package com.techinova.almoxarifado.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.techinova.almoxarifado.R;
import com.techinova.almoxarifado.databinding.ActivityCadastroBinding;
import com.techinova.almoxarifado.util.MensagensAuth;
import com.techinova.almoxarifado.util.Teclado;
import com.techinova.almoxarifado.util.Validacao;

import java.util.HashMap;
import java.util.Map;

public class CadastroActivity extends AppCompatActivity {

    private ActivityCadastroBinding binding;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCadastroBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        auth = FirebaseAuth.getInstance();

        binding.btnCadastrar.setOnClickListener(v -> cadastrar());
        binding.btnJaTenhoConta.setOnClickListener(v -> finish());
        binding.etConfirmarSenha.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                cadastrar();
                return true;
            }
            return false;
        });
    }

    private void cadastrar() {
        binding.tilNome.setError(null);
        binding.tilEmail.setError(null);
        binding.tilSenha.setError(null);
        binding.tilConfirmarSenha.setError(null);

        String nome = textoDe(binding.etNome.getText());
        String email = textoDe(binding.etEmail.getText());
        String senha = binding.etSenha.getText() == null ? "" : binding.etSenha.getText().toString();
        String confirmar = binding.etConfirmarSenha.getText() == null
                ? "" : binding.etConfirmarSenha.getText().toString();

        boolean valido = true;
        if (!Validacao.nomeValido(nome)) {
            binding.tilNome.setError(getString(R.string.erro_nome_obrigatorio));
            valido = false;
        }
        if (!Validacao.emailValido(email)) {
            binding.tilEmail.setError(getString(R.string.erro_email_invalido));
            valido = false;
        }
        if (!Validacao.senhaValida(senha)) {
            binding.tilSenha.setError(getString(R.string.erro_senha_curta));
            valido = false;
        }
        if (!senha.equals(confirmar)) {
            binding.tilConfirmarSenha.setError(getString(R.string.erro_senhas_diferentes));
            valido = false;
        }
        if (!valido) {
            return;
        }

        Teclado.esconder(binding.getRoot());
        setCarregando(true);
        auth.createUserWithEmailAndPassword(email, senha).addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                setCarregando(false);
                Snackbar.make(binding.getRoot(),
                        MensagensAuth.traduzir(this, task.getException()),
                        Snackbar.LENGTH_LONG).show();
                return;
            }
            salvarUsuario(task.getResult().getUser(), nome, email);
        });
    }

    /**
     * Cria usuarios/{uid} SEM o campo "perfil": o perfil é definido no console pelo grupo (NC4).
     */
    private void salvarUsuario(FirebaseUser usuario, String nome, String email) {
        Map<String, Object> dados = new HashMap<>();
        dados.put("nome", nome);
        dados.put("email", email);
        dados.put("criadoEm", FieldValue.serverTimestamp());

        FirebaseFirestore.getInstance().collection("usuarios").document(usuario.getUid())
                .set(dados)
                .addOnCompleteListener(task -> {
                    setCarregando(false);
                    if (!task.isSuccessful()) {
                        Snackbar.make(binding.getRoot(), R.string.erro_salvar_usuario,
                                Snackbar.LENGTH_LONG).show();
                    }
                    irParaPrincipal();
                });
    }

    private void setCarregando(boolean carregando) {
        binding.progress.setVisibility(carregando ? View.VISIBLE : View.GONE);
        binding.btnCadastrar.setEnabled(!carregando);
        binding.btnJaTenhoConta.setEnabled(!carregando);
    }

    private void irParaPrincipal() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private static String textoDe(CharSequence texto) {
        return texto == null ? "" : texto.toString().trim();
    }
}
