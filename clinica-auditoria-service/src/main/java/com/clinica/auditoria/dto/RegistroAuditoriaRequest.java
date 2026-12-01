package com.clinica.auditoria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Corpo do POST. Usuário, perfil, IP e data/hora NÃO vêm daqui:
 * o serviço obtém do token JWT e da requisição, para ninguém falsificar o log.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroAuditoriaRequest {

    @NotBlank(message = "Serviço de origem é obrigatório")
    @Size(max = 50)
    private String servico;

    @NotBlank(message = "Ação é obrigatória")
    @Size(max = 50)
    private String acao;

    @Size(max = 50)
    private String entidade;

    private Long entidadeId;

    @Size(max = 1000, message = "Detalhes deve ter no máximo 1000 caracteres")
    private String detalhes;

    @Pattern(regexp = "SUCESSO|FALHA", message = "Resultado deve ser SUCESSO ou FALHA")
    private String resultado;
}
