package com.clinica.paciente.repository;

import com.clinica.paciente.entity.PacienteConvenio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PacienteConvenioRepository extends JpaRepository<PacienteConvenio, Long> {
    Optional<PacienteConvenio> findByIdPacienteAndAtivoTrue(Long idPaciente);
}
