package com.techinova.almoxarifado.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.techinova.almoxarifado.R;
import com.techinova.almoxarifado.databinding.ActivityMainBinding;
import com.techinova.almoxarifado.model.Perfil;
import com.techinova.almoxarifado.util.LeitorCodigo;
import com.techinova.almoxarifado.util.Sessao;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private FirebaseAuth auth;
    private ListenerRegistration registro;
    private final LeitorCodigo leitor = new LeitorCodigo(this,
            codigo -> ItemNavegacao.abrirPorCodigo(this, codigo));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            irParaLogin();
            return;
        }
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_sair) {
            sair();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (binding == null || auth.getCurrentUser() == null) {
            return;
        }
        escutarUsuario(auth.getCurrentUser());
    }

    @Override
    protected void onStop() {
        super.onStop();
        pararDeEscutar();
    }

    /** Lê usuarios/{uid} em tempo real: o perfil pode ser liberado no console com o app aberto. */
    private void escutarUsuario(FirebaseUser usuario) {
        registro = FirebaseFirestore.getInstance()
                .collection("usuarios").document(usuario.getUid())
                .addSnapshotListener((snapshot, erro) -> {
                    binding.progress.setVisibility(View.GONE);
                    if (erro != null || snapshot == null) {
                        binding.tvSaudacao.setText(getString(R.string.main_saudacao,
                                getString(R.string.usuario_sem_nome)));
                        binding.chipPerfil.setVisibility(View.GONE);
                        binding.tvDescricao.setText(R.string.erro_carregar_perfil);
                        return;
                    }
                    exibir(usuario, snapshot);
                });
    }

    private void exibir(FirebaseUser usuario, DocumentSnapshot snapshot) {
        String nome = snapshot.getString("nome");
        if (nome == null || nome.trim().isEmpty()) {
            nome = getString(R.string.usuario_sem_nome);
        }
        String email = usuario.getEmail() == null ? "" : usuario.getEmail();
        String perfil = Perfil.normalizar(snapshot.getString("perfil"));

        binding.tvSaudacao.setText(getString(R.string.main_saudacao, nome));

        if (!Perfil.valido(perfil)) {
            // Conta criada, mas o grupo ainda não definiu o perfil no console.
            Sessao.atualizar(nome, email, null);
            binding.chipPerfil.setVisibility(View.GONE);
            binding.tvDescricao.setText(getString(R.string.perfil_pendente_msg, email));
            binding.llAcoes.removeAllViews();
            return;
        }

        Sessao.atualizar(nome, email, perfil);
        binding.chipPerfil.setVisibility(View.VISIBLE);
        if (Perfil.ALMOXARIFE.equals(perfil)) {
            binding.chipPerfil.setText(R.string.perfil_almoxarife);
            binding.tvDescricao.setText(R.string.desc_almoxarife);
        } else {
            binding.chipPerfil.setText(R.string.perfil_solicitante);
            binding.tvDescricao.setText(R.string.desc_solicitante);
        }
        montarAcoes(perfil);
    }

    /** Botões da tela inicial. Cada funcionalidade nova acrescenta suas ações aqui. */
    private void montarAcoes(String perfil) {
        binding.llAcoes.removeAllViews();
        adicionarAcao(R.string.acao_itens, R.drawable.ic_list,
                () -> startActivity(new Intent(this, ItensActivity.class)));
        adicionarAcao(R.string.acao_ler_codigo, R.drawable.ic_scanner, leitor::iniciar);
        if (Perfil.ALMOXARIFE.equals(perfil)) {
            adicionarAcao(R.string.acao_abaixo_minimo, R.drawable.ic_warning,
                    () -> startActivity(new Intent(this, AbaixoMinimoActivity.class)));
        }
        adicionarAcao(Perfil.ALMOXARIFE.equals(perfil)
                        ? R.string.acao_requisicoes_pendentes
                        : R.string.acao_minhas_requisicoes,
                R.drawable.ic_inbox,
                () -> startActivity(new Intent(this, RequisicoesActivity.class)));
    }

    protected void adicionarAcao(@StringRes int texto, @DrawableRes int icone, Runnable acao) {
        MaterialButton botao = new MaterialButton(this, null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle);
        botao.setText(texto);
        botao.setIconResource(icone);
        botao.setIconGravity(MaterialButton.ICON_GRAVITY_START);
        botao.setOnClickListener(v -> acao.run());
        ViewGroup.MarginLayoutParams params = new ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
        params.topMargin = dp(12);
        binding.llAcoes.addView(botao, params);
    }

    private int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }

    private void sair() {
        pararDeEscutar();
        Sessao.limpar();
        auth.signOut();
        irParaLogin();
    }

    private void pararDeEscutar() {
        if (registro != null) {
            registro.remove();
            registro = null;
        }
    }

    private void irParaLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /** Usado pelos próximos PRs para mostrar mensagens na tela inicial. */
    protected void mostrarMensagem(@StringRes int texto) {
        Snackbar.make(binding.getRoot(), texto, Snackbar.LENGTH_LONG).show();
    }
}
