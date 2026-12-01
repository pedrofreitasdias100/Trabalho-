package com.clinica.atendimento.config;

import com.clinica.atendimento.service.AtendimentoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "POSTGRES_PASSWORD=senha-apenas-para-testes",
        "eureka.client.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:autorizacao;DB_CLOSE_DELAY=-1",
        "app.auth.jwt-secret=chave-apenas-para-testes-com-32-bytes"
})
@AutoConfigureMockMvc
class AutorizacaoAtendimentoTest {
    @Autowired MockMvc mvc;
    @MockBean AtendimentoService service;

    @Test void recepcaoPodeRecepcionarAgendamento() throws Exception {
        mvc.perform(post("/api/agendamentos/1/recepcao")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USUARIO"))))
                .andExpect(status().isOk());
    }

    @Test void colaboradorPodeEncerrarAtendimento() throws Exception {
        mvc.perform(patch("/api/atendimentos/1/encerrar")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_COLABORADOR"))))
                .andExpect(status().isOk());
    }

    @Test void recepcaoNaoPodeEncerrarAtendimento() throws Exception {
        mvc.perform(patch("/api/atendimentos/1/encerrar")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USUARIO"))))
                .andExpect(status().isForbidden());
    }
}
