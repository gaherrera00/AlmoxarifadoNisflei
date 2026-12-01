package com.techinova.almoxarifado.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.techinova.almoxarifado.R;
import com.techinova.almoxarifado.databinding.ItemEstoqueBinding;
import com.techinova.almoxarifado.model.Item;

public class ItensAdapter extends ListAdapter<Item, ItensAdapter.VH> {

    public interface Clique {
        void aoClicar(Item item);
    }

    private static final DiffUtil.ItemCallback<Item> DIFF = new DiffUtil.ItemCallback<Item>() {
        @Override
        public boolean areItemsTheSame(@NonNull Item a, @NonNull Item b) {
            return a.getCodigo().equals(b.getCodigo());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Item a, @NonNull Item b) {
            return a.getDescricao().equals(b.getDescricao())
                    && a.getUnidade().equals(b.getUnidade())
                    && a.getLocal().equals(b.getLocal())
                    && a.getSaldo() == b.getSaldo()
                    && a.getMinimo() == b.getMinimo();
        }
    };

    private Clique clique;

    public ItensAdapter() {
        super(DIFF);
    }

    public void setClique(Clique clique) {
        this.clique = clique;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemEstoqueBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Item item = getItem(position);
        ItemEstoqueBinding binding = holder.binding;
        android.content.Context ctx = binding.getRoot().getContext();

        binding.tvDescricao.setText(item.getDescricao());
        binding.tvCodigo.setText(ctx.getString(R.string.item_codigo_fmt, item.getCodigo()));
        binding.tvLocal.setText(ctx.getString(R.string.item_local_fmt, item.getLocal()));
        binding.tvSaldo.setText(ctx.getString(R.string.item_saldo_fmt, item.getSaldo(), item.getUnidade()));
        binding.tvAlerta.setVisibility(item.abaixoDoMinimo() ? View.VISIBLE : View.GONE);
        binding.tvSaldo.setTextColor(androidx.core.content.ContextCompat.getColor(ctx,
                item.abaixoDoMinimo() ? R.color.vermelho_alerta : R.color.laranja_seguranca));
        binding.getRoot().setOnClickListener(v -> {
            if (clique != null) {
                clique.aoClicar(item);
            }
        });
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemEstoqueBinding binding;

        VH(ItemEstoqueBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
