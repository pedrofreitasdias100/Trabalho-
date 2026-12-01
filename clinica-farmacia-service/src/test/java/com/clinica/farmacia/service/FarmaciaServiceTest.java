package com.clinica.farmacia.service;

import com.clinica.farmacia.entity.Medicamento;
import com.clinica.farmacia.repository.MedicamentoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FarmaciaServiceTest {
    private Medicamento medicamento;
    private FarmaciaService service;
    @BeforeEach void preparar() {
        MedicamentoRepository repo = mock(MedicamentoRepository.class);
        medicamento = new Medicamento();
        medicamento.setId(1L);
        medicamento.setQuantidade(10);
        medicamento.setValidade(LocalDate.now().plusDays(10));
        when(repo.bloquear(1L)).thenReturn(Optional.of(medicamento));
        service = new FarmaciaService(repo);
    }
    @Test void entradaAumentaEstoque() { assertEquals(15, service.entrada(1L,5).quantidade()); }
    @Test void saidaReduzEstoque() { assertEquals(7, service.saida(1L,3).quantidade()); }
    @Test void estoqueInsuficiente() { assertThrows(ResponseStatusException.class, () -> service.saida(1L,11)); assertEquals(10, medicamento.getQuantidade()); }
    @Test void vencidoNaoSai() { medicamento.setValidade(LocalDate.now().minusDays(1)); assertThrows(ResponseStatusException.class, () -> service.saida(1L,1)); }
    @Test void inativoNaoMovimenta() { service.inativar(1L); assertThrows(ResponseStatusException.class, () -> service.entrada(1L,1)); }
}
