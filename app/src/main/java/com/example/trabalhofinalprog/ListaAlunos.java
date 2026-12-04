package com.example.trabalhofinalprog;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.trabalhofinalprog.controller.UsuarioController;
import com.example.trabalhofinalprog.model.Usuario;
import java.util.ArrayList;

public class ListaAlunos extends AppCompatActivity {
    private UsuarioController controladorUsuario;
    private ArrayAdapter<Usuario> adaptadorAlunos;

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        setContentView(R.layout.activity_lista_alunos);
        controladorUsuario = new UsuarioController(this);
        ListView listaAlunos = findViewById(R.id.lvAlunos);
        adaptadorAlunos = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        listaAlunos.setAdapter(adaptadorAlunos);
        findViewById(R.id.btnNovoAluno).setOnClickListener(visualizacao -> {
            Intent intencao = new Intent(this, CadastroActivity.class);
            intencao.putExtra("tipoCadastro", Usuario.ALUNO);
            startActivity(intencao);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adaptadorAlunos != null) {
            adaptadorAlunos.clear();
            adaptadorAlunos.addAll(controladorUsuario.listarAlunos(null));
        }
    }
}
