package com.example.proyectolinkelind.adapter; // Asegúrate que esté en la carpeta adapter

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectolinkelind.R;
import com.example.proyectolinkelind.model.Mensaje;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    // Se agrega 'final' para quitar el aviso de Android Studio
    private final List<Mensaje> mensajes;
    private final String miId;

    public ChatAdapter(List<Mensaje> mensajes, String miId) {
        this.mensajes = mensajes;
        this.miId = miId;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        Mensaje m = mensajes.get(position);
        holder.tvMensaje.setText(m.getMensaje());

        // Configuramos la posición (Gravedad)
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) holder.tvMensaje.getLayoutParams();

        if (m.getEmisorId().equals(miId)) {
            params.gravity = Gravity.END;
            holder.tvMensaje.setBackgroundResource(R.drawable.burbuja_mia);
            holder.tvMensaje.setTextColor(android.graphics.Color.WHITE);
        } else {
            params.gravity = Gravity.START;
            holder.tvMensaje.setBackgroundResource(R.drawable.burbuja_suya);
            holder.tvMensaje.setTextColor(android.graphics.Color.BLACK);
        }
        holder.tvMensaje.setLayoutParams(params);
    }

    @Override
    public int getItemCount() {
        return mensajes.size();
    }

    // Se agrega 'static' para optimizar memoria (quita el aviso del IDE)
    public static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView tvMensaje;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMensaje = itemView.findViewById(R.id.tvLastMessage);
        }
    }
}