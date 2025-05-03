package com.example.vitarecord

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiConfiguracion {

    // const val URL = "https://vitarecord-api.onrender.com"
    const val URL = "https://vitarecord.onrender.com/"

    fun getApiService(): ApiService {
        val retrofit = Retrofit.Builder()
            .baseUrl(URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        return retrofit.create(ApiService::class.java)
    }
}
