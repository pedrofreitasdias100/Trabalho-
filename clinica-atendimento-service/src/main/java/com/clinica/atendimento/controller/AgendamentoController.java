package com.clinica.atendimento.controller;

import com.clinica.atendimento.dto.AgendamentoDTO;
import com.clinica.atendimento.dto.AtendimentoDTO;
import com.clinica.atendimento.dto.MotivoRequest;
import com.clinica.atendimento.service.AtendimentoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    private final AtendimentoService service;

    public AgendamentoController(AtendimentoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<AgendamentoDTO>> listar() {
        return ResponseEntity.ok(service.listarAgendamentos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AgendamentoDTO> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarAgendamentoPorId(id));
    }

    @PostMapping
    public ResponseEntity<AgendamentoDTO> cadastrar(@RequestBody AgendamentoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrarAgendamento(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AgendamentoDTO> editar(@PathVariable Long id, @RequestBody AgendamentoDTO dto) {
        return ResponseEntity.ok(service.editarAgendamento(id, dto));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<AgendamentoDTO> cancelar(@PathVariable Long id, @RequestBody MotivoRequest req) {
        return ResponseEntity.ok(service.cancelarAgendamento(id, req));
    }

    @PostMapping("/{id}/recepcao")
    public ResponseEntity<AtendimentoDTO> recepcao(@PathVariable Long id) {
        return ResponseEntity.ok(service.recepcao(id));
    }
}
