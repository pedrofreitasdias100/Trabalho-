package com.clinica.paciente.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "paciente_convenio")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PacienteConvenio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paciente_convenio")
    private Long id;

    @Column(name = "id_paciente", nullable = false)
    private Long idPaciente;

    @Column(name = "id_convenio", nullable = false)
    private Long idConvenio;

    @Column(name = "numero_carteira", length = 100)
    private String numeroCarteira;

    private LocalDate validade;

    @Builder.Default
    private boolean ativo = true;
}
