package com.clinica.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import static org.junit.jupiter.api.Assertions.*;

class DisponibilidadeFilterTest {
    private final DisponibilidadeFilter filter = new DisponibilidadeFilter(new ObjectMapper());

    @Test void ausenciaDeInstanciaRetorna503SemExporDetalhes() throws Exception {
        var response = new MockHttpServletResponse();
        filter.doFilter(new MockHttpServletRequest("POST", "/api/medicamentos"), response,
                (req, res) -> { throw new ServletException(new HttpServerErrorException(HttpStatus.SERVICE_UNAVAILABLE, "endereço interno")); });
        assertEquals(503, response.getStatus());
        assertFalse(response.getContentAsString().contains("interno"));
    }

    @Test void falhaDeConexaoRetorna503SemRepetirEscrita() throws Exception {
        var response = new MockHttpServletResponse();
        var attempts = new java.util.concurrent.atomic.AtomicInteger();
        filter.doFilter(new MockHttpServletRequest("POST", "/api/medicamentos"), response,
                (req, res) -> { attempts.incrementAndGet(); throw new ResourceAccessException("conexão recusada"); });
        assertEquals(503, response.getStatus());
        assertEquals(1, attempts.get());
    }

    @Test void preservaErrosQueNaoSaoDeDisponibilidade() {
        assertThrows(IllegalArgumentException.class, () -> filter.doFilter(new MockHttpServletRequest(),
                new MockHttpServletResponse(), (req, res) -> { throw new IllegalArgumentException("inválido"); }));
    }
}
