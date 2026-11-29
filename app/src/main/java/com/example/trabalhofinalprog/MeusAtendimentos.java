package com.example.trabalhofinalprog;

import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.View;
import android.widget.AdapterView;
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

import com.example.trabalhofinalprog.model.Disciplina;

import com.example.trabalhofinalprog.model.Atendimento;
import com.example.trabalhofinalprog.controller.AtendimentoController;


public class MeusAtendimentos extends AppCompatActivity {
    private String tipoUsuario() {
        Usuario u = new UsuarioController(this).buscarPorId(getIntent().getLongExtra("idUsuario", -1));
        return u == null ? "" : u.getTipo();
    }

    private AtendimentoController atendimentoController;
    private Atendimento atendimento;
    private Spinner filtro;
    private ListView listar;
    private ArrayAdapter<Atendimento> adapterListar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meus_atendimentos);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.MeusAtendimentos), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        atendimentoController = new AtendimentoController(this);

        filtro = findViewById(R.id.spFiltroAtendimentos);
        listar = findViewById(R.id.lvAtendimentos);

        adapterListar = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<Atendimento>());
        listar.setAdapter(adapterListar);
        ArrayAdapter<String> filtros = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{"Todos", "AGENDADO", "REALIZADO", "FALTA", "CANCELADO", "ALTERACAO_SOLICITADA", "CANCELAMENTO_SOLICITADO"});
        filtros.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        filtro.setAdapter(filtros);
        filtro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                carregarLista();
            }

            @Override
            public void onNothingSelected(AdapterView<?> p) {
            }
        });

        listar.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                Atendimento atendimentoSelecionado = adapterListar.getItem(position);

                Intent intent = new Intent(MeusAtendimentos.this, DetalheAtendimento.class);

                intent.putExtra("idAtendimento", atendimentoSelecionado.getId());
                intent.putExtra("idUsuario", getIntent().getLongExtra("idUsuario", -1));
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarLista();
    }

    private void carregarLista() {
        long id = getIntent().getLongExtra("idUsuario", -1);
        String status = filtro.getSelectedItemPosition() == 0 ? null : filtro.getSelectedItem().toString();
        List<Atendimento> lista = Usuario.ALUNO.equals(tipoUsuario())
                ? atendimentoController.listarPorAluno(id, status)
                : atendimentoController.listarPorProfessor(id, status);
        adapterListar.clear();
        adapterListar.addAll(lista);
    }
}
