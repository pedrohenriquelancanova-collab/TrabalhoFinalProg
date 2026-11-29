package com.example.trabalhofinalprog.controller;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.trabalhofinalprog.database.ConectaDB;
import com.example.trabalhofinalprog.model.Atendimento;
import com.example.trabalhofinalprog.model.Presenca;

import java.text.SimpleDateFormat;
import java.util.*;

public class AtendimentoController {
    private static final String SELECT = "SELECT t.id_atendimento,t.id_solicitacao,t.id_professor,t.id_aluno," +
            "t.id_disciplina,t.tipo_atendimento,t.data,t.hora_inicio,t.hora_fim,t.modalidade,t.descricao," +
            "t.status,t.conteudo_tratado,t.observacoes,t.presente,p.nome,d.nome " +
            "FROM atendimento t JOIN usuario p ON p.id_usuario=t.id_professor " +
            "JOIN usuario a ON a.id_usuario=t.id_aluno LEFT JOIN disciplina d ON d.id_disciplina=t.id_disciplina ";
    private final ConectaDB banco;

    public AtendimentoController(Context c) {
        banco = ConectaDB.getInstance(c);
    }

    public Atendimento buscarPorId(long id) {
        List<Atendimento> l = consultar(SELECT + "WHERE t.id_atendimento=?", new String[]{String.valueOf(id)});
        return l.isEmpty() ? null : l.get(0);
    }

    public List<Atendimento> listarPorProfessor(long id, String status) {
        return listar("t.id_professor=?", id, status);
    }

    public List<Atendimento> listarPorAluno(long id, String status) {
        return listar("t.id_aluno=?", id, status);
    }

    public List<Atendimento> proximosDoAluno(long id, int limite) {
        return consultar(SELECT + "WHERE t.id_aluno=? AND t.status='AGENDADO' AND t.data>=? " +
                "ORDER BY t.data,t.hora_inicio LIMIT ?", new String[]{String.valueOf(id), hoje(), String.valueOf(Math.max(1, limite))});
    }

    public boolean solicitarAlteracao(long id) {
        return mudarStatus(id, Atendimento.ALTERACAO_SOLICITADA, Atendimento.AGENDADO);
    }

    public boolean solicitarCancelamento(long id) {
        return mudarStatus(id, Atendimento.CANCELAMENTO_SOLICITADO, Atendimento.AGENDADO);
    }

    public boolean cancelar(long id) {
        return mudarStatus(id, Atendimento.CANCELADO, Atendimento.AGENDADO, Atendimento.ALTERACAO_SOLICITADA, Atendimento.CANCELAMENTO_SOLICITADO);
    }

    public boolean reagendar(long id, String data, String inicio, String fim) {
        if (!dataValida(data) || !DisponibilidadeController.horarioValido(inicio) ||
                (fim != null && (!DisponibilidadeController.horarioValido(fim) || fim.compareTo(inicio) <= 0)))
            return false;
        Atendimento a = buscarPorId(id);
        if (a == null || conflito(a.getIdProfessor(), data, inicio, fim, id)) return false;
        ContentValues v = new ContentValues();
        v.put("data", data);
        v.put("hora_inicio", inicio);
        v.put("hora_fim", fim);
        v.put("status", Atendimento.AGENDADO);
        return banco.getWritableDatabase().update("atendimento", v, "id_atendimento=? AND status IN ('AGENDADO','ALTERACAO_SOLICITADA','CANCELAMENTO_SOLICITADO')", new String[]{String.valueOf(id)}) > 0;
    }

    public List<Presenca> listarPresencas(long idAtendimento) {
        List<Presenca> l = new ArrayList<>();
        try (Cursor c = banco.getReadableDatabase().rawQuery("SELECT id_atendimento,id_aluno,presente,nome FROM atendimento a JOIN usuario u ON u.id_usuario=a.id_aluno WHERE id_atendimento=?", new String[]{String.valueOf(idAtendimento)})) {
            if (c.moveToFirst()) {
                Presenca p = new Presenca(c.getLong(0), c.getLong(1), c.getInt(2) == 1);
                p.setNomeAluno(c.getString(3));
                l.add(p);
            }
        }
        return l;
    }

    public boolean registrarResultado(long id, String situacao, String conteudo, String obs, List<Presenca> presencas) {
        if (!Arrays.asList(Atendimento.REALIZADO, Atendimento.FALTA, Atendimento.CANCELADO).contains(situacao))
            return false;
        ContentValues v = new ContentValues();
        v.put("status", situacao);
        v.put("conteudo_tratado", conteudo);
        v.put("observacoes", obs);
        if (presencas != null && !presencas.isEmpty())
            v.put("presente", presencas.get(0).isPresente() ? 1 : 0);
        return banco.getWritableDatabase().update("atendimento", v, "id_atendimento=?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean registrarResultado(long id, String situacao, String conteudo, String obs, boolean presente) {
        ContentValues v = new ContentValues();
        v.put("status", situacao);
        v.put("conteudo_tratado", conteudo);
        v.put("observacoes", obs);
        v.put("presente", presente ? 1 : 0);
        return banco.getWritableDatabase().update("atendimento", v, "id_atendimento=?", new String[]{String.valueOf(id)}) > 0;
    }

    public int contarHoje(long id) {
        return contar("SELECT COUNT(*) FROM atendimento WHERE id_professor=? AND data=? AND status<>'CANCELADO'", String.valueOf(id), hoje());
    }

    public int contarPorStatus(long id, String status) {
        return contar("SELECT COUNT(*) FROM atendimento WHERE id_professor=? AND status=?", String.valueOf(id), status);
    }

    private int contar(String sql, String... args) {
        try (Cursor c = banco.getReadableDatabase().rawQuery(sql, args)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    private boolean mudarStatus(long id, String novo, String... permitidos) {
        StringJoiner sj = new StringJoiner(",");
        List<String> args = new ArrayList<>();
        args.add(String.valueOf(id));
        for (String x : permitidos) {
            sj.add("?");
            args.add(x);
        }
        ContentValues v = new ContentValues();
        v.put("status", novo);
        return banco.getWritableDatabase().update("atendimento", v, "id_atendimento=? AND status IN (" + sj + ")", args.toArray(new String[0])) > 0;
    }

    private boolean conflito(long professor, String data, String inicio, String fim, long ignorar) {
        try (Cursor c = banco.getReadableDatabase().rawQuery("SELECT 1 FROM atendimento WHERE id_professor=? AND data=? AND status<>'CANCELADO' AND id_atendimento<>? AND hora_inicio<COALESCE(?,?) AND COALESCE(hora_fim,hora_inicio)>?", new String[]{String.valueOf(professor), data, String.valueOf(ignorar), fim, inicio, inicio})) {
            return c.moveToFirst();
        }
    }

    private List<Atendimento> listar(String cond, long id, String status) {
        String sql = SELECT + "WHERE " + cond;
        List<String> a = new ArrayList<>();
        a.add(String.valueOf(id));
        if (status != null && !status.isEmpty()) {
            sql += " AND t.status=?";
            a.add(status);
        }
        return consultar(sql + " ORDER BY t.data,t.hora_inicio", a.toArray(new String[0]));
    }

    private List<Atendimento> consultar(String sql, String[] args) {
        List<Atendimento> l = new ArrayList<>();
        try (Cursor c = banco.getReadableDatabase().rawQuery(sql, args)) {
            while (c.moveToNext()) {
                Atendimento a = new Atendimento();
                a.setId(c.getLong(0));
                a.setIdSolicitacao(c.isNull(1) ? 0 : c.getLong(1));
                a.setIdProfessor(c.getLong(2));
                a.setIdAluno(c.getLong(3));
                a.setIdDisciplina(c.isNull(4) ? 0 : c.getLong(4));
                a.setTipoAtendimento(c.getString(5));
                a.setData(c.getString(6));
                a.setHoraInicio(c.getString(7));
                a.setHoraFim(c.getString(8));
                a.setModalidade(c.getString(9));
                a.setDescricao(c.getString(10));
                a.setStatus(c.getString(11));
                a.setConteudoTratado(c.getString(12));
                a.setObservacoes(c.getString(13));
                a.setPresente(c.getInt(14) == 1);
                a.setNomeProfessor(c.getString(15));
                a.setNomeDisciplina(c.getString(16));
                l.add(a);
            }
        }
        return l;
    }

    private static String hoje() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private boolean dataValida(String d) {
        return d != null && d.matches("\\d{4}-\\d{2}-\\d{2}");
    }
}
