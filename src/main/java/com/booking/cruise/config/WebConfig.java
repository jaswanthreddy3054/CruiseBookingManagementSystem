package com.booking.cruise.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // This maps the URL path "/uploads/**" to the physical "uploads" folder in your project root
        // "file:uploads/" looks for a folder named 'uploads' next to your pom.xml
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
    }
}