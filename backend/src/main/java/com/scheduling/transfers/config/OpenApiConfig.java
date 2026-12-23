package com.scheduling.transfers.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiDocumentation() {
        return new OpenAPI().info(new Info()
                .title("Agendamento de transferências")
                .description("Agenda transferências financeiras com taxa calculada conforme a data.")
                .version("1.0"));
    }
}
