package com.recruitcrm.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI candidateManagementOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Recruit CRM - Candidate Management API")
                        .description("RESTful API for creating, updating, viewing, searching, and multi-criteria filtering of candidate records.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Recruit CRM Engineering Evaluation")
                                .email("shreyask@recruitcrm.io"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://springdoc.org")));
    }
}
