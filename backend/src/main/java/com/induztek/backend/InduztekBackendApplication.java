package com.induztek.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del monolito Induztek Protocolos.
 *
 * Arquitectura MVC en capas:
 *   Controller -> Service -> Repository (Spring Data JPA) -> MySQL
 *
 * @SpringBootApplication activa la configuración automática, el escaneo de
 * componentes del paquete com.induztek.backend y la configuración de Spring.
 */
@SpringBootApplication
public class InduztekBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(InduztekBackendApplication.class, args);
    }
}
