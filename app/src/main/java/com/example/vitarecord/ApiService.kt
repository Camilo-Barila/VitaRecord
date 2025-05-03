package com.example.vitarecord

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Body
import retrofit2.http.POST


interface ApiService {
    @GET("/usuarios")
    fun obtenerUsuarios(): Call<List<Usuario>>

    @POST("/recuperar-password")
    fun recuperarPassword(@Body datos: Map<String, String>): Call<RespuestaRecuperacion>

    // Registrar un nuevo usuario (usando RegistroRequest)
    @POST("registrarse")
    fun registrarUsuario(@Body request: RegistroRequest): Call<RegistroResponse>


    //login
    @POST("login")
    fun loginUsuario(@Body request: LoginRequest): Call<LoginResponse>
}