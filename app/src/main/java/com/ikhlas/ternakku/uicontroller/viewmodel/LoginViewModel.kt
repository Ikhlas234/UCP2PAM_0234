package com.ikhlas.ternakku.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas.ternakku.repositori.HasilAuth
import com.ikhlas.ternakku.repositori.RepositoryAuth
import com.ikhlas.ternakku.repositori.pesanJaringan
import kotlinx.coroutines.launch

data class UIStateLogin(
    val email: String = "",
    val password: String = "",
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null
) {
    val isEntryValid: Boolean
        get() = email.isNotBlank() && password.isNotBlank()
}

class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {
    var uiStateLogin by mutableStateOf(UIStateLogin())
        private set

    fun updateEmail(email: String) {
        uiStateLogin = uiStateLogin.copy(email = email, pesanError = null)
    }

    fun updatePassword(password: String) {
        uiStateLogin = uiStateLogin.copy(password = password, pesanError = null)
    }

    fun login(onLoginSukses: () -> Unit) {
        if (!uiStateLogin.isEntryValid) return
        viewModelScope.launch {
            uiStateLogin = uiStateLogin.copy(sedangMemuat = true, pesanError = null)
            val hasil = try {
                repositoryAuth.login(uiStateLogin.email.trim(), uiStateLogin.password)
            } catch (e: Exception) {
                HasilAuth.Gagal(e.pesanJaringan())
            }
            when (hasil) {
                is HasilAuth.Sukses -> {
                    uiStateLogin = UIStateLogin()
                    onLoginSukses()
                }
                is HasilAuth.Gagal -> {
                    uiStateLogin = uiStateLogin.copy(sedangMemuat = false, pesanError = hasil.pesan)
                }
            }
        }
    }
}
