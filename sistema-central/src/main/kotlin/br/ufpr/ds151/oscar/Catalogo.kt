package br.ufpr.ds151.oscar

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import tools.jackson.core.JacksonException
import tools.jackson.databind.json.JsonMapper

@Component
class Catalogo(
    @Value("\${oscar.catalogo.url}") endereco: String,
    private val json: JsonMapper
) {

    private val cliente = RestClient.builder()
        .baseUrl(endereco.trimEnd('/'))
        .requestFactory(
            SimpleClientHttpRequestFactory().apply {
                setConnectTimeout(4000)
                setReadTimeout(5000)
            }
        )
        .build()

    fun filmes(): List<Map<String, String>> =
        buscar("/filme.json", listOf("id", "nome", "genero", "foto"))

    fun diretores(): List<Map<String, String>> =
        buscar("/diretor.json", listOf("id", "nome"))

    private fun buscar(
        arquivo: String,
        campos: List<String>
    ): List<Map<String, String>> {

        val conteudo = try {
            cliente.get()
                .uri(arquivo)
                .retrieve()
                .body(String::class.java)

        } catch (_: RestClientException) {
            indisponivel()
        } ?: indisponivel()

        val lista = try {
            json.readTree(conteudo)

        } catch (_: JacksonException) {
            indisponivel()
        }

        if (!lista.isArray) indisponivel()

        return lista.iterator().asSequence().map { item ->
            campos.associateWith { campo ->
                val valor = item.path(campo)

                if (
                    !valor.isTextual ||
                    (campo != "foto" && valor.asString().isBlank())
                ) {
                    indisponivel()
                }

                valor.asString()
            }
        }.toList()
    }

    private fun indisponivel(): Nothing {
        throw ErroApi(
            HttpStatus.SERVICE_UNAVAILABLE,
            "Catálogo indisponível."
        )
    }
}

@RestController
class CatalogoController(
    private val sincronizador: SincronizadorCatalogo
) {

    @GetMapping("/filme.json")
    fun filmes(): List<Map<String, String>> =
        sincronizador.filmesAtualizados()

    @GetMapping("/diretor.json")
    fun diretores(): List<Map<String, String>> =
        sincronizador.diretoresAtualizados()
}