package com.example.trabalhofinalprog;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalhofinalprog.model.Usuario;
import com.example.trabalhofinalprog.controller.UsuarioController;

import java.util.List;
import java.util.ArrayList;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.trabalhofinalprog.controller.SolicitacaoController;
import com.example.trabalhofinalprog.model.Disponibilidade;
import com.example.trabalhofinalprog.model.Solicitacao;


public class Solicitacoes extends AppCompatActivity {
    private String tipoUsuario() {
        Usuario u = new UsuarioController(this).buscarPorId(getIntent().getLongExtra("idUsuario", -1));
        return u == null ? "" : u.getTipo();
    }

    private SolicitacaoController solicitacaoController;
    private Spinner spFiltroSolicitacoes;
    private ListView lvListarSolicitacoes;
    private ArrayAdapter<Solicitacao> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_solicitacoes);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.solicitacoes), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        solicitacaoController = new SolicitacaoController(this);
        spFiltroSolicitacoes = findViewById(R.id.spFiltroSolicitacoes);
        lvListarSolicitacoes = findViewById(R.id.lvSolicitacoes);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<Solicitacao>());
        lvListarSolicitacoes.setAdapter(adapter);
        ArrayAdapter<String> filtros = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{"Todos", "PENDENTE", "APROVADA", "RECUSADA", "CANCELADA"});
        filtros.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFiltroSolicitacoes.setAdapter(filtros);
        spFiltroSolicitacoes.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> p, android.view.View v, int pos, long id) {
                carregarLista();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> p) {
            }
        });

        lvListarSolicitacoes.setOnItemClickListener((parent, view, position, idItem) -> {

            Solicitacao solicitacaoSelecionada =
                    (Solicitacao) parent.getItemAtPosition(position);

            Intent intent = new Intent(Solicitacoes.this, ItemSolicitacao.class);

            intent.putExtra("idSolicitacao", solicitacaoSelecionada.getId());
            intent.putExtra("idUsuario", getIntent().getLongExtra("idUsuario", -1));
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarLista();
    }

    private void carregarLista() {
        long id = getIntent().getLongExtra("idUsuario", -1);
        String status = spFiltroSolicitacoes.getSelectedItemPosition() == 0 ? null : spFiltroSolicitacoes.getSelectedItem().toString();
        List<Solicitacao> lista = Usuario.ALUNO.equals(tipoUsuario())
                ? solicitacaoController.listarPorAluno(id, status)
                : solicitacaoController.listarPorProfessor(id, status);
        adapter.clear();
        adapter.addAll(lista);
    }
}
