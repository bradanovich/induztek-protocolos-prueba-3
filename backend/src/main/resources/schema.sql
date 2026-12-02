-- Cada protocolo tendrá un identificador único y sus datos en JSON.
CREATE TABLE IF NOT EXISTS protocolos (
    id VARCHAR(64) PRIMARY KEY,
    contenido CLOB NOT NULL
);