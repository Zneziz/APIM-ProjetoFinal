package br.edu.ifsp.lms.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI lmsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LMS Ciências Exatas — Monólito Modular API (Fase 5)")
                        .version("v1")
                        .description("API do Monólito Modular após a extração do microsserviço Execução de Avaliações: "
                                + "Gestão Acadêmica (Dummy), Curadoria, Correção (integrados via RestClient/ACL ao "
                                + "execucao-avaliacoes-service) e Analytics (Dummy).")
                        .contact(new Contact().name("Equipe LMS Exatas — IFSP Guarulhos")));
    }
}
