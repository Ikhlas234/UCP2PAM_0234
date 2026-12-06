package com.ikhlas.ternakku.repositori

import com.ikhlas.ternakku.apiservice.ServiceApiTernak
import com.ikhlas.ternakku.modeldata.LoginRequest
import com.ikhlas.ternakku.modeldata.RegisterRequest

// Hasil proses login / register yang dikirim ke ViewModel
sealed interface HasilAuth {
    data class Sukses(val pesan: String) : HasilAuth
    data class Gagal(val pesan: String) : HasilAuth
}

interface RepositoryAuth {
    suspend fun login(email: String, password: String): HasilAuth
    suspend fun register(username: String, email: String, password: String): HasilAuth
    fun logout()
    fun sudahLogin(): Boolean
    fun ambilUsername(): String?
}

class JaringanRepositoryAuth(
    private val serviceApiTernak: ServiceApiTernak,
    private val tokenManager: TokenManager
) : RepositoryAuth {

    override suspend fun login(email: String, password: String): HasilAuth {
        val response = serviceApiTernak.login(LoginRequest(email, password))
        val body = response.body()
        val token = body?.token
        return if (response.isSuccessful && !token.isNullOrBlank()) {
            // Authentication berhasil -> simpan token untuk request berikutnya
            tokenManager.simpanSesi(token, body.user?.username.orEmpty())
            HasilAuth.Sukses(body.message)
        } else {
            HasilAuth.Gagal(response.pesanError())
        }
    }

    override suspend fun register(username: String, email: String, password: String): HasilAuth {
        val response = serviceApiTernak.register(RegisterRequest(username, email, password))
        return if (response.isSuccessful) {
            HasilAuth.Sukses(response.body()?.message.orEmpty())
        } else {
            HasilAuth.Gagal(response.pesanError())
        }
    }

    override fun logout() = tokenManager.hapusSesi()

    override fun sudahLogin(): Boolean = tokenManager.sudahLogin()

    override fun ambilUsername(): String? = tokenManager.ambilUsername()
}
