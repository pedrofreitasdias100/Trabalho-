package com.example.api.controller;
import com.example.api.entity.Perfil;
import com.example.api.repository.PerfilRepository;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
@RestController
@RequestMapping("/api/usuario/perfis")
public class PerfilController {
    private final PerfilRepository perfis;
    public PerfilController(PerfilRepository perfis) { this.perfis = perfis; }
    @GetMapping @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<Perfil> listar() { return perfis.findAll(); }
}
