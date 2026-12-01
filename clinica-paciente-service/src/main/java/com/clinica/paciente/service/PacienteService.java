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
    private final ProntuarioRepository prontuarioRepo;
    private final PacienteConvenioRepository pacienteConvenioRepo;

    public PacienteService(PacienteRepository pacienteRepo,
                           ProntuarioRepository prontuarioRepo,
                           PacienteConvenioRepository pacienteConvenioRepo) {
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

        Paciente paciente = Paciente.builder()
                .nomeCompleto(dto.getNomeCompleto().trim())
                .cpf(dto.getCpf())
                .dataNascimento(dto.getDataNascimento())
                .sexo(dto.getSexo())
                .telefone(dto.getTelefone())
                .email(dto.getEmail())
                .endereco(dto.getEndereco())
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

        // Regra do projeto: 1 prontuário por paciente criado automaticamente
        Prontuario prontuario = Prontuario.builder()
                .idPaciente(salvo.getId())
                .idConvenio(dto.getConvenioId())
                .status("ATIVO")
                .dataCadastro(LocalDateTime.now())
                .build();
        prontuarioRepo.save(prontuario);

        return toDTO(salvo);
    }

    @Transactional
    public PacienteDTO editar(Long id, PacienteDTO dto) {
        Paciente p = pacienteRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado"));

        if (dto.getNomeCompleto() != null) p.setNomeCompleto(dto.getNomeCompleto());
        if (dto.getCpf() != null) p.setCpf(dto.getCpf());
        if (dto.getDataNascimento() != null) p.setDataNascimento(dto.getDataNascimento());
        if (dto.getSexo() != null) p.setSexo(dto.getSexo());
        if (dto.getTelefone() != null) p.setTelefone(dto.getTelefone());
        if (dto.getEmail() != null) p.setEmail(dto.getEmail());
        if (dto.getEndereco() != null) p.setEndereco(dto.getEndereco());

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
                .convenioId(convId)
                .build();
    }
}
