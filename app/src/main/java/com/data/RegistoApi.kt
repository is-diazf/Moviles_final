package com.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface RegistrosApi {
    @POST("api/registros")
    suspend fun guardarRegistro(
        @Header("Authorization") token: String,
        @Body registro: Registro
    ): Response<Unit>

    @GET("api/registros")
    suspend fun listar(
        @Header("Authorization") token: String
    ): Response<List<Registro>>

    @GET("api/registros/mis-registros")
    suspend fun misRegistros(
        @Header("Authorization") token: String
    ): Response<List<Registro>>
}