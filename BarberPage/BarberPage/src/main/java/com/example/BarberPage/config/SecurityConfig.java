package com.example.BarberPage.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Preflight CORS y manejo de errores
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/error").permitAll()

                // Swagger / OpenAPI
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()

                // Auth y registro público de usuarios
                .requestMatchers(HttpMethod.POST, "/api/v1/usuarios/login").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/usuarios").permitAll()

                // Servicios: lectura pública, modificación solo ADMIN
                .requestMatchers(HttpMethod.GET, "/api/v1/servicios/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/servicios/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/v1/servicios/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/servicios/**").hasRole("ADMIN")

                // Roles: gestión solo ADMIN
                .requestMatchers("/api/v1/roles/**").hasRole("ADMIN")

                // Usuarios: listar todos y eliminar solo ADMIN; resto autenticados
                .requestMatchers(HttpMethod.GET, "/api/v1/usuarios").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/usuarios/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/usuarios/**").hasAnyRole("ADMIN", "USUARIO")

                // Reservas: listar todas y eliminar solo ADMIN; resto autenticados
                .requestMatchers(HttpMethod.GET, "/api/v1/reservas").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/reservas/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/reservas/**").hasAnyRole("ADMIN", "USUARIO")

                // Detalles de reserva: eliminar solo ADMIN; resto autenticados
                .requestMatchers(HttpMethod.DELETE, "/api/v1/detalles-reserva/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/detalles-reserva/**").hasAnyRole("ADMIN", "USUARIO")

                // Pagos: listar todos, editar y eliminar solo ADMIN; resto autenticados
                .requestMatchers(HttpMethod.GET, "/api/v1/pagos").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/v1/pagos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/pagos/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/pagos/**").hasAnyRole("ADMIN", "USUARIO")

                // Cualquier otra ruta requiere autenticación
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of(
                "http://localhost:5173",
                "https://barber-page-vite.vercel.app",
                "https://*.vercel.app"
        ));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}