package com.example.trabalhofinalprog;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.trabalhofinalprog.controller.*;
import com.example.trabalhofinalprog.model.*;

public class TelaProfessor extends AppCompatActivity {
    private long obterIdentificadorProfessor() {
        return getIntent().getLongExtra("idUsuario", -1);
    }

    private AtendimentoController controladorAtendimento;
    private TextView textoSaudacao, textoTotalAtendimentos, textoAtendimentosRealizados;

    private void abrir(Class<?> classeDestino) {
        Intent intencao = new Intent(this, classeDestino);
        intencao.putExtra("idUsuario", obterIdentificadorProfessor());
        startActivity(intencao);
    }

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        setContentView(R.layout.activity_dashboard_professor);
        controladorAtendimento = new AtendimentoController(this);
        textoSaudacao = findViewById(R.id.tvSaudacaoProfessor);
        textoTotalAtendimentos = findViewById(R.id.tvQtdHoje);
        textoAtendimentosRealizados = findViewById(R.id.tvQtdRealizados);
        Usuario usuarioProfessor = new UsuarioController(this).buscarPorId(obterIdentificadorProfessor());
        textoSaudacao.setText("Olá, " + (usuarioProfessor == null ? "professor" : usuarioProfessor.getNome()) + "!");
        findViewById(R.id.btnMenuAlunos).setOnClickListener(visualizacao -> abrir(ListaAlunos.class));
        findViewById(R.id.btnMenuAtendimentos).setOnClickListener(visualizacao -> abrir(MeusAtendimentos.class));
        findViewById(R.id.btnNovoAtendimento)
                .setOnClickListener(visualizacao -> abrir(CadastroAtendimentoActivity.class));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (controladorAtendimento != null) {
            textoTotalAtendimentos
                    .setText(String.valueOf(controladorAtendimento.contar(obterIdentificadorProfessor(), null)));
            textoAtendimentosRealizados.setText(String
                    .valueOf(controladorAtendimento.contar(obterIdentificadorProfessor(), Atendimento.REALIZADO)));
        }
    }
}
