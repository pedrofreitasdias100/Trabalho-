package com.clinica.auditoria.service;

import com.clinica.auditoria.dto.RegistroAuditoriaDTO;
import com.clinica.auditoria.dto.RegistroAuditoriaRequest;
import com.clinica.auditoria.entity.RegistroAuditoria;
import com.clinica.auditoria.repository.RegistroAuditoriaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class AuditoriaService {

    private final RegistroAuditoriaRepository repo;

    public AuditoriaService(RegistroAuditoriaRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public RegistroAuditoriaDTO registrar(RegistroAuditoriaRequest req, String ipOrigem) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth instanceof JwtAuthenticationToken jwtAuth)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não identificado");
        }
        Jwt jwt = jwtAuth.getToken();

        RegistroAuditoria registro = RegistroAuditoria.builder()
                .idUsuario(Long.parseLong(jwt.getSubject()))
                .perfil(jwt.getClaimAsString("perfilNome"))
                .usuarioIdentificacao(jwt.getSubject())
                .servico(req.getServico().trim().toLowerCase())
                .acao(req.getAcao().trim().toUpperCase())
                .entidade(req.getEntidade() == null ? null : req.getEntidade().trim())
                .idEntidade(req.getEntidadeId())
                .detalhes(req.getDetalhes())
                .resultado(req.getResultado() == null ? "SUCESSO" : req.getResultado())
                .ipOrigem(ipOrigem)
                .dataHora(LocalDateTime.now())
                .build();

        return toDTO(repo.save(registro));
    }

    @Transactional(readOnly = true)
    public Page<RegistroAuditoriaDTO> listar(Long usuarioId, String servico, String acao, String entidade,
                                             LocalDateTime de, LocalDateTime ate, Pageable pageable) {
        if (de != null && ate != null && de.isAfter(ate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Data inicial não pode ser maior que a final");
        }

        Specification<RegistroAuditoria> spec = (r, q, cb) -> cb.conjunction();
        if (usuarioId != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("idUsuario"), usuarioId));
        }
        if (servico != null && !servico.isBlank()) {
            String v = servico.trim().toLowerCase();
            spec = spec.and((r, q, cb) -> cb.equal(r.get("servico"), v));
        }
        if (acao != null && !acao.isBlank()) {
            String v = acao.trim().toUpperCase();
            spec = spec.and((r, q, cb) -> cb.equal(r.get("acao"), v));
        }
        if (entidade != null && !entidade.isBlank()) {
            String v = entidade.trim().toLowerCase();
            spec = spec.and((r, q, cb) -> cb.equal(cb.lower(r.get("entidade")), v));
        }
        if (de != null) {
            spec = spec.and((r, q, cb) -> cb.greaterThanOrEqualTo(r.get("dataHora"), de));
        }
        if (ate != null) {
            spec = spec.and((r, q, cb) -> cb.lessThanOrEqualTo(r.get("dataHora"), ate));
        }

        return repo.findAll(spec, pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public RegistroAuditoriaDTO buscarPorId(Long id) {
        return repo.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro de auditoria não encontrado"));
    }

    private RegistroAuditoriaDTO toDTO(RegistroAuditoria r) {
        return RegistroAuditoriaDTO.builder()
                .id(r.getId())
                .usuarioId(r.getIdUsuario())
                .perfil(r.getPerfil())
                .servico(r.getServico())
                .acao(r.getAcao())
                .entidade(r.getEntidade())
                .entidadeId(r.getIdEntidade())
                .detalhes(r.getDetalhes())
                .resultado(r.getResultado())
                .ipOrigem(r.getIpOrigem())
                .dataHora(r.getDataHora())
                .build();
    }
}
