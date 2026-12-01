package com.example.oscarapp.api

import android.content.Context
import com.example.oscarapp.R
import com.example.oscarapp.model.Diretor
import com.example.oscarapp.model.Filme
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface IndicadosApi {

    @GET("filme.json")
    suspend fun buscarFilmes(): List<Filme>

    @GET("diretor.json")
    suspend fun buscarDiretores(): List<Diretor>
}

fun apiIndicados(contexto: Context): IndicadosApi =
    Retrofit.Builder()
        .baseUrl(contexto.getString(R.string.oscar_catalogo_base_url))
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(IndicadosApi::class.java)