package com.museo.louvre.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
public class Sesiones {
    @Bean
    HttpSessionEventPublisher publicadorSesiones() {
        return new HttpSessionEventPublisher();
    }
}