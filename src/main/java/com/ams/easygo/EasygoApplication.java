package com.ams.easygo;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableAsync
@OpenAPIDefinition(
    info = @Info(
        title = "EasyGo Airline Management System API",
        version = "2.0",
        description = "Modernized Spring Boot + JPA + PostgreSQL API for Authentication, Carrier, Flight, Schedule, and Booking Management"
    )
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
public class EasygoApplication {

    public static void main(String[] args) {
        SpringApplication.run(EasygoApplication.class, args);
    }
}
