package com.clinica.paciente.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "paciente")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Paciente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paciente")
    private Long id;

    @Column(name = "nome_completo", nullable = false, length = 200)
    private String nomeCompleto;

    @Column(length = 14)
    private String cpf;

    @Column(name = "data_nascimento")
    private LocalDate dataNascimento;

    @Column(length = 30)
    private String sexo;

    @Column(length = 20)
    private String telefone;

    @Column(length = 150)
    private String email;

    @Column(length = 255)
    private String endereco;

    @Column(name = "data_cadastro", nullable = false)
    @Builder.Default
    private LocalDateTime dataCadastro = LocalDateTime.now();

    @Column(name = "data_inativacao")
    private LocalDateTime dataInativacao;

    @Column(name = "motivo_inativacao")
    private String motivoInativacao;

    @Column(name="id_clinica",nullable=false)
    private Long idClinica;

    @Column(name="id_medico",nullable=false)
    private Long idMedico;

    @Column(name="id_especialidade",nullable=false)
    private Long idEspecialidade;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "ATIVO";
}
