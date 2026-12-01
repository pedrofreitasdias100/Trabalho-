package com.clinica.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

/** Registra automaticamente operações confirmadas, sem copiar dados clínicos ou senhas. */
@Component
@Order(Ordered.LOWEST_PRECEDENCE - 10)
public class AuditoriaFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(AuditoriaFilter.class);
    private static final Map<String, String> SERVICOS = Map.of(
            "usuario", "usuario", "pacientes", "paciente", "prontuarios", "paciente",
            "agendamentos", "atendimento", "atendimentos", "atendimento",
            "medicamentos", "farmacia", "colaboradores", "colaboradores", "relatorios", "relatorio");
    private final DiscoveryClient discovery;
    private final ObjectMapper mapper;
    private final RestClient client;

    public AuditoriaFilter(DiscoveryClient discovery, ObjectMapper mapper) {
        this.discovery = discovery;
        this.mapper = mapper;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);
        client = RestClient.builder().requestFactory(factory).build();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String[] path = request.getRequestURI().split("/");
        return path.length < 3 || !SERVICOS.containsKey(path[2])
                || !Set.of("POST", "PUT", "PATCH", "DELETE").contains(request.getMethod())
                || request.getHeader("Authorization") == null;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        var cached = new ContentCachingResponseWrapper(response);
        try {
            chain.doFilter(request, cached);
            if (cached.getStatus() >= 200 && cached.getStatus() < 300) {
                String[] path = request.getRequestURI().split("/");
                try {
                    var instancias = discovery.getInstances("auditoria-service");
                    if (instancias.isEmpty()) throw new IllegalStateException("Auditoria fora do Eureka");
                    Long entidadeId = null;
                    if (cached.getContentSize() > 0) {
                        var body = mapper.readTree(cached.getContentAsByteArray());
                        if (body != null && body.path("id").canConvertToLong()) entidadeId = body.path("id").asLong();
                    }
                    var payload = new java.util.LinkedHashMap<String, Object>();
                    payload.put("servico", SERVICOS.get(path[2]));
                    payload.put("acao", request.getMethod());
                    payload.put("entidade", path[2]);
                    payload.put("entidadeId", entidadeId);
                    payload.put("resultado", "SUCESSO");
                    payload.put("detalhes", "Operação confirmada pela Gateway: " + request.getMethod() + " " + request.getRequestURI());
                    client.post().uri(instancias.get(0).getUri() + "/api/auditorias")
                            .header("Authorization", request.getHeader("Authorization"))
                            .body(payload).retrieve().toBodilessEntity();
                    cached.setHeader("X-Auditoria-Status", "registrada");
                } catch (Exception e) {
                    // O serviço de negócio já confirmou: retornar 500 induziria repetição e duplicação.
                    cached.setHeader("X-Auditoria-Status", "falha");
                    log.warn("Auditoria falhou após {} {}: {}", request.getMethod(), request.getRequestURI(), e.getClass().getSimpleName());
                }
            }
        } finally {
            cached.copyBodyToResponse();
        }
    }
}
