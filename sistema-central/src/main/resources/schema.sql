CREATE TABLE IF NOT EXISTS usuarios (
    id INTEGER PRIMARY KEY,
    login TEXT NOT NULL UNIQUE CHECK (length(login) BETWEEN 1 AND 80),
    senha_hash TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS sessoes (
    usuario_id INTEGER PRIMARY KEY REFERENCES usuarios(id),
    identificador TEXT NOT NULL UNIQUE,
    token INTEGER NOT NULL CHECK (token BETWEEN 0 AND 100),
    expira_em TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS filmes (
    id TEXT PRIMARY KEY,
    nome TEXT NOT NULL,
    genero TEXT NOT NULL,
    foto TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS diretores (
    id TEXT PRIMARY KEY,
    nome TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS votos (
    usuario_id INTEGER PRIMARY KEY REFERENCES usuarios(id),
    filme_id TEXT NOT NULL REFERENCES filmes(id),
    filme_nome TEXT NOT NULL,
    diretor_id TEXT NOT NULL REFERENCES diretores(id),
    diretor_nome TEXT NOT NULL,
    confirmado_em TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
