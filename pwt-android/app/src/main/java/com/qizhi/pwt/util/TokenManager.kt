package com.qizhi.pwt.util

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class TokenManager(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        PREFS_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveToken(token: String) {
        sharedPreferences.edit().putString(KEY_JWT_TOKEN, token).apply()
    }

    fun getToken(): String? {
        return sharedPreferences.getString(KEY_JWT_TOKEN, null)
    }

    fun clearToken() {
        sharedPreferences.edit().remove(KEY_JWT_TOKEN).apply()
    }

    fun hasToken(): Boolean {
        return getToken() != null
    }

    fun saveUserInfo(role: String, displayName: String) {
        sharedPreferences.edit()
            .putString(KEY_USER_ROLE, role)
            .putString(KEY_USER_DISPLAY_NAME, displayName)
            .apply()
    }

    fun getUserRole(): String? {
        return sharedPreferences.getString(KEY_USER_ROLE, null)
    }

    fun getUserDisplayName(): String? {
        return sharedPreferences.getString(KEY_USER_DISPLAY_NAME, null)
    }

    fun clearUserInfo() {
        sharedPreferences.edit()
            .remove(KEY_USER_ROLE)
            .remove(KEY_USER_DISPLAY_NAME)
            .apply()
    }

    fun saveFcmToken(token: String) {
        sharedPreferences.edit().putString(KEY_FCM_TOKEN, token).apply()
    }

    fun getFcmToken(): String? {
        return sharedPreferences.getString(KEY_FCM_TOKEN, null)
    }

    companion object {
        private const val PREFS_NAME = "pwt_secure_prefs"
        private const val KEY_JWT_TOKEN = "jwt_token"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_USER_DISPLAY_NAME = "user_display_name"
        private const val KEY_FCM_TOKEN = "fcm_token"
    }
}
