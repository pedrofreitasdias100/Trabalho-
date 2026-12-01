package com.clinica.paciente.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PacienteDTO {
    private Long id;
    private String nomeCompleto;
    private String cpf;
    private LocalDate dataNascimento;
    private String sexo;
    private String telefone;
    private String email;
    private String endereco;
    private Long convenioId;
    private Long clinicaId;
    private Long medicoId;
    private Long especialidadeId;
    private String status;
    private LocalDateTime dataCadastro;
}
