package com.clinica.atendimento.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AtendimentoDTO {
    private Long id;
    private Long prontuarioId;
    private Long pacienteId;
    private Long colaboradorId;
    private Long tipoAtendimentoId;
    private LocalDateTime dataHoraInicio;
    private String sintomas;
    private String diagnostico;
    private String tratamento;
    private LocalDateTime dataHoraEncerramento;
    private String status;
    private Long agendamentoId;
}
