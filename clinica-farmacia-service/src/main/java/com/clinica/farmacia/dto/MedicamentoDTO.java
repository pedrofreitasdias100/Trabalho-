package com.clinica.farmacia.dto;
import com.clinica.farmacia.entity.Medicamento;
import java.time.LocalDate;
public record MedicamentoDTO(Long id, String nome, String descricao, String dosagem, int quantidade, int estoqueMinimo, LocalDate validade, boolean ativo) {
    public static MedicamentoDTO de(Medicamento m){
        return new MedicamentoDTO(m.getId(), m.getNome(), m.getDescricao(), m.getDosagem(), m.getQuantidade(), m.getEstoqueMinimo(), m.getValidade(), m.isAtivo());
    }
}
