package com.data

import android.content.Context
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "https://cw6xrt4j-8080.brs.devtunnels.ms/"

    private val cliente = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request()
                .newBuilder()
                .header("X-Tunnel-Skip-AntiPhishing-Page", "true")
                .build()

            chain.proceed(request)
        }
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)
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

    val token = preferencias.getString("jwt_token", "").orEmpty()

    require(token.isNotBlank()) {
        "No existe una sesion activa"
    }

    return "Bearer $token"
}