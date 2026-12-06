package com.ikhlas.ternakku.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas.ternakku.modeldata.DataHewan
import com.ikhlas.ternakku.repositori.RepositoryHewan
import com.ikhlas.ternakku.repositori.pesanError
import com.ikhlas.ternakku.repositori.pesanJaringan
import com.ikhlas.ternakku.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface StatusUIDetail {
    data class Success(val hewan: DataHewan) : StatusUIDetail
    data class Error(val pesan: String) : StatusUIDetail
    object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    // id hewan diambil dari argumen rute "detail/{id_hewan}"
    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set

    var pesanHapus by mutableStateOf<String?>(null)
        private set

    fun getSatuHewan() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetail.Loading
            statusUIDetail = try {
                StatusUIDetail.Success(hewan = repositoryHewan.getSatuHewan(idHewan))
            } catch (e: Exception) {
                StatusUIDetail.Error(e.pesanJaringan())
            }
        }
    }

    // Mengembalikan true jika hewan berhasil dihapus
    suspend fun hapusSatuHewan(): Boolean {
        return try {
            val response = repositoryHewan.hapusSatuHewan(idHewan)
            if (response.isSuccessful) {
                true
            } else {
                pesanHapus = response.pesanError()
                false
            }
        } catch (e: Exception) {
            pesanHapus = e.pesanJaringan()
            false
        }
    }
}
