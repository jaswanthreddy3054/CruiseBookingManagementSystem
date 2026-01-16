package com.booking.cruise;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class PracticeJpaApplication {

	//It marks the main class of a Spring Boot application and is a shortcut for @Configuration, @EnableAutoConfiguration, and @ComponentScan. It tells Spring Boot to auto-configure components and scan this package and its children for beans.
	public static void main(String[] args) {
		SpringApplication.run(PracticeJpaApplication.class, args);
	
	}
	
	// This tells Spring how to create the BCrypt object 
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
