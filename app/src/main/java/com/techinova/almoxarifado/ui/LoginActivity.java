package com.techinova.almoxarifado.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.techinova.almoxarifado.R;
import com.techinova.almoxarifado.databinding.ActivityLoginBinding;
import com.techinova.almoxarifado.util.MensagensAuth;
import com.techinova.almoxarifado.util.Teclado;
import com.techinova.almoxarifado.util.Validacao;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();

        // Sessão persistente: se já existe usuário logado, pula o login.
        if (auth.getCurrentUser() != null) {
            irParaPrincipal();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnEntrar.setOnClickListener(v -> entrar());
        binding.btnCriarConta.setOnClickListener(v ->
                startActivity(new Intent(this, CadastroActivity.class)));
        binding.etSenha.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                entrar();
                return true;
            }
            return false;
        });
    }

    private void entrar() {
        binding.tilEmail.setError(null);
        binding.tilSenha.setError(null);

        String email = textoDe(binding.etEmail.getText());
        String senha = binding.etSenha.getText() == null ? "" : binding.etSenha.getText().toString();

        boolean valido = true;
        if (!Validacao.emailValido(email)) {
            binding.tilEmail.setError(getString(R.string.erro_email_invalido));
            valido = false;
        }
        if (senha.isEmpty()) {
            binding.tilSenha.setError(getString(R.string.erro_senha_vazia));
            valido = false;
        }
        if (!valido) {
            return;
        }

        Teclado.esconder(binding.getRoot());
        setCarregando(true);
        auth.signInWithEmailAndPassword(email, senha).addOnCompleteListener(task -> {
            setCarregando(false);
            if (task.isSuccessful()) {
                irParaPrincipal();
            } else {
                Snackbar.make(binding.getRoot(),
                        MensagensAuth.traduzir(this, task.getException()),
                        Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void setCarregando(boolean carregando) {
        binding.progress.setVisibility(carregando ? View.VISIBLE : View.GONE);
        binding.btnEntrar.setEnabled(!carregando);
        binding.btnCriarConta.setEnabled(!carregando);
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
