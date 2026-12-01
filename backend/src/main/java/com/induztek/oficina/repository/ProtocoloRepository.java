package com.induztek.oficina.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.induztek.oficina.model.Protocolo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public class ProtocoloRepository {

    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    // Spring proporciona el acceso a la base y el conversor a JSON.
    public ProtocoloRepository(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public void guardar(Protocolo protocolo) {
        try {
            // Convertimos el protocolo a JSON para guardar su contenido.
            String contenido = json.writeValueAsString(protocolo);

            // Si el ID es nuevo, H2 inserta una fila.
            // Si el ID ya existe, actualiza esa misma fila.
            jdbc.update(
                    "MERGE INTO protocolos (id, contenido) KEY (id) VALUES (?, ?)",
                    protocolo.id(),
                    contenido
            );
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudo convertir el protocolo a JSON", e);
        }
    }

    public Optional<Protocolo> buscarPorId(String id) {
    // Buscamos el JSON de la fila que tiene este identificador.
    return jdbc.query(
            "SELECT contenido FROM protocolos WHERE id = ?",
            (fila, numero) -> {
                try {
                    return json.readValue(fila.getString("contenido"), Protocolo.class);
                } catch (JsonProcessingException e) {
                    throw new IllegalStateException("No se pudo leer el protocolo guardado", e);
                }
            },
            id
    ).stream().findFirst();
}
}