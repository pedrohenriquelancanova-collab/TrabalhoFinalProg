package com.example.trabalhofinalprog;

import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalhofinalprog.controller.AtendimentoController;
import com.example.trabalhofinalprog.model.Atendimento;

import java.util.Arrays;

public class RegistroAtendimento extends AppCompatActivity {
    private Spinner situacao;
    private EditText conteudo, observacoes;
    private CheckBox presente;
    private AtendimentoController controller;
    private Atendimento atendimento;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_registro_atendimento);
        controller = new AtendimentoController(this);
        situacao = findViewById(R.id.spSituacaoAtendimento);
        conteudo = findViewById(R.id.etConteudoTratado);
        observacoes = findViewById(R.id.etObservacoesAtendimento);
        ArrayAdapter<String> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, Arrays.asList("REALIZADO", "FALTA"));
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        situacao.setAdapter(a);
        long id = getIntent().getLongExtra("idAtendimento", -1);
        atendimento = controller.buscarPorId(id);
        if (atendimento == null) {
            Toast.makeText(this, "Atendimento não encontrado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        conteudo.setText(atendimento.getConteudoTratado());
        observacoes.setText(atendimento.getObservacoes());
        int checkId = getResources().getIdentifier("cbPresente", "id", getPackageName());
        if (checkId != 0) {
            presente = findViewById(checkId);
            presente.setChecked(atendimento.isPresente());
        }
        findViewById(R.id.btnSalvarRegistro).setOnClickListener(v -> salvar());
    }

    private void salvar() {
        String estado = situacao.getSelectedItem().toString();
        boolean compareceu = presente == null || presente.isChecked();
        if (!controller.registrarResultado(atendimento.getId(), estado, conteudo.getText().toString().trim(),
                observacoes.getText().toString().trim(), compareceu)) {
            Toast.makeText(this, "Não foi possível salvar o registro.", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "Atendimento registrado!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
