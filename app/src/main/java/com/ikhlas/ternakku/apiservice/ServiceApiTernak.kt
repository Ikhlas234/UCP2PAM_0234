package com.ikhlas.ternakku.apiservice

import com.ikhlas.ternakku.modeldata.HewanRequest
import com.ikhlas.ternakku.modeldata.LoginRequest
import com.ikhlas.ternakku.modeldata.LoginResponse
import com.ikhlas.ternakku.modeldata.RegisterRequest
import com.ikhlas.ternakku.modeldata.RegisterResponse
import com.ikhlas.ternakku.modeldata.ResponseHewan
import com.ikhlas.ternakku.modeldata.ResponseListHewan
import com.ikhlas.ternakku.modeldata.ResponsePesan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Daftar endpoint backend ternak-be (base URL: .../api/v1/)
interface ServiceApiTernak {

    // ---------- Auth (tidak perlu token) ----------
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    // ---------- Hewan (wajib token, ditambahkan oleh interceptor) ----------
    @GET("hewan")
    suspend fun getHewan(): ResponseListHewan

    @GET("hewan/{id}")
    suspend fun getSatuHewan(@Path("id") id: Int): ResponseHewan

    @POST("hewan")
    suspend fun postHewan(@Body body: HewanRequest): Response<ResponseHewan>

    @PUT("hewan/{id}")
    suspend fun editHewan(@Path("id") id: Int, @Body body: HewanRequest): Response<ResponseHewan>

    @DELETE("hewan/{id}")
    suspend fun hapusHewan(@Path("id") id: Int): Response<ResponsePesan>
}
