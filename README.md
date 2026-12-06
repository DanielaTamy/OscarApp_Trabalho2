# Aplicativo Oscar App

Aplicativo Android em Kotlin/XML e Sistema Central REST em Kotlin, Spring Boot e SQLite. O jurado entra com uma conta de demonstração, escolhe um filme e um diretor no dispositivo e confirma os dois votos com o token gerado no login.

## Integrantes

| Nome | GRR |
| --- | --- |
| Daniela Tamy Yuki | GRR20241665 |
| Laura Klemba Cordeiro | GRR20243748 |
| Nathalia Lyra Varela de Albuquerque | GRR20245377 |

## Funcionalidades

- Login de jurados com validação de usuário e senha pelo Sistema Central.
- Tela de boas-vindas com troféu local, token de votação e acesso às demais telas.
- Listagem de filmes e diretores obtidos diretamente do catálogo externo, com detalhes e pôsteres dos filmes.
- Escolha de um filme e um diretor, com possibilidade de alterar as escolhas antes da confirmação.
- Confirmação dos votos com validação do token pela API e bloqueio de alterações após o registro.
- Persistência dos usuários, sessões, catálogos e votos no SQLite do Sistema Central.


