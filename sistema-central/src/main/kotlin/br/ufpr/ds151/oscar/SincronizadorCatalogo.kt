package br.ufpr.ds151.oscar

import org.slf4j.LoggerFactory
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.support.TransactionTemplate

@Component
class SincronizadorCatalogo(
    private val catalogo: Catalogo,
    private val banco: JdbcClient,
    gerenciador: PlatformTransactionManager
) {

    private val transacoes = TransactionTemplate(gerenciador)

    private val log = LoggerFactory.getLogger(
        SincronizadorCatalogo::class.java
    )

    fun filmesAtualizados(): List<Map<String, String>> {
        val filmes = catalogo.filmes()

        transacoes.executeWithoutResult {
            gravarFilmes(filmes)
        }

        return filmes
    }

    fun diretoresAtualizados(): List<Map<String, String>> {
        val diretores = catalogo.diretores()

        transacoes.executeWithoutResult {
            gravarDiretores(diretores)
        }

        return diretores
    }

    @EventListener(ApplicationReadyEvent::class)
    @Scheduled(fixedDelayString = "\${oscar.catalogo.sync-interval-ms:60000}")
    fun sincronizarAutomaticamente() {
        try {
            val filmes = catalogo.filmes()
            val diretores = catalogo.diretores()

            transacoes.executeWithoutResult {
                gravarFilmes(filmes)
                gravarDiretores(diretores)
            }

            log.info(
                "Catálogo sincronizado: {} filmes e {} diretores",
                filmes.size,
                diretores.size
            )

        } catch (erro: RuntimeException) {
            log.warn(
                "Catálogo indisponível; os dados já gravados foram preservados",
                erro
            )
        }
    }

    private fun gravarFilmes(filmes: List<Map<String, String>>) {
        for (filme in filmes) {
            banco.sql(
                """
                INSERT INTO filmes (id, nome, genero, foto)
                VALUES (:id, :nome, :genero, :foto)
                ON CONFLICT (id) DO UPDATE SET
                    nome = EXCLUDED.nome,
                    genero = EXCLUDED.genero,
                    foto = EXCLUDED.foto
                """.trimIndent()
            ).params(filme).update()
        }
    }

    private fun gravarDiretores(diretores: List<Map<String, String>>) {
        for (diretor in diretores) {
            banco.sql(
                """
                INSERT INTO diretores (id, nome)
                VALUES (:id, :nome)
                ON CONFLICT (id) DO UPDATE SET
                    nome = EXCLUDED.nome
                """.trimIndent()
            ).params(diretor).update()
        }
    }
}