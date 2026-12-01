package com.techinova.almoxarifado.ui;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.techinova.almoxarifado.R;
import com.techinova.almoxarifado.data.AtendimentoRepository;
import com.techinova.almoxarifado.data.Retorno;
import com.techinova.almoxarifado.data.RequisicaoRepository;
import com.techinova.almoxarifado.databinding.ActivityRequisicoesBinding;
import com.techinova.almoxarifado.model.Perfil;
import com.techinova.almoxarifado.model.Requisicao;
import com.techinova.almoxarifado.util.Sessao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Almoxarife: fila de requisições pendentes (mais antigas primeiro).
 * Solicitante: as próprias requisições, com status (mais recentes primeiro).
 */
public class RequisicoesActivity extends AppCompatActivity {

    protected ActivityRequisicoesBinding binding;
    protected final RequisicoesAdapter adapter = new RequisicoesAdapter();
    private ListenerRegistration registro;
    private boolean almoxarife;
    private boolean atendendo = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Sessao.exigirPerfil(this, Perfil.ALMOXARIFE, Perfil.SOLICITANTE)) {
            return;
        }
        almoxarife = Sessao.ehAlmoxarife();
        binding = ActivityRequisicoesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setTitle(almoxarife
                ? R.string.titulo_requisicoes_pendentes
                : R.string.titulo_minhas_requisicoes);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.recycler.setLayoutManager(new LinearLayoutManager(this));
        binding.recycler.setAdapter(adapter);
        adapter.setAtender(this::atender);
    }

    private void atender(Requisicao requisicao) {
        if (atendendo) {
            return; // evita toque duplo enquanto a transação roda
        }
        atendendo = true;
        AtendimentoRepository.atender(requisicao.getId(), new Retorno<Long>() {
            @Override
            public void ok(Long novoSaldo) {
                atendendo = false;
                Snackbar.make(binding.getRoot(),
                        getString(R.string.requisicao_atendida, novoSaldo), Snackbar.LENGTH_LONG).show();
            }

            @Override
            public void erro(String mensagem) {
                atendendo = false;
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
        // Só filtros de igualdade: não exige índice composto no Firestore. A ordem é feita aqui.
        Query consulta = FirebaseFirestore.getInstance().collection(RequisicaoRepository.COLECAO);
        if (almoxarife) {
            consulta = consulta.whereEqualTo("status", Requisicao.PENDENTE);
        } else {
            consulta = consulta.whereEqualTo("solicitanteUid", FirebaseAuth.getInstance().getUid());
        }

        registro = consulta.addSnapshotListener((snapshot, erro) -> {
            if (erro != null || snapshot == null) {
                mostrarVazio(getString(R.string.erro_carregar_requisicoes), "");
                return;
            }
            List<Requisicao> lista = new ArrayList<>();
            for (DocumentSnapshot doc : snapshot.getDocuments()) {
                lista.add(Requisicao.de(doc));
            }
            ordenar(lista);
            adapter.submitList(lista);
            atualizarEstadoVazio(lista.isEmpty());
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

    private void ordenar(List<Requisicao> lista) {
        Collections.sort(lista, (a, b) -> {
            long ta = tempo(a.getData());
            long tb = tempo(b.getData());
            return almoxarife ? Long.compare(ta, tb) : Long.compare(tb, ta);
        });
    }

    private static long tempo(Date data) {
        return data == null ? Long.MAX_VALUE : data.getTime();
    }

    private void atualizarEstadoVazio(boolean vazia) {
        if (!vazia) {
            binding.llVazio.setVisibility(View.GONE);
        } else if (almoxarife) {
            mostrarVazio(getString(R.string.vazio_req_pendentes_titulo), getString(R.string.vazio_req_pendentes_msg));
        } else {
            mostrarVazio(getString(R.string.vazio_minhas_req_titulo), getString(R.string.vazio_minhas_req_msg));
        }
    }

    private void mostrarVazio(String titulo, String mensagem) {
        binding.tvVazioTitulo.setText(titulo);
        binding.tvVazioMsg.setText(mensagem);
        binding.llVazio.setVisibility(View.VISIBLE);
    }
}
