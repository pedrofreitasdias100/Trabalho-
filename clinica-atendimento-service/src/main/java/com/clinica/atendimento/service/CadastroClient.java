package com.clinica.atendimento.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

/** Consulta os cadastros pelo Eureka, repassando o JWT da requisição. */
@Component
public class CadastroClient {
    private final DiscoveryClient discovery;
    private final RestClient client;

    public CadastroClient(DiscoveryClient discovery) {
        this.discovery = discovery;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        this.client = RestClient.builder().requestFactory(factory).build();
    }

    public Long validarEObterProntuario(Long pacienteId, Long colaboradorId) {
        if (pacienteId == null || pacienteId <= 0 || colaboradorId == null || colaboradorId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Paciente e colaborador são obrigatórios");
        }
        JsonNode paciente = consultar("paciente-service", "/api/pacientes/" + pacienteId);
        JsonNode colaborador = consultar("colaboradores-service", "/api/colaboradores/" + colaboradorId);
        if (!"ATIVO".equals(paciente.path("status").asText()) || !colaborador.path("ativo").asBoolean()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Paciente ou colaborador inativo");
        }
        JsonNode prontuarios = consultar("paciente-service", "/api/prontuarios?pacienteId=" + pacienteId);
        if (!prontuarios.isArray() || prontuarios.isEmpty() || !prontuarios.get(0).path("id").canConvertToLong()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Prontuário ausente na resposta de pacientes");
        }
        if (!"ATIVO".equals(prontuarios.get(0).path("status").asText())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Prontuário inativo");
        }
        return prontuarios.get(0).path("id").asLong();
    }

    private JsonNode consultar(String servico, String path) {
        var instancias = discovery.getInstances(servico);
        if (instancias.isEmpty()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Cadastro indisponível: " + servico);
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth instanceof JwtAuthenticationToken jwt)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        try {
            JsonNode result = client.get().uri(instancias.get(0).getUri() + path)
                    .headers(h -> h.setBearerAuth(jwt.getToken().getTokenValue())).retrieve().body(JsonNode.class);
            if (result == null) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Resposta vazia de cadastro");
            return result;
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Paciente ou colaborador não encontrado");
            if (e.getStatusCode().value() == 401 || e.getStatusCode().value() == 403) throw new ResponseStatusException(e.getStatusCode(), "Acesso ao cadastro negado");
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Erro no cadastro: " + servico);
        } catch (org.springframework.web.client.RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Cadastro indisponível: " + servico);
        }
    }
}
