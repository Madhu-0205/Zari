package com.example.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.File
import java.io.FileOutputStream
import java.net.SocketTimeoutException
import java.net.UnknownHostException

private val IPV4_REGEX = Regex("^(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})$")
private val PROMPT_DIRECTIVE_REGEX = Regex(
    "\\b(OUTFIT_IDS|MISSING_PIECES|COMPARE_PRODUCT|FOLLOW_UPS|SYSTEM|INSTRUCTIONS)\\s*:",
    RegexOption.IGNORE_CASE
)
private val EMAIL_PII_REGEX = Regex("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b")
private val PHONE_PII_REGEX = Regex("(?:\\+?\\d{1,3}[\\s.-]?)?(?:\\(?\\d{3,4}\\)?[\\s.-]?)?\\d{3}[\\s.-]?\\d{4,6}\\b")
private val LONG_DIGIT_ID_REGEX = Regex("\\b\\d{10,16}\\b")
private val SPACED_TWELVE_DIGIT_ID_REGEX = Regex("\\b\\d{4}[\\s-]\\d{4}[\\s-]\\d{4}\\b")
private val PAN_ID_REGEX = Regex("\\b[A-Z]{5}\\d{4}[A-Z]\\b")
private val BEARER_OR_KEY_REGEX = Regex("(?:Bearer\\s+[A-Za-z0-9._\\-+/=]{12,}|AIza[0-9A-Za-z\\-_]{20,}|ya29\\.[0-9A-Za-z\\-_]{16,})")
private val URL_SECRET_PARAM_REGEX = Regex("([?&](?:token|key|api_key|apikey|secret|auth|password|sig|signature)=)[^&\\s]+", RegexOption.IGNORE_CASE)

fun isSafeExternalHttpsUrl(rawUrl: String): Boolean {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty() || trimmed.length > 2048 || trimmed.any { it.isWhitespace() } || trimmed.contains("\\") || trimmed.contains("@")) {
        return false
    }
    val uri = Uri.parse(trimmed)
    if (!uri.scheme.equals("https", ignoreCase = true)) return false
    if (!uri.userInfo.isNullOrEmpty()) return false
    if (uri.port != -1 && uri.port != 443) return false
    val host = uri.host?.trim()?.lowercase() ?: return false
    if (host.isEmpty() || host.startsWith(".") || host.endsWith(".") || host.startsWith("-") || host.endsWith("-")) return false
    if (host == "localhost" || host.endsWith(".local") || host.endsWith(".internal") || host.endsWith(".localhost")) {
        return false
    }
    if (host.contains(":") || host.startsWith("[")) return false
    val ipMatch = IPV4_REGEX.matchEntire(host)
    if (ipMatch != null) {
        val octets = ipMatch.groupValues.drop(1).mapNotNull { it.toIntOrNull() }
        if (octets.size != 4 || octets.any { it !in 0..255 }) return false
        val (a, b, _, _) = octets
        val isRestricted = a == 0 ||
            a == 10 ||
            a == 127 ||
            (a == 169 && b == 254) ||
            (a == 172 && b in 16..31) ||
            (a == 192 && b == 168) ||
            (a == 100 && b in 64..127)
        if (isRestricted) return false
    } else if (!host.contains(".")) {
        return false
    }
    return true
}

fun isAllowedGarmentImageUri(rawUri: String, internalFilesDir: File? = null): Boolean {
    val trimmed = rawUri.trim()
    if (trimmed.isEmpty() || trimmed.length > 1000 || trimmed.any { it.isWhitespace() }) return false
    val uri = Uri.parse(trimmed)
    return when (uri.scheme?.lowercase()) {
        "content" -> !uri.authority.isNullOrBlank()
        "https" -> isSafeExternalHttpsUrl(trimmed)
        "file" -> {
            val path = uri.path ?: return false
            if (path.contains("..")) return false
            if (internalFilesDir != null) {
                runCatching {
                    val wardrobeRoot = File(internalFilesDir, "wardrobe").canonicalFile
                    val target = File(path).canonicalFile
                    target.path.startsWith(wardrobeRoot.path + File.separator)
                }.getOrDefault(false)
            } else {
                path.startsWith("/data/") && !path.contains("..")
            }
        }
        else -> false
    }
}

fun sanitizeGarmentImageUri(rawUri: String): String {
    val trimmed = rawUri.trim().take(1000)
    if (trimmed.isEmpty()) return ""
    return if (isAllowedGarmentImageUri(trimmed, internalFilesDir = null)) trimmed else ""
}

fun redactSensitivePii(raw: String): String {
    if (raw.isBlank()) return ""
    var redacted = BEARER_OR_KEY_REGEX.replace(raw, "[redacted]")
    redacted = URL_SECRET_PARAM_REGEX.replace(redacted) { match ->
        "${match.groupValues[1]}[redacted]"
    }
    redacted = EMAIL_PII_REGEX.replace(redacted, "[redacted]")
    redacted = PAN_ID_REGEX.replace(redacted, "[redacted]")
    redacted = SPACED_TWELVE_DIGIT_ID_REGEX.replace(redacted, "[redacted]")
    redacted = LONG_DIGIT_ID_REGEX.replace(redacted, "[redacted]")
    redacted = PHONE_PII_REGEX.replace(redacted) { match ->
        val digitCount = match.value.count { it.isDigit() }
        if (digitCount >= 10) "[redacted]" else match.value
    }
    return redacted
}

fun sanitizeAiPromptInput(raw: String, maxLen: Int = 500): String {
    if (raw.isBlank() || maxLen <= 0) return ""
    val noControl = buildString(raw.length) {
        for (ch in raw) {
            if (ch == '\n' || ch == '\r' || ch == '\t') {
                append(' ')
            } else if (!ch.isISOControl()) {
                append(ch)
            }
        }
    }
    val scrubbed = redactSensitivePii(PROMPT_DIRECTIVE_REGEX.replace(noControl, ""))
    return scrubbed
        .replace(Regex("\\s+"), " ")
        .trim()
        .take(maxLen)
}

fun safeUserErrorMessage(error: Throwable?, fallback: String): String {
    if (error == null) return fallback
    val causes = generateSequence(error) { it.cause }.toList()
    val root = causes.lastOrNull() ?: error
    return when {
        causes.any { it is com.google.firebase.ai.type.QuotaExceededException } ->
            "AI stylist quota is temporarily busy. Please wait a few seconds and retry."
        causes.any { it is com.google.firebase.ai.type.RequestTimeoutException } ->
            "Zari AI timed out while thinking. Please check your connection and try again."
        root is FirebaseNetworkException || root is UnknownHostException || root is SocketTimeoutException ->
            "Network connection unavailable. Please check your internet and try again."
        error is FirebaseFirestoreException -> when (error.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Access denied for this wardrobe item. Please sign in again."
            FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                "Your session expired. Please sign in with Google again."
            FirebaseFirestoreException.Code.UNAVAILABLE ->
                "Cloud service temporarily unavailable. Your changes will retry shortly."
            else -> if (BuildConfig.DEBUG) error.localizedMessage?.takeIf { it.isNotBlank() } ?: fallback else fallback
        }
        BuildConfig.DEBUG -> error.localizedMessage?.takeIf { it.isNotBlank() } ?: fallback
        else -> fallback
    }
}

fun writeExportJsonToCacheFile(context: Context, jsonContent: String): Uri {
    val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
    exportDir.listFiles()?.forEach { oldFile ->
        if (oldFile.isFile) oldFile.delete()
    }
    val file = File(exportDir, "zari_export_${System.currentTimeMillis()}.json")
    file.writeText(jsonContent, Charsets.UTF_8)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

fun writeLookbookSpreadImageToCache(
    context: Context,
    @androidx.annotation.DrawableRes drawableRes: Int,
    spreadId: String
): Uri? = runCatching {
    val lookbookDir = File(context.cacheDir, "lookbook").apply { mkdirs() }
    lookbookDir.listFiles()?.forEach { oldFile ->
        if (oldFile.isFile) oldFile.delete()
    }
    val safeSlug = spreadId.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "spread" }
    val outFile = File(lookbookDir, "zari_${safeSlug}_${System.currentTimeMillis()}.jpg")
    val bitmap = android.graphics.BitmapFactory.decodeResource(context.resources, drawableRes)
        ?: return null
    try {
        outFile.outputStream().use { stream ->
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 92, stream)
        }
    } finally {
        bitmap.recycle()
    }
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
}.getOrNull()

fun loadDownsampledBitmapFromUri(context: Context, uri: Uri, maxDim: Int): Bitmap? {
    return try {
        val appContext = context.applicationContext
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        appContext.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        while ((bounds.outWidth / sampleSize) > maxDim * 2 || (bounds.outHeight / sampleSize) > maxDim * 2) {
            sampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize.coerceAtLeast(1) }
        appContext.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)
        }
    } catch (_: Exception) {
        null
    }
}

fun saveSanitizedGarmentImageToInternal(
    context: Context,
    sourceUri: Uri,
    maxDim: Int = 1280
): Uri? {
    var decoded: Bitmap? = null
    var rotated: Bitmap? = null
    var scaled: Bitmap? = null
    return try {
        val appContext = context.applicationContext
        decoded = loadDownsampledBitmapFromUri(appContext, sourceUri, maxDim) ?: return null

        val exifOrientation = runCatching {
            appContext.contentResolver.openInputStream(sourceUri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val matrix = Matrix().apply {
            when (exifOrientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> postScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> {
                    postRotate(90f)
                    postScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_TRANSVERSE -> {
                    postRotate(270f)
                    postScale(-1f, 1f)
                }
            }
        }
        rotated = if (!matrix.isIdentity) {
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        } else {
            decoded
        }

        scaled = if (rotated.width > maxDim || rotated.height > maxDim) {
            val ratio = maxDim.toFloat() / maxOf(rotated.width, rotated.height).toFloat()
            Bitmap.createScaledBitmap(
                rotated,
                (rotated.width * ratio).toInt().coerceAtLeast(1),
                (rotated.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else {
            rotated
        }

        // Re-encoding as fresh JPEG strips all EXIF GPS, camera serial, and personal metadata tags.
        val dir = File(appContext.filesDir, "wardrobe").apply { mkdirs() }
        val outFile = File(dir, "g_${System.currentTimeMillis()}_${java.util.UUID.randomUUID().toString().take(6)}.jpg")
        FileOutputStream(outFile).use { fos ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 85, fos)
        }
        Uri.fromFile(outFile)
    } catch (_: Exception) {
        null
    } finally {
        if (scaled != null && scaled !== rotated && !scaled.isRecycled) scaled.recycle()
        if (rotated != null && rotated !== decoded && !rotated.isRecycled) rotated.recycle()
        if (decoded != null && !decoded.isRecycled) decoded.recycle()
    }
}

fun deleteManagedGarmentImageIfOrphaned(
    context: Context,
    imageUri: String,
    remainingImageUris: Collection<String>
) {
    if (imageUri.isBlank() || remainingImageUris.any { it == imageUri }) return
    val uri = Uri.parse(imageUri)
    if (!uri.scheme.equals("file", ignoreCase = true)) return
    val rawPath = uri.path ?: return
    runCatching {
        val wardrobeRoot = File(context.filesDir, "wardrobe").canonicalFile
        val target = File(rawPath).canonicalFile
        if (target.path.startsWith(wardrobeRoot.path + File.separator) && target.isFile) {
            target.delete()
        }
    }
}

fun cleanupTransientLocalCaches(context: Context) {
    val appContext = context.applicationContext
    runCatching { File(appContext.cacheDir, "captures").deleteRecursively() }
    runCatching { File(appContext.cacheDir, "exports").deleteRecursively() }
    runCatching { File(appContext.cacheDir, "lookbook").deleteRecursively() }
    ZariImageLoader.clearCaches(appContext)
}

fun cleanupAllLocalWardrobeFiles(context: Context) {
    val appContext = context.applicationContext
    runCatching { File(appContext.filesDir, "wardrobe").deleteRecursively() }
    cleanupTransientLocalCaches(appContext)
}

data class GoogleIdTokenValidationResult(
    val isValid: Boolean,
    val failureReason: String? = null,
    val subject: String = ""
)

fun generateAuthNoncePair(): Pair<String, String> {
    val bytes = ByteArray(32)
    java.security.SecureRandom().nextBytes(bytes)
    val rawNonce = android.util.Base64.encodeToString(
        bytes,
        android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING
    )
    val digest = java.security.MessageDigest.getInstance("SHA-256")
        .digest(rawNonce.toByteArray(Charsets.UTF_8))
    val hashedNonce = digest.joinToString("") { "%02x".format(it) }
    return rawNonce to hashedNonce
}

fun validateGoogleIdTokenClaims(
    idToken: String,
    expectedAudience: String,
    expectedHashedNonce: String?,
    nowEpochSeconds: Long = System.currentTimeMillis() / 1000L
): GoogleIdTokenValidationResult {
    val parts = idToken.trim().split(".")
    if (parts.size != 3 || parts.any { it.isBlank() }) {
        return GoogleIdTokenValidationResult(false, "Malformed Google ID token structure.")
    }
    return try {
        val payloadBytes = android.util.Base64.decode(
            parts[1],
            android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING
        )
        val claims = org.json.JSONObject(String(payloadBytes, Charsets.UTF_8))
        val issuer = claims.optString("iss", "")
        if (issuer != "https://accounts.google.com" && issuer != "accounts.google.com") {
            return GoogleIdTokenValidationResult(false, "Untrusted Google ID token issuer.")
        }
        val audience = claims.optString("aud", "")
        if (expectedAudience.isBlank() || audience != expectedAudience) {
            return GoogleIdTokenValidationResult(false, "Google ID token audience mismatch.")
        }
        val subject = claims.optString("sub", "")
        if (subject.isBlank()) {
            return GoogleIdTokenValidationResult(false, "Google ID token missing subject.")
        }
        val hasEmailClaim = claims.has("email") || claims.has("email_verified")
        if (hasEmailClaim && !claims.optBoolean("email_verified", false)) {
            return GoogleIdTokenValidationResult(false, "Google account email is not verified.")
        }
        val exp = claims.optLong("exp", 0L)
        if (exp <= nowEpochSeconds - 30L) {
            return GoogleIdTokenValidationResult(false, "Google ID token is expired.")
        }
        val iat = claims.optLong("iat", 0L)
        if (iat > nowEpochSeconds + 120L) {
            return GoogleIdTokenValidationResult(false, "Google ID token issued-at timestamp is invalid.")
        }
        val nbf = claims.optLong("nbf", 0L)
        if (nbf > nowEpochSeconds + 60L) {
            return GoogleIdTokenValidationResult(false, "Google ID token is not active yet.")
        }
        if (!expectedHashedNonce.isNullOrBlank()) {
            val tokenNonce = claims.optString("nonce", "")
            val expectedBytes = expectedHashedNonce.toByteArray(Charsets.UTF_8)
            val actualBytes = tokenNonce.toByteArray(Charsets.UTF_8)
            if (tokenNonce.isBlank() || !java.security.MessageDigest.isEqual(expectedBytes, actualBytes)) {
                return GoogleIdTokenValidationResult(false, "Google ID token nonce mismatch.")
            }
        }
        GoogleIdTokenValidationResult(isValid = true, subject = subject)
    } catch (_: Exception) {
        GoogleIdTokenValidationResult(false, "Unable to parse Google ID token claims.")
    }
}
