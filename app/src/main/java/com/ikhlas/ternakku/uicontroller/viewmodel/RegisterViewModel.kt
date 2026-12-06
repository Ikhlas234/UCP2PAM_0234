package com.ikhlas.ternakku.uicontroller.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas.ternakku.repositori.HasilAuth
import com.ikhlas.ternakku.repositori.RepositoryAuth
import com.ikhlas.ternakku.repositori.pesanJaringan
import kotlinx.coroutines.launch

// Aturan validasi sama dengan backend (auth.validation.js)
data class UIStateRegister(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null
) {
    val errorUsername: String?
        get() = when {
            username.isEmpty() -> null
            username.trim().length < 3 -> "Username minimal 3 karakter"
            username.trim().contains(' ') -> "Username tidak boleh mengandung spasi"
            else -> null
        }

    val errorEmail: String?
        get() = if (email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            "Format email salah"
        } else {
            null
        }

    val errorPassword: String?
        get() = if (password.isNotEmpty() && password.length < 8) {
            "Password minimal 8 karakter"
        } else {
            null
        }

    val isEntryValid: Boolean
        get() = username.isNotBlank() && email.isNotBlank() && password.isNotBlank() &&
            errorUsername == null && errorEmail == null && errorPassword == null
}

class RegisterViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {
    var uiStateRegister by mutableStateOf(UIStateRegister())
        private set

    fun updateUsername(username: String) {
        uiStateRegister = uiStateRegister.copy(username = username, pesanError = null)
    }

    fun updateEmail(email: String) {
        uiStateRegister = uiStateRegister.copy(email = email, pesanError = null)
    }

    fun updatePassword(password: String) {
        uiStateRegister = uiStateRegister.copy(password = password, pesanError = null)
    }

    fun register(onRegisterSukses: () -> Unit) {
        if (!uiStateRegister.isEntryValid) return
        viewModelScope.launch {
            uiStateRegister = uiStateRegister.copy(sedangMemuat = true, pesanError = null)
            val hasil = try {
                repositoryAuth.register(
                    uiStateRegister.username.trim(),
                    uiStateRegister.email.trim(),
                    uiStateRegister.password
                )
            } catch (e: Exception) {
                HasilAuth.Gagal(e.pesanJaringan())
            }
            when (hasil) {
                is HasilAuth.Sukses -> {
                    uiStateRegister = UIStateRegister()
                    onRegisterSukses()
                }
                is HasilAuth.Gagal -> {
                    uiStateRegister = uiStateRegister.copy(sedangMemuat = false, pesanError = hasil.pesan)
                }
            }
        }
    }
}
