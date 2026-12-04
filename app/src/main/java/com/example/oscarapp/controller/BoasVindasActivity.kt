package com.example.oscarapp.controller

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.oscarapp.R
import com.example.oscarapp.data.SessaoVotacao

class BoasVindasActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val token = SessaoVotacao.token
        if (SessaoVotacao.login == null || token == null) {
            voltarAoLogin()
            return
        }
        setContentView(R.layout.activity_boas_vindas)
        findViewById<TextView>(R.id.texto_token).text = "Token de votação: $token"
    }

    fun abrirFilmes(@Suppress("UNUSED_PARAMETER") visao: View) {
        startActivity(Intent(this, FilmesActivity::class.java))
    }

    fun abrirDiretores(@Suppress("UNUSED_PARAMETER") visao: View) {
        startActivity(Intent(this, DiretoresActivity::class.java))
    }

    fun abrirConfirmacao(@Suppress("UNUSED_PARAMETER") visao: View) {
        startActivity(Intent(this, ConfirmarVotoActivity::class.java))
    }

    fun sair(@Suppress("UNUSED_PARAMETER") visao: View) {
        voltarAoLogin()
    }

    private fun voltarAoLogin() {
        SessaoVotacao.encerrar()
        val navegacao = Intent(this, MainActivity::class.java)
        navegacao.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(navegacao)
        finish()
    }
}
