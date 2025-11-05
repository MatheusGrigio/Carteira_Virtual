package com.example.carteira_virtual.api

import com.example.carteira_virtual.api.ServicoAwesomeApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ClienteRetrofit {

    private const val BASE_URL = "https://economia.awesomeapi.com.br/"

    val instancia: ServicoAwesomeApi by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(ServicoAwesomeApi::class.java)
    }
}