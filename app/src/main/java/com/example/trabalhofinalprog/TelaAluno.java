package com.example.trabalhofinalprog;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.trabalhofinalprog.controller.AtendimentoController;
import com.example.trabalhofinalprog.controller.UsuarioController;

public class TelaAluno extends AppCompatActivity {
    private long idUsuario() {
        return getIntent().getLongExtra("idUsuario", -1);
    }

    private void abrir(Class<?> tela) {
        Intent i = new Intent(this, tela);
        i.putExtra("idUsuario", idUsuario());
        startActivity(i);
    }

    TextView nome, atendimentos;

    Button solicitar, historico, minhasSolictacoes;

    private AtendimentoController atendimentoController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard_aluno);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.TelaAluno), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        nome = findViewById(R.id.tvSaudacaoAluno);
        atendimentos = findViewById(R.id.tvEstadoProximos);
        solicitar = findViewById(R.id.btnSolicitarAtendimento);
        historico = findViewById(R.id.btnMeuHistorico);
        minhasSolictacoes = findViewById(R.id.btnMinhasSolicitacoes);
        atendimentoController = new AtendimentoController(this);

        long id = idUsuario();
        com.example.trabalhofinalprog.model.Usuario u = new UsuarioController(this).buscarPorId(id);
        nome.setText(u == null ? "Aluno" : u.getNome());
        java.util.List<com.example.trabalhofinalprog.model.Atendimento> proximos = atendimentoController.proximosDoAluno(id, 3);
        if (proximos.isEmpty()) atendimentos.setText("Você não possui atendimentos agendados.");
        else {
            StringBuilder resumo = new StringBuilder("Próximos atendimentos:\n");
            for (com.example.trabalhofinalprog.model.Atendimento a : proximos)
                resumo.append(a.getData()).append(" • ").append(a.getHoraInicio()).append(" - ").append(a.getNomeDisciplina()).append("\n");
            atendimentos.setText(resumo.toString().trim());
        }

        solicitar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrir(SolicitacaoAtendimento.class);
            }
        });

        minhasSolictacoes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrir(MeusAtendimentos.class);
            }
        });

        historico.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrir(Solicitacoes.class);
            }
        });
    }
}