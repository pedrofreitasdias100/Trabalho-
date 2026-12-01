package com.clinica.farmacia.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public record MedicamentoRequest(@NotBlank @Size(max=200) String nome,
 @Size(max=500) String descricao,@NotBlank @Size(max=80) String dosagem,
 @NotNull @PositiveOrZero Integer estoqueMinimo,@NotNull LocalDate validade,
 @NotBlank @Pattern(regexp="AMBIENTE|REFRIGERACAO") String formaArmazenamento,
 LocalDate dataAquisicao,@Size(max=200) String fornecedor,@Positive Long clinicaId){}
