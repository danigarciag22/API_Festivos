package com.api.festivos.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // Root path
        registry.addViewController("/").setViewName("forward:/index.html");

        // SPA fallback for client-side routes (exclude API and common server paths)
        registry
            .addViewController("/{spring:(?!api|actuator|error|static|assets|webjars).*$}")
            .setViewName("forward:/index.html");

        registry
            .addViewController("/**/{spring:(?!api|actuator|error).*$}")
            .setViewName("forward:/index.html");
    }
}
