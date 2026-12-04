package com.gorent.gorent.configurations;

import org.springframework.boot.security.autoconfigure.web.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, SecurityContextRepository repo) {
        http.securityContext(context -> context.securityContextRepository(repo));
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                        .requestMatchers("/index.html").permitAll()
                        .requestMatchers("/", "/error", "/login", "/register").permitAll()
                        .requestMatchers("/api/logout", "/api/csrf", "/api/account/register/start",
                                "/api/account/login", "/api/vehicle/get/**", "/api/vehicle/get-short/**")
                        .permitAll()
                        .requestMatchers("/api/otp/verify", "/api/otp/regenerate")
                        .hasAnyRole("REG_STARTED", "LOGIN_STARTED")
                        .requestMatchers("/api/account/register/finish").hasRole("REG_VERIFIED")
                        .anyRequest().hasRole("USER"))
                .logout(logout -> logout
                        .logoutUrl("/logout") // default, shown for clarity
                        .logoutSuccessUrl("/login")
                        .invalidateHttpSession(true) // default
                        .deleteCookies("SESSION")) // Spring Session's cookie name
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login")));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // saltLength, hashLength, parallelism, memory (KiB), iterations
        return new Argon2PasswordEncoder(16, 32, 1, 19 * 1024, 2);
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new DelegatingSecurityContextRepository(
                new RequestAttributeSecurityContextRepository(),
                new HttpSessionSecurityContextRepository());
    }
}
