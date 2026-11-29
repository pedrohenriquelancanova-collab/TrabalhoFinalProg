package com.example.trabalhofinalprog.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class ConectaDB extends SQLiteOpenHelper {
    public static final String NOME_BANCO = "atendemais.db";
    public static final int VERSAO = 2;
    private static ConectaDB instancia;

    public static synchronized ConectaDB getInstance(Context c) {
        if (instancia == null) instancia = new ConectaDB(c.getApplicationContext());
        return instancia;
    }

    private ConectaDB(Context c) {
        super(c, NOME_BANCO, null, VERSAO);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE usuario (" +
                "id_usuario INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL, " +
                "email TEXT NOT NULL UNIQUE, matricula TEXT UNIQUE, senha TEXT NOT NULL, " +
                "tipo TEXT NOT NULL CHECK(tipo IN ('ALUNO','PROFESSOR')))");
        db.execSQL("CREATE TABLE disciplina (" +
                "id_disciplina INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL, " +
                "id_professor INTEGER NOT NULL, UNIQUE(nome,id_professor), " +
                "FOREIGN KEY(id_professor) REFERENCES usuario(id_usuario) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE disponibilidade (" +
                "id_disponibilidade INTEGER PRIMARY KEY AUTOINCREMENT, id_professor INTEGER NOT NULL, " +
                "dia_semana INTEGER NOT NULL CHECK(dia_semana BETWEEN 1 AND 7), " +
                "hora_inicio TEXT NOT NULL, hora_fim TEXT NOT NULL, " +
                "FOREIGN KEY(id_professor) REFERENCES usuario(id_usuario) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE solicitacao (" +
                "id_solicitacao INTEGER PRIMARY KEY AUTOINCREMENT, id_aluno INTEGER NOT NULL, " +
                "id_professor INTEGER NOT NULL, id_disciplina INTEGER, tipo_atendimento TEXT, " +
                "data_desejada TEXT NOT NULL, hora_inicio TEXT NOT NULL, hora_fim TEXT, " +
                "modalidade TEXT NOT NULL DEFAULT 'PRESENCIAL', descricao TEXT, " +
                "status TEXT NOT NULL DEFAULT 'PENDENTE', criado_em TEXT NOT NULL, " +
                "FOREIGN KEY(id_aluno) REFERENCES usuario(id_usuario) ON DELETE CASCADE, " +
                "FOREIGN KEY(id_professor) REFERENCES usuario(id_usuario) ON DELETE CASCADE, " +
                "FOREIGN KEY(id_disciplina) REFERENCES disciplina(id_disciplina) ON DELETE SET NULL)");
        db.execSQL("CREATE TABLE atendimento (" +
                "id_atendimento INTEGER PRIMARY KEY AUTOINCREMENT, id_solicitacao INTEGER UNIQUE, " +
                "id_professor INTEGER NOT NULL, id_aluno INTEGER NOT NULL, id_disciplina INTEGER, " +
                "tipo_atendimento TEXT, data TEXT NOT NULL, hora_inicio TEXT NOT NULL, hora_fim TEXT, " +
                "modalidade TEXT NOT NULL DEFAULT 'PRESENCIAL', descricao TEXT, " +
                "status TEXT NOT NULL DEFAULT 'AGENDADO', conteudo_tratado TEXT, observacoes TEXT, " +
                "presente INTEGER NOT NULL DEFAULT 0, " +
                "FOREIGN KEY(id_solicitacao) REFERENCES solicitacao(id_solicitacao) ON DELETE SET NULL, " +
                "FOREIGN KEY(id_professor) REFERENCES usuario(id_usuario) ON DELETE CASCADE, " +
                "FOREIGN KEY(id_aluno) REFERENCES usuario(id_usuario) ON DELETE CASCADE, " +
                "FOREIGN KEY(id_disciplina) REFERENCES disciplina(id_disciplina) ON DELETE SET NULL)");
        db.execSQL("CREATE INDEX idx_solicitacao_professor_status ON solicitacao(id_professor,status)");
        db.execSQL("CREATE INDEX idx_atendimento_professor_data ON atendimento(id_professor,data)");
        db.execSQL("CREATE INDEX idx_atendimento_aluno_data ON atendimento(id_aluno,data)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Migração da versão antiga: a tabela presenca é incorporada em atendimento.
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE atendimento ADD COLUMN id_aluno INTEGER");
            db.execSQL("ALTER TABLE atendimento ADD COLUMN presente INTEGER NOT NULL DEFAULT 0");
            db.execSQL("UPDATE atendimento SET id_aluno = (SELECT id_aluno FROM presenca WHERE presenca.id_atendimento = atendimento.id_atendimento)");
            db.execSQL("DROP TABLE IF EXISTS presenca");
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_atendimento_aluno_data ON atendimento(id_aluno,data)");
        }
    }
}
