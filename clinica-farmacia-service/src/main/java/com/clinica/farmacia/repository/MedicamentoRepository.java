package com.clinica.farmacia.repository;
import com.clinica.farmacia.entity.Medicamento;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface MedicamentoRepository extends JpaRepository<Medicamento, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select m from Medicamento m where m.id = :id")
    Optional<Medicamento> bloquear(@Param("id") Long id);
    @Query("select m from Medicamento m where m.status = 'ATIVO' and m.estoque.quantidade <= m.estoqueMinimo")
    List<Medicamento> estoqueBaixo();
}
