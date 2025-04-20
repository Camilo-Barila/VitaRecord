package com.example.vitarecord

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    // Obtener todos los usuarios (opcional)
    @GET("/usuarios")
    fun obtenerUsuarios(): Call<List<Usuario>>

    // Registrar un nuevo usuario (usando RegistroRequest)
    @POST("/usuarios")
    fun registrarUsuario(@Body nuevoUsuario: RegistroRequest): Call<RegistroResponse>
}
