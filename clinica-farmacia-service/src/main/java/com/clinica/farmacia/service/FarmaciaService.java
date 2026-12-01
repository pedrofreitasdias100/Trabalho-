package com.clinica.farmacia.service;
import com.clinica.farmacia.dto.*;
import com.clinica.farmacia.entity.Medicamento;
import com.clinica.farmacia.repository.MedicamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.LocalDate;
import java.util.List;
@Service
public class FarmaciaService {
    private final MedicamentoRepository repo;
    public FarmaciaService(MedicamentoRepository repo){
        this.repo = repo;
    }
    @Transactional
    public MedicamentoDTO criar(MedicamentoRequest r){
        Medicamento m = new Medicamento();
        preencher(m, r);
        return MedicamentoDTO.de(repo.save(m));
    }
    @Transactional(readOnly = true)
    public List<MedicamentoDTO> listar(){
        return repo.findAll().stream().map(MedicamentoDTO::de).toList();
    }
    @Transactional(readOnly = true)
    public MedicamentoDTO buscar(Long id){
        return MedicamentoDTO.de(repo.findById(id).orElseThrow(FarmaciaService::naoEncontrado));
    }
    @Transactional(readOnly = true)
    public List<MedicamentoDTO> estoqueBaixo(){
        return repo.estoqueBaixo().stream().map(MedicamentoDTO::de).toList();
    }
    @Transactional
    public MedicamentoDTO atualizar(Long id, MedicamentoRequest r){
        Medicamento m = ativo(id);
        preencher(m, r);
        return MedicamentoDTO.de(m);
    }
    @Transactional
    public MedicamentoDTO entrada(Long id, int q){
        Medicamento m = ativo(id);
        if(q<=0 || q>Integer.MAX_VALUE-m.getQuantidade()) throw conflito("Quantidade inválida");
        m.setQuantidade(m.getQuantidade()+q);
        return MedicamentoDTO.de(m);
    }
    @Transactional
    public MedicamentoDTO saida(Long id, int q){
        Medicamento m = ativo(id);
        if(m.getValidade().isBefore(LocalDate.now())) throw conflito("Medicamento vencido");
        if(q<=0 || q>m.getQuantidade()) throw conflito("Estoque insuficiente ou quantidade inválida");
        m.setQuantidade(m.getQuantidade()-q);
        return MedicamentoDTO.de(m);
    }
    @Transactional
    public MedicamentoDTO inativar(Long id){
        Medicamento m = repo.bloquear(id).orElseThrow(FarmaciaService::naoEncontrado);
        m.setAtivo(false);
        return MedicamentoDTO.de(m);
    }
    private Medicamento ativo(Long id){
        Medicamento m = repo.bloquear(id).orElseThrow(FarmaciaService::naoEncontrado);
        if(!m.isAtivo()) throw conflito("Medicamento inativo");
        return m;
    }
    private void preencher(Medicamento m, MedicamentoRequest r){
        m.setNome(r.nome().trim());
        m.setDescricao(r.descricao());
        m.setDosagem(r.dosagem().trim());
        m.setEstoqueMinimo(r.estoqueMinimo());
        m.setValidade(r.validade());
    }
    private static ResponseStatusException naoEncontrado(){
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Medicamento não encontrado");
    }
    private static ResponseStatusException conflito(String msg){
        return new ResponseStatusException(HttpStatus.CONFLICT, msg);
    }
}
