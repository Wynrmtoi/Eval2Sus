package com.example.dawi.es.supo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    /**
     * Pregunta 04: Configuración de seguridad
     * - SOLO el servicio POST /reservas requiere autenticación (Basic Auth)
     * - Los demás servicios GET (listarReservas, obtenerReservaPorId, reportes) son públicos
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // SOLO el registro (POST /reservas) requiere autenticacion
                .requestMatchers(HttpMethod.POST, "/reservas").authenticated()
                // Preflight CORS siempre libre
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // Todos los demas servicios son publicos
                .requestMatchers(HttpMethod.GET, "/reservas").permitAll()
                .requestMatchers(HttpMethod.GET, "/reservas/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/reportes").permitAll()
                .requestMatchers(HttpMethod.GET, "/reportes/**").permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic(httpBasic -> httpBasic
                .realmName("CyberTurismo-API")
            )
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            );
        return http.build();
    }

    /**
     * Usuario en memoria para Basic Auth
     * Usuario: dawi_user / Contraseña: secret123
     */
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user = User.withUsername("dawi_user")
                .password("{noop}secret123")
                .roles("USER")
                .build();
        return new InMemoryUserDetailsManager(user);
    }
}