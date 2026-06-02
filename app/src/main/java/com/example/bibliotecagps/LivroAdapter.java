package com.example.bibliotecagps;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class LivroAdapter extends RecyclerView.Adapter<LivroAdapter.LivroViewHolder> {

    private List<Livro> lista;
    private OnItemClickListener clickListener;
    private OnItemLongClickListener longClickListener;

    public interface OnItemClickListener {
        void onClick(Livro livro);
    }

    public interface OnItemLongClickListener {
        void onLongClick(Livro livro);
    }

    public LivroAdapter(List<Livro> lista) {
        this.lista = lista;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.longClickListener = listener;
    }

    @NonNull
    @Override
    public LivroViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_livro, parent, false);
        return new LivroViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LivroViewHolder holder, int position) {
        Livro livro = lista.get(position);

        holder.txtTitulo.setText(livro.getTitulo());
        holder.txtAutor.setText("Autor: " + livro.getAutor());
        holder.txtStatus.setText("Status: " + livro.getStatus());
        holder.txtSituacao.setText("Local: " + livro.getSituacao());
        holder.txtCoordenadas.setText(
                String.format("📍 Lat: %.4f | Lon: %.4f",
                        livro.getLatitude(), livro.getLongitude())
        );

        // Clique curto - abre edição
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onClick(livro);
        });

        // Clique longo - opção de excluir
        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) longClickListener.onLongClick(livro);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class LivroViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitulo, txtAutor, txtStatus, txtSituacao, txtCoordenadas;

        public LivroViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitulo = itemView.findViewById(R.id.txtTitulo);
            txtAutor = itemView.findViewById(R.id.txtAutor);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            txtSituacao = itemView.findViewById(R.id.txtSituacao);
            txtCoordenadas = itemView.findViewById(R.id.txtCoordenadas);
        }
    }
}
