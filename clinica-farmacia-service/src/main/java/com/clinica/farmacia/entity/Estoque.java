package com.clinica.farmacia.entity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;
@Entity @Table(name="estoque") @Immutable @Getter @Setter
public class Estoque {
 @Id @Column(name="id_estoque") private Long id;
 @Column(name="id_medicamento",nullable=false,unique=true) private Long medicamentoId;
 @Column(name="quantidade_atual",nullable=false) private int quantidade;
}
