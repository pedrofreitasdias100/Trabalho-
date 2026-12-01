package com.clinica.atendimento.repository;

import com.clinica.atendimento.entity.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select a from Agendamento a where a.id = :id")
    java.util.Optional<Agendamento> bloquear(@org.springframework.data.repository.query.Param("id") Long id);
    List<Agendamento> findByStatus(String status);
    List<Agendamento> findByIdPaciente(Long idPaciente);
    List<Agendamento> findByIdColaborador(Long idColaborador);
}
