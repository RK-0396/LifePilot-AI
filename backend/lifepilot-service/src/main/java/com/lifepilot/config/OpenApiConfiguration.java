package com.lifepilot.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI lifePilotOpenApi() {
        return new OpenAPI().info(new Info()
                .title("LifePilot AI API")
                .description("Personal AI assistant: chat, tasks, reminders, notes and expenses")
                .version("v1"));
    }
}
