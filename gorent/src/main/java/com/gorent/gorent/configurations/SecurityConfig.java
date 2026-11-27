package com.gorent.gorent.configurations;

import org.springframework.boot.security.autoconfigure.web.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean 
    public SecurityFilterChain filterChain(HttpSecurity http){
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/error", "/login").permitAll()
                .requestMatchers("/index.html").permitAll()
                .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(Customizer.withDefaults())
            ;
        
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // saltLength, hashLength, parallelism, memory (KiB), iterations
        return new Argon2PasswordEncoder(16, 32, 1, 19 * 1024, 2);
    }
}
