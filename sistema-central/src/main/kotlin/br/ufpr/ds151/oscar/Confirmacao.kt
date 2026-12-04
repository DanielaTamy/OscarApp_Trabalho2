package br.ufpr.ds151.oscar
import java.util.UUID
import org.springframework.http.HttpStatus
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
@RestController
open class Confirmacao(
    private val banco: JdbcClient,
    private val sincronizador: SincronizadorCatalogo
) {
    private data class Sessao(val usuarioId: Long, val token: Int)
    @PostMapping("/votos")
    @Transactional
    open fun confirmar(@RequestBody pedido: Map<String, Any?>): Map<String, Map<String, String>> {
        val sessaoId = lerSessao(pedido)
        val token = pedido["token"] as? Int
        val filmeId = (pedido["filmeId"] as? String).orEmpty().trim()
        val diretorId = (pedido["diretorId"] as? String).orEmpty().trim()
        if (token == null || token !in 0..100 || filmeId.isBlank() || diretorId.isBlank()) {
            throw ErroApi(HttpStatus.BAD_REQUEST, "Informe os dois votos e o token.")
        }
        val sessao = banco.sql("""
            SELECT usuario_id, token FROM sessoes
            WHERE identificador = :sessao AND expira_em > CURRENT_TIMESTAMP
        """.trimIndent())
            .param("sessao", sessaoId.toString())
            .query { linha, _ -> Sessao(linha.getLong("usuario_id"), linha.getInt("token")) }
            .optional().orElse(null)
        if (sessao == null || sessao.token != token) {
            throw ErroApi(HttpStatus.UNAUTHORIZED, "Sessão expirada ou token inválido.")
        }
        consultarVoto(banco, sessao.usuarioId)?.let { voto ->
            throw ErroApi(HttpStatus.CONFLICT, "Este usuário já confirmou seu voto.", voto)
        }
        val filme = sincronizador.filmesAtualizados().find { it["id"] == filmeId }
            ?: candidatoInvalido("filme")
        val diretor = sincronizador.diretoresAtualizados().find { it["id"] == diretorId }
            ?: candidatoInvalido("diretor")
        val voto = mapOf(
            "filmeId" to filmeId,
            "filmeNome" to filme.getValue("nome"),
            "diretorId" to diretorId,
            "diretorNome" to diretor.getValue("nome")
        )
        banco.sql("""
            INSERT INTO votos (usuario_id, filme_id, filme_nome, diretor_id, diretor_nome)
            VALUES (:usuario, :filmeId, :filmeNome, :diretorId, :diretorNome)
        """.trimIndent())
            .param("usuario", sessao.usuarioId)
            .params(voto)
            .update()
        return mapOf("voto" to voto)
    }
    private fun lerSessao(pedido: Map<String, Any?>): UUID {
        val sessao = (pedido["sessao"] as? String).orEmpty()
        return try {
            UUID.fromString(sessao)
        } catch (_: IllegalArgumentException) {
            throw ErroApi(HttpStatus.UNAUTHORIZED, "Entre novamente para votar.")
        }
    }
    private fun candidatoInvalido(categoria: String): Nothing {
        throw ErroApi(HttpStatus.BAD_REQUEST, "Escolha um $categoria da lista atual.")
    }
}
