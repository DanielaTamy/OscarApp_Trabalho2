package com.example.oscarapp.controller

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.oscarapp.R
import com.example.oscarapp.api.apiCentral
import com.example.oscarapp.data.SessaoVotacao
import com.example.oscarapp.data.VotosLocais
import com.example.oscarapp.model.PedidoLogin
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class MainActivity : AppCompatActivity() {
    private lateinit var campoLogin: EditText
    private lateinit var campoSenha: EditText
    private lateinit var botao: Button
    private lateinit var progresso: ProgressBar
    private lateinit var aviso: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SessaoVotacao.encerrar()
        setContentView(R.layout.activity_main)
        campoLogin = findViewById(R.id.campo_login)
        campoSenha = findViewById(R.id.campo_senha)
        botao = findViewById(R.id.botao_entrar)
        progresso = findViewById(R.id.progresso_login)
        aviso = findViewById(R.id.aviso_login)
    }

    fun entrar(@Suppress("UNUSED_PARAMETER") visao: View) {
        val login = campoLogin.text.toString().trim()
        val senha = campoSenha.text.toString()
        aviso.text = ""
        if (login.isBlank() || login.length > 80) {
            campoLogin.error = "Informe um login de até 80 caracteres."
            return
        }
        if (senha.isBlank() || senha.toByteArray(Charsets.UTF_8).size > 72) {
            campoSenha.error = "Informe uma senha válida."
            return
        }

        botao.isEnabled = false
        progresso.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val resposta = apiCentral(this@MainActivity).entrar(PedidoLogin(login, senha))
                val usuario = resposta.login
                val sessao = resposta.sessao
                val token = resposta.token
                if (usuario.isNullOrBlank() || sessao.isNullOrBlank() || token == null || token !in 0..100) {
                    aviso.text = "O servidor enviou uma sessão inválida."
                    return@launch
                }
                SessaoVotacao.iniciar(usuario, token, sessao, resposta.voto)
                if (resposta.voto != null) VotosLocais(this@MainActivity, usuario).apagar()
                campoSenha.text.clear()
                startActivity(Intent(this@MainActivity, BoasVindasActivity::class.java))
                finish()
            } catch (_: IOException) {
                aviso.text = "Não foi possível acessar o Sistema Central."
            } catch (erro: HttpException) {
                aviso.text = when (erro.code()) {
                    400 -> "Confira os campos de login e senha."
                    401 -> "Login ou senha incorretos."
                    else -> "Falha ao entrar. Tente novamente."
                }
            } catch (_: JsonParseException) {
                aviso.text = "O servidor enviou uma resposta inválida."
            } finally {
                progresso.visibility = View.GONE
                botao.isEnabled = true
            }
        }
    }
}
