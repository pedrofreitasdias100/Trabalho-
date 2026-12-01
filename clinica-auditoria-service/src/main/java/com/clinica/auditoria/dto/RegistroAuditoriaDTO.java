package com.clinica.auditoria.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroAuditoriaDTO {
    private Long id;
    private Long usuarioId;
    private String perfil;
    private String servico;
    private String acao;
    private String entidade;
    private Long entidadeId;
    private String detalhes;
    private String resultado;
    private String ipOrigem;
    private LocalDateTime dataHora;
}
