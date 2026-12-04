package com.example.trabalhofinalprog.controller;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.example.trabalhofinalprog.database.ConectaDB;
import com.example.trabalhofinalprog.model.Usuario;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class UsuarioController {
    public static final long DUPLICADO = -2;
    private final ConectaDB bancoDeDados;

    public UsuarioController(Context contextoAplicacao) {
        bancoDeDados = ConectaDB.getInstance(contextoAplicacao);
    }

    public long cadastrar(String nomeCompleto, String emailUsuario, String numeroMatricula, String senhaAcesso,
            String tipoUsuario) {
        ContentValues valoresRegistro = new ContentValues();
        valoresRegistro.put("nome", nomeCompleto.trim());
        valoresRegistro.put("email", emailUsuario.trim().toLowerCase(Locale.ROOT));
        valoresRegistro.put("matricula",
                numeroMatricula == null || numeroMatricula.trim().isEmpty() ? null : numeroMatricula.trim());
        valoresRegistro.put("senha", senhaAcesso);
        valoresRegistro.put("tipo", tipoUsuario);

        try {
            return bancoDeDados.getWritableDatabase().insertOrThrow("usuario", null, valoresRegistro);
        } catch (Exception erroBancoDados) {
            return DUPLICADO;
        }
    }

    public Usuario autenticar(String nomeUsuario, String senhaInformada) {
        if (nomeUsuario == null || !nomeUsuario.toLowerCase(Locale.ROOT).endsWith("@professor")) {
            return null;
        }

        String sql = "SELECT id_usuario,nome,email,matricula,tipo FROM usuario "
                + "WHERE email=? AND senha=? AND tipo='PROFESSOR'";
        String[] parametrosConsulta = { nomeUsuario.trim().toLowerCase(Locale.ROOT), senhaInformada };

        try (Cursor cursorResultado = bancoDeDados.getReadableDatabase().rawQuery(sql, parametrosConsulta)) {
            return cursorResultado.moveToFirst() ? lerUsuario(cursorResultado) : null;
        }
    }

    public Usuario buscarPorId(long identificadorUsuario) {
        String sql = "SELECT id_usuario,nome,email,matricula,tipo FROM usuario WHERE id_usuario=?";
        String[] parametrosConsulta = { String.valueOf(identificadorUsuario) };

        try (Cursor cursorResultado = bancoDeDados.getReadableDatabase().rawQuery(sql, parametrosConsulta)) {
            return cursorResultado.moveToFirst() ? lerUsuario(cursorResultado) : null;
        }
    }

    public List<Usuario> listarAlunos(String filtroNomeAluno) {
        List<Usuario> alunos = new ArrayList<>();
        List<String> parametrosConsulta = new ArrayList<>();
        String sql = "SELECT id_usuario,nome,email,matricula,tipo FROM usuario WHERE tipo='ALUNO'";

        if (filtroNomeAluno != null && !filtroNomeAluno.trim().isEmpty()) {
            sql += " AND (nome LIKE ? OR matricula LIKE ?)";
            parametrosConsulta.add("%" + filtroNomeAluno.trim() + "%");
            parametrosConsulta.add("%" + filtroNomeAluno.trim() + "%");
        }

        sql += " ORDER BY nome";
        try (Cursor cursorResultado = bancoDeDados.getReadableDatabase().rawQuery(
                sql, parametrosConsulta.toArray(new String[0]))) {
            while (cursorResultado.moveToNext()) {
                alunos.add(lerUsuario(cursorResultado));
            }
        }
        return alunos;
    }

    private Usuario lerUsuario(Cursor cursorResultado) {
        Usuario usuario = new Usuario();
        usuario.setId(cursorResultado.getLong(0));
        usuario.setNome(cursorResultado.getString(1));
        usuario.setEmail(cursorResultado.getString(2));
        usuario.setMatricula(cursorResultado.getString(3));
        usuario.setTipo(cursorResultado.getString(4));
        return usuario;
    }
}
