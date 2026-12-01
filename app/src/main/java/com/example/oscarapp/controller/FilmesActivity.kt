package com.example.oscarapp.controller

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.oscarapp.R
import com.example.oscarapp.api.apiIndicados
import com.example.oscarapp.data.SessaoVotacao
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class FilmesActivity : AppCompatActivity() {

    private lateinit var lista: RecyclerView
    private lateinit var progresso: ProgressBar
    private lateinit var aviso: TextView
    private lateinit var tentar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (SessaoVotacao.login == null) {
            finish()
            return
        }

        setContentView(R.layout.activity_filmes)

        lista = findViewById(R.id.lista_filmes)
        progresso = findViewById(R.id.progresso_filmes)
        aviso = findViewById(R.id.aviso_filmes)
        tentar = findViewById(R.id.tentar_filmes)

        lista.layoutManager = LinearLayoutManager(this)

        carregarFilmes()
    }

    fun recarregar(
        @Suppress("UNUSED_PARAMETER") visao: View
    ) = carregarFilmes()

    private fun carregarFilmes() {
        progresso.visibility = View.VISIBLE
        tentar.visibility = View.GONE
        aviso.text = ""

        lifecycleScope.launch {
            try {
                val filmes = apiIndicados(
                    this@FilmesActivity
                ).buscarFilmes()

                lista.adapter = FilmesAdapter(filmes) { filme ->
                    startActivity(
                        Intent(
                            this@FilmesActivity,
                            DetalheFilmeActivity::class.java
                        ).apply {
                            putExtra("FILME", filme)
                        }
                    )
                }

                if (filmes.isEmpty()) {
                    mostrarAviso("Nenhum filme disponível.")
                }

            } catch (_: IOException) {
                mostrarAviso(
                    "Não foi possível acessar a lista de filmes."
                )

            } catch (erro: HttpException) {
                mostrarAviso(
                    "Erro ao buscar filmes (HTTP ${erro.code()})."
                )

            } catch (_: JsonParseException) {
                mostrarAviso(
                    "A lista de filmes veio em um formato inválido."
                )

            } finally {
                progresso.visibility = View.GONE
            }
        }
    }

    private fun mostrarAviso(mensagem: String) {
        aviso.text = mensagem
        tentar.visibility = View.VISIBLE
    }
}