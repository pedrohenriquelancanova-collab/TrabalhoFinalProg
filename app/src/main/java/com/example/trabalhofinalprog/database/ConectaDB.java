package com.example.trabalhofinalprog.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class ConectaDB extends SQLiteOpenHelper {
    private static final String NOME_BANCO_DADOS = "atendemais.db";
    private static final int VERSAO_BANCO_DADOS = 3;
    private static ConectaDB instanciaBancoDados;

    public static synchronized ConectaDB getInstance(Context contextoAplicacao) {
        if (instanciaBancoDados == null)
            instanciaBancoDados = new ConectaDB(contextoAplicacao.getApplicationContext());
        return instanciaBancoDados;
    }

    private ConectaDB(Context contextoAplicacao) {
        super(contextoAplicacao, NOME_BANCO_DADOS, null, VERSAO_BANCO_DADOS);
    }

    @Override
    public void onConfigure(SQLiteDatabase bancoDados) {
        super.onConfigure(bancoDados);
        bancoDados.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase bancoDados) {
        criar(bancoDados);
    }

    private void criar(SQLiteDatabase bancoDados) {
        bancoDados.execSQL(
                "CREATE TABLE IF NOT EXISTS usuario(id_usuario INTEGER PRIMARY KEY AUTOINCREMENT,nome TEXT NOT NULL,email TEXT NOT NULL UNIQUE,matricula TEXT UNIQUE,senha TEXT NOT NULL,tipo TEXT NOT NULL CHECK(tipo IN ('ALUNO','PROFESSOR')))");
        bancoDados.execSQL(
                "CREATE TABLE IF NOT EXISTS atendimento(id_atendimento INTEGER PRIMARY KEY AUTOINCREMENT,id_professor INTEGER NOT NULL,id_aluno INTEGER NOT NULL,disciplina TEXT NOT NULL,data TEXT NOT NULL,hora_inicio TEXT NOT NULL,hora_fim TEXT NOT NULL,modalidade TEXT NOT NULL,descricao TEXT,status TEXT NOT NULL DEFAULT 'AGENDADO',conteudo_tratado TEXT,observacoes TEXT,presente INTEGER NOT NULL DEFAULT 0,FOREIGN KEY(id_professor) REFERENCES usuario(id_usuario) ON DELETE CASCADE,FOREIGN KEY(id_aluno) REFERENCES usuario(id_usuario) ON DELETE CASCADE)");
        bancoDados
                .execSQL("CREATE INDEX IF NOT EXISTS idx_atendimento_professor_data ON atendimento(id_professor,data)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase bancoDados, int versaoAntiga, int novaVersao) {
        if (versaoAntiga < 3) {
            bancoDados.beginTransaction();
            try {
                bancoDados.execSQL(
                        "CREATE TABLE atendimento_novo(id_atendimento INTEGER PRIMARY KEY AUTOINCREMENT,id_professor INTEGER NOT NULL,id_aluno INTEGER NOT NULL,disciplina TEXT NOT NULL,data TEXT NOT NULL,hora_inicio TEXT NOT NULL,hora_fim TEXT NOT NULL,modalidade TEXT NOT NULL,descricao TEXT,status TEXT NOT NULL DEFAULT 'AGENDADO',conteudo_tratado TEXT,observacoes TEXT,presente INTEGER NOT NULL DEFAULT 0,FOREIGN KEY(id_professor) REFERENCES usuario(id_usuario) ON DELETE CASCADE,FOREIGN KEY(id_aluno) REFERENCES usuario(id_usuario) ON DELETE CASCADE)");
                try {
                    bancoDados.execSQL(
                            "INSERT INTO atendimento_novo SELECT a.id_atendimento,a.id_professor,a.id_aluno,COALESCE(d.nome,'Não informada'),a.data,a.hora_inicio,COALESCE(a.hora_fim,a.hora_inicio),COALESCE(a.modalidade,'PRESENCIAL'),a.descricao,a.status,a.conteudo_tratado,a.observacoes,COALESCE(a.presente,0) FROM atendimento a LEFT JOIN disciplina d ON d.id_disciplina=a.id_disciplina WHERE a.id_aluno IS NOT NULL");
                } catch (Exception erroMigracao) {
                }
                bancoDados.execSQL("DROP TABLE atendimento");
                bancoDados.execSQL("ALTER TABLE atendimento_novo RENAME TO atendimento");
                bancoDados.execSQL("DROP TABLE IF EXISTS solicitacao");
                bancoDados.execSQL("DROP TABLE IF EXISTS disponibilidade");
                bancoDados.execSQL("DROP TABLE IF EXISTS disciplina");
                bancoDados.execSQL(
                        "CREATE INDEX IF NOT EXISTS idx_atendimento_professor_data ON atendimento(id_professor,data)");
                bancoDados.setTransactionSuccessful();
            } finally {
                bancoDados.endTransaction();
            }
        }
    }
}
