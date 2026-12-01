package com.clinica.atendimento.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "atendimento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Atendimento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_atendimento")
    private Long id;

    @Column(name = "id_prontuario", nullable = false)
    private Long idProntuario;

    @Column(name = "id_paciente", nullable = false)
    private Long idPaciente;

    @Column(name = "id_colaborador", nullable = false)
    private Long idColaborador;

    @Column(name = "id_tipo_atendimento", nullable = false)
    @Builder.Default
    private Long idTipoAtendimento = 1L;

    @Column(name = "data_hora_inicio", nullable = false)
    @Builder.Default
    private LocalDateTime dataHoraInicio = LocalDateTime.now();

    private String sintomas;

    private String diagnostico;

    private String tratamento;

    @Column(name = "data_hora_encerramento")
    private LocalDateTime dataHoraEncerramento;

    @Column(name = "data_cadastro", nullable = false)
    @Builder.Default
    private LocalDateTime dataCadastro = LocalDateTime.now();

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "ATIVO";

    @Column(name="id_clinica",nullable=false)
    private Long idClinica;
    @Column(nullable=false,columnDefinition="text")
    private String especialidade;
    @Column(name="convenio_nome",nullable=false,columnDefinition="text")
    private String convenioNome;
    @Column(nullable=false)
    private boolean internado;
    @Column(name="data_hora_recepcao")
    private LocalDateTime dataHoraRecepcao;

    @Column(name = "id_agendamento")
    private Long idAgendamento;
}
