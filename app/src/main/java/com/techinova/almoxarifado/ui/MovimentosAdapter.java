package com.techinova.almoxarifado.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.techinova.almoxarifado.R;
import com.techinova.almoxarifado.databinding.ItemMovimentoBinding;
import com.techinova.almoxarifado.model.Movimento;
import com.techinova.almoxarifado.util.Formatador;

import java.util.Objects;

public class MovimentosAdapter extends ListAdapter<Movimento, MovimentosAdapter.VH> {

    private static final DiffUtil.ItemCallback<Movimento> DIFF = new DiffUtil.ItemCallback<Movimento>() {
        @Override
        public boolean areItemsTheSame(@NonNull Movimento a, @NonNull Movimento b) {
            return a.getId().equals(b.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Movimento a, @NonNull Movimento b) {
            return a.getTipo().equals(b.getTipo())
                    && a.getQuantidade() == b.getQuantidade()
                    && a.getSaldoApos() == b.getSaldoApos()
                    && Objects.equals(a.getData(), b.getData());
        }
    };

    public MovimentosAdapter() {
        super(DIFF);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemMovimentoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Movimento mov = getItem(position);
        ItemMovimentoBinding binding = holder.binding;
        Context ctx = binding.getRoot().getContext();

        int corTexto = mov.entrada() ? R.color.verde_escuro : R.color.marrom_escuro;
        int corFundo = mov.entrada() ? R.color.verde_claro : R.color.laranja_claro;
        binding.chipTipo.setText(mov.entrada() ? R.string.mov_entrada : R.string.mov_saida);
        binding.chipTipo.setChipBackgroundColor(ColorStateList.valueOf(ContextCompat.getColor(ctx, corFundo)));
        binding.chipTipo.setTextColor(ContextCompat.getColor(ctx, corTexto));

        binding.tvQuantidade.setText(ctx.getString(
                mov.entrada() ? R.string.mov_entrada_qtd : R.string.mov_saida_qtd, mov.getQuantidade()));
        binding.tvQuantidade.setTextColor(ContextCompat.getColor(ctx, corTexto));
        binding.tvSaldoApos.setText(ctx.getString(R.string.mov_saldo_apos, mov.getSaldoApos()));
        binding.tvUsuarioData.setText(ctx.getString(R.string.mov_usuario_data,
                mov.getUsuarioNome(), Formatador.dataHora(mov.getData())));
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemMovimentoBinding binding;

        VH(ItemMovimentoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
