package com.parking.smartlot.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Development Server")
                ))
                .info(new Info()
                        .title("Smart Parking Lot Backend API")
                        .version("1.0.0")
                        .description("Backend system for smart parking lot management with automatic parking spot allocation, real-time availability tracking, and fee calculation")
                        .contact(new Contact()
                                .name("Parking System Team")
                                .url("https://github.com/yourusername/smart-parking-lot"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")));
    }
}
