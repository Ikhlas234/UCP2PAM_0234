package com.ikhlas.ternakku.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas.ternakku.repositori.RepositoryHewan
import com.ikhlas.ternakku.repositori.pesanError
import com.ikhlas.ternakku.repositori.pesanJaringan
import com.ikhlas.ternakku.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var pesanError by mutableStateOf<String?>(null)
        private set

    var sedangMenyimpan by mutableStateOf(false)
        private set

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    // Isi form dengan data lama saat halaman edit dibuka
    init {
        viewModelScope.launch {
            try {
                uiStateHewan = repositoryHewan.getSatuHewan(idHewan).toUiStateHewan(true)
            } catch (e: Exception) {
                pesanError = e.pesanJaringan()
            }
        }
    }

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(detailHewan = detailHewan, isEntryValid = detailHewan.isValid())
        pesanError = null
    }

    // Mengembalikan true jika perubahan berhasil disimpan
    suspend fun editSatuHewan(): Boolean {
        if (!uiStateHewan.detailHewan.isValid()) return false
        sedangMenyimpan = true
        return try {
            val response = repositoryHewan.editSatuHewan(idHewan, uiStateHewan.detailHewan.toHewanRequest())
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
