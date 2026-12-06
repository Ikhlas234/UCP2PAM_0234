package com.ikhlas.ternakku.repositori

import com.ikhlas.ternakku.apiservice.ServiceApiTernak
import com.ikhlas.ternakku.modeldata.DataHewan
import com.ikhlas.ternakku.modeldata.HewanRequest
import com.ikhlas.ternakku.modeldata.ResponseHewan
import com.ikhlas.ternakku.modeldata.ResponsePesan
import retrofit2.Response

interface RepositoryHewan {
    suspend fun getDataHewan(): List<DataHewan>
    suspend fun getSatuHewan(id: Int): DataHewan
    suspend fun postDataHewan(hewan: HewanRequest): Response<ResponseHewan>
    suspend fun editSatuHewan(id: Int, hewan: HewanRequest): Response<ResponseHewan>
    suspend fun hapusSatuHewan(id: Int): Response<ResponsePesan>
}

class JaringanRepositoryHewan(
    private val serviceApiTernak: ServiceApiTernak
) : RepositoryHewan {

    // Backend membungkus data di field "data", jadi yang diambil hanya isinya
    override suspend fun getDataHewan(): List<DataHewan> =
        serviceApiTernak.getHewan().data

    override suspend fun getSatuHewan(id: Int): DataHewan =
        serviceApiTernak.getSatuHewan(id).data
            ?: throw IllegalStateException("Hewan tidak ditemukan")

    override suspend fun postDataHewan(hewan: HewanRequest): Response<ResponseHewan> =
        serviceApiTernak.postHewan(hewan)

    override suspend fun editSatuHewan(id: Int, hewan: HewanRequest): Response<ResponseHewan> =
        serviceApiTernak.editHewan(id, hewan)

    override suspend fun hapusSatuHewan(id: Int): Response<ResponsePesan> =
        serviceApiTernak.hapusHewan(id)
}
