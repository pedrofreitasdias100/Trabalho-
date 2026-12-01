package com.clinica.paciente.service;

import com.clinica.paciente.dto.InativarRequest;
import com.clinica.paciente.dto.PacienteDTO;
import com.clinica.paciente.entity.Paciente;
import com.clinica.paciente.entity.PacienteConvenio;
import com.clinica.paciente.entity.Prontuario;
import com.clinica.paciente.repository.PacienteConvenioRepository;
import com.clinica.paciente.repository.PacienteRepository;
import com.clinica.paciente.repository.ProntuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PacienteService {
    private final PacienteRepository pacienteRepo;
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;
    private final ProntuarioRepository prontuarioRepo;
    private final PacienteConvenioRepository pacienteConvenioRepo;

    public PacienteService(PacienteRepository pacienteRepo,
                           ProntuarioRepository prontuarioRepo,
                           PacienteConvenioRepository pacienteConvenioRepo,org.springframework.jdbc.core.JdbcTemplate jdbc) {
        this.jdbc=jdbc;
        this.pacienteRepo = pacienteRepo;
        this.prontuarioRepo = prontuarioRepo;
        this.pacienteConvenioRepo = pacienteConvenioRepo;
    }

    public List<PacienteDTO> listar() {
        return pacienteRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public PacienteDTO buscarPorId(Long id) {
        Paciente p = pacienteRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado"));
        return toDTO(p);
    }

    @Transactional
    public PacienteDTO cadastrar(PacienteDTO dto) {
        if (dto.getNomeCompleto() == null || dto.getNomeCompleto().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome completo é obrigatório");
        }

        if(dto.getCpf()==null||!dto.getCpf().replaceAll("\\D", "").matches("[0-9]{11}")||dto.getDataNascimento()==null||dto.getTelefone()==null||dto.getTelefone().isBlank()||dto.getMedicoId()==null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"CPF, nascimento, telefone e médico são obrigatórios");
        }
        Long clinica=dto.getClinicaId();
        if(clinica==null)clinica=jdbc.queryForObject("select id_clinica from usuario where id_usuario=?",Long.class,Long.valueOf(org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName()));
        var medicos=jdbc.queryForList("select c.id_especialidade from colaborador c join funcao f on f.id_funcao=c.id_funcao where c.id_colaborador=? and c.id_clinica=? and c.status='ATIVO' and f.nome='MEDICO'",Long.class,dto.getMedicoId(),clinica);
        if(medicos.isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Médico ativo da clínica não encontrado");
        Long especialidade=dto.getEspecialidadeId()!=null?dto.getEspecialidadeId():medicos.getFirst();
        if(especialidade==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Especialidade obrigatória");
        if(dto.getConvenioId()!=null&&jdbc.queryForList("select id_convenio from convenio where id_convenio=? and id_clinica=? and status='ATIVO'",Long.class,dto.getConvenioId(),clinica).isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Convênio inválido");
        Paciente paciente = Paciente.builder()
                .nomeCompleto(dto.getNomeCompleto().trim())
                .cpf(dto.getCpf().replaceAll("\\D", ""))
                .dataNascimento(dto.getDataNascimento())
                .sexo(dto.getSexo())
                .telefone(dto.getTelefone())
                .email(dto.getEmail())
                .endereco(dto.getEndereco())
                .idClinica(clinica)
                .idMedico(dto.getMedicoId())
                .idEspecialidade(especialidade)
                .status("ATIVO")
                .dataCadastro(LocalDateTime.now())
                .build();

        Paciente salvo = pacienteRepo.save(paciente);

        // Vincula convênio se informado
        if (dto.getConvenioId() != null) {
            PacienteConvenio pc = PacienteConvenio.builder()
                    .idPaciente(salvo.getId())
                    .idConvenio(dto.getConvenioId())
                    .ativo(true)
                    .build();
            pacienteConvenioRepo.save(pc);
        }

        return toDTO(salvo);
    }

    @Transactional
    public PacienteDTO editar(Long id, PacienteDTO dto) {
        Paciente p = pacienteRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado"));

        if (dto.getNomeCompleto() != null) p.setNomeCompleto(dto.getNomeCompleto());
        if (dto.getCpf() != null) {
            String cpf=dto.getCpf().replaceAll("\\D","");
            if(!cpf.matches("[0-9]{11}"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"CPF deve conter 11 dígitos");
            p.setCpf(cpf);
        }
        if (dto.getDataNascimento() != null) p.setDataNascimento(dto.getDataNascimento());
        if (dto.getSexo() != null) p.setSexo(dto.getSexo());
        if (dto.getTelefone() != null) p.setTelefone(dto.getTelefone());
        if (dto.getEmail() != null) p.setEmail(dto.getEmail());
        if (dto.getEndereco() != null) p.setEndereco(dto.getEndereco());

        if(dto.getMedicoId()!=null){
            if(jdbc.queryForList("select id_colaborador from colaborador where id_colaborador=? and id_clinica=? and status='ATIVO'",Long.class,dto.getMedicoId(),p.getIdClinica()).isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Médico inválido");
            p.setIdMedico(dto.getMedicoId());
        }
        if(dto.getEspecialidadeId()!=null)p.setIdEspecialidade(dto.getEspecialidadeId());
        Paciente atualizado = pacienteRepo.save(p);
        return toDTO(atualizado);
    }

    @Transactional
    public PacienteDTO inativar(Long id, InativarRequest request) {
        if (request == null || request.getMotivo() == null || request.getMotivo().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Motivo da inativação é obrigatório");
        }

        Paciente p = pacienteRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado"));

        p.setStatus("INATIVO");
        p.setMotivoInativacao(request.getMotivo().trim());
        p.setDataInativacao(LocalDateTime.now());

        // Inativa também o prontuário
        prontuarioRepo.findByIdPaciente(id).ifPresent(prontuario -> {
            prontuario.setStatus("INATIVO");
            prontuario.setMotivoInativacao(request.getMotivo().trim());
            prontuario.setDataInativacao(LocalDateTime.now());
            prontuarioRepo.save(prontuario);
        });

        return toDTO(pacienteRepo.save(p));
    }

    // Métodos para Prontuário
    public List<Prontuario> listarProntuarios() {
        return prontuarioRepo.findAll();
    }

    public Prontuario buscarProntuarioPorId(Long id) {
        return prontuarioRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prontuário não encontrado"));
    }

    public Prontuario buscarProntuarioPorPaciente(Long pacienteId) {
        return prontuarioRepo.findByIdPaciente(pacienteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prontuário do paciente não encontrado"));
    }

    @Transactional
    public Prontuario inativarProntuario(Long id, InativarRequest request) {
        if (request == null || request.getMotivo() == null || request.getMotivo().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Motivo da inativação é obrigatório");
        }
        Prontuario p = buscarProntuarioPorId(id);
        p.setStatus("INATIVO");
        p.setMotivoInativacao(request.getMotivo().trim());
        p.setDataInativacao(LocalDateTime.now());
        return prontuarioRepo.save(p);
    }

    private PacienteDTO toDTO(Paciente p) {
        Long convId = pacienteConvenioRepo.findByIdPacienteAndAtivoTrue(p.getId())
                .map(PacienteConvenio::getIdConvenio)
                .orElse(null);

        return PacienteDTO.builder()
                .id(p.getId())
                .nomeCompleto(p.getNomeCompleto())
                .cpf(p.getCpf())
                .dataNascimento(p.getDataNascimento())
                .sexo(p.getSexo())
                .telefone(p.getTelefone())
                .email(p.getEmail())
                .endereco(p.getEndereco())
                .status(p.getStatus())
                .dataCadastro(p.getDataCadastro())
                .clinicaId(p.getIdClinica())
                .medicoId(p.getIdMedico())
                .especialidadeId(p.getIdEspecialidade())
                .convenioId(convId)
                .build();
    }
}
