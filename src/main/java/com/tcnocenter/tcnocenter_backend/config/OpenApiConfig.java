package com.tcnocenter.tcnocenter_backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Metadatos de documentación Swagger / OpenAPI accesible en /swagger-ui.html.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI tcnocenterOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Tcnocenter API")
                        .version("v1")
                        .description("API REST para Tcnocenter (e-commerce de smartphones con variantes combinadas)")
                        .contact(new Contact()
                                .name("Equipo Tcnocenter")
                                .email("contacto@tcnocenter.com")));
    }
}
