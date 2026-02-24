package com.example.proyectolinkelind.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.proyectolinkelind.R;
import com.example.proyectolinkelind.model.Usuario;

import java.util.List;

public class NetworkAdapter extends RecyclerView.Adapter<NetworkAdapter.ViewHolder> {

    private List<Usuario> listaUsuarios;
    private Context context;
    private OnUserClickListener listener;

    // ✨ INTERFAZ ACTUALIZADA: Ahora soporta dos acciones distintas
    public interface OnUserClickListener {
        void onConectarClick(Usuario usuario); // Acción antigua: Enviar solicitud
        void onContactarClick(Usuario usuario); // Acción nueva: Abrir chat
    }

    public NetworkAdapter(Context context, List<Usuario> listaUsuarios, OnUserClickListener listener) {
        this.context = context;
        this.listaUsuarios = listaUsuarios;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_network_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Usuario usuario = listaUsuarios.get(position);

        String nombreCompleto = usuario.getNombre() + " " + usuario.getApellidos();
        holder.tvNameNetwork.setText(nombreCompleto);

        if (usuario.getTitular() != null && !usuario.getTitular().isEmpty()) {
            holder.tvJobNetwork.setText(usuario.getTitular());
        } else {
            holder.tvJobNetwork.setText("Sin titular");
        }

        if (usuario.getFotoUrl() != null && !usuario.getFotoUrl().isEmpty()) {
            Glide.with(context).load(usuario.getFotoUrl()).circleCrop().into(holder.imgProfileNetwork);
        } else {
            holder.imgProfileNetwork.setImageResource(R.mipmap.ic_launcher_round);
        }

        // ✨ AQUÍ ESTÁ LA LÓGICA PRINCIPAL ✨
        if (usuario.isEsContacto()) {
            // CASO 1: YA SON AMIGOS
            holder.btnConnect.setText("Contactar");
            // Opcional: Cambiar el color del botón si quieres que se vea distinto
            // holder.btnConnect.setBackgroundColor(android.graphics.Color.parseColor("#0077B5"));
            holder.btnConnect.setOnClickListener(v -> {
                // Avisamos al fragmento que queremos CHATEAR
                listener.onContactarClick(usuario);
            });
        } else {
            // CASO 2: NO SON AMIGOS TODAVÍA
            holder.btnConnect.setText("Conectar");
            // Resetear color si lo cambiaste arriba
            // holder.btnConnect.setBackgroundColor(android.graphics.Color.parseColor("#0A66C2"));
            holder.btnConnect.setOnClickListener(v -> {
                // Avisamos al fragmento que queremos ENVIAR SOLICITUD
                listener.onConectarClick(usuario);
            });
        }
    }

    @Override
    public int getItemCount() {
        return listaUsuarios.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProfileNetwork;
        TextView tvNameNetwork, tvJobNetwork;
        Button btnConnect;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProfileNetwork = itemView.findViewById(R.id.imgProfileNetwork);
            tvNameNetwork = itemView.findViewById(R.id.tvNameNetwork);
            tvJobNetwork = itemView.findViewById(R.id.tvJobNetwork);
            btnConnect = itemView.findViewById(R.id.btnConnect);
        }
    }
}