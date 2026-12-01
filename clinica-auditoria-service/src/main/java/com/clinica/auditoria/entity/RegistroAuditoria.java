package com.clinica.auditoria.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

/**
 * Registro de auditoria. É imutável: depois de gravado não pode ser alterado.
 */
@Entity
@Immutable
@Table(name = "log_auditoria", indexes = {
        @Index(name = "idx_auditoria_usuario", columnList = "id_usuario"),
        @Index(name = "idx_auditoria_servico", columnList = "servico"),
        @Index(name = "idx_auditoria_data", columnList = "data_hora")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_log")
    private Long id;

    /** Quem executou a ação (vem do JWT). */
    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    /** Perfil do usuário no momento da ação (vem do JWT). */
    @Column(length = 30)
    private String perfil;

    /** Serviço de origem: paciente, atendimento, farmacia... */
    @Column(nullable = false, length = 50)
    private String servico;

    /** Ação executada: CRIAR, EDITAR, INATIVAR, CANCELAR, DISPENSAR... */
    @Column(nullable = false, length = 50)
    private String acao;

    /** Entidade afetada: Paciente, Atendimento, Medicamento... */
    @Column(length = 50)
    private String entidade;

    @Convert(converter=IdentificadorConverter.class)
    @Column(name = "id_registro",columnDefinition="text")
    private Long idEntidade;

    @Column(name="descricao",columnDefinition="text")
    private String detalhes;

    @Column(name="usuario_identificacao",nullable=false,columnDefinition="text")
    private String usuarioIdentificacao;
    @Column(name="id_clinica")
    private Long idClinica;

    /** SUCESSO ou FALHA. */
    @Column(nullable = false, length = 10)
    @Builder.Default
    private String resultado = "SUCESSO";

    @Column(name = "endereco_ip", length = 45)
    private String ipOrigem;

    @Column(name = "data_hora", nullable = false)
    @Builder.Default
    private LocalDateTime dataHora = LocalDateTime.now();
}
