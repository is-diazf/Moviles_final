package com.data

import android.content.Context
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "http://10.155.84.172:8080/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authApi: AuthApi by lazy {
        retrofit.create(AuthApi::class.java)
    }

    val registrosApi: RegistrosApi by lazy {
        retrofit.create(RegistrosApi::class.java)
    }
}

fun autorizacion(context: Context): String {

    val preferencias = context.getSharedPreferences(
        "cuentas_demo",
        Context.MODE_PRIVATE
    )

    val token = preferencias.getString("jwt_token", "")
        .orEmpty()

    require(token.isNotBlank()) {
        "No existe una sesion activa"
    }

    return "Bearer $token"
}