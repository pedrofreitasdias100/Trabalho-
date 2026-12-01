package com.clinica.atendimento.service;

import com.clinica.atendimento.dto.AgendamentoDTO;
import com.clinica.atendimento.dto.AtendimentoDTO;
import com.clinica.atendimento.dto.MotivoRequest;
import com.clinica.atendimento.entity.Agendamento;
import com.clinica.atendimento.entity.Atendimento;
import com.clinica.atendimento.repository.AgendamentoRepository;
import com.clinica.atendimento.repository.AtendimentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AtendimentoService {

    private final AgendamentoRepository agendamentoRepo;
    private final AtendimentoRepository atendimentoRepo;
    private final CadastroClient cadastros;
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;

    public AtendimentoService(AgendamentoRepository agendamentoRepo, AtendimentoRepository atendimentoRepo, CadastroClient cadastros,org.springframework.jdbc.core.JdbcTemplate jdbc) {
        this.jdbc=jdbc;
        this.agendamentoRepo = agendamentoRepo;
        this.atendimentoRepo = atendimentoRepo;
        this.cadastros = cadastros;
    }

    // ====== AGENDAMENTOS ======

    public List<AgendamentoDTO> listarAgendamentos() {
        return agendamentoRepo.findAll().stream().map(this::toAgendamentoDTO).collect(Collectors.toList());
    }

    public AgendamentoDTO buscarAgendamentoPorId(Long id) {
        Agendamento a = agendamentoRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado"));
        return toAgendamentoDTO(a);
    }

    @Transactional
    public AgendamentoDTO cadastrarAgendamento(AgendamentoDTO dto) {
        if (dto.getPacienteId() == null || dto.getColaboradorId() == null ||
            dto.getDataConsulta() == null || dto.getHoraConsulta() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Paciente, médico, data e hora são obrigatórios");
        }

        cadastros.validarEObterProntuario(dto.getPacienteId(), dto.getColaboradorId());
        var contexto=contexto(dto.getPacienteId(),dto.getColaboradorId());
        if(dto.getClinicaId()!=null&&!dto.getClinicaId().equals(numero(contexto,"id_clinica")))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Clínica incompatível com o paciente");
        Agendamento agendamento = Agendamento.builder()
                .idPaciente(dto.getPacienteId())
                .idColaborador(dto.getColaboradorId())
                .dataConsulta(dto.getDataConsulta())
                .horaConsulta(dto.getHoraConsulta())
                .status("AGENDADO")
                .idClinica(numero(contexto,"id_clinica"))
                .idSetor(dto.getSetorId()!=null?dto.getSetorId():numero(contexto,"id_setor"))
                .idEspecialidade(dto.getEspecialidadeId()!=null?dto.getEspecialidadeId():numero(contexto,"id_especialidade"))
                .idConvenio(dto.getConvenioId())
                .atendimentoParticular(dto.isAtendimentoParticular())
                .dataCadastro(LocalDateTime.now())
                .build();

        return toAgendamentoDTO(agendamentoRepo.save(agendamento));
    }

    @Transactional
    public AgendamentoDTO editarAgendamento(Long id, AgendamentoDTO dto) {
        Agendamento a = agendamentoRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado"));

        if (dto.getDataConsulta() != null) a.setDataConsulta(dto.getDataConsulta());
        if (dto.getHoraConsulta() != null) a.setHoraConsulta(dto.getHoraConsulta());
        if (dto.getSetorId() != null) a.setIdSetor(dto.getSetorId());
        if (dto.getColaboradorId() != null) {
            cadastros.validarEObterProntuario(a.getIdPaciente(), dto.getColaboradorId());
            a.setIdColaborador(dto.getColaboradorId());
        }

        return toAgendamentoDTO(agendamentoRepo.save(a));
    }

    @Transactional
    public AgendamentoDTO cancelarAgendamento(Long id, MotivoRequest req) {
        if (req == null || req.getMotivo() == null || req.getMotivo().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Motivo do cancelamento é obrigatório");
        }

        Agendamento a = agendamentoRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado"));

        a.setStatus("CANCELADO");
        a.setMotivoInativacao(req.getMotivo().trim());
        return toAgendamentoDTO(agendamentoRepo.save(a));
    }

    @Transactional
    public AtendimentoDTO recepcao(Long idAgendamento) {
        Agendamento a = agendamentoRepo.bloquear(idAgendamento)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado"));

        if (!"AGENDADO".equals(a.getStatus()) || a.getDataHoraRecepcao()!=null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Apenas agendamentos em status AGENDADO podem ser recepcionados");
        }

        Long prontuarioId = cadastros.validarEObterProntuario(a.getIdPaciente(), a.getIdColaborador());
        a.setDataHoraRecepcao(LocalDateTime.now());
        a.setIdUsuarioRecepcao(Long.valueOf(org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName()));
        agendamentoRepo.save(a);
        var contexto=contexto(a.getIdPaciente(),a.getIdColaborador());
        // Gera o atendimento vinculado
        Atendimento atendimento = Atendimento.builder()
                .idAgendamento(a.getId())
                .idPaciente(a.getIdPaciente())
                .idColaborador(a.getIdColaborador())
                .idClinica(numero(contexto,"id_clinica"))
                .especialidade(contexto.get("especialidade").toString())
                .convenioNome(convenio(dtoPaciente(contexto)))
                .dataHoraRecepcao(LocalDateTime.now())
                .idProntuario(prontuarioId)
                .idTipoAtendimento(1L)
                .status("ATIVO")
                .dataHoraInicio(LocalDateTime.now())
                .dataCadastro(LocalDateTime.now())
                .build();

        Atendimento salvo = atendimentoRepo.save(atendimento);
        return toAtendimentoDTO(salvo);
    }

    // ====== ATENDIMENTOS ======

    public List<AtendimentoDTO> listarAtendimentos() {
        return atendimentoRepo.findAll().stream().map(this::toAtendimentoDTO).collect(Collectors.toList());
    }

    public AtendimentoDTO buscarAtendimentoPorId(Long id) {
        Atendimento at = atendimentoRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atendimento não encontrado"));
        return toAtendimentoDTO(at);
    }

    @Transactional
    public AtendimentoDTO cadastrarAtendimento(AtendimentoDTO dto) {
        Long prontuarioId = cadastros.validarEObterProntuario(dto.getPacienteId(), dto.getColaboradorId());
        var contexto=contexto(dto.getPacienteId(),dto.getColaboradorId());
        if (dto.getProntuarioId() != null && !dto.getProntuarioId().equals(prontuarioId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Prontuário não pertence ao paciente");
        }
        Atendimento atendimento = Atendimento.builder()
                .idPaciente(dto.getPacienteId())
                .idColaborador(dto.getColaboradorId())
                .idClinica(numero(contexto,"id_clinica"))
                .especialidade(contexto.get("especialidade").toString())
                .convenioNome(convenio(dtoPaciente(contexto)))
                .dataHoraRecepcao(LocalDateTime.now())
                .idProntuario(prontuarioId)
                .idTipoAtendimento(dto.getTipoAtendimentoId() != null ? dto.getTipoAtendimentoId() : 1L)
                .sintomas(dto.getSintomas())
                .diagnostico(dto.getDiagnostico())
                .tratamento(dto.getTratamento())
                .status("ATIVO")
                .dataHoraInicio(LocalDateTime.now())
                .dataCadastro(LocalDateTime.now())
                .build();

        return toAtendimentoDTO(atendimentoRepo.save(atendimento));
    }

    @Transactional
    public AtendimentoDTO editarAtendimento(Long id, AtendimentoDTO dto) {
        Atendimento at = atendimentoRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atendimento não encontrado"));

        if (dto.getSintomas() != null) at.setSintomas(dto.getSintomas());
        if (dto.getDiagnostico() != null) at.setDiagnostico(dto.getDiagnostico());
        if (dto.getTratamento() != null) at.setTratamento(dto.getTratamento());

        return toAtendimentoDTO(atendimentoRepo.save(at));
    }

    @Transactional
    public AtendimentoDTO encerrarAtendimento(Long id) {
        Atendimento at = atendimentoRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atendimento não encontrado"));

        if(at.getSintomas()==null||at.getSintomas().isBlank()||at.getDiagnostico()==null||at.getDiagnostico().isBlank()||at.getTratamento()==null||at.getTratamento().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Sintomas, diagnóstico e tratamento são obrigatórios no encerramento");
        at.setStatus("FINALIZADO");
        at.setDataHoraEncerramento(LocalDateTime.now());

        // Regra do projeto: finalizar o agendamento vinculado
        if (at.getIdAgendamento() != null) {
            agendamentoRepo.findById(at.getIdAgendamento()).ifPresent(ag -> {
                ag.setStatus("FINALIZADO");
                agendamentoRepo.save(ag);
            });
        }

        return toAtendimentoDTO(atendimentoRepo.save(at));
    }

    private java.util.Map<String,Object> contexto(Long paciente,Long colaborador){
        var dados=jdbc.queryForList("select p.id_paciente,p.id_clinica,p.id_especialidade,c.id_setor,e.nome as especialidade from paciente p join colaborador c on c.id_colaborador=? and c.id_clinica=p.id_clinica join especialidade e on e.id_especialidade=p.id_especialidade where p.id_paciente=?",colaborador,paciente);
        if(dados.isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Cadastros incompatíveis com a clínica");
        return dados.getFirst();
    }
    private static Long numero(java.util.Map<String,Object> contexto,String nome){return ((Number)contexto.get(nome)).longValue();}
    private static Long dtoPaciente(java.util.Map<String,Object> contexto){return numero(contexto,"id_paciente");}
    private String convenio(Long paciente){
        var nomes=jdbc.queryForList("select coalesce(nullif(c.nome_fantasia,''),c.razao_social) from paciente_convenio pc join convenio c on c.id_convenio=pc.id_convenio where pc.id_paciente=? and pc.ativo=true",String.class,paciente);
        return nomes.isEmpty()?"Particular":nomes.getFirst();
    }

    private AgendamentoDTO toAgendamentoDTO(Agendamento a) {
        return AgendamentoDTO.builder()
                .id(a.getId())
                .pacienteId(a.getIdPaciente())
                .colaboradorId(a.getIdColaborador())
                .dataConsulta(a.getDataConsulta())
                .horaConsulta(a.getHoraConsulta())
                .status("AGENDADO".equals(a.getStatus())&&a.getDataHoraRecepcao()!=null?"RECEPCIONADO":a.getStatus())
                .clinicaId(a.getIdClinica())
                .setorId(a.getIdSetor())
                .especialidadeId(a.getIdEspecialidade())
                .convenioId(a.getIdConvenio())
                .atendimentoParticular(a.getIdConvenio()==null)
                .motivoInativacao(a.getMotivoInativacao())
                .dataCadastro(a.getDataCadastro())
                .build();
    }

    private AtendimentoDTO toAtendimentoDTO(Atendimento at) {
        return AtendimentoDTO.builder()
                .id(at.getId())
                .pacienteId(at.getIdPaciente())
                .colaboradorId(at.getIdColaborador())
                .prontuarioId(at.getIdProntuario())
                .tipoAtendimentoId(at.getIdTipoAtendimento())
                .sintomas(at.getSintomas())
                .diagnostico(at.getDiagnostico())
                .tratamento(at.getTratamento())
                .dataHoraInicio(at.getDataHoraInicio())
                .dataHoraEncerramento(at.getDataHoraEncerramento())
                .status("ATIVO".equals(at.getStatus())?"EM_ANDAMENTO":at.getStatus())
                .agendamentoId(at.getIdAgendamento())
                .build();
    }
}
