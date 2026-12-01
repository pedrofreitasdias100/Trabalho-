package com.clinica.farmacia.dto;
import jakarta.validation.constraints.*;
public record MovimentacaoRequest(@NotNull @Positive Integer quantidade) {
}
