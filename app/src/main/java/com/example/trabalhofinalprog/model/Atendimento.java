package com.example.trabalhofinalprog.model;

public class Atendimento {
    public static final String AGENDADO = "AGENDADO", REALIZADO = "REALIZADO", FALTA = "FALTA", CANCELADO = "CANCELADO";
    private long identificador, identificadorProfessor, identificadorAluno;
    private String nomeAluno, nomeDisciplina, dataAtendimento, horarioInicio, horarioFim, modalidadeAtendimento,
            descricaoAtendimento, statusAtendimento, conteudoTratado, observacoesAtendimento;
    private boolean alunoPresente;

    public long getId() {
        return identificador;
    }

    public void setId(long valor) {
        identificador = valor;
    }

    public long getIdProfessor() {
        return identificadorProfessor;
    }

    public void setIdProfessor(long valor) {
        identificadorProfessor = valor;
    }

    public long getIdAluno() {
        return identificadorAluno;
    }

    public void setIdAluno(long valor) {
        identificadorAluno = valor;
    }

    public String getNomeAluno() {
        return nomeAluno;
    }

    public void setNomeAluno(String valor) {
        nomeAluno = valor;
    }

    public String getDisciplina() {
        return nomeDisciplina;
    }

    public void setDisciplina(String valor) {
        nomeDisciplina = valor;
    }

    public String getNomeDisciplina() {
        return nomeDisciplina;
    }

    public void setNomeDisciplina(String valor) {
        nomeDisciplina = valor;
    }

    public String getData() {
        return dataAtendimento;
    }

    public void setData(String valor) {
        dataAtendimento = valor;
    }

    public String getHoraInicio() {
        return horarioInicio;
    }

    public void setHoraInicio(String valor) {
        horarioInicio = valor;
    }

    public String getHoraFim() {
        return horarioFim;
    }

    public void setHoraFim(String valor) {
        horarioFim = valor;
    }

    public String getModalidade() {
        return modalidadeAtendimento;
    }

    public void setModalidade(String valor) {
        modalidadeAtendimento = valor;
    }

    public String getDescricao() {
        return descricaoAtendimento;
    }

    public void setDescricao(String valor) {
        descricaoAtendimento = valor;
    }

    public String getStatus() {
        return statusAtendimento;
    }

    public void setStatus(String valor) {
        statusAtendimento = valor;
    }

    public String getConteudoTratado() {
        return conteudoTratado;
    }

    public void setConteudoTratado(String valor) {
        conteudoTratado = valor;
    }

    public String getObservacoes() {
        return observacoesAtendimento;
    }

    public void setObservacoes(String valor) {
        observacoesAtendimento = valor;
    }

    public boolean isPresente() {
        return alunoPresente;
    }

    public void setPresente(boolean valor) {
        alunoPresente = valor;
    }

    @Override
    public String toString() {
        return nomeAluno + " - " + nomeDisciplina + "\n" + dataAtendimento + " | " + horarioInicio + " às " + horarioFim
                + "\n" + statusAtendimento;
    }
}
