package com.clinica.farmacia.config;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.annotation.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;

class PersistenciaExceptionHandlerTest {
    private final MockMvc mvc=MockMvcBuilders.standaloneSetup(new BancoController())
            .setControllerAdvice(new PersistenciaExceptionHandler()).build();

    @RestController static class BancoController {
        @GetMapping("/database/{tipo}") String banco(@PathVariable String tipo) {
            if(tipo.equals("transacao"))throw new CannotCreateTransactionException("detalhe interno da conexão");
            if(tipo.equals("conexao"))throw new DataAccessResourceFailureException("detalhe interno da conexão");
            throw new DataIntegrityViolationException("detalhe interno da tabela");
        }
    }

    @Test void conexaoIndisponivelRetorna503SemExporDetalhes() throws Exception {
        mvc.perform(get("/database/conexao")).andExpect(status().isServiceUnavailable())
                .andExpect(content().string(not(containsString("detalhe interno"))));
    }

    @Test void falhaAoAbrirTransacaoRetorna503() throws Exception {
        mvc.perform(get("/database/transacao")).andExpect(status().isServiceUnavailable());
    }

    @Test void conflitoDeDadosContinuaRetornando409() throws Exception {
        mvc.perform(get("/database/conflito")).andExpect(status().isConflict());
    }
}
