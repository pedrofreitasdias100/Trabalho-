package com.clinica.farmacia.controller;
import com.clinica.farmacia.dto.*;
import com.clinica.farmacia.service.FarmaciaService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController
@RequestMapping("/api/medicamentos")
public class FarmaciaController {
    private final FarmaciaService service;
    public FarmaciaController(FarmaciaService service){
        this.service = service;
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MedicamentoDTO criar(@Valid @RequestBody MedicamentoRequest r){
        return service.criar(r);
    }
    @GetMapping
    public List<MedicamentoDTO> listar(){
        return service.listar();
    }
    @GetMapping("/{id}")
    public MedicamentoDTO buscar(@PathVariable Long id){
        return service.buscar(id);
    }
    @GetMapping("/estoque-baixo")
    public List<MedicamentoDTO> estoqueBaixo(){
        return service.estoqueBaixo();
    }
    @PutMapping("/{id}")
    public MedicamentoDTO atualizar(@PathVariable Long id, @Valid @RequestBody MedicamentoRequest r){
        return service.atualizar(id, r);
    }
    @PostMapping("/{id}/entrada")
    public MedicamentoDTO entrada(@PathVariable Long id, @Valid @RequestBody MovimentacaoRequest r){
        return service.entrada(id, r.quantidade());
    }
    @PostMapping("/{id}/saida")
    public MedicamentoDTO saida(@PathVariable Long id, @Valid @RequestBody MovimentacaoRequest r){
        return service.saida(id, r.quantidade());
    }
    @PatchMapping("/{id}/inativar")
    public MedicamentoDTO inativar(@PathVariable Long id){
        return service.inativar(id);
    }
}
