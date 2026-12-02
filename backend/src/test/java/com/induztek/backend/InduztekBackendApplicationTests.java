package com.induztek.backend;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Prueba de integración del monolito.
 *
 * Levanta el contexto Spring completo (controllers, services, repositories,
 * JPA y validaciones) contra H2 en memoria. El runtime real usa MySQL.
 */
@SpringBootTest
@AutoConfigureMockMvc
class InduztekBackendApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void flujoCompletoDelMonolito() throws Exception {
        // 1. Login correcto con el administrador sembrado.
        mockMvc
            .perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {"email":"admin@duoc.cl","password":"admin123"}
                        """
                    )
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("admin@duoc.cl"))
            .andExpect(jsonPath("$.tipoUsuarioId").value(1));

        // 2. Login con contraseña incorrecta.
        mockMvc
            .perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {"email":"admin@duoc.cl","password":"incorrecta"}
                        """
                    )
            )
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.error").value("Credenciales inválidas"));

        // 3. Crear empresa cliente.
        mockMvc
            .perform(
                post("/api/empresas")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"nombre\":\"ACME\"}")
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.nombre").value("ACME"));

        // 4. Nombre de empresa duplicado.
        mockMvc
            .perform(
                post("/api/empresas")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"nombre\":\"ACME\"}")
            )
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.error").value(containsString("Ya existe")));

        // 5. Validación de campos (nombre vacío).
        mockMvc
            .perform(
                post("/api/empresas")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"nombre\":\"\"}")
            )
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errores.nombre").exists());

        // 6. Crear una prueba eléctrica del administrador (id 1).
        mockMvc
            .perform(
                post("/api/pruebas")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(pruebaJson(1700000000000L, "primera"))
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.codigoEquipo").value("TR-001"))
            .andExpect(jsonPath("$.usuarioId").value(1));

        // 7. Contador de pruebas para Inicio.
        mockMvc
            .perform(get("/api/pruebas/contador"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(1));

        // 8. No existe prueba anterior para la primera medición.
        mockMvc
            .perform(
                get("/api/pruebas/anterior")
                    .param("codigoEquipo", "TR-001")
                    .param("fechaHora", "1700000000000")
            )
            .andExpect(status().isNoContent());

        // 9. Segunda medición del mismo equipo.
        mockMvc
            .perform(
                post("/api/pruebas")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(pruebaJson(1700000001000L, "segunda"))
            )
            .andExpect(status().isCreated());

        // 10. La prueba anterior de la segunda es la primera.
        mockMvc
            .perform(
                get("/api/pruebas/anterior")
                    .param("codigoEquipo", "TR-001")
                    .param("fechaHora", "1700000001000")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.observaciones").value("primera"));

        // 11. No se puede eliminar un usuario con pruebas (FK RESTRICT).
        mockMvc
            .perform(delete("/api/usuarios/1"))
            .andExpect(status().isConflict())
            .andExpect(
                jsonPath("$.error").value(containsString("pruebas registradas"))
            );
    }

    private String pruebaJson(long fechaHora, String observaciones) {
        return """
            {
              "tipoEquipo": "Transformador",
              "codigoEquipo": "TR-001",
              "clienteInstalacion": "ACME",
              "medicion1": 12.5,
              "medicion2": 13.1,
              "observaciones": "%s",
              "fechaHora": %d,
              "usuarioId": 1
            }
            """.formatted(observaciones, fechaHora);
    }
}
