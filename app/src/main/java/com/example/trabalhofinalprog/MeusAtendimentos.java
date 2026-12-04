package com.example.trabalhofinalprog;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.trabalhofinalprog.controller.AtendimentoController;
import com.example.trabalhofinalprog.model.Atendimento;
import java.util.*;

public class MeusAtendimentos extends AppCompatActivity {
    private long identificadorProfessor;
    private AtendimentoController controladorAtendimento;
    private Spinner filtroAtendimentos;
    private ArrayAdapter<Atendimento> adaptadorAtendimentos;

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        setContentView(R.layout.activity_meus_atendimentos);
        identificadorProfessor = getIntent().getLongExtra("idUsuario", -1);
        controladorAtendimento = new AtendimentoController(this);
        filtroAtendimentos = findViewById(R.id.spFiltroAtendimentos);
        ArrayAdapter<String> adaptadorFiltros = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                Arrays.asList("Todos", "AGENDADO", "REALIZADO", "FALTA", "CANCELADO"));
        adaptadorFiltros.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        filtroAtendimentos.setAdapter(adaptadorFiltros);
        ListView listaAtendimentos = findViewById(R.id.lvAtendimentos);
        adaptadorAtendimentos = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        listaAtendimentos.setAdapter(adaptadorAtendimentos);
        filtroAtendimentos.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> adaptadorPai, android.view.View visualizacao,
                    int posicaoSelecionada, long identificadorItem) {
                carregar();
            }

            public void onNothingSelected(AdapterView<?> adaptadorPai) {
            }
        });
        listaAtendimentos
                .setOnItemClickListener((adaptadorPai, visualizacao, posicaoSelecionada, identificadorItem) -> {
                    Atendimento atendimentoSelecionado = adaptadorAtendimentos.getItem(posicaoSelecionada);
                    Intent intencao = new Intent(this, DetalheAtendimento.class);
                    intencao.putExtra("idUsuario", identificadorProfessor);
                    intencao.putExtra("idAtendimento", atendimentoSelecionado.getId());
                    startActivity(intencao);
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregar();
    }

    private void carregar() {
        if (adaptadorAtendimentos == null)
            return;
        String statusSelecionado = filtroAtendimentos.getSelectedItemPosition() == 0 ? null
                : filtroAtendimentos.getSelectedItem().toString();
        adaptadorAtendimentos.clear();
        adaptadorAtendimentos.addAll(controladorAtendimento.listar(identificadorProfessor, statusSelecionado));
    }
}
