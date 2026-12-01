package com.clinica.atendimento.controller;

import com.clinica.atendimento.dto.AtendimentoDTO;
import com.clinica.atendimento.service.AtendimentoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/atendimentos")
public class AtendimentoController {

    private final AtendimentoService service;

    public AtendimentoController(AtendimentoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<AtendimentoDTO>> listar() {
        return ResponseEntity.ok(service.listarAtendimentos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AtendimentoDTO> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarAtendimentoPorId(id));
    }

    @PostMapping
    public ResponseEntity<AtendimentoDTO> cadastrar(@RequestBody AtendimentoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrarAtendimento(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AtendimentoDTO> editar(@PathVariable Long id, @RequestBody AtendimentoDTO dto) {
        return ResponseEntity.ok(service.editarAtendimento(id, dto));
    }

    @PatchMapping("/{id}/encerrar")
    public ResponseEntity<AtendimentoDTO> encerrar(@PathVariable Long id) {
        return ResponseEntity.ok(service.encerrarAtendimento(id));
    }
}
