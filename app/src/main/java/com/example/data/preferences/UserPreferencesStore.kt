package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.AppLanguage
import com.example.core.AppThemeMode
import com.example.data.local.EncryptedStorageManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "stylesaathi_prefs")

data class AppPreferences(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val reducedMotion: Boolean = false,
    val aiPhotoConsent: Boolean = false,
    val dailyReminderEnabled: Boolean = true,
    val priceAlertEnabled: Boolean = true,
    val guestModeActive: Boolean = false,
    val privacyScreenShield: Boolean = false
)

class UserPreferencesStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language_code")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val AI_PHOTO_CONSENT = booleanPreferencesKey("ai_photo_consent")
        val DAILY_REMINDER = booleanPreferencesKey("daily_reminder")
        val PRICE_ALERT = booleanPreferencesKey("price_alert")
        val GUEST_MODE = booleanPreferencesKey("guest_mode")
        val PRIVACY_SCREEN_SHIELD = booleanPreferencesKey("privacy_screen_shield")
    }

    val preferences: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            themeMode = AppThemeMode.fromName(prefs[Keys.THEME_MODE]),
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            aiPhotoConsent = prefs[Keys.AI_PHOTO_CONSENT] ?: false,
            dailyReminderEnabled = prefs[Keys.DAILY_REMINDER] ?: true,
            priceAlertEnabled = prefs[Keys.PRICE_ALERT] ?: true,
            guestModeActive = prefs[Keys.GUEST_MODE] ?: false,
            privacyScreenShield = prefs[Keys.PRIVACY_SCREEN_SHIELD] ?: false
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    private val encryptedStorage by lazy {
        EncryptedStorageManager.getInstance(context.applicationContext)
    }

    suspend fun setAiPhotoConsent(granted: Boolean) {
        context.dataStore.edit { it[Keys.AI_PHOTO_CONSENT] = granted }
        runCatching { encryptedStorage.putEncryptedBoolean("ai_photo_consent", granted) }
    }

    suspend fun setDailyReminder(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DAILY_REMINDER] = enabled }
    }

    suspend fun setPriceAlert(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRICE_ALERT] = enabled }
    }

    suspend fun setGuestMode(active: Boolean) {
        context.dataStore.edit { it[Keys.GUEST_MODE] = active }
    }

    suspend fun setPrivacyScreenShield(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRIVACY_SCREEN_SHIELD] = enabled }
        runCatching { encryptedStorage.putEncryptedBoolean("privacy_screen_shield", enabled) }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
        runCatching { encryptedStorage.clearAll() }
    }
}
