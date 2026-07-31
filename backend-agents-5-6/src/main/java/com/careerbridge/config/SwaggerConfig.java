package com.careerbridge.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CareerBridge AI API")
                        .description("Multi-Agent Placement Ecosystem — Agent 3 (Resume) & Agent 4 (Interview)")
                        .version("1.0.0"))
                .tags(List.of(
                        new Tag().name("Student").description("Student registration and profile"),
                        new Tag().name("Resume").description("Agent 3 - Resume upload, review, and suggestions"),
                        new Tag().name("Interview").description("Agent 4 - Spoken English & Communication Coach")
                ));
    }
}
