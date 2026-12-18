package com.example.core

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

fun isSafeExternalHttpsUrl(rawUrl: String): Boolean {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() }) return false
    val uri = Uri.parse(trimmed)
    return uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
}

fun isAllowedGarmentImageUri(rawUri: String, internalFilesDir: File? = null): Boolean {
    val trimmed = rawUri.trim()
    if (trimmed.isEmpty()) return false
    val uri = Uri.parse(trimmed)
    return when (uri.scheme?.lowercase()) {
        "content" -> !uri.authority.isNullOrBlank()
        "https" -> !uri.host.isNullOrBlank()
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
                path.isNotBlank()
            }
        }
        else -> false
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

fun cleanupAllLocalWardrobeFiles(context: Context) {
    runCatching { File(context.filesDir, "wardrobe").deleteRecursively() }
    runCatching { File(context.cacheDir, "captures").deleteRecursively() }
    runCatching { File(context.cacheDir, "exports").deleteRecursively() }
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
        val exp = claims.optLong("exp", 0L)
        if (exp <= nowEpochSeconds - 30L) {
            return GoogleIdTokenValidationResult(false, "Google ID token is expired.")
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

