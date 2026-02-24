package com.example.proyectolinkelind.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.proyectolinkelind.R;
import com.example.proyectolinkelind.model.Usuario;
import java.util.List;

public class InboxAdapter extends RecyclerView.Adapter<InboxAdapter.ViewHolder> {

    // 1. Campos marcados como final para evitar advertencias y mejorar estabilidad
    private final List<Usuario> lista;
    private final OnItemClickListener listener;

    // Interface para el clic
    public interface OnItemClickListener {
        void onItemClick(Usuario usuario);
    }

    // Constructor actualizado
    public InboxAdapter(List<Usuario> lista, OnItemClickListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflamos el diseño de la fila que creamos en res/layout/item_inbox.xml
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_inbox, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Usuario usuario = lista.get(position);

        // 2. Corregimos el aviso de concatenación de texto
        String nombre = usuario.getNombre() != null ? usuario.getNombre() : "";
        String apellido = usuario.getApellidos() != null ? usuario.getApellidos() : "";
        String nombreCompleto = nombre + " " + apellido;

        holder.tvNombre.setText(nombreCompleto.trim());

        // Listener para abrir el chat desde el MessagesFragment
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(usuario);
            }
        });
    }

    @Override
    public int getItemCount() {
        return lista != null ? lista.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        // Asegúrate de que este ID coincida con el que pusimos en item_inbox.xml
        final TextView tvNombre;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreInbox);
        }
    }
}