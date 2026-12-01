package com.techinova.almoxarifado.ui;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.techinova.almoxarifado.R;
import com.techinova.almoxarifado.data.ItemRepository;
import com.techinova.almoxarifado.data.Retorno;
import com.techinova.almoxarifado.databinding.ActivityItemFormBinding;
import com.techinova.almoxarifado.model.Item;
import com.techinova.almoxarifado.model.Perfil;
import com.techinova.almoxarifado.util.LeitorCodigo;
import com.techinova.almoxarifado.util.Numeros;
import com.techinova.almoxarifado.util.Sessao;
import com.techinova.almoxarifado.util.Teclado;
import com.techinova.almoxarifado.util.ValidacaoItem;

/** Cadastro de item (somente almoxarife). */
public class ItemFormActivity extends AppCompatActivity {

    /** Código de barras para já vir preenchido (usado pela leitura de código). */
    public static final String EXTRA_CODIGO = "codigo";

    private ActivityItemFormBinding binding;
    private final LeitorCodigo leitor = new LeitorCodigo(this,
            codigo -> binding.etCodigo.setText(codigo));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Sessao.exigirPerfil(this, Perfil.ALMOXARIFE)) {
            return;
        }
        binding = ActivityItemFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        // Só preenche na primeira abertura: depois disso o Android restaura o que foi digitado.
        if (savedInstanceState == null) {
            String codigo = getIntent().getStringExtra(EXTRA_CODIGO);
            if (codigo != null) {
                binding.etCodigo.setText(codigo);
            }
        }

        binding.tilCodigo.setEndIconOnClickListener(v -> leitor.iniciar());
        binding.btnSalvar.setOnClickListener(v -> salvar());
        binding.etMinimo.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                salvar();
                return true;
            }
            return false;
        });
    }

    private void salvar() {
        binding.tilCodigo.setError(null);
        binding.tilDescricao.setError(null);
        binding.tilUnidade.setError(null);
        binding.tilLocal.setError(null);
        binding.tilSaldo.setError(null);
        binding.tilMinimo.setError(null);

        String codigo = texto(binding.etCodigo.getText());
        String descricao = texto(binding.etDescricao.getText());
        String unidade = texto(binding.etUnidade.getText());
        String local = texto(binding.etLocal.getText());
        Long saldo = Numeros.inteiroNaoNegativo(texto(binding.etSaldo.getText()));
        Long minimo = Numeros.inteiroNaoNegativo(texto(binding.etMinimo.getText()));

        boolean valido = true;
        if (!ValidacaoItem.codigoValido(codigo)) {
            binding.tilCodigo.setError(getString(R.string.erro_codigo_invalido));
            valido = false;
        }
        if (!ValidacaoItem.textoValido(descricao, 80)) {
            binding.tilDescricao.setError(getString(R.string.erro_descricao));
            valido = false;
        }
        if (!ValidacaoItem.textoValido(unidade, 6)) {
            binding.tilUnidade.setError(getString(R.string.erro_unidade));
            valido = false;
        }
        if (!ValidacaoItem.textoValido(local, 40)) {
            binding.tilLocal.setError(getString(R.string.erro_local));
            valido = false;
        }
        if (saldo == null) {
            binding.tilSaldo.setError(getString(R.string.erro_numero_invalido));
            valido = false;
        }
        if (minimo == null) {
            binding.tilMinimo.setError(getString(R.string.erro_numero_invalido));
            valido = false;
        }
        if (!valido) {
            return;
        }

        Teclado.esconder(binding.getRoot());
        setCarregando(true);
        Item item = new Item(codigo, descricao, unidade, local, saldo, minimo);
        ItemRepository.criar(item, new Retorno<Void>() {
            @Override
            public void ok(Void resultado) {
                Toast.makeText(ItemFormActivity.this, R.string.item_cadastrado, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void erro(String mensagem) {
                setCarregando(false);
                Snackbar.make(binding.getRoot(), mensagem, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void setCarregando(boolean carregando) {
        binding.progress.setVisibility(carregando ? View.VISIBLE : View.GONE);
        binding.btnSalvar.setEnabled(!carregando);
    }

    private static String texto(CharSequence valor) {
        return valor == null ? "" : valor.toString().trim();
    }
}
