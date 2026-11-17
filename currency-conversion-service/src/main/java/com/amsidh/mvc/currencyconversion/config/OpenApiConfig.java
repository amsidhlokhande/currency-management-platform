package com.amsidh.mvc.currencyconversion.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Currency Conversion Service API")
                        .version("1.0.0")
                        .description("Enterprise-Grade Financial Microservice for High-Throughput Conversion Orders & Event Streaming")
                        .contact(new Contact().name("Amsidh Lokhande").email("amsidhlokhande@gmail.com"))
                        .license(new License().name("Apache 2.0").url("https://spring.io")));
    }
}
