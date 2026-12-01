package com.techinova.almoxarifado.ui;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.techinova.almoxarifado.R;
import com.techinova.almoxarifado.data.ItemRepository;
import com.techinova.almoxarifado.databinding.ActivityAbaixoMinimoBinding;
import com.techinova.almoxarifado.model.Item;
import com.techinova.almoxarifado.model.Perfil;
import com.techinova.almoxarifado.util.Sessao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Itens com saldo abaixo do estoque mínimo, do mais crítico para o menos crítico. */
public class AbaixoMinimoActivity extends AppCompatActivity {

    private ActivityAbaixoMinimoBinding binding;
    private final ItensAdapter adapter = new ItensAdapter();
    private ListenerRegistration registro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Sessao.exigirPerfil(this, Perfil.ALMOXARIFE)) {
            return;
        }
        binding = ActivityAbaixoMinimoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.recycler.setLayoutManager(new LinearLayoutManager(this));
        binding.recycler.setAdapter(adapter);
        adapter.setClique(item -> ItemNavegacao.abrirFicha(this, item.getCodigo()));
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (binding == null) {
            return;
        }
        // O Firestore não compara dois campos do mesmo documento, então o filtro é feito aqui.
        registro = FirebaseFirestore.getInstance().collection(ItemRepository.COLECAO)
                .addSnapshotListener((snapshot, erro) -> {
                    if (erro != null || snapshot == null) {
                        mostrarVazio(getString(R.string.erro_carregar_abaixo), "");
                        return;
                    }
                    List<Item> criticos = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Item item = Item.de(doc);
                        if (item.abaixoDoMinimo()) {
                            criticos.add(item);
                        }
                    }
                    Collections.sort(criticos, (a, b) -> Long.compare(b.getFalta(), a.getFalta()));
                    adapter.submitList(criticos);
                    if (criticos.isEmpty()) {
                        mostrarVazio(getString(R.string.vazio_abaixo_titulo), getString(R.string.vazio_abaixo_msg));
                    } else {
                        binding.llVazio.setVisibility(View.GONE);
                    }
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

    private void mostrarVazio(String titulo, String mensagem) {
        binding.tvVazioTitulo.setText(titulo);
        binding.tvVazioMsg.setText(mensagem);
        binding.llVazio.setVisibility(View.VISIBLE);
    }
}
