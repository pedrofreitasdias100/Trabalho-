package com.clinica.paciente.controller;

import com.clinica.paciente.dto.InativarRequest;
import com.clinica.paciente.entity.Prontuario;
import com.clinica.paciente.service.PacienteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prontuarios")
public class ProntuarioController {

    private final PacienteService service;

    public ProntuarioController(PacienteService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Prontuario>> listar(@RequestParam(required = false) Long pacienteId) {
        if (pacienteId != null) {
            return ResponseEntity.ok(List.of(service.buscarProntuarioPorPaciente(pacienteId)));
        }
        return ResponseEntity.ok(service.listarProntuarios());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Prontuario> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarProntuarioPorId(id));
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Prontuario> inativar(@PathVariable Long id, @RequestBody InativarRequest req) {
        return ResponseEntity.ok(service.inativarProntuario(id, req));
    }
}
