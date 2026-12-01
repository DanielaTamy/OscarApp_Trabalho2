package com.example.oscarapp.controller

import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.oscarapp.R
import com.example.oscarapp.data.SessaoVotacao
import com.example.oscarapp.data.VotosLocais
import com.example.oscarapp.model.Filme
import java.io.IOException

class DetalheFilmeActivity : AppCompatActivity() {

    private lateinit var filme: Filme

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val indicado = receberFilme()

        if (SessaoVotacao.login == null || indicado == null) {
            finish()
            return
        }

        filme = indicado

        setContentView(R.layout.activity_detalhe_filme)

        findViewById<TextView>(R.id.nome_filme).text = filme.nome
        findViewById<TextView>(R.id.genero_filme).text = filme.genero

        val poster = findViewById<ImageView>(R.id.poster_filme)
        PosterFilme.exibir(poster, filme)
    }

    override fun onResume() {
        super.onResume()

        if (::filme.isInitialized) {
            findViewById<Button>(R.id.votar_filme).isEnabled =
                SessaoVotacao.votoConfirmado == null
        }
    }

    @Suppress("DEPRECATION")
    private fun receberFilme(): Filme? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("FILME", Filme::class.java)
        } else {
            intent.getSerializableExtra("FILME") as? Filme
        }

    fun votar(@Suppress("UNUSED_PARAMETER") visao: View) {
        val login = SessaoVotacao.login ?: return

        if (SessaoVotacao.votoConfirmado != null) return

        val votos = VotosLocais(this, login)

        try {
            votos.salvar(
                votos.ler().copy(
                    filmeId = filme.identificador,
                    filmeNome = filme.nome
                )
            )

            Toast.makeText(
                this,
                "Voto em filme salvo.",
                Toast.LENGTH_SHORT
            ).show()

            finish()

        } catch (_: IOException) {
            Toast.makeText(
                this,
                "Falha ao salvar o voto.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}