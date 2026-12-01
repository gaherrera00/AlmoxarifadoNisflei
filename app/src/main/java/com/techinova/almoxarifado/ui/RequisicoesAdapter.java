package com.techinova.almoxarifado.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.techinova.almoxarifado.R;
import com.techinova.almoxarifado.databinding.ItemRequisicaoBinding;
import com.techinova.almoxarifado.model.Requisicao;
import com.techinova.almoxarifado.util.Formatador;
import com.techinova.almoxarifado.util.Sessao;

import java.util.Objects;

public class RequisicoesAdapter extends ListAdapter<Requisicao, RequisicoesAdapter.VH> {

    private static final DiffUtil.ItemCallback<Requisicao> DIFF = new DiffUtil.ItemCallback<Requisicao>() {
        @Override
        public boolean areItemsTheSame(@NonNull Requisicao a, @NonNull Requisicao b) {
            return a.getId().equals(b.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Requisicao a, @NonNull Requisicao b) {
            return a.getItemDescricao().equals(b.getItemDescricao())
                    && a.getQuantidade() == b.getQuantidade()
                    && a.getStatus().equals(b.getStatus())
                    && a.getSolicitanteNome().equals(b.getSolicitanteNome())
                    && Objects.equals(a.getData(), b.getData());
        }
    };

    public interface Atender {
        void aoAtender(Requisicao requisicao);
    }

    private Atender atender;

    public void setAtender(Atender atender) {
        this.atender = atender;
    }

    public RequisicoesAdapter() {
        super(DIFF);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemRequisicaoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Requisicao req = getItem(position);
        ItemRequisicaoBinding binding = holder.binding;
        Context ctx = binding.getRoot().getContext();

        binding.tvItem.setText(req.getItemDescricao());
        binding.tvQuantidade.setText(ctx.getString(R.string.req_quantidade_fmt, req.getQuantidade(), req.getUnidade()));
        binding.tvData.setText(ctx.getString(R.string.req_data_fmt, Formatador.dataHora(req.getData())));

        // O almoxarife precisa saber quem pediu; o solicitante só vê os próprios pedidos.
        if (Sessao.ehAlmoxarife()) {
            binding.tvSolicitante.setVisibility(View.VISIBLE);
            binding.tvSolicitante.setText(ctx.getString(R.string.req_solicitante_fmt, req.getSolicitanteNome()));
        } else {
            binding.tvSolicitante.setVisibility(View.GONE);
        }

        // Só o almoxarife atende, e só o que ainda está pendente.
        boolean podeAtender = Sessao.ehAlmoxarife() && req.pendente();
        binding.btnAtender.setVisibility(podeAtender ? View.VISIBLE : View.GONE);
        binding.btnAtender.setOnClickListener(v -> {
            if (atender != null) {
                atender.aoAtender(req);
            }
        });

        if (req.pendente()) {
            binding.chipStatus.setText(R.string.status_pendente);
            binding.chipStatus.setChipBackgroundColor(ColorStateList.valueOf(
                    ContextCompat.getColor(ctx, R.color.laranja_claro)));
            binding.chipStatus.setTextColor(ContextCompat.getColor(ctx, R.color.marrom_escuro));
        } else {
            binding.chipStatus.setText(R.string.status_atendida);
            binding.chipStatus.setChipBackgroundColor(ColorStateList.valueOf(
                    ContextCompat.getColor(ctx, R.color.verde_claro)));
            binding.chipStatus.setTextColor(ContextCompat.getColor(ctx, R.color.verde_escuro));
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemRequisicaoBinding binding;

        VH(ItemRequisicaoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
