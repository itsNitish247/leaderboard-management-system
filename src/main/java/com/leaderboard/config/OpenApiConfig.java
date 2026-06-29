package com.leaderboard.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI leaderboardOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Leaderboard Management System API")
                        .version("1.0")
                        .description("Platform for game developers and tournament organizers to manage leaderboards and scores.")
                        .contact(new Contact()
                                .name("Nitish Kumar P")
                                .email("meganitish@gmail.com")));
    }
}