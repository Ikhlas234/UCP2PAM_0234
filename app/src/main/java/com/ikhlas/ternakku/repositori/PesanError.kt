package com.ikhlas.ternakku.repositori

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

// Mengambil pesan error dari body respons backend.
// Backend mengirim { "message": "..." } atau { "errors": [ { "msg": "..." } ] }
fun Response<*>.pesanError(): String {
    val teks = try {
        errorBody()?.string().orEmpty()
    } catch (e: IOException) {
        ""
    }
    return try {
        val json = Json.parseToJsonElement(teks).jsonObject
        json["message"]?.jsonPrimitive?.contentOrNull
            ?: json["errors"]?.jsonArray?.firstOrNull()
                ?.jsonObject?.get("msg")?.jsonPrimitive?.contentOrNull
            ?: "Terjadi kesalahan (kode ${code()})"
    } catch (e: Exception) {
        "Terjadi kesalahan (kode ${code()})"
    }
}

// Mengubah exception menjadi pesan yang mudah dipahami pengguna
fun Throwable.pesanJaringan(): String = when (this) {
    is IOException -> "Tidak dapat terhubung ke server. Pastikan backend sudah berjalan."
    is HttpException -> response()?.pesanError() ?: "Terjadi kesalahan (kode ${code()})"
    else -> "Terjadi kesalahan: ${message ?: "tidak diketahui"}"
}

// true jika server menolak token (belum login / token kadaluarsa)
fun Throwable.tokenDitolak(): Boolean =
    this is HttpException && (code() == 401 || code() == 403)
