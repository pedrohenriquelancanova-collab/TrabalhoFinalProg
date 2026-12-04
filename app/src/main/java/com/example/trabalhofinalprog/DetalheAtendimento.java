package com.example.trabalhofinalprog;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.trabalhofinalprog.controller.AtendimentoController;
import com.example.trabalhofinalprog.model.Atendimento;

public class DetalheAtendimento extends AppCompatActivity {
    private long identificadorProfessor, identificadorAtendimento;
    private AtendimentoController controladorAtendimento;
    private Atendimento atendimentoSelecionado;

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        setContentView(R.layout.activity_detalhe_atendimento);
        identificadorProfessor = getIntent().getLongExtra("idUsuario", -1);
        identificadorAtendimento = getIntent().getLongExtra("idAtendimento", -1);
        controladorAtendimento = new AtendimentoController(this);
        findViewById(R.id.btnAlterarAtendimento).setOnClickListener(visualizacao -> {
            Intent intencao = new Intent(this, CadastroAtendimentoActivity.class);
            intencao.putExtra("idUsuario", identificadorProfessor);
            intencao.putExtra("idAtendimento", identificadorAtendimento);
            startActivity(intencao);
        });
        findViewById(R.id.btnCancelarAtendimento).setOnClickListener(visualizacao -> {
            if (controladorAtendimento.excluir(identificadorAtendimento, identificadorProfessor)) {
                Toast.makeText(this, "Atendimento excluído.", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
        findViewById(R.id.btnRegistrarResultado).setOnClickListener(visualizacao -> {
            Intent intencao = new Intent(this, RegistroAtendimento.class);
            intencao.putExtra("idUsuario", identificadorProfessor);
            intencao.putExtra("idAtendimento", identificadorAtendimento);
            startActivity(intencao);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregar();
    }

    private void carregar() {
        atendimentoSelecionado = controladorAtendimento.buscarPorId(identificadorAtendimento, identificadorProfessor);
        if (atendimentoSelecionado == null) {
            finish();
            return;
        }
        ((TextView) findViewById(R.id.tvDetalheProfessor)).setText("Aluno: " + atendimentoSelecionado.getNomeAluno());
        ((TextView) findViewById(R.id.tvDetalheDisciplina))
                .setText("Disciplina: " + atendimentoSelecionado.getDisciplina());
        ((TextView) findViewById(R.id.tvDetalheData)).setText("Data: " + atendimentoSelecionado.getData());
        ((TextView) findViewById(R.id.tvDetalheHorario)).setText(
                "Horário: " + atendimentoSelecionado.getHoraInicio() + " às " + atendimentoSelecionado.getHoraFim());
        ((TextView) findViewById(R.id.tvDetalheModalidade))
                .setText("Modalidade: " + atendimentoSelecionado.getModalidade());
        ((TextView) findViewById(R.id.tvDetalheStatus)).setText("Situação: " + atendimentoSelecionado.getStatus());
        ((TextView) findViewById(R.id.tvDetalheDescricao)).setText(atendimentoSelecionado.getDescricao());
        boolean atendimentoFinalizado = Atendimento.REALIZADO.equals(atendimentoSelecionado.getStatus())
                || Atendimento.FALTA.equals(atendimentoSelecionado.getStatus())
                || Atendimento.CANCELADO.equals(atendimentoSelecionado.getStatus());
        findViewById(R.id.btnAlterarAtendimento)
                .setVisibility(atendimentoFinalizado ? android.view.View.GONE : android.view.View.VISIBLE);
        findViewById(R.id.btnCancelarAtendimento)
                .setVisibility(atendimentoFinalizado ? android.view.View.GONE : android.view.View.VISIBLE);
        findViewById(R.id.btnRegistrarResultado)
                .setVisibility(atendimentoFinalizado ? android.view.View.GONE : android.view.View.VISIBLE);
    }
}
