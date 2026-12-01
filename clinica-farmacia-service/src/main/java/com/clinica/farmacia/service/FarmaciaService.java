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
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;
    public FarmaciaService(MedicamentoRepository repo,org.springframework.jdbc.core.JdbcTemplate jdbc){
        this.jdbc=jdbc;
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
        Integer saldo=jdbc.queryForObject("insert into movimentacao_estoque(id_medicamento,tipo_movimentacao,quantidade,id_usuario_responsavel,data_aquisicao,data_validade) values(?,'ENTRADA',?,?,?,?) returning saldo_resultante",Integer.class,id,q,usuario(),m.getDataAquisicao(),m.getValidade());
        m.setQuantidade(saldo);
        return MedicamentoDTO.de(m);
    }
    @Transactional
    public MedicamentoDTO saida(Long id, int q){
        Medicamento m = ativo(id);
        if(m.getValidade().isBefore(LocalDate.now())) throw conflito("Medicamento vencido");
        if(q<=0 || q>m.getQuantidade()) throw conflito("Estoque insuficiente ou quantidade inválida");
        Long usuario=usuario();
        var colaboradores=jdbc.queryForList("select id_colaborador from colaborador where id_usuario=? and id_clinica=? and status='ATIVO'",Long.class,usuario,m.getClinicaId());
        if(colaboradores.isEmpty())throw conflito("Usuário sem colaborador ativo vinculado à clínica");
        Long colaborador=colaboradores.getFirst();
        Long solicitacao=jdbc.queryForObject("insert into solicitacao_medicamento(id_medicamento,id_colaborador_solicitante,quantidade,justificativa,id_usuario_aprovador,data_aprovacao,status) values(?,?,?,'Saída autorizada pela API de medicamentos',?,CURRENT_TIMESTAMP,'APROVADA') returning id_solicitacao",Long.class,id,colaborador,q,usuario);
        Integer saldo=jdbc.queryForObject("insert into movimentacao_estoque(id_medicamento,id_colaborador,tipo_movimentacao,quantidade,id_usuario_responsavel,id_solicitacao) values(?,?,'SAIDA',?,?,?) returning saldo_resultante",Integer.class,id,colaborador,q,usuario,solicitacao);
        m.setQuantidade(saldo);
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
        LocalDate aquisicao=r.dataAquisicao()!=null?r.dataAquisicao():LocalDate.now();
        if(r.validade().isBefore(aquisicao))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Validade anterior à aquisição");
        m.setDataAquisicao(aquisicao);m.setFormaArmazenamento(r.formaArmazenamento());m.setFornecedor(r.fornecedor());
        m.setClinicaId(r.clinicaId()!=null?r.clinicaId():jdbc.queryForObject("select id_clinica from usuario where id_usuario=? and status=true",Long.class,usuario()));
        m.setNome(r.nome().trim());
        m.setDescricao(r.descricao());
        m.setDosagem(r.dosagem().trim());
        m.setEstoqueMinimo(r.estoqueMinimo());
        m.setValidade(r.validade());
    }
    private static Long usuario(){
        var auth=org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if(auth==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return Long.valueOf(auth.getName());
    }
    private static ResponseStatusException naoEncontrado(){
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Medicamento não encontrado");
    }
    private static ResponseStatusException conflito(String msg){
        return new ResponseStatusException(HttpStatus.CONFLICT, msg);
    }
}
