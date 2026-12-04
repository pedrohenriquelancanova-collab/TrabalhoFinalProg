package com.example.trabalhofinalprog;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.trabalhofinalprog.controller.AtendimentoController;
import com.example.trabalhofinalprog.model.Atendimento;
import java.util.*;

public class RegistroAtendimento extends AppCompatActivity {
    private long identificadorProfessor;
    private Atendimento atendimentoSelecionado;
    private AtendimentoController controladorAtendimento;
    private Spinner campoSituacao;
    private EditText campoConteudo, campoObservacoes;
    private CheckBox campoPresenca;

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        setContentView(R.layout.activity_registro_atendimento);
        identificadorProfessor = getIntent().getLongExtra("idUsuario", -1);
        controladorAtendimento = new AtendimentoController(this);
        long identificadorAtendimentoSelecionado = getIntent().getLongExtra("idAtendimento", -1);
        atendimentoSelecionado = controladorAtendimento.buscarPorId(identificadorAtendimentoSelecionado,
                identificadorProfessor);
        if (atendimentoSelecionado == null) {
            finish();
            return;
        }
        campoSituacao = findViewById(R.id.spSituacaoAtendimento);
        campoConteudo = findViewById(R.id.etConteudoTratado);
        campoObservacoes = findViewById(R.id.etObservacoesAtendimento);
        campoPresenca = findViewById(R.id.cbPresente);
        ArrayAdapter<String> adaptadorSituacoes = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                Arrays.asList("REALIZADO", "FALTA"));
        adaptadorSituacoes.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        campoSituacao.setAdapter(adaptadorSituacoes);
        campoConteudo.setText(atendimentoSelecionado.getConteudoTratado());
        campoObservacoes.setText(atendimentoSelecionado.getObservacoes());
        campoPresenca.setChecked(atendimentoSelecionado.isPresente());
        findViewById(R.id.btnSalvarRegistro).setOnClickListener(visualizacao -> salvar());
    }

    private void salvar() {
        String statusSelecionado = campoSituacao.getSelectedItem().toString();
        boolean registroSalvo = controladorAtendimento.registrarResultado(atendimentoSelecionado.getId(),
                identificadorProfessor, statusSelecionado, campoConteudo.getText().toString().trim(),
                campoObservacoes.getText().toString().trim(), campoPresenca.isChecked());
        if (registroSalvo) {
            Toast.makeText(this, "Registro salvo.", Toast.LENGTH_SHORT).show();
            finish();
        } else
            Toast.makeText(this, "Não foi possível salvar.", Toast.LENGTH_SHORT).show();
    }
}
