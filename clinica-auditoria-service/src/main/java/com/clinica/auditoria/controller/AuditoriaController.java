package com.clinica.auditoria.controller;

import com.clinica.auditoria.dto.RegistroAuditoriaDTO;
import com.clinica.auditoria.dto.RegistroAuditoriaRequest;
import com.clinica.auditoria.service.AuditoriaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auditorias")
public class AuditoriaController {

    private final AuditoriaService service;

    public AuditoriaController(AuditoriaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<RegistroAuditoriaDTO> registrar(@Valid @RequestBody RegistroAuditoriaRequest req,
                                                          HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(req, extrairIp(http)));
    }

    @GetMapping
    public ResponseEntity<Page<RegistroAuditoriaDTO>> listar(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) String servico,
            @RequestParam(required = false) String acao,
            @RequestParam(required = false) String entidade,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime de,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime ate,
            @PageableDefault(size = 50, sort = "dataHora", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.listar(usuarioId, servico, acao, entidade, de, ate, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegistroAuditoriaDTO> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    private String extrairIp(HttpServletRequest http) {
        return http.getRemoteAddr();
    }
}
