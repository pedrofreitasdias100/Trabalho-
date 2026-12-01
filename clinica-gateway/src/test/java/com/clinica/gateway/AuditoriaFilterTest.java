package com.clinica.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.*;
import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuditoriaFilterTest {
    private HttpServer server;
    private DiscoveryClient discovery;
    private AuditoriaFilter filter;
    private final AtomicReference<String> payload = new AtomicReference<>();
    private final AtomicReference<String> authorization = new AtomicReference<>();

    @BeforeEach void preparar() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/auditorias", exchange -> {
            payload.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            exchange.sendResponseHeaders(201, -1);
            exchange.close();
        });
        server.start();
        discovery = mock(DiscoveryClient.class);
        when(discovery.getInstances("auditoria-service")).thenReturn(List.of(
                new DefaultServiceInstance("auditoria", "auditoria-service", "127.0.0.1", server.getAddress().getPort(), false)));
        filter = new AuditoriaFilter(discovery, new ObjectMapper());
    }

    @AfterEach void parar() { server.stop(0); }

    @Test void encaminhaJwtERegistraIdentificadorSemCopiarDadosSensiveis() throws Exception {
        var request = new MockHttpServletRequest("POST", "/api/medicamentos");
        request.addHeader("Authorization", "Bearer token-original");
        var response = new MockHttpServletResponse();
        filter.doFilter(request, response, (req, res) -> {
            ((jakarta.servlet.http.HttpServletResponse) res).setStatus(201);
            res.setContentType("application/json");
            res.setCharacterEncoding(StandardCharsets.UTF_8.name());
            res.getWriter().write("{\"id\":42,\"nome\":\"dado sensível\"}");
        });
        assertEquals(201, response.getStatus());
        assertTrue(response.getContentAsString().contains("42"));
        assertEquals("registrada", response.getHeader("X-Auditoria-Status"));
        assertEquals("Bearer token-original", authorization.get());
        var registro = new ObjectMapper().readTree(payload.get());
        assertEquals(42, registro.path("entidadeId").asLong());
        assertEquals("farmacia", registro.path("servico").asText());
        assertFalse(payload.get().contains("sensível"));
        assertFalse(payload.get().contains("token-original"));
    }

    @Test void falhaDeAuditoriaPreservaResultadoConfirmado() throws Exception {
        when(discovery.getInstances("auditoria-service")).thenReturn(List.of());
        var request = new MockHttpServletRequest("POST", "/api/medicamentos/42/entrada");
        request.addHeader("Authorization", "Bearer token");
        var response = new MockHttpServletResponse();
        filter.doFilter(request, response, (req, res) -> res.getWriter().write("{\"id\":42,\"quantidade\":10}"));
        assertEquals(200, response.getStatus());
        assertEquals("falha", response.getHeader("X-Auditoria-Status"));
        assertTrue(response.getContentAsString().contains("10"));
    }

    @Test void naoAuditaLoginNemOperacaoRejeitada() throws Exception {
        var request = new MockHttpServletRequest("POST", "/api/auth/login");
        var response = new MockHttpServletResponse();
        filter.doFilter(request, response, (req, res) -> {});
        request = new MockHttpServletRequest("POST", "/api/medicamentos");
        request.addHeader("Authorization", "Bearer token");
        filter.doFilter(request, response, (req, res) -> ((jakarta.servlet.http.HttpServletResponse) res).setStatus(403));
        assertNull(payload.get());
        verifyNoInteractions(discovery);
    }
}
