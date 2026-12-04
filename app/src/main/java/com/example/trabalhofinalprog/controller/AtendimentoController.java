package com.example.trabalhofinalprog.controller;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.example.trabalhofinalprog.database.ConectaDB;
import com.example.trabalhofinalprog.model.Atendimento;

import java.util.ArrayList;
import java.util.List;

public class AtendimentoController {
    private final ConectaDB bancoDeDados;

    public AtendimentoController(Context contextoAplicacao) {
        bancoDeDados = ConectaDB.getInstance(contextoAplicacao);
    }

    public long salvar(Atendimento atendimento) {
        ContentValues valoresRegistro = criarValores(atendimento);
        if (atendimento.getId() > 0) {
            int quantidadeAtualizada = bancoDeDados.getWritableDatabase().update(
                    "atendimento", valoresRegistro, "id_atendimento=? AND id_professor=?",
                    new String[]{String.valueOf(atendimento.getId()), String.valueOf(atendimento.getIdProfessor())});
            return quantidadeAtualizada > 0 ? atendimento.getId() : -1;
        }
        return bancoDeDados.getWritableDatabase().insert("atendimento", null, valoresRegistro);
    }

    public boolean excluir(long identificadorAtendimento, long identificadorProfessor) {
        return bancoDeDados.getWritableDatabase().delete("atendimento",
                "id_atendimento=? AND id_professor=?",
                new String[]{String.valueOf(identificadorAtendimento), String.valueOf(identificadorProfessor)}) > 0;
    }

    public Atendimento buscarPorId(long identificadorAtendimento, long identificadorProfessor) {
        List<Atendimento> atendimentos = consultar(
                "WHERE a.id_atendimento=? AND a.id_professor=?",
                new String[]{String.valueOf(identificadorAtendimento), String.valueOf(identificadorProfessor)});
        return atendimentos.isEmpty() ? null : atendimentos.get(0);
    }

    public List<Atendimento> listar(long identificadorProfessor, String statusAtendimento) {
        String sql = "WHERE a.id_professor=?";
        List<String> parametrosConsulta = new ArrayList<>();
        parametrosConsulta.add(String.valueOf(identificadorProfessor));
        if (statusAtendimento != null && !statusAtendimento.isEmpty()) {
            sql += " AND a.status=?";
            parametrosConsulta.add(statusAtendimento);
        }
        return consultar(sql + " ORDER BY a.data,a.hora_inicio", parametrosConsulta.toArray(new String[0]));
    }

    public int contar(long identificadorProfessor, String statusAtendimento) {
        String sql = "SELECT COUNT(*) FROM atendimento WHERE id_professor=?";
        List<String> parametrosConsulta = new ArrayList<>();
        parametrosConsulta.add(String.valueOf(identificadorProfessor));
        if (statusAtendimento != null) {
            sql += " AND status=?";
            parametrosConsulta.add(statusAtendimento);
        }
        try (Cursor cursorResultado = bancoDeDados.getReadableDatabase().rawQuery(
                sql, parametrosConsulta.toArray(new String[0]))) {
            return cursorResultado.moveToFirst() ? cursorResultado.getInt(0) : 0;
        }
    }

    public boolean registrarResultado(long identificadorAtendimento, long identificadorProfessor,
                                      String statusAtendimento, String conteudoTratado, String observacoesAtendimento, boolean alunoPresente) {
        ContentValues valoresRegistro = new ContentValues();
        valoresRegistro.put("status", statusAtendimento);
        valoresRegistro.put("conteudo_tratado", conteudoTratado);
        valoresRegistro.put("observacoes", observacoesAtendimento);
        valoresRegistro.put("presente", alunoPresente ? 1 : 0);
        return bancoDeDados.getWritableDatabase().update("atendimento", valoresRegistro,
                "id_atendimento=? AND id_professor=?",
                new String[]{String.valueOf(identificadorAtendimento), String.valueOf(identificadorProfessor)}) > 0;
    }

    private ContentValues criarValores(Atendimento atendimento) {
        ContentValues valoresRegistro = new ContentValues();
        valoresRegistro.put("id_professor", atendimento.getIdProfessor());
        valoresRegistro.put("id_aluno", atendimento.getIdAluno());
        valoresRegistro.put("disciplina", atendimento.getDisciplina());
        valoresRegistro.put("data", atendimento.getData());
        valoresRegistro.put("hora_inicio", atendimento.getHoraInicio());
        valoresRegistro.put("hora_fim", atendimento.getHoraFim());
        valoresRegistro.put("modalidade", atendimento.getModalidade());
        valoresRegistro.put("descricao", atendimento.getDescricao());
        valoresRegistro.put("status", atendimento.getStatus() == null ? Atendimento.AGENDADO : atendimento.getStatus());
        valoresRegistro.put("conteudo_tratado", atendimento.getConteudoTratado());
        valoresRegistro.put("observacoes", atendimento.getObservacoes());
        valoresRegistro.put("presente", atendimento.isPresente() ? 1 : 0);
        return valoresRegistro;
    }

    private List<Atendimento> consultar(String condicaoSql, String[] parametrosConsulta) {
        List<Atendimento> atendimentos = new ArrayList<>();
        String sql = "SELECT a.id_atendimento,a.id_professor,a.id_aluno,u.nome,a.disciplina,"
                + "a.data,a.hora_inicio,a.hora_fim,a.modalidade,a.descricao,a.status,"
                + "a.conteudo_tratado,a.observacoes,a.presente FROM atendimento a "
                + "JOIN usuario u ON u.id_usuario=a.id_aluno " + condicaoSql;

        try (Cursor cursorResultado = bancoDeDados.getReadableDatabase().rawQuery(sql, parametrosConsulta)) {
            while (cursorResultado.moveToNext()) {
                Atendimento atendimento = new Atendimento();
                atendimento.setId(cursorResultado.getLong(0));
                atendimento.setIdProfessor(cursorResultado.getLong(1));
                atendimento.setIdAluno(cursorResultado.getLong(2));
                atendimento.setNomeAluno(cursorResultado.getString(3));
                atendimento.setDisciplina(cursorResultado.getString(4));
                atendimento.setData(cursorResultado.getString(5));
                atendimento.setHoraInicio(cursorResultado.getString(6));
                atendimento.setHoraFim(cursorResultado.getString(7));
                atendimento.setModalidade(cursorResultado.getString(8));
                atendimento.setDescricao(cursorResultado.getString(9));
                atendimento.setStatus(cursorResultado.getString(10));
                atendimento.setConteudoTratado(cursorResultado.getString(11));
                atendimento.setObservacoes(cursorResultado.getString(12));
                atendimento.setPresente(cursorResultado.getInt(13) == 1);
                atendimentos.add(atendimento);
            }
        }
        return atendimentos;
    }
}
