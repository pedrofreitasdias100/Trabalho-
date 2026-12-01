package com.clinica.atendimento.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgendamentoDTO {
    private Long id;
    private Long colaboradorId;
    private Long pacienteId;
    private LocalDate dataConsulta;
    private LocalTime horaConsulta;
    private String status;
    private Long clinicaId;
    private Long setorId;
    private Long especialidadeId;
    private Long convenioId;
    private boolean atendimentoParticular;
    private String motivoInativacao;
    private LocalDateTime dataCadastro;
}
