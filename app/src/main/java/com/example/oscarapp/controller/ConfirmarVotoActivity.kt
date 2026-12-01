package com.example.oscarapp.controller
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.oscarapp.R
import com.example.oscarapp.api.apiCentral
import com.example.oscarapp.data.SessaoVotacao
import com.example.oscarapp.data.VotosLocais
import com.example.oscarapp.model.PedidoVoto
import com.example.oscarapp.model.RespostaVoto
import com.example.oscarapp.model.Voto
import com.google.gson.Gson
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.launch
import retrofit2.HttpException
class ConfirmarVotoActivity : AppCompatActivity() {
    private lateinit var filme: TextView
    private lateinit var diretor: TextView
    private lateinit var campoToken: EditText
    private lateinit var botao: Button
    private lateinit var progresso: ProgressBar
    private lateinit var estadoVoto: TextView
    private lateinit var votos: VotosLocais
    private var enviando = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val login = SessaoVotacao.login
        if (login == null) {
            finish()
            return
        }
        votos = VotosLocais(this, login)
        setContentView(R.layout.activity_confirmar_voto)
        filme = findViewById(R.id.filme_escolhido)
        diretor = findViewById(R.id.diretor_escolhido)
        campoToken = findViewById(R.id.campo_token)
        botao = findViewById(R.id.botao_confirmar)
        progresso = findViewById(R.id.progresso_confirmacao)
        estadoVoto = findViewById(R.id.estado_voto)
        atualizarTela()
    }
    override fun onResume() {
        super.onResume()
        if (::votos.isInitialized) atualizarTela()
    }
    private fun atualizarTela() {
        val definitivo = SessaoVotacao.votoConfirmado
        val escolha = definitivo ?: votos.ler()
        filme.text = "Filme: ${escolha.filmeNome ?: "a escolher"}"
        diretor.text = "Diretor: ${escolha.diretorNome ?: "a escolher"}"
        val temDoisVotos = !escolha.filmeId.isNullOrBlank() && !escolha.diretorId.isNullOrBlank()
        campoToken.visibility = if (definitivo == null) View.VISIBLE else View.GONE
        botao.visibility = if (definitivo == null) View.VISIBLE else View.GONE
        botao.isEnabled = definitivo == null && temDoisVotos && !enviando
        campoToken.isEnabled = !enviando
        estadoVoto.text = when {
            definitivo != null -> "Voto confirmado."
            !temDoisVotos -> "Escolha um filme e um diretor antes de confirmar."
            else -> "Digite o token exibido na tela de boas-vindas."
        }
    }
    fun confirmar(@Suppress("UNUSED_PARAMETER") visao: View) {
        if (enviando || SessaoVotacao.votoConfirmado != null) return
        val sessao = SessaoVotacao.identificadorSessao ?: return
        val escolha = votos.ler()
        val filmeId = escolha.filmeId ?: return
        val diretorId = escolha.diretorId ?: return
        val token = campoToken.text.toString().trim().toIntOrNull()
        if (token == null || token !in 0..100) {
            campoToken.error = "Digite um token entre 0 e 100."
            return
        }
        enviando = true
        atualizarTela()
        progresso.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val definitivo = apiCentral(this@ConfirmarVotoActivity)
                    .confirmar(PedidoVoto(sessao, token, filmeId, diretorId)).voto
                if (definitivo == null) {
                    mostrarDialogo("Falha", "O servidor não devolveu o voto confirmado.")
                } else {
                    registrarConfirmado(definitivo)
                    mostrarDialogo("Sucesso", "Seus votos foram confirmados.")
                }
            } catch (_: IOException) {
                mostrarDialogo("Falha", "Não foi possível acessar o Sistema Central.")
            } catch (erro: HttpException) {
                tratarErroHttp(erro)
            } catch (_: JsonParseException) {
                mostrarDialogo("Falha", "A resposta do servidor é inválida.")
            } finally {
                enviando = false
                progresso.visibility = View.GONE
                atualizarTela()
            }
        }
    }
    private fun tratarErroHttp(erro: HttpException) {
        when (erro.code()) {
            400 -> mostrarDialogo("Falha", "Confira os votos e o token informado.")
            401 -> mostrarDialogo("Falha", "Token incorreto ou sessão expirada.")
            409 -> {
                val definitivo = try {
                    erro.response()?.errorBody()?.use { corpo ->
                        Gson().fromJson(corpo.charStream(), RespostaVoto::class.java)?.voto
                    }
                } catch (_: JsonParseException) {
                    null
                }
                if (definitivo != null) registrarConfirmado(definitivo)
                mostrarDialogo("Voto já confirmado", "O Sistema Central já tem seu voto.")
            }
            503 -> mostrarDialogo("Falha", "O catálogo está indisponível. Tente mais tarde.")
            else -> mostrarDialogo("Falha", "O servidor não confirmou o voto.")
        }
    }
    private fun registrarConfirmado(voto: Voto) {
        SessaoVotacao.confirmar(voto)
        votos.apagar()
        campoToken.text.clear()
    }
    private fun mostrarDialogo(titulo: String, mensagem: String) {
        AlertDialog.Builder(this).setTitle(titulo).setMessage(mensagem).setPositiveButton("OK", null).show()
    }
}
