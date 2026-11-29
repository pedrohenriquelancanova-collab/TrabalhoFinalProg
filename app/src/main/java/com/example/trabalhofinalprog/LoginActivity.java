package com.example.trabalhofinalprog;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalhofinalprog.controller.UsuarioController;
import com.example.trabalhofinalprog.model.Usuario;

public class LoginActivity extends AppCompatActivity {
    private EditText textoEmail, textoSenha;
    private UsuarioController controller;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_login);
        controller = new UsuarioController(this);
        textoEmail = findViewById(R.id.etEmail);
        textoSenha = findViewById(R.id.etSenha);
        Button entrar = findViewById(R.id.btnEntrar);
        Button cadastro = findViewById(R.id.btCadastro);
        cadastro.setOnClickListener(v -> startActivity(new Intent(this, CadastroActivity.class)));
        entrar.setOnClickListener(v -> realizarLogin());
        textoEmail.setHint("Usuário@aluno ou Usuário@professor");
    }

    private void realizarLogin() {
        String identificador = textoEmail.getText().toString().trim();
        String senha = textoSenha.getText().toString();
        if (TextUtils.isEmpty(identificador) || TextUtils.isEmpty(senha)) {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
            return;
        }
        Usuario u = controller.autenticar(identificador, senha);
        if (u == null) {
            Toast.makeText(this, "Usuário, perfil ou senha inválidos!", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent i = new Intent(this, u.isProfessor() ? TelaProfessor.class : TelaAluno.class);
        i.putExtra("idUsuario", u.getId());
        i.putExtra("nomeUsuario", u.getNome());
        i.putExtra("tipoUsuario", u.getTipo());
        startActivity(i);
        finish();
    }
}
