package com.example.oscarapp.controller
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.oscarapp.R
import com.example.oscarapp.api.apiIndicados
import com.example.oscarapp.data.SessaoVotacao
import com.example.oscarapp.data.VotosLocais
import com.example.oscarapp.model.Diretor
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.launch
import retrofit2.HttpException
class DiretoresActivity : AppCompatActivity() {
    private lateinit var grupo: RadioGroup
    private lateinit var progresso: ProgressBar
    private lateinit var aviso: TextView
    private lateinit var tentar: Button
    private lateinit var botaoVotar: Button
    private lateinit var votos: VotosLocais
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val login = SessaoVotacao.login
        if (login == null) {
            finish()
            return
        }
        votos = VotosLocais(this, login)
        setContentView(R.layout.activity_diretores)
        grupo = findViewById(R.id.grupo_diretores)
        progresso = findViewById(R.id.progresso_diretores)
        aviso = findViewById(R.id.aviso_diretores)
        tentar = findViewById(R.id.tentar_diretores)
        botaoVotar = findViewById(R.id.votar_diretor)
        carregarDiretores()
    }
    fun recarregar(@Suppress("UNUSED_PARAMETER") visao: View) = carregarDiretores()
    private fun carregarDiretores() {
        progresso.visibility = View.VISIBLE
        tentar.visibility = View.GONE
        aviso.text = ""
        botaoVotar.isEnabled = false
        lifecycleScope.launch {
            try {
                val diretores = apiIndicados(this@DiretoresActivity).buscarDiretores()
                preencherDiretores(diretores)
                if (diretores.isEmpty()) mostrarAviso("Nenhum diretor disponível.")
            } catch (_: IOException) {
                mostrarAviso("Não foi possível acessar a lista de diretores.")
            } catch (erro: HttpException) {
                mostrarAviso("Erro ao buscar diretores (HTTP ${erro.code()}).")
            } catch (_: JsonParseException) {
                mostrarAviso("A lista de diretores veio em um formato inválido.")
            } finally {
                progresso.visibility = View.GONE
            }
        }
    }
    private fun preencherDiretores(diretores: List<Diretor>) {
        grupo.clearCheck()
        grupo.removeAllViews()
        val confirmado = SessaoVotacao.votoConfirmado
        val selecionado = (confirmado ?: votos.ler()).diretorId
        for (diretor in diretores) {
            val opcao = RadioButton(this)
            opcao.id = View.generateViewId()
            opcao.text = diretor.nome
            opcao.tag = diretor
            opcao.isEnabled = confirmado == null
            grupo.addView(opcao)
            if (diretor.identificador == selecionado) grupo.check(opcao.id)
        }
        botaoVotar.isEnabled = diretores.isNotEmpty() && confirmado == null
    }
    fun votar(@Suppress("UNUSED_PARAMETER") visao: View) {
        if (SessaoVotacao.votoConfirmado != null) return
        val selecionado = grupo.checkedRadioButtonId
        if (selecionado == View.NO_ID) {
            aviso.text = "Selecione um diretor."
            return
        }
        val diretor = grupo.findViewById<RadioButton>(selecionado)?.tag as? Diretor ?: return
        try {
            votos.salvar(votos.ler().copy(diretorId = diretor.identificador, diretorNome = diretor.nome))
            Toast.makeText(this, "Voto em diretor salvo.", Toast.LENGTH_SHORT).show()
            finish()
        } catch (_: IOException) {
            aviso.text = "Falha ao salvar o voto."
        }
    }
    private fun mostrarAviso(mensagem: String) {
        aviso.text = mensagem
        tentar.visibility = View.VISIBLE
    }
}