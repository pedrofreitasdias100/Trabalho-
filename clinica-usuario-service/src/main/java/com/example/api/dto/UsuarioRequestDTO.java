package com.example.api.dto;

import java.time.Instant;

public class UsuarioRequestDTO {

    public UsuarioRequestDTO() {
    }

    public UsuarioRequestDTO(Long id, String nome, String email, String senha, Instant dataCadastro, Instant dataUltimoAcesso,
            long idClinica, boolean status, String motivoInatividade, Instant dataInatividade) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.idClinica = idClinica;
        this.status = status;
        this.dataCadastro = dataCadastro;
    }

    @jakarta.validation.constraints.NotBlank
    private String nome;

    @jakarta.validation.constraints.NotBlank
    @jakarta.validation.constraints.Email
    private String email;

    private String senha;

    private long idClinica;

    @jakarta.validation.constraints.NotNull
    @jakarta.validation.constraints.Positive
    private Long perfilId;

    public Long getPerfilId() {
        return perfilId;
    }

    public void setPerfilId(Long perfilId) {
        this.perfilId = perfilId;
    }

    private boolean status;

    private Instant dataCadastro;

    public String getNome() {
        return this.nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public long getIdClinica() {
        return this.idClinica;
    }

    public void setIdClinica(long idClinica) {
        this.idClinica = idClinica;
    }

    public boolean getStatus() {
        return this.status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public Instant getDataCadastro() {
        return this.dataCadastro;
    }

    public void setDataCadastro(Instant dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public String getSenha() {
        return this.senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

}
