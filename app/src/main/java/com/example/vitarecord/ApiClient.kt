package com.example.vitarecord
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


object ApiClient {
    private const val BASE_URL = "http://10.0.2.2:3000/"  // <-- esta URL apunta al backend local



    val retrofit: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // Para convertir JSON automáticamente
            .build()
            .create(ApiService::class.java)//pone la URL base, el converter JSON y crea una instancia de ApiService para que la app la use.
    }
}