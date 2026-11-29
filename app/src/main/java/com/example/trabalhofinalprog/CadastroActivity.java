package com.example.trabalhofinalprog;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalhofinalprog.controller.UsuarioController;
import com.example.trabalhofinalprog.model.Usuario;

public class CadastroActivity extends AppCompatActivity {
    private EditText nome, email, matricula, senha, confirmaSenha;
    private RadioGroup rg;
    private UsuarioController controller;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_cadastro_usuario);
        controller = new UsuarioController(this);
        nome = findViewById(R.id.etNome);
        email = findViewById(R.id.etEmailCadastro);
        matricula = findViewById(R.id.etMatricula);
        senha = findViewById(R.id.etSenhaCadastro);
        confirmaSenha = findViewById(R.id.etConfirmarSenha);
        rg = findViewById(R.id.rgTipoUsuario);
        email.setHint("Nome de usuário (sem @aluno/@professor)");
        findViewById(R.id.btnCadastrarUsuario).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cadastrar();
            }
        });
    }

    private void cadastrar() {
        String n = nome.getText().toString().trim();
        String login = email.getText().toString().trim();
        String m = matricula.getText().toString().trim();
        String s = senha.getText().toString();
        int selecionado = rg.getCheckedRadioButtonId();
        if (TextUtils.isEmpty(n) || TextUtils.isEmpty(login) || TextUtils.isEmpty(s) ||
                TextUtils.isEmpty(confirmaSenha.getText().toString()) || selecionado == -1) {
            aviso("Preencha todos os campos obrigatórios!");
            return;
        }
        if (!s.equals(confirmaSenha.getText().toString())) {
            aviso("As senhas não coincidem!");
            return;
        }
        boolean aluno = selecionado == R.id.rbAluno;
        if (aluno && (m.length() < 6 || !m.matches("[0-9]+"))) {
            aviso("Informe uma matrícula numérica com pelo menos 6 dígitos!");
            return;
        }
        String identificador = login.replaceAll("(?i)@(aluno|professor)$", "");
        if (!identificador.matches("[A-Za-z0-9._-]{3,30}")) {
            aviso("Use de 3 a 30 caracteres: letras, números, ponto, hífen ou underline.");
            return;
        }
        identificador += aluno ? "@aluno" : "@professor";
        long r = controller.cadastrar(n, identificador, aluno ? m : null, s,
                aluno ? Usuario.ALUNO : Usuario.PROFESSOR);
        if (r == UsuarioController.EMAIL_DUPLICADO) aviso("Este usuário já está cadastrado!");
        else if (r == UsuarioController.MATRICULA_DUPLICADA)
            aviso("Esta matrícula já está cadastrada!");
        else if (r < 0) aviso("Não foi possível cadastrar o usuário.");
        else {
            aviso("Usuário cadastrado com sucesso!");
            finish();
        }
    }

    private void aviso(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
