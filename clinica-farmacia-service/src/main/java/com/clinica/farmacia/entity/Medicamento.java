package com.clinica.farmacia.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
@Entity @Getter @Setter @NoArgsConstructor
public class Medicamento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 120) private String nome;
    @Column(length = 500) private String descricao;
    @Column(nullable = false, length = 80) private String dosagem;
    @Column(nullable = false) private int quantidade;
    @Column(nullable = false) private int estoqueMinimo;
    @Column(nullable = false) private LocalDate validade;
    @Column(nullable = false) private boolean ativo = true;
}
