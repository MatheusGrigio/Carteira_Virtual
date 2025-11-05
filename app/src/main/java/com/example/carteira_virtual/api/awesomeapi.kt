package com.example.carteira_virtual.api

import com.example.carteira_virtual.model.cotacao
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface ServicoAwesomeApi {

    @GET("json/last/{moedas}")
    suspend fun buscarCotacao(
        @Path("moedas") moedas: String
    ): Response<Map<String, cotacao>>
}