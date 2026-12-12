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
                        .requestMatchers("/api/dev/**", "/dev/**").denyAll()
                        .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                        .requestMatchers("/index.html", "/assets/**", "/css/**", "/js/**", "/vehicle-images/**", "/video/**", "/avatar/*").permitAll()
                        .requestMatchers("/vehicle/add").hasRole(Constants.Session.Roles.BASIC_USER)
                        .requestMatchers("/", "/about", "/video-guide", "/error", "/login", "/register", "/pp", "/terms", "/privacy-policy", "/terms-of-service", "/vehicle/*").permitAll()
                        .requestMatchers("/api/logout", "/api/csrf", "/api/account/register/start",
                                "/api/account/login", "/api/vehicle/get/**", "/api/vehicle/get-short/**")
                        .permitAll()
                        .requestMatchers("/api/otp/verify", "/api/otp/regenerate")
                        .hasAnyRole(Constants.Session.Roles.Registration.STARTED, Constants.Session.Roles.Login.STARTED, Constants.Session.Roles.BASIC_USER)
                        .requestMatchers("/api/account/register/cancel").hasAnyRole(Constants.Session.Roles.Registration.VERIFIED, Constants.Session.Roles.Registration.STARTED)
                        .requestMatchers("/api/account/login/cancel").hasRole(Constants.Session.Roles.Login.STARTED)
                        .requestMatchers("/api/account/register/finish").hasRole(Constants.Session.Roles.Registration.VERIFIED)
                        .anyRequest().hasRole(Constants.Session.Roles.BASIC_USER))
                .logout(logout -> logout
                        .logoutUrl("/logout") 
                        .logoutSuccessUrl("/login")
                        .invalidateHttpSession(true)
                        .deleteCookies("SESSION"))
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
