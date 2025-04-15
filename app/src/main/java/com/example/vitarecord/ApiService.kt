package com.example.vitarecord

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Call

interface ApiService {
    @GET("/usuarios")
    fun obtenerUsuarios(): Call<List<Usuario>>

    @POST("/usuarios")
    fun registrarUsuario(@Body nuevoUsuario: Usuario): Call<Usuario>
}
