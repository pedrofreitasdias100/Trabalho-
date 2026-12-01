package com.clinica.atendimento.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Entity
@Table(name = "agendamento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Agendamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_agendamento")
    private Long id;

    @Column(name = "id_colaborador", nullable = false)
    private Long idColaborador;

    @Column(name = "id_paciente", nullable = false)
    private Long idPaciente;

    @Column(name = "data_consulta", nullable = false)
    private LocalDate dataConsulta;

    @Column(name = "hora_consulta", nullable = false)
    private LocalTime horaConsulta;

    @Column(name = "data_cadastro", nullable = false)
    @Builder.Default
    private LocalDateTime dataCadastro = LocalDateTime.now();

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "AGENDADO";

    @Column(name = "id_clinica")
    private Long idClinica;

    @Column(name = "id_setor")
    private Long idSetor;

    @Column(name = "id_especialidade")
    private Long idEspecialidade;

    @Column(name = "id_convenio")
    private Long idConvenio;

    @Transient
    @Builder.Default
    private boolean atendimentoParticular = false;

    @Column(name="data_hora_recepcao")
    private LocalDateTime dataHoraRecepcao;
    @Column(name="id_usuario_recepcao")
    private Long idUsuarioRecepcao;
    @Column(name="data_inativacao")
    private LocalDateTime dataInativacao;

    @Column(name = "motivo_inativacao")
    private String motivoInativacao;
}
