package com.ikhlas.ternakku.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ikhlas.ternakku.repositori.RepositoryHewan
import com.ikhlas.ternakku.repositori.pesanError
import com.ikhlas.ternakku.repositori.pesanJaringan

class EntryViewModel(private val repositoryHewan: RepositoryHewan) : ViewModel() {
    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var pesanError by mutableStateOf<String?>(null)
        private set

    var sedangMenyimpan by mutableStateOf(false)
        private set

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(detailHewan = detailHewan, isEntryValid = detailHewan.isValid())
        pesanError = null
    }

    // Mengembalikan true jika data berhasil disimpan di server
    suspend fun addHewan(): Boolean {
        if (!uiStateHewan.detailHewan.isValid()) return false
        sedangMenyimpan = true
        return try {
            val response = repositoryHewan.postDataHewan(uiStateHewan.detailHewan.toHewanRequest())
            if (response.isSuccessful) {
                true
            } else {
                pesanError = response.pesanError()
                false
            }
        } catch (e: Exception) {
            pesanError = e.pesanJaringan()
            false
        } finally {
            sedangMenyimpan = false
        }
    }
}
