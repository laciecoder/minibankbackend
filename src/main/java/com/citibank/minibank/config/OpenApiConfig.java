package com.citibank.minibank.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MiniBank API")
                        .version("v1.0")
                        .description("A comprehensive banking system API that provides endpoints for managing customers, accounts, and transactions. " +
                                   "This API supports all basic banking operations including account creation, money transfers, deposits, withdrawals, and transaction history.")
                        .contact(new Contact()
                                .name("MiniBank Support Team")
                                .email("support@minibank.com")
                                .url("https://minibank.com/support"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Development server"),
                        new Server()
                                .url("https://api.minibank.com")
                                .description("Production server")
                ));
    }
}