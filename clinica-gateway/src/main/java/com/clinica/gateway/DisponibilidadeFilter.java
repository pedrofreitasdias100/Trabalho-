package com.clinica.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.filter.OncePerRequestFilter;

/** Traduz falhas de descoberta ou conexão sem repetir operações de escrita. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class DisponibilidadeFilter extends OncePerRequestFilter {
    private final ObjectMapper mapper;

    public DisponibilidadeFilter(ObjectMapper mapper) { this.mapper = mapper; }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            chain.doFilter(request, response);
        } catch (ServletException | RuntimeException exception) {
            if (response.isCommitted() || !indisponivel(exception)) throw exception;
            response.resetBuffer();
            response.setStatus(503);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            mapper.writeValue(response.getOutputStream(), Map.of("status", 503,
                    "mensagem", "Serviço temporariamente indisponível."));
        }
    }

    private boolean indisponivel(Throwable exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof ResourceAccessException
                    || cause instanceof HttpServerErrorException http && http.getStatusCode().value() == 503) return true;
        }
        return false;
    }
}
