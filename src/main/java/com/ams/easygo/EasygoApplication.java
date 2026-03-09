package com.ams.easygo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@SpringBootApplication
public class EasygoApplication implements WebMvcConfigurer {

    public static void main(String[] args) {
        SpringApplication.run(EasygoApplication.class, args);
    }

}

@OpenAPIDefinition(info = @Info(title = "Easy.go Service API's", version = "2.0", description = "Documentation for Easy.go Services (Authentication, Admin, Booking)"))
@Configuration
class OpenAPIConfig {

}
