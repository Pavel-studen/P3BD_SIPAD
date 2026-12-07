package com.example.sipad.data.remote

import android.content.Context
import android.content.SharedPreferences

object AuthTokenManager {

    private const val PREF_NAME = "sipad_auth"
    private const val TOKEN_KEY = "auth_token"

    private lateinit var preferences: SharedPreferences

    fun initialize(context: Context) {
        preferences = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )
    }

    fun saveToken(token: String) {
        preferences.edit()
            .putString(TOKEN_KEY, token)
            .apply()
    }

    fun getToken(): String? {
        return preferences.getString(TOKEN_KEY, null)
    }

    fun clearToken() {
        preferences.edit()
            .remove(TOKEN_KEY)
            .apply()
    }
}