package com.example.vitarecord

import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
    @GET("/usuarios")
    fun obtenerUsuarios(): Call<List<Usuario>>
}
