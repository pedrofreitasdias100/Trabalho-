package com.clinica.atendimento.service;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.*;
import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CadastroClientTest {
    private HttpServer server;
    private CadastroClient client;
    private DiscoveryClient discovery;
    private final AtomicReference<String> authorization = new AtomicReference<>();

    @BeforeEach void preparar() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api", exchange -> {
            authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            String path = exchange.getRequestURI().getPath();
            String body = switch (path) {
                case "/api/pacientes/7" -> "{\"id\":7,\"status\":\"ATIVO\"}";
                case "/api/colaboradores/3" -> "{\"id\":3,\"ativo\":true}";
                case "/api/prontuarios" -> "[{\"id\":41,\"idPaciente\":7,\"status\":\"ATIVO\"}]";
                default -> "{}";
            };
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(body.equals("{}") ? 404 : 200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
        discovery = mock(DiscoveryClient.class);
        for (String nome : new String[]{"paciente-service", "colaboradores-service"}) {
            when(discovery.getInstances(nome)).thenReturn(List.of(new DefaultServiceInstance(nome, nome, "127.0.0.1", server.getAddress().getPort(), false)));
        }
        client = new CadastroClient(discovery);
        var jwt = Jwt.withTokenValue("jwt-original").header("alg", "HS256").subject("1").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }

    @AfterEach void parar() { server.stop(0); SecurityContextHolder.clearContext(); }

    @Test void consultaProntuarioRealSemPresumirMesmoIdDoPaciente() {
        assertEquals(41L, client.validarEObterProntuario(7L, 3L));
        assertEquals("Bearer jwt-original", authorization.get());
    }

    @Test void rejeitaPacienteInexistente() {
        var e = assertThrows(ResponseStatusException.class, () -> client.validarEObterProntuario(99L, 3L));
        assertEquals(400, e.getStatusCode().value());
    }

    @Test void informaIndisponibilidadeSemCriarVinculoFalso() {
        when(discovery.getInstances("paciente-service")).thenReturn(List.of());
        var e = assertThrows(ResponseStatusException.class, () -> client.validarEObterProntuario(7L, 3L));
        assertEquals(503, e.getStatusCode().value());
    }
}
