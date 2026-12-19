package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.util.Base64
import androidx.annotation.VisibleForTesting
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.io.File
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Manages AES-256 encrypted preferences via [EncryptedSharedPreferences] (AES256-SIV keys +
 * AES256-GCM values backed by Android Keystore [MasterKey]) alongside 256-bit random keys for:
 * 1. SQLCipher full-database encryption ([getOrCreateDatabasePassphraseBytes]).
 * 2. Per-record AES-256-GCM authenticated payload sealing ([sealJson] / [unsealJson]) bound with AAD.
 */
class EncryptedStorageManager private constructor(
    private val encryptedPrefs: SharedPreferences
) {

    private val secureRandom = SecureRandom()
    private val keyLock = Any()

    @Volatile
    private var cachedRecordKey: SecretKey? = null

    val isUsingHardwareEncryptedPrefs: Boolean
        get() = encryptedPrefs is EncryptedSharedPreferences

    fun getOrCreateDatabasePassphraseBytes(): ByteArray {
        synchronized(keyLock) {
            val existing = encryptedPrefs.getString(KEY_SQLCIPHER_PASSPHRASE, null)
            if (!existing.isNullOrBlank()) {
                val decoded = runCatching { Base64.decode(existing, Base64.NO_WRAP) }.getOrNull()
                if (decoded != null && decoded.size == AES_256_KEY_BYTES) {
                    return decoded
                }
            }
            val raw = ByteArray(AES_256_KEY_BYTES).also { secureRandom.nextBytes(it) }
            val encoded = Base64.encodeToString(raw, Base64.NO_WRAP)
            encryptedPrefs.edit().putString(KEY_SQLCIPHER_PASSPHRASE, encoded).apply()
            return raw
        }
    }

    private fun getOrCreateRecordAesKey(): SecretKey {
        cachedRecordKey?.let { return it }
        synchronized(keyLock) {
            cachedRecordKey?.let { return it }
            val existing = encryptedPrefs.getString(KEY_RECORD_AES_256, null)
            val keyBytes = if (!existing.isNullOrBlank()) {
                runCatching { Base64.decode(existing, Base64.NO_WRAP) }
                    .getOrNull()
                    ?.takeIf { it.size == AES_256_KEY_BYTES }
            } else {
                null
            } ?: ByteArray(AES_256_KEY_BYTES).also { raw ->
                secureRandom.nextBytes(raw)
                encryptedPrefs.edit()
                    .putString(KEY_RECORD_AES_256, Base64.encodeToString(raw, Base64.NO_WRAP))
                    .apply()
            }
            return SecretKeySpec(keyBytes, "AES").also { cachedRecordKey = it }
        }
    }

    fun sealJson(
        userId: String,
        entityType: String,
        entityId: String,
        plainJson: String
    ): String {
        val key = getOrCreateRecordAesKey()
        val iv = ByteArray(GCM_IV_BYTES).also { secureRandom.nextBytes(it) }
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        cipher.updateAAD(buildAad(userId, entityType, entityId))
        val ciphertext = cipher.doFinal(plainJson.toByteArray(Charsets.UTF_8))
        val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
        val cipherB64 = Base64.encodeToString(ciphertext, Base64.NO_WRAP)
        return "$PAYLOAD_VERSION:$ivB64:$cipherB64"
    }

    fun unsealJson(
        userId: String,
        entityType: String,
        entityId: String,
        sealedPayload: String
    ): String? {
        if (!sealedPayload.startsWith("$PAYLOAD_VERSION:")) return null
        val parts = sealedPayload.split(":", limit = 3)
        if (parts.size != 3) return null
        return runCatching {
            val iv = Base64.decode(parts[1], Base64.NO_WRAP)
            val ciphertext = Base64.decode(parts[2], Base64.NO_WRAP)
            if (iv.size != GCM_IV_BYTES || ciphertext.isEmpty()) return null
            val key = getOrCreateRecordAesKey()
            val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            cipher.updateAAD(buildAad(userId, entityType, entityId))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        }.getOrNull()
    }

    fun setLastSyncTimestamp(userId: String, epochMs: Long) {
        if (userId.isBlank()) return
        encryptedPrefs.edit()
            .putLong(syncKeyFor(userId), epochMs)
            .putString(KEY_LAST_ACTIVE_UID, userId)
            .apply()
    }

    fun getLastSyncTimestamp(userId: String): Long {
        if (userId.isBlank()) return 0L
        return encryptedPrefs.getLong(syncKeyFor(userId), 0L)
    }

    fun putEncryptedString(key: String, value: String) {
        encryptedPrefs.edit().putString(USER_META_PREFIX + key, value).apply()
    }

    fun getEncryptedString(key: String): String? =
        encryptedPrefs.getString(USER_META_PREFIX + key, null)

    fun putEncryptedBoolean(key: String, value: Boolean) {
        encryptedPrefs.edit().putBoolean(USER_META_PREFIX + key, value).apply()
    }

    fun getEncryptedBoolean(key: String, defaultValue: Boolean = false): Boolean =
        encryptedPrefs.getBoolean(USER_META_PREFIX + key, defaultValue)

    fun clearUserMetadata(userId: String) {
        if (userId.isBlank()) return
        encryptedPrefs.edit()
            .remove(syncKeyFor(userId))
            .apply()
    }

    fun clearAll() {
        synchronized(keyLock) {
            cachedRecordKey = null
            encryptedPrefs.edit().clear().apply()
        }
    }

    private fun buildAad(userId: String, entityType: String, entityId: String): ByteArray =
        "$userId|$entityType|$entityId".toByteArray(Charsets.UTF_8)

    private fun syncKeyFor(userId: String): String = "last_sync_ms_$userId"

    companion object {
        const val PREFS_FILE_NAME = "zari_encrypted_prefs"
        private const val KEY_SQLCIPHER_PASSPHRASE = "db_sqlcipher_passphrase_v1"
        private const val KEY_RECORD_AES_256 = "record_aes_256_gcm_v1"
        private const val KEY_LAST_ACTIVE_UID = "last_active_uid"
        private const val USER_META_PREFIX = "meta_"
        private const val PAYLOAD_VERSION = "v1"
        private const val AES_256_KEY_BYTES = 32
        private const val GCM_IV_BYTES = 12
        private const val GCM_TAG_BITS = 128
        private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"

        @Volatile
        private var instance: EncryptedStorageManager? = null

        fun getInstance(context: Context): EncryptedStorageManager {
            return instance ?: synchronized(this) {
                instance ?: EncryptedStorageManager(
                    createBackingPrefs(context.applicationContext)
                ).also { instance = it }
            }
        }

        @VisibleForTesting
        fun createForTesting(backingPrefs: SharedPreferences): EncryptedStorageManager =
            EncryptedStorageManager(backingPrefs)

        @VisibleForTesting
        internal fun resetInstanceForTests() {
            synchronized(this) {
                instance = null
            }
        }

        @Suppress("DEPRECATION")
        private fun createBackingPrefs(appContext: Context): SharedPreferences {
            return try {
                createHardwareEncryptedPrefs(appContext)
            } catch (e: Exception) {
                // Only fall back to private app SharedPreferences inside Robolectric JVM tests where
                // AndroidKeyStore hardware/TEE backing is absent; on real Android devices, purge corrupted
                // Tink keyset files once and re-create EncryptedSharedPreferences cleanly.
                if (Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) {
                    appContext.getSharedPreferences("${PREFS_FILE_NAME}_robolectric", Context.MODE_PRIVATE)
                } else {
                    runCatching {
                        File(appContext.filesDir.parentFile, "shared_prefs/$PREFS_FILE_NAME.xml").delete()
                    }
                    createHardwareEncryptedPrefs(appContext)
                }
            }
        }

        @Suppress("DEPRECATION")
        private fun createHardwareEncryptedPrefs(appContext: Context): SharedPreferences {
            val masterKey = MasterKey.Builder(appContext)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            return EncryptedSharedPreferences.create(
                appContext,
                PREFS_FILE_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        }
    }
}
