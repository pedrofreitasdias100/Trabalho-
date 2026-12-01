package com.clinica.farmacia.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
@Entity @Getter @Setter @NoArgsConstructor @Table(name="medicamento")
public class Medicamento {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_medicamento") private Long id;
 @Column(nullable=false,length=200) private String nome;
 @Column(columnDefinition="text") private String descricao;
 @Column(nullable=false,length=80) private String dosagem;
 @Column(name="quantidade_minima",nullable=false) private int estoqueMinimo;
 @Column(name="data_validade",nullable=false) private LocalDate validade;
 @Column(name="data_aquisicao",nullable=false) private LocalDate dataAquisicao;
 @Column(name="forma_armazenamento",nullable=false,length=100) private String formaArmazenamento;
 @Column(length=200) private String fornecedor;
 @Column(name="id_clinica",nullable=false) private Long clinicaId;
 @Column(nullable=false,length=20) private String status="ATIVO";
 @Column(name="data_inativacao") private LocalDateTime dataInativacao;
 @OneToOne(fetch=FetchType.EAGER) @JoinColumn(name="id_medicamento",referencedColumnName="id_medicamento",insertable=false,updatable=false)
 private Estoque estoque;
 public int getQuantidade(){return estoque==null?0:estoque.getQuantidade();}
 public void setQuantidade(int valor){if(estoque==null)estoque=new Estoque();estoque.setQuantidade(valor);}
 public boolean isAtivo(){return "ATIVO".equals(status);}
 public void setAtivo(boolean valor){status=valor?"ATIVO":"INATIVO";dataInativacao=valor?null:LocalDateTime.now();}
}
