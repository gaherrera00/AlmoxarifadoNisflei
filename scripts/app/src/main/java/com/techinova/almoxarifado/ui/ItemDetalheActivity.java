package com.techinova.almoxarifado.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.techinova.almoxarifado.R;
import com.techinova.almoxarifado.data.ItemRepository;
import com.techinova.almoxarifado.databinding.ActivityItemDetalheBinding;
import com.techinova.almoxarifado.model.Item;
import com.techinova.almoxarifado.model.Perfil;
import com.techinova.almoxarifado.util.Sessao;

/** Ficha do item, atualizada em tempo real. */
public class ItemDetalheActivity extends AppCompatActivity {

    public static final String EXTRA_CODIGO = "codigo";

    private ActivityItemDetalheBinding binding;
    private ListenerRegistration registro;
    private String codigo;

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
        binding.tvDescricao.setText(item.getDescricao());
        binding.tvCodigo.setText(getString(R.string.ficha_codigo, item.getCodigo()));
        binding.tvUnidade.setText(getString(R.string.ficha_unidade, item.getUnidade()));
        binding.tvLocal.setText(getString(R.string.ficha_local, item.getLocal()));
        binding.tvSaldo.setText(getString(R.string.item_saldo_fmt, item.getSaldo(), item.getUnidade()));
        binding.tvMinimo.setText(getString(R.string.ficha_minimo, item.getMinimo(), item.getUnidade()));
    }
}
