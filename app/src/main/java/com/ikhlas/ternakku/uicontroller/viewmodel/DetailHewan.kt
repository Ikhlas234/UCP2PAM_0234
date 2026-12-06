package com.ikhlas.ternakku.uicontroller.viewmodel

import com.ikhlas.ternakku.modeldata.DataHewan
import com.ikhlas.ternakku.modeldata.HewanRequest

// State satu halaman form (Entry dan Edit)
data class UIStateHewan(
    val detailHewan: DetailHewan = DetailHewan(),
    val isEntryValid: Boolean = false
)

// Isi kolom-kolom form. Harga disimpan sebagai String
// karena TextField hanya menerima teks.
data class DetailHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = STATUS_TERSEDIA
)

const val STATUS_TERSEDIA = "tersedia"
const val STATUS_TERJUAL = "terjual"

// Aturan validasi form, dipakai oleh EntryViewModel dan EditViewModel
fun DetailHewan.isValid(): Boolean =
    nama.isNotBlank() &&
        jenis.isNotBlank() &&
        (harga.toIntOrNull() ?: 0) > 0 &&
        status in listOf(STATUS_TERSEDIA, STATUS_TERJUAL)

// Form -> body request yang dikirim ke API
fun DetailHewan.toHewanRequest(): HewanRequest = HewanRequest(
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir.ifBlank { null },
    harga = harga.toIntOrNull() ?: 0,
    status = status
)

// Data dari API -> isi form (untuk halaman Edit)
fun DataHewan.toDetailHewan(): DetailHewan = DetailHewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir.orEmpty(),
    harga = harga.toString(),
    status = status
)

fun DataHewan.toUiStateHewan(isEntryValid: Boolean = false): UIStateHewan = UIStateHewan(
    detailHewan = this.toDetailHewan(),
    isEntryValid = isEntryValid
)
