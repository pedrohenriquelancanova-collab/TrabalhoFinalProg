package com.example.trabalhofinalprog.model;

public class Usuario {
    public static final String ALUNO = "ALUNO";
    public static final String PROFESSOR = "PROFESSOR";

    private long identificador;
    private String nomeCompleto;
    private String enderecoEmail;
    private String numeroMatricula;
    private String senhaAcesso;
    private String tipoUsuario;

    public Usuario() {
    }

    public Usuario(String nomeCompleto, String enderecoEmail, String numeroMatricula, String tipoUsuario) {
        this.nomeCompleto = nomeCompleto;
        this.enderecoEmail = enderecoEmail;
        this.numeroMatricula = numeroMatricula;
        this.tipoUsuario = tipoUsuario;
    }

    public long getId() {
        return identificador;
    }

    public void setId(long identificador) {
        this.identificador = identificador;
    }

    public String getNome() {
        return nomeCompleto;
    }

    public void setNome(String nomeCompleto) {
        this.nomeCompleto = nomeCompleto;
    }

    public String getEmail() {
        return enderecoEmail;
    }

    public void setEmail(String enderecoEmail) {
        this.enderecoEmail = enderecoEmail;
    }

    public String getMatricula() {
        return numeroMatricula;
    }

    public void setMatricula(String numeroMatricula) {
        this.numeroMatricula = numeroMatricula;
    }

    public String getSenha() {
        return senhaAcesso;
    }

    public void setSenha(String senhaAcesso) {
        this.senhaAcesso = senhaAcesso;
    }

    public String getTipo() {
        return tipoUsuario;
    }

    public void setTipo(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public boolean isProfessor() {
        return PROFESSOR.equals(tipoUsuario);
    }

    public boolean isAluno() {
        return ALUNO.equals(tipoUsuario);
    }

    @Override
    public String toString() {
        return isAluno() && numeroMatricula != null && !numeroMatricula.isEmpty()
                ? nomeCompleto + " (" + numeroMatricula + ")"
                : nomeCompleto;
    }
}
