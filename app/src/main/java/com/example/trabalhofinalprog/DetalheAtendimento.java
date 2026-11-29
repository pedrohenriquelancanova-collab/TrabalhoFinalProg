package com.example.trabalhofinalprog;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalhofinalprog.controller.AtendimentoController;
import com.example.trabalhofinalprog.controller.UsuarioController;
import com.example.trabalhofinalprog.model.Atendimento;
import com.example.trabalhofinalprog.model.Usuario;

import java.text.SimpleDateFormat;
import java.util.*;

public class DetalheAtendimento extends AppCompatActivity {
    private AtendimentoController controller;
    private Atendimento atendimento;
    private TextView professor, disciplina, data, horario, modalidade, status, descricao;
    private Button alterar, cancelar, registrar;
    private long idUsuario;
    private boolean professorLogado;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_detalhe_atendimento);
        controller = new AtendimentoController(this);
        idUsuario = getIntent().getLongExtra("idUsuario", -1);
        Usuario u = new UsuarioController(this).buscarPorId(idUsuario);
        professorLogado = u != null && u.isProfessor();
        professor = findViewById(R.id.tvDetalheProfessor);
        disciplina = findViewById(R.id.tvDetalheDisciplina);
        data = findViewById(R.id.tvDetalheData);
        horario = findViewById(R.id.tvDetalheHorario);
        modalidade = findViewById(R.id.tvDetalheModalidade);
        status = findViewById(R.id.tvDetalheStatus);
        descricao = findViewById(R.id.tvDetalheDescricao);
        alterar = findViewById(R.id.btnAlterarAtendimento);
        cancelar = findViewById(R.id.btnCancelarAtendimento);
        registrar = findViewById(R.id.btnRegistrarResultado);
        carregar();
        alterar.setOnClickListener(v -> pedirAlteracao());
        cancelar.setOnClickListener(v -> cancelar());
        registrar.setOnClickListener(v -> {
            android.content.Intent i = new android.content.Intent(this, RegistroAtendimento.class);
            i.putExtra("idAtendimento", atendimento.getId());
            i.putExtra("idUsuario", idUsuario);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (controller != null)
            carregar();
    }

    private void carregar() {
        long id = getIntent().getLongExtra("idAtendimento", -1);
        atendimento = controller.buscarPorId(id);
        if (atendimento == null) {
            Toast.makeText(this, "Atendimento não encontrado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        professor.setText(atendimento.getNomeProfessor());
        disciplina.setText(atendimento.getNomeDisciplina());
        data.setText(atendimento.getData());
        horario.setText(atendimento.getHoraInicio() + " às " + atendimento.getHoraFim());
        modalidade.setText(atendimento.getModalidade());
        status.setText(atendimento.getStatus());
        descricao.setText(atendimento.getDescricao());
        boolean agendado = Atendimento.AGENDADO.equals(atendimento.getStatus());
        boolean alteracaoPendente = Atendimento.ALTERACAO_SOLICITADA.equals(atendimento.getStatus());
        boolean cancelamentoPendente = Atendimento.CANCELAMENTO_SOLICITADO.equals(atendimento.getStatus());
        alterar.setVisibility((!professorLogado && agendado) || (professorLogado && alteracaoPendente) ? android.view.View.VISIBLE : android.view.View.GONE);
        cancelar.setVisibility((!professorLogado && agendado) || (professorLogado && (agendado || cancelamentoPendente)) ? android.view.View.VISIBLE : android.view.View.GONE);
        registrar.setVisibility(professorLogado && agendado ? android.view.View.VISIBLE : android.view.View.GONE);
        if (professorLogado && cancelamentoPendente) cancelar.setText("Aprovar cancelamento");
        else if (professorLogado) cancelar.setText("Cancelar atendimento");
        else cancelar.setText("Solicitar cancelamento");
        if (professorLogado && alteracaoPendente) alterar.setText("Definir novo horário");
        else alterar.setText("Solicitar alteração");
    }

    private void pedirAlteracao() {
        if (professorLogado && Atendimento.ALTERACAO_SOLICITADA.equals(atendimento.getStatus())) {
            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(32, 16, 32, 8);
            EditText novaData = new EditText(this);
            novaData.setHint("Nova data (AAAA-MM-DD)");
            novaData.setText(atendimento.getData());
            EditText inicio = new EditText(this);
            inicio.setHint("Hora inicial (HH:mm)");
            inicio.setText(atendimento.getHoraInicio());
            EditText fim = new EditText(this);
            fim.setHint("Hora final (HH:mm)");
            fim.setText(atendimento.getHoraFim());
            layout.addView(novaData);
            layout.addView(inicio);
            layout.addView(fim);
            new AlertDialog.Builder(this).setTitle("Definir novo horário").setView(layout)
                    .setNegativeButton("Voltar", null).setPositiveButton("Salvar", (d, w) -> {
                        boolean ok = controller.reagendar(atendimento.getId(), novaData.getText().toString().trim(), inicio.getText().toString().trim(), fim.getText().toString().trim());
                        Toast.makeText(this, ok ? "Atendimento reagendado." : "Horário inválido ou ocupado.", Toast.LENGTH_SHORT).show();
                        carregar();
                    }).show();
            return;
        }
        if (controller.solicitarAlteracao(atendimento.getId()))
            Toast.makeText(this, "Solicitação de alteração enviada ao professor.", Toast.LENGTH_SHORT).show();
        else
            Toast.makeText(this, "Não foi possível solicitar alteração.", Toast.LENGTH_SHORT).show();
        carregar();
    }

    private void cancelar() {
        boolean ok;
        if (!professorLogado) ok = controller.solicitarCancelamento(atendimento.getId());
        else ok = controller.cancelar(atendimento.getId());
        Toast.makeText(this, ok ? (professorLogado ? "Atendimento cancelado." : "Solicitação de cancelamento enviada.") : "Não foi possível realizar a ação.", Toast.LENGTH_SHORT).show();
        carregar();
    }
}
