package com.ikhlas.ternakku.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas.ternakku.modeldata.DataHewan
import com.ikhlas.ternakku.repositori.RepositoryAuth
import com.ikhlas.ternakku.repositori.RepositoryHewan
import com.ikhlas.ternakku.repositori.pesanJaringan
import com.ikhlas.ternakku.repositori.tokenDitolak
import kotlinx.coroutines.launch

sealed interface StatusUiHewan {
    data class Success(val hewan: List<DataHewan>) : StatusUiHewan
    data class Error(val pesan: String) : StatusUiHewan
    object Loading : StatusUiHewan
    object SesiHabis : StatusUiHewan
}

class HomeViewModel(
    private val repositoryHewan: RepositoryHewan,
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var listHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    // Kata kunci pencarian (fitur Search pada CRUDS)
    var kataKunci by mutableStateOf("")
        private set

    val username: String
        get() = repositoryAuth.ambilUsername().orEmpty()

    fun loadHewan() {
        viewModelScope.launch {
            listHewan = StatusUiHewan.Loading
            listHewan = try {
                StatusUiHewan.Success(repositoryHewan.getDataHewan())
            } catch (e: Exception) {
                if (e.tokenDitolak()) {
                    // Token tidak ada / kadaluarsa -> hapus sesi lalu kembali ke login
                    repositoryAuth.logout()
                    StatusUiHewan.SesiHabis
                } else {
                    StatusUiHewan.Error(e.pesanJaringan())
                }
            }
        }
    }

    fun updateKataKunci(kata: String) {
        kataKunci = kata
    }

    // API tidak punya endpoint pencarian, jadi data disaring di aplikasi
    fun cariHewan(daftar: List<DataHewan>): List<DataHewan> {
        val kata = kataKunci.trim()
        if (kata.isEmpty()) return daftar
        return daftar.filter {
            it.nama.contains(kata, ignoreCase = true) ||
                it.jenis.contains(kata, ignoreCase = true) ||
                it.status.contains(kata, ignoreCase = true)
        }
    }

    fun logout() {
        repositoryAuth.logout()
    }
}
