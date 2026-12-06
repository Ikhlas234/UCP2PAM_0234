package com.ikhlas.ternakku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Satu data hewan seperti yang dikirim backend (tabel hewans)
@Serializable
data class DataHewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

// Isi body saat menambah (POST) atau mengubah (PUT) hewan.
// Dibuat terpisah dari DataHewan karena id dibuat otomatis oleh database.
@Serializable
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

// Respons GET /hewan -> { success, message, data: [ ... ] }
@Serializable
data class ResponseListHewan(
    val success: Boolean = false,
    val message: String = "",
    val data: List<DataHewan> = emptyList()
)

// Respons GET/POST/PUT satu hewan -> { success, message, data: { ... } }
@Serializable
data class ResponseHewan(
    val success: Boolean = false,
    val message: String = "",
    val data: DataHewan? = null
)

// Respons DELETE /hewan/{id} -> { success, message }
@Serializable
data class ResponsePesan(
    val success: Boolean = false,
    val message: String = ""
)
