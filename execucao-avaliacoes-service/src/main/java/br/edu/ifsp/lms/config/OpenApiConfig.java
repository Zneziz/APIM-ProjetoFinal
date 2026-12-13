package br.edu.ifsp.lms.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI execucaoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LMS Ciências Exatas — Execução de Avaliações Microservice API")
                        .version("v1")
                        .description("Microsserviço extraído na Fase 5 responsável pelo Bounded Context "
                                + "Execução de Avaliações (Clean Architecture) com banco PostgreSQL dedicado.")
                        .contact(new Contact().name("Equipe LMS Exatas — IFSP Guarulhos")));
    }
}
