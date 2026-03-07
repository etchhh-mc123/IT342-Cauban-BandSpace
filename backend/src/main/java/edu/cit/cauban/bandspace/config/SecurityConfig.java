package edu.cit.cauban.bandspace.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // SDD Specification: Use BCrypt with salt rounds = 12
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF for local development to allow API testing [cite: 105]
                .csrf(csrf -> csrf.disable())

                // Set up authorization rules
                .authorizeHttpRequests(auth -> auth
                        // Permit all requests to authentication endpoints [cite: 105, 182]
                        .requestMatchers("/api/auth/**").permitAll()
                        // Permit access to the H2 Database Console for the lab
                        .requestMatchers("/h2-console/**").permitAll()
                        // All other requests require authentication
                        .anyRequest().authenticated()
                )

                // Required to allow the H2 Console to load in a browser frame
                .headers(headers -> headers
                        .frameOptions(frame -> frame.disable())
                );

        return http.build();
    }
}