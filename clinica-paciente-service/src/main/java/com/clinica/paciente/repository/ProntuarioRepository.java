package com.clinica.paciente.repository;

import com.clinica.paciente.entity.Prontuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface ProntuarioRepository extends JpaRepository<Prontuario, Long> {
    Optional<Prontuario> findByIdPaciente(Long idPaciente);
    List<Prontuario> findByStatus(String status);
}
