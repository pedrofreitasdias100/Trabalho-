package com.clinica.paciente.repository;

import com.clinica.paciente.entity.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    List<Paciente> findByStatus(String status);
    Optional<Paciente> findByCpf(String cpf);
}
