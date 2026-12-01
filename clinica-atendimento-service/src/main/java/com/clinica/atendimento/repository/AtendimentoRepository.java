package com.clinica.atendimento.repository;

import com.clinica.atendimento.entity.Atendimento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AtendimentoRepository extends JpaRepository<Atendimento, Long> {
    List<Atendimento> findByIdProntuario(Long idProntuario);
    List<Atendimento> findByIdPaciente(Long idPaciente);
    Optional<Atendimento> findByIdAgendamento(Long idAgendamento);
}
