package com.techinova.almoxarifado.ui;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.techinova.almoxarifado.R;
import com.techinova.almoxarifado.data.EstoqueRepository;
import com.techinova.almoxarifado.databinding.ActivityMovimentosBinding;
import com.techinova.almoxarifado.model.Movimento;
import com.techinova.almoxarifado.model.Perfil;
import com.techinova.almoxarifado.util.Sessao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/** Histórico de entradas e saídas de um item (somente almoxarife), da mais recente para a mais antiga. */
public class MovimentosActivity extends AppCompatActivity {

    public static final String EXTRA_CODIGO = "codigo";
    public static final String EXTRA_DESCRICAO = "descricao";

    private ActivityMovimentosBinding binding;
    private final MovimentosAdapter adapter = new MovimentosAdapter();
    private ListenerRegistration registro;
    private String codigo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Sessao.exigirPerfil(this, Perfil.ALMOXARIFE)) {
            return;
        }
        codigo = getIntent().getStringExtra(EXTRA_CODIGO);
        if (codigo == null || codigo.isEmpty()) {
            finish();
            return;
        }
        binding = ActivityMovimentosBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setSubtitle(getIntent().getStringExtra(EXTRA_DESCRICAO));
        binding.toolbar.setSubtitleTextColor(getColor(R.color.white));
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.recycler.setLayoutManager(new LinearLayoutManager(this));
        binding.recycler.setAdapter(adapter);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (binding == null) {
            return;
        }
        // Filtro por igualdade (sem índice composto); a ordem por data é feita aqui.
        registro = FirebaseFirestore.getInstance().collection(EstoqueRepository.COLECAO_MOVIMENTOS)
                .whereEqualTo("itemId", codigo)
                .addSnapshotListener((snapshot, erro) -> {
                    if (erro != null || snapshot == null) {
                        mostrarVazio(getString(R.string.erro_carregar_movimentos), "");
                        return;
                    }
                    List<Movimento> lista = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        lista.add(Movimento.de(doc));
                    }
                    Collections.sort(lista, (a, b) -> Long.compare(tempo(b.getData()), tempo(a.getData())));
                    adapter.submitList(lista);
                    if (lista.isEmpty()) {
                        mostrarVazio(getString(R.string.vazio_mov_titulo), getString(R.string.vazio_mov_msg));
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

    private static long tempo(Date data) {
        return data == null ? Long.MAX_VALUE : data.getTime();
    }

    private void mostrarVazio(String titulo, String mensagem) {
        binding.tvVazioTitulo.setText(titulo);
        binding.tvVazioMsg.setText(mensagem);
        binding.llVazio.setVisibility(View.VISIBLE);
    }
}
