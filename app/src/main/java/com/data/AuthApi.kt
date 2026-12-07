package com.data

import com.model.Usuario
import com.model.LoginRequest
import com.model.LoginResponse
import com.model.RegisterRequest
import com.model.RecoverRequest
import com.model.SolicitarCodigoRequest
import com.model.RestablecerContrasenaRequest
import com.model.CambiarContrasenaRequest
import com.model.CrearUsuarioRequest
import com.model.CambiarEstadoUsuarioRequest
import com.model.ActualizarUsuarioRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Path
import retrofit2.http.GET
import retrofit2.http.Header

interface AuthApi {

    @DELETE("api/auth/delete/{correo}")
    suspend fun deleteUser(
        @Path("correo") correo: String
    ): Response<Unit>

    @GET("api/auth/users")
    suspend fun getUsers(
        @Header("Authorization") token: String
    ): Response<List<Usuario>>

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<Unit>

    @PUT("api/auth/recover")
    suspend fun recoverPassword(
        @Body request: RecoverRequest
    ): Response<Unit>

    @POST("api/auth/solicitar-codigo")
    suspend fun solicitarCodigo(
        @Body request: SolicitarCodigoRequest
    ): Response<Unit>

    @PUT("api/auth/restablecer-contrasena")
    suspend fun restablecerContrasena(
        @Body request: RestablecerContrasenaRequest
    ): Response<Unit>

    @PUT("api/auth/cambiar-contrasena")
    suspend fun cambiarContrasena(
        @Header("Authorization") token: String,
        @Body request: CambiarContrasenaRequest
    ): Response<Unit>

    @POST("api/auth/crear-usuario")
    suspend fun crearUsuario(
        @Header("Authorization") token: String,
        @Body request: CrearUsuarioRequest
    ): Response<Unit>

    @PUT("api/auth/usuarios/{id}/estado")
    suspend fun cambiarEstadoUsuario(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body request: CambiarEstadoUsuarioRequest
    ): Response<Unit>

    @PUT("api/auth/usuarios/{id}")
    suspend fun actualizarUsuario(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body request: ActualizarUsuarioRequest
    ): Response<Unit>
}