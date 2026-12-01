package com.clinica.paciente.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "prontuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prontuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_prontuario")
    private Long id;

    @Column(name = "id_paciente", nullable = false)
    private Long idPaciente;

    @Column(name = "id_convenio")
    private Long idConvenio;

    @Column(name = "data_cadastro", nullable = false)
    @Builder.Default
    private LocalDateTime dataCadastro = LocalDateTime.now();

    @Column(name = "data_inativacao")
    private LocalDateTime dataInativacao;

    @Column(name = "motivo_inativacao")
    private String motivoInativacao;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "ATIVO";
}
