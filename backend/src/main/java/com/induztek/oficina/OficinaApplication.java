package com.induztek.oficina;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Marca esta clase como el punto de partida de Spring Boot.
// Spring también buscará componentes dentro de este paquete y sus subpaquetes.
@SpringBootApplication
public class OficinaApplication {

    // Java ejecuta este método al iniciar el programa.
    public static void main(String[] args) {
        // Arranca Spring Boot y el servidor web integrado.
        SpringApplication.run(OficinaApplication.class, args);
    }
}