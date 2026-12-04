package com.example.trabalhofinalprog;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalhofinalprog.controller.UsuarioController;
import com.example.trabalhofinalprog.model.Usuario;

public class CadastroActivity extends AppCompatActivity {
    private EditText campoNomeCompleto;
    private EditText campoNomeUsuario;
    private EditText campoNumeroMatricula;
    private EditText campoSenhaAcesso;
    private EditText campoConfirmacaoSenhaAcesso;
    private String tipoUsuarioCadastro;
    private UsuarioController controladorUsuario;

    @Override
    protected void onCreate(Bundle estadoInstancia) {
        super.onCreate(estadoInstancia);
        setContentView(R.layout.activity_cadastro_usuario);

        controladorUsuario = new UsuarioController(this);
        campoNomeCompleto = findViewById(R.id.etNome);
        campoNomeUsuario = findViewById(R.id.etEmailCadastro);
        campoNumeroMatricula = findViewById(R.id.etMatricula);
        campoSenhaAcesso = findViewById(R.id.etSenhaCadastro);
        campoConfirmacaoSenhaAcesso = findViewById(R.id.etConfirmarSenha);

        tipoUsuarioCadastro = getIntent().getStringExtra("tipoCadastro");
        if (tipoUsuarioCadastro == null) {
            tipoUsuarioCadastro = Usuario.PROFESSOR;
        }

        TextView tituloCadastro = findViewById(R.id.tvTituloCadastro);
        tituloCadastro.setText(Usuario.ALUNO.equals(tipoUsuarioCadastro)
                ? "Cadastrar aluno"
                : "Criar conta do professor");
        campoNumeroMatricula.setVisibility(Usuario.ALUNO.equals(tipoUsuarioCadastro) ? View.VISIBLE : View.GONE);
        campoNomeUsuario.setHint("Nome de usuário");

        Button botaoCadastrar = findViewById(R.id.btnCadastrarUsuario);
        botaoCadastrar.setOnClickListener(visualizacao -> cadastrarUsuario());
    }

    private void cadastrarUsuario() {
        String nomeCompleto = campoNomeCompleto.getText().toString().trim();
        String nomeUsuario = campoNomeUsuario.getText().toString().trim();
        String numeroMatricula = campoNumeroMatricula.getText().toString().trim();
        String senhaAcesso = campoSenhaAcesso.getText().toString();
        String confirmacaoSenhaAcesso = campoConfirmacaoSenhaAcesso.getText().toString();

        boolean cadastroAluno = Usuario.ALUNO.equals(tipoUsuarioCadastro);
        if (TextUtils.isEmpty(nomeCompleto) || TextUtils.isEmpty(nomeUsuario)
                || TextUtils.isEmpty(senhaAcesso) || TextUtils.isEmpty(confirmacaoSenhaAcesso)
                || (cadastroAluno && TextUtils.isEmpty(numeroMatricula))) {
            mostrarAviso("Preencha os campos obrigatórios.");
            return;
        }

        if (!senhaAcesso.equals(confirmacaoSenhaAcesso)) {
            mostrarAviso("As senhas não coincidem.");
            return;
        }

        if (!nomeUsuario.matches("[A-Za-z0-9._-]{3,30}")) {
            mostrarAviso("Usuário deve ter de 3 a 30 caracteres.");
            return;
        }

        String emailUsuarioCadastro = nomeUsuario + (cadastroAluno ? "@aluno" : "@professor");
        String matriculaUsuarioCadastro = cadastroAluno ? numeroMatricula : null;
        long identificadorCadastro = controladorUsuario.cadastrar(
                nomeCompleto, emailUsuarioCadastro, matriculaUsuarioCadastro, senhaAcesso, tipoUsuarioCadastro);

        if (identificadorCadastro < 0) {
            mostrarAviso("Usuário ou matrícula já cadastrado.");
            return;
        }

        mostrarAviso("Cadastro realizado.");
        finish();
    }

    private void mostrarAviso(String mensagemAviso) {
        Toast.makeText(this, mensagemAviso, Toast.LENGTH_SHORT).show();
    }
}
