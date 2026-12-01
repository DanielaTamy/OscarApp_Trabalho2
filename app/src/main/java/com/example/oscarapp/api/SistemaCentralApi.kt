package com.example.oscarapp.api
import android.content.Context
import com.example.oscarapp.R
import com.example.oscarapp.model.PedidoLogin
import com.example.oscarapp.model.PedidoVoto
import com.example.oscarapp.model.RespostaLogin
import com.example.oscarapp.model.RespostaVoto
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
interface SistemaCentralApi {
    @POST("login")
    suspend fun entrar(@Body pedido: PedidoLogin): RespostaLogin
    @POST("votos")
    suspend fun confirmar(@Body pedido: PedidoVoto): RespostaVoto
}
fun apiCentral(contexto: Context): SistemaCentralApi = Retrofit.Builder()
    .baseUrl(contexto.getString(R.string.oscar_api_base_url))
    .addConverterFactory(GsonConverterFactory.create())
    .build()
    .create(SistemaCentralApi::class.java)