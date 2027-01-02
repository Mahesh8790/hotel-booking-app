package com.example.hotelbookingapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** Defines how visitors can browse hotels and how callers sign in for protected routes. */
@EnableMethodSecurity
@Configuration
public class SecurityConfig {

    // @Bean registers the returned filter chain with Spring. HttpSecurity is the builder
    // Spring supplies for configuring checks that run before requests reach a controller.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Declare access rules in order. The first matching rule applies.
        http.authorizeHttpRequests(auth-> auth
                // Anyone may list hotels or look up one hotel by ID using GET.
                .requestMatchers(HttpMethod.GET,"/api/hotels","/api/hotel/{id}").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/csrf").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/signup").permitAll()
                .requestMatchers("/api/user/**", "/api/delete/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/hotel").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET,"/api/users","/api/user/{id}").hasRole("ADMIN")
                // Every remaining request requires a signed-in caller.
                .anyRequest().authenticated()
        );
        // Accept Basic Auth credentials, as in the Postman test.
        // A Customizer configures a feature. withDefaults() enables it with its default settings.
        http.httpBasic(Customizer.withDefaults());
        // Use Spring Security's default login form for browser sign-in.
        http.formLogin(Customizer.withDefaults());
        // Create the filter chain from the configuration above.
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
