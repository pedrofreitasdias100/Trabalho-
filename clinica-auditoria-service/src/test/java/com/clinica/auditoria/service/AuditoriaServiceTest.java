package com.clinica.auditoria.service;
import com.clinica.auditoria.repository.RegistroAuditoriaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
class AuditoriaServiceTest {
    @Test void periodoInvertido() {
        var service = new AuditoriaService(mock(RegistroAuditoriaRepository.class));
        var agora = LocalDateTime.now();
        assertThrows(ResponseStatusException.class, () -> service.listar(null, null, null, null, agora, agora.minusDays(1), Pageable.unpaged()));
    }
}
