package com.example.trabalhofinalprog;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.trabalhofinalprog.controller.*;
import com.example.trabalhofinalprog.model.*;
import java.util.*;

public class CadastroAtendimentoActivity extends AppCompatActivity {
    private Spinner campoAluno, campoModalidade;
    private EditText campoDisciplina, campoData, campoHoraInicio, campoHoraFim, campoDescricao;
    private AtendimentoController controladorAtendimento;
    private List<Usuario> listaAlunos;
    private long identificadorProfessor, identificadorAtendimentoEdicao;

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        setContentView(R.layout.activity_cadastro_atendimento);
        identificadorProfessor = getIntent().getLongExtra("idUsuario", -1);
        identificadorAtendimentoEdicao = getIntent().getLongExtra("idAtendimento", -1);
        controladorAtendimento = new AtendimentoController(this);
        campoAluno = findViewById(R.id.spAlunoAtendimento);
        campoModalidade = findViewById(R.id.spModalidadeAtendimento);
        campoDisciplina = findViewById(R.id.etDisciplinaAtendimento);
        campoData = findViewById(R.id.etDataAtendimento);
        campoHoraInicio = findViewById(R.id.etHoraInicio);
        campoHoraFim = findViewById(R.id.etHoraFim);
        campoDescricao = findViewById(R.id.etDescricaoAtendimento);
        listaAlunos = new UsuarioController(this).listarAlunos(null);
        ArrayAdapter<Usuario> adaptadorAlunos = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                listaAlunos);
        adaptadorAlunos.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        campoAluno.setAdapter(adaptadorAlunos);
        ArrayAdapter<String> adaptadorModalidades = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                Arrays.asList("Presencial", "Online"));
        adaptadorModalidades.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        campoModalidade.setAdapter(adaptadorModalidades);
        campoData.setOnClickListener(visualizacao -> selecionarData());
        findViewById(R.id.btnSalvarAtendimento).setOnClickListener(visualizacao -> salvar());
        if (identificadorAtendimentoEdicao > 0)
            preencher();
    }

    private void selecionarData() {
        Calendar calendario = Calendar.getInstance();
        new DatePickerDialog(this,
                (visualizacao, ano, mes, dia) -> campoData
                        .setText(String.format(Locale.US, "%04d-%02d-%02d", ano, mes + 1, dia)),
                calendario.get(Calendar.YEAR), calendario.get(Calendar.MONTH), calendario.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    private void preencher() {
        Atendimento atendimento = controladorAtendimento.buscarPorId(identificadorAtendimentoEdicao,
                identificadorProfessor);
        if (atendimento == null) {
            finish();
            return;
        }
        for (int indice = 0; indice < listaAlunos.size(); indice++)
            if (listaAlunos.get(indice).getId() == atendimento.getIdAluno())
                campoAluno.setSelection(indice);
        campoDisciplina.setText(atendimento.getDisciplina());
        campoData.setText(atendimento.getData());
        campoHoraInicio.setText(atendimento.getHoraInicio());
        campoHoraFim.setText(atendimento.getHoraFim());
        campoDescricao.setText(atendimento.getDescricao());
        campoModalidade.setSelection("ONLINE".equals(atendimento.getModalidade()) ? 1 : 0);
        ((TextView) findViewById(R.id.tvTituloCadastroAtendimento)).setText("Editar atendimento");
    }

    private void salvar() {
        if (listaAlunos.isEmpty()) {
            aviso("Cadastre um aluno antes.");
            return;
        }
        Usuario alunoSelecionado = (Usuario) campoAluno.getSelectedItem();
        String nomeDisciplina = campoDisciplina.getText().toString().trim(),
                dataInformada = campoData.getText().toString().trim(),
                horaInicioInformada = campoHoraInicio.getText().toString().trim(),
                horaFimInformada = campoHoraFim.getText().toString().trim();
        if (alunoSelecionado == null || nomeDisciplina.isEmpty() || dataInformada.isEmpty()
                || horaInicioInformada.isEmpty() || horaFimInformada.isEmpty()) {
            aviso("Preencha os campos obrigatórios.");
            return;
        }
        if (!dataInformada.matches("\\d{4}-\\d{2}-\\d{2}") || !horaInicioInformada.matches("\\d{2}:\\d{2}")
                || !horaFimInformada.matches("\\d{2}:\\d{2}") || horaFimInformada.compareTo(horaInicioInformada) <= 0) {
            aviso("Confira a data e os horários (HH:mm).");
            return;
        }
        Atendimento atendimento = identificadorAtendimentoEdicao > 0
                ? controladorAtendimento.buscarPorId(identificadorAtendimentoEdicao, identificadorProfessor)
                : new Atendimento();
        if (atendimento == null) {
            finish();
            return;
        }
        atendimento.setIdProfessor(identificadorProfessor);
        atendimento.setIdAluno(alunoSelecionado.getId());
        atendimento.setDisciplina(nomeDisciplina);
        atendimento.setData(dataInformada);
        atendimento.setHoraInicio(horaInicioInformada);
        atendimento.setHoraFim(horaFimInformada);
        atendimento.setModalidade(campoModalidade.getSelectedItem().toString().toUpperCase());
        atendimento.setDescricao(campoDescricao.getText().toString().trim());
        if (atendimento.getStatus() == null)
            atendimento.setStatus(Atendimento.AGENDADO);
        if (controladorAtendimento.salvar(atendimento) < 0) {
            aviso("Não foi possível salvar.");
            return;
        }
        aviso("Atendimento salvo.");
        finish();
    }

    private void aviso(String mensagem) {
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
    }
}
