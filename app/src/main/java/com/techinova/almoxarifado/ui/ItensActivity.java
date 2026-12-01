package com.techinova.almoxarifado.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.techinova.almoxarifado.R;
import com.techinova.almoxarifado.data.ItemRepository;
import com.techinova.almoxarifado.databinding.ActivityItensBinding;
import com.techinova.almoxarifado.model.Item;
import com.techinova.almoxarifado.model.Perfil;
import com.techinova.almoxarifado.util.LeitorCodigo;
import com.techinova.almoxarifado.util.Sessao;
import com.techinova.almoxarifado.util.Texto;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Lista de itens em tempo real, com busca. Almoxarife também vê o botão de novo item. */
public class ItensActivity extends AppCompatActivity {

    private ActivityItensBinding binding;
    private final ItensAdapter adapter = new ItensAdapter();
    private ListenerRegistration registro;
    private List<Item> todos = new ArrayList<>();
    private boolean falhaAoCarregar = false;
    private final LeitorCodigo leitor = new LeitorCodigo(this,
            codigo -> ItemNavegacao.abrirPorCodigo(this, codigo));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Sessao.exigirPerfil(this, Perfil.ALMOXARIFE, Perfil.SOLICITANTE)) {
            return;
        }
        binding = ActivityItensBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.toolbar.inflateMenu(R.menu.menu_itens);
        binding.toolbar.setOnMenuItemClickListener(opcao -> {
            if (opcao.getItemId() == R.id.action_ler_codigo) {
                leitor.iniciar();
                return true;
            }
            return false;
        });

        binding.recycler.setLayoutManager(new LinearLayoutManager(this));
        binding.recycler.setAdapter(adapter);
        adapter.setClique(item -> ItemNavegacao.abrirFicha(this, item.getCodigo()));

        if (Sessao.ehAlmoxarife()) {
            binding.fabNovo.setVisibility(View.VISIBLE);
            binding.fabNovo.setOnClickListener(v ->
                    startActivity(new Intent(this, ItemFormActivity.class)));
        }

        binding.etBusca.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                aplicarFiltro();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (binding == null) {
            return;
        }
        registro = FirebaseFirestore.getInstance().collection(ItemRepository.COLECAO)
                .addSnapshotListener((snapshot, erro) -> {
                    if (erro != null || snapshot == null) {
                        falhaAoCarregar = true;
                        aplicarFiltro();
                        return;
                    }
                    falhaAoCarregar = false;
                    List<Item> itens = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        itens.add(Item.de(doc));
                    }
                    todos = itens;
                    aplicarFiltro();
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

    private void aplicarFiltro() {
        CharSequence digitado = binding.etBusca.getText();
        String busca = Texto.normalizar(digitado == null ? "" : digitado.toString());

        List<Item> filtrados = new ArrayList<>();
        for (Item item : todos) {
            if (busca.isEmpty()
                    || Texto.normalizar(item.getDescricao()).contains(busca)
                    || Texto.normalizar(item.getCodigo()).contains(busca)
                    || Texto.normalizar(item.getLocal()).contains(busca)) {
                filtrados.add(item);
            }
        }
        Collator collator = Collator.getInstance(new Locale("pt", "BR"));
        Collections.sort(filtrados, (a, b) -> collator.compare(a.getDescricao(), b.getDescricao()));
        adapter.submitList(filtrados);

        atualizarEstadoVazio(filtrados.isEmpty(), !busca.isEmpty());
    }

    private void atualizarEstadoVazio(boolean listaVazia, boolean buscando) {
        if (falhaAoCarregar && todos.isEmpty()) {
            mostrarVazio(getString(R.string.erro_carregar_itens), "");
        } else if (!listaVazia) {
            binding.llVazio.setVisibility(View.GONE);
        } else if (buscando && !todos.isEmpty()) {
            mostrarVazio(getString(R.string.vazio_busca_titulo), getString(R.string.vazio_busca_msg));
        } else {
            mostrarVazio(getString(R.string.vazio_itens_titulo),
                    getString(Sessao.ehAlmoxarife()
                            ? R.string.vazio_itens_almoxarife
                            : R.string.vazio_itens_solicitante));
        }
    }

    private void mostrarVazio(String titulo, String mensagem) {
        binding.tvVazioTitulo.setText(titulo);
        binding.tvVazioMsg.setText(mensagem);
        binding.llVazio.setVisibility(View.VISIBLE);
    }
}
