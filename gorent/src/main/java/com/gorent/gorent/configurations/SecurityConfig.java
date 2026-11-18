package com.gorent.gorent.configurations;

import org.springframework.boot.security.autoconfigure.web.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean 
    public SecurityFilterChain filterChain(HttpSecurity http){
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/error", "/login").permitAll()
                .requestMatchers("/basePage/**").permitAll()
                .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(Customizer.withDefaults())
            ;
        
        return http.build();
    }
}
