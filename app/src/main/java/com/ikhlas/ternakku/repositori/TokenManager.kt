package com.ikhlas.ternakku.repositori

import android.content.Context
import androidx.core.content.edit

// Menyimpan token JWT dan username di SharedPreferences,
// supaya pengguna tetap login walaupun aplikasi ditutup.
class TokenManager(context: Context) {

    private val prefs = context.getSharedPreferences(NAMA_PREFS, Context.MODE_PRIVATE)

    fun simpanSesi(token: String, username: String) {
        prefs.edit {
            putString(KEY_TOKEN, token)
            putString(KEY_USERNAME, username)
        }
    }

    fun ambilToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun ambilUsername(): String? = prefs.getString(KEY_USERNAME, null)

    fun sudahLogin(): Boolean = !ambilToken().isNullOrBlank()

    // Dipanggil saat logout atau saat token ditolak server (401/403)
    fun hapusSesi() {
        prefs.edit { clear() }
    }

    companion object {
        private const val NAMA_PREFS = "ternakku_prefs"
        private const val KEY_TOKEN = "token"
        private const val KEY_USERNAME = "username"
    }
}
