package com.clinica.atendimento.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final CustomJwtAuthenticationConverter authenticationConverter;

    public SecurityConfig(CustomJwtAuthenticationConverter authenticationConverter) {
        this.authenticationConverter = authenticationConverter;
    }

    @Bean
    public SecretKey jwtSecretKey(@Value("${app.auth.jwt-secret}") String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET deve ter pelo menos 32 bytes.");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey key) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("clinica-backend"));
        return decoder;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health", "/actuator/health/**", "/error").permitAll()
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                
                // Leitura de agendamentos: ADMIN, COLABORADOR, USUARIO
                .requestMatchers(HttpMethod.GET, "/api/agendamentos/**").hasAnyRole("ADMINISTRADOR", "COLABORADOR", "USUARIO")
                // Agendamento, alteração, cancelamento e recepção: ADMIN ou USUARIO (recepção)
                .requestMatchers(HttpMethod.POST, "/api/agendamentos").hasAnyRole("ADMINISTRADOR", "USUARIO")
                .requestMatchers(HttpMethod.PUT, "/api/agendamentos/**").hasAnyRole("ADMINISTRADOR", "USUARIO")
                .requestMatchers(HttpMethod.PATCH, "/api/agendamentos/*/cancelar").hasAnyRole("ADMINISTRADOR", "USUARIO")
                .requestMatchers(HttpMethod.POST, "/api/agendamentos/*/recepcao").hasAnyRole("ADMINISTRADOR", "USUARIO")
                
                // Leitura de atendimentos: ADMIN, COLABORADOR, USUARIO
                .requestMatchers(HttpMethod.GET, "/api/atendimentos/**").hasAnyRole("ADMINISTRADOR", "COLABORADOR", "USUARIO")
                // Realização, edição e encerramento de atendimento médico: ADMIN ou COLABORADOR (médico)
                .requestMatchers(HttpMethod.POST, "/api/atendimentos").hasAnyRole("ADMINISTRADOR", "COLABORADOR")
                .requestMatchers(HttpMethod.PUT, "/api/atendimentos/**").hasAnyRole("ADMINISTRADOR", "COLABORADOR")
                .requestMatchers(HttpMethod.PATCH, "/api/atendimentos/*/encerrar").hasAnyRole("ADMINISTRADOR", "COLABORADOR")
                
                .anyRequest().authenticated()
            )
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint((request, response, exception) -> {
                    response.setStatus(401);
                    response.setContentType("application/json");
                    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                    response.getWriter().write("{\"mensagem\":\"Sessão inválida ou expirada.\"}");
                })
                .accessDeniedHandler((request, response, exception) -> {
                    response.setStatus(403);
                    response.setContentType("application/json");
                    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                    response.getWriter().write("{\"mensagem\":\"Acesso não permitido para o seu perfil.\"}");
                })
            )
            .oauth2ResourceServer(oauth -> oauth
                .jwt(jwt -> jwt.jwtAuthenticationConverter(authenticationConverter))
                .authenticationEntryPoint((request, response, exception) -> {
                    response.setStatus(401);
                    response.setContentType("application/json");
                    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                    response.getWriter().write("{\"mensagem\":\"Sessão inválida ou expirada.\"}");
                })
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With", "Accept"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
