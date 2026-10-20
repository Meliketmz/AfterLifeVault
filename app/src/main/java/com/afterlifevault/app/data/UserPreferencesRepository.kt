package com.afterlifevault.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.afterlifevault.app.security.PasswordManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

data class UserProfile(
    val firstName: String = "",
    val lastName: String = "",
    val hasProfile: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    companion object {
        private val KEY_FIRST_NAME = stringPreferencesKey("first_name")
        private val KEY_LAST_NAME = stringPreferencesKey("last_name")
        private val KEY_HAS_PROFILE = booleanPreferencesKey("has_profile")

        private const val SECURE_PREFS_FILE = "secure_vault_prefs"
        private const val KEY_PASSWORD_HASH = "stored_password_hash"
        private const val KEY_PASSWORD_SALT = "stored_password_salt"
    }

    // EncryptedSharedPreferences (Android KeyStore Destekli)
    private val securePrefs: SharedPreferences by lazy {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                SECURE_PREFS_FILE,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            // Düşük seviyeli erişimlerde veya testlerde fallback
            context.getSharedPreferences(SECURE_PREFS_FILE, Context.MODE_PRIVATE)
        }
    }

    // DataStore Veri Akisi (Ad, Soyad, Profil Var mi)
    val userProfileFlow: Flow<UserProfile> = context.dataStore.data.map { preferences ->
        UserProfile(
            firstName = preferences[KEY_FIRST_NAME] ?: "",
            lastName = preferences[KEY_LAST_NAME] ?: "",
            hasProfile = preferences[KEY_HAS_PROFILE] ?: false
        )
    }

    val hasProfileFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_HAS_PROFILE] ?: false
    }

    /**
     * Profil bilgilerini DataStore'a, Parola Hash ve Tuzunu ise EncryptedSharedPreferences'a kaydeder.
     * Ağır CPU işlemlerini Dispatchers.Default üzerinde asenkron yürütür.
     */
    suspend fun saveProfile(firstName: String, lastName: String, rawPassword: String) = withContext(Dispatchers.Default) {
        // 1. PasswordManager kullanarak Parolayi Tuzla & Hashle
        val hashedResult = PasswordManager.hashPassword(rawPassword)

        // 2. Hash ve Tuzu Şifreli Depoya Sakla
        securePrefs.edit()
            .putString(KEY_PASSWORD_HASH, hashedResult.hashBase64)
            .putString(KEY_PASSWORD_SALT, hashedResult.saltBase64)
            .apply()

        // 3. Ad, Soyad ve Profil Bayragini Jetpack DataStore'a Yaz
        context.dataStore.edit { preferences ->
            preferences[KEY_FIRST_NAME] = firstName.trim()
            preferences[KEY_LAST_NAME] = lastName.trim()
            preferences[KEY_HAS_PROFILE] = true
        }
    }

    /**
     * Girilen parolayi EncryptedSharedPreferences'taki Hash/Tuz ile kıyaslar.
     * Ağır CPU hesabını Dispatchers.Default üzerinde çalıştırır.
     */
    suspend fun verifyPassword(inputPassword: String): Boolean = withContext(Dispatchers.Default) {
        val storedHash = securePrefs.getString(KEY_PASSWORD_HASH, null) ?: return@withContext false
        val storedSalt = securePrefs.getString(KEY_PASSWORD_SALT, null) ?: return@withContext false

        PasswordManager.verifyPassword(
            inputPassword = inputPassword,
            storedHashBase64 = storedHash,
            storedSaltBase64 = storedSalt
        )
    }
}
