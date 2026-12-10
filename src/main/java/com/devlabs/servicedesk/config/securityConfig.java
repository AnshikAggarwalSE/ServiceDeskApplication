//package com.devlabs.servicedesk.config;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.crypto.factory.PasswordEncoderFactories;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//
//@Configuration
//@EnableMethodSecurity
//public class securityConfig {
//
//    @Bean
//    PasswordEncoder passwordEncoder(){
//        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
//    }
//
//    @Bean
//    SecurityFilterChain securityFilterChain(
//            HttpSecurity http,
//            Converter<Jwt, ? extends AbstractAuthenticationToken>
//                    jwtAuthenticationConverter
//    ) throws Exception {
//        http
//                .csrf(csrf -> csrf.disable())
//                .headers(headers ->
//                        headers.frameOptions(frame -> frame.sameOrigin()))
//                .sessionManagement(session ->
//                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers("/api/auth/login").permitAll()
//
//                        // Local development only: don't expose H2 Console in production.
//                        .requestMatchers("/h2-console/**").permitAll()
//
//                        // Your ticket endpoints currently belong to employees.
//                        .requestMatchers("/api/tickets/**").hasRole("EMPLOYEE")
//
//                        .anyRequest().authenticated()
//                )
//                .oauth2ResourceServer(oauth -> oauth
//                        .jwt(jwt -> jwt.jwtAuthenticationConverter(
//                                jwtAuthenticationConverter
//                        ))
//                );
//
//        return http.build();
//    }
//
//}
