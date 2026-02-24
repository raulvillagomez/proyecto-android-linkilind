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

import com.example.proyectolinkelind.R;
import com.example.proyectolinkelind.model.Solicitud;

import java.util.List;

public class SolicitudesAdapter extends RecyclerView.Adapter<SolicitudesAdapter.ViewHolder> {

    private Context context;
    private List<Solicitud> listaSolicitudes;
    private OnSolicitudActionListener listener;

    // Interfaz para detectar cuando presionas Aceptar o Ignorar
    public interface OnSolicitudActionListener {
        void onAceptar(Solicitud solicitud);
        void onIgnorar(Solicitud solicitud);
    }

    public SolicitudesAdapter(Context context, List<Solicitud> listaSolicitudes, OnSolicitudActionListener listener) {
        this.context = context;
        this.listaSolicitudes = listaSolicitudes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_solicitud, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Solicitud solicitud = listaSolicitudes.get(position);

        // Mostramos el nombre de quien te invita
        String nombreCompleto = solicitud.getRemitente().getNombre() + " " + solicitud.getRemitente().getApellidos();
        holder.tvNombre.setText(nombreCompleto);

        // Configurar los botones
        holder.btnAceptar.setOnClickListener(v -> listener.onAceptar(solicitud));
        holder.btnIgnorar.setOnClickListener(v -> listener.onIgnorar(solicitud));
    }

    @Override
    public int getItemCount() {
        return listaSolicitudes.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre;
        ImageView imgFoto;
        Button btnAceptar, btnIgnorar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreSolicitud);
            imgFoto = itemView.findViewById(R.id.imgFotoSolicitud);
            btnAceptar = itemView.findViewById(R.id.btnAceptar);
            btnIgnorar = itemView.findViewById(R.id.btnRechazar);
        }
    }
}