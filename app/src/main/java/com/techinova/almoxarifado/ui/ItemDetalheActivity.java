package com.techinova.almoxarifado.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.techinova.almoxarifado.R;
import com.techinova.almoxarifado.data.EstoqueRepository;
import com.techinova.almoxarifado.data.ItemRepository;
import com.techinova.almoxarifado.data.RequisicaoRepository;
import com.techinova.almoxarifado.data.Retorno;
import com.techinova.almoxarifado.databinding.ActivityItemDetalheBinding;
import com.techinova.almoxarifado.model.Item;
import com.techinova.almoxarifado.model.Perfil;
import com.techinova.almoxarifado.util.Numeros;
import com.techinova.almoxarifado.util.Sessao;
import com.techinova.almoxarifado.util.Teclado;

/** Ficha do item, atualizada em tempo real. */
public class ItemDetalheActivity extends AppCompatActivity {

    public static final String EXTRA_CODIGO = "codigo";

    private ActivityItemDetalheBinding binding;
    private ListenerRegistration registro;
    private String codigo;
    private String unidadeAtual = "";
    private String descricaoAtual = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Sessao.exigirPerfil(this, Perfil.ALMOXARIFE, Perfil.SOLICITANTE)) {
            return;
        }
        codigo = getIntent().getStringExtra(EXTRA_CODIGO);
        if (codigo == null || codigo.isEmpty()) {
            finish();
            return;
        }
        binding = ActivityItemDetalheBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        if (Sessao.ehAlmoxarife()) {
            binding.cardEntrada.setVisibility(View.VISIBLE);
            binding.btnHistorico.setVisibility(View.VISIBLE);
            binding.btnHistorico.setOnClickListener(v -> {
                Intent intent = new Intent(this, MovimentosActivity.class);
                intent.putExtra(MovimentosActivity.EXTRA_CODIGO, codigo);
                intent.putExtra(MovimentosActivity.EXTRA_DESCRICAO, descricaoAtual);
                startActivity(intent);
            });
            binding.btnEntrada.setOnClickListener(v -> registrarEntrada());
            binding.etQtdEntrada.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    registrarEntrada();
                    return true;
                }
                return false;
            });
        } else {
            binding.cardRequisicao.setVisibility(View.VISIBLE);
            binding.btnRequisitar.setOnClickListener(v -> requisitar());
            binding.etQtdReq.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    requisitar();
                    return true;
                }
                return false;
            });
        }
    }

    private void requisitar() {
        binding.tilQtdReq.setError(null);
        CharSequence digitado = binding.etQtdReq.getText();
        Long quantidade = Numeros.inteiroPositivo(digitado == null ? "" : digitado.toString());
        if (quantidade == null) {
            binding.tilQtdReq.setError(getString(R.string.erro_quantidade_invalida));
            return;
        }

<<<<<<< HEAD
        Teclado.esconder(binding.getRoot());
=======
>>>>>>> 4386689966d86384b588bfb8c50e8b5217390797
        binding.btnRequisitar.setEnabled(false);
        RequisicaoRepository.criar(codigo, descricaoAtual, unidadeAtual, quantidade, new Retorno<Void>() {
            @Override
            public void ok(Void resultado) {
                binding.btnRequisitar.setEnabled(true);
                binding.etQtdReq.setText("");
                Snackbar.make(binding.getRoot(), R.string.requisicao_enviada, Snackbar.LENGTH_LONG).show();
            }

            @Override
            public void erro(String mensagem) {
                binding.btnRequisitar.setEnabled(true);
                Snackbar.make(binding.getRoot(), mensagem, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void registrarEntrada() {
        binding.tilQtdEntrada.setError(null);
        CharSequence digitado = binding.etQtdEntrada.getText();
        Long quantidade = Numeros.inteiroPositivo(digitado == null ? "" : digitado.toString());
        if (quantidade == null) {
            binding.tilQtdEntrada.setError(getString(R.string.erro_quantidade_invalida));
            return;
        }

        Teclado.esconder(binding.getRoot());
        binding.btnEntrada.setEnabled(false);
        EstoqueRepository.registrarEntrada(codigo, quantidade, new Retorno<Long>() {
            @Override
            public void ok(Long novoSaldo) {
                binding.btnEntrada.setEnabled(true);
                binding.etQtdEntrada.setText("");
                Snackbar.make(binding.getRoot(),
                        getString(R.string.entrada_registrada, novoSaldo, unidadeAtual),
                        Snackbar.LENGTH_LONG).show();
            }

            @Override
            public void erro(String mensagem) {
                binding.btnEntrada.setEnabled(true);
                Snackbar.make(binding.getRoot(), mensagem, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (binding == null) {
            return;
        }
        registro = FirebaseFirestore.getInstance().collection(ItemRepository.COLECAO).document(codigo)
                .addSnapshotListener((snapshot, erro) -> {
                    if (erro != null || snapshot == null) {
                        return;
                    }
                    if (!snapshot.exists()) {
                        // Um "não existe" vindo só do cache local ainda não é definitivo.
                        if (!snapshot.getMetadata().isFromCache()) {
                            Toast.makeText(this, R.string.ficha_item_removido, Toast.LENGTH_LONG).show();
                            finish();
                        }
                        return;
                    }
                    exibir(Item.de(snapshot));
                });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (registro != null) {
            registro.remove();
            registro = null;
        }
    }

    protected void exibir(Item item) {
        unidadeAtual = item.getUnidade();
        descricaoAtual = item.getDescricao();
<<<<<<< HEAD
        binding.tvAlerta.setVisibility(item.abaixoDoMinimo() ? View.VISIBLE : View.GONE);
=======
>>>>>>> 4386689966d86384b588bfb8c50e8b5217390797
        binding.tvDescricao.setText(item.getDescricao());
        binding.tvCodigo.setText(getString(R.string.ficha_codigo, item.getCodigo()));
        binding.tvUnidade.setText(getString(R.string.ficha_unidade, item.getUnidade()));
        binding.tvLocal.setText(getString(R.string.ficha_local, item.getLocal()));
        binding.tvSaldo.setText(getString(R.string.item_saldo_fmt, item.getSaldo(), item.getUnidade()));
        binding.tvMinimo.setText(getString(R.string.ficha_minimo, item.getMinimo(), item.getUnidade()));
    }
}
