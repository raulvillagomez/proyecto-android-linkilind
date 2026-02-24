package com.example.proyectolinkelind;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectolinkelind.adapter.NetworkAdapter;
import com.example.proyectolinkelind.adapter.SolicitudesAdapter;
import com.example.proyectolinkelind.model.Solicitud;
import com.example.proyectolinkelind.model.Usuario;
import com.example.proyectolinkelind.ui.Chat;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class NetworkFragment extends Fragment {

    private NetworkAdapter adapterRed;
    private List<Usuario> userList;
    private SolicitudesAdapter adapterSolicitudes;
    private List<Solicitud> listaSolicitudes;
    private TextView tvTituloInvitaciones;
    private FirebaseFirestore db;
    private String miId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_network, container, false);

        db = FirebaseFirestore.getInstance();
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            miId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }

        // 1. Configurar Invitaciones
        tvTituloInvitaciones = view.findViewById(R.id.tvTituloInvitaciones);
        RecyclerView recyclerViewSolicitudes = view.findViewById(R.id.recyclerViewSolicitudes);
        recyclerViewSolicitudes.setLayoutManager(new LinearLayoutManager(getContext()));

        listaSolicitudes = new ArrayList<>();
        adapterSolicitudes = new SolicitudesAdapter(getContext(), listaSolicitudes, new SolicitudesAdapter.OnSolicitudActionListener() {
            @Override
            public void onAceptar(Solicitud solicitud) {
                responderSolicitud(solicitud, "aceptado");
            }

            @Override
            public void onIgnorar(Solicitud solicitud) {
                responderSolicitud(solicitud, "rechazado");
            }
        });
        recyclerViewSolicitudes.setAdapter(adapterSolicitudes);

        // 2. Configurar Red
        RecyclerView recyclerViewNetwork = view.findViewById(R.id.recyclerViewNetwork);
        recyclerViewNetwork.setLayoutManager(new GridLayoutManager(getContext(), 2));

        userList = new ArrayList<>();
        adapterRed = new NetworkAdapter(getContext(), userList, new NetworkAdapter.OnUserClickListener() {
            @Override
            public void onConectarClick(Usuario usuario) {
                enviarSolicitudAmistad(usuario);
            }

            @Override
            public void onContactarClick(Usuario usuario) {
                abrirPantallaDeChat(usuario);
            }
        });
        recyclerViewNetwork.setAdapter(adapterRed);

        cargarSolicitudesPendientes();
        cargarUsuariosYVerificarContactos();

        return view;
    }

    private void abrirPantallaDeChat(Usuario usuarioDestino) {
        if (usuarioDestino.getId() == null) {
            Toast.makeText(getContext(), "Error: ID no encontrado", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(getContext(), Chat.class);
        intent.putExtra("idDestino", usuarioDestino.getId());
        intent.putExtra("nombreDestino", usuarioDestino.getNombre() + " " + usuarioDestino.getApellidos());
        startActivity(intent);
    }

    @SuppressLint("NotifyDataSetChanged")
    private void cargarUsuariosYVerificarContactos() {
        if (miId == null) return;

        Task<QuerySnapshot> t1 = db.collection("Solicitudes").whereEqualTo("remitenteId", miId).whereEqualTo("estado", "aceptado").get();
        Task<QuerySnapshot> t2 = db.collection("Solicitudes").whereEqualTo("receptorId", miId).whereEqualTo("estado", "aceptado").get();

        Tasks.whenAllSuccess(t1, t2).addOnSuccessListener(listas -> {
            Set<String> idsAmigos = new HashSet<>();
            QuerySnapshot res1 = (QuerySnapshot) listas.get(0);
            QuerySnapshot res2 = (QuerySnapshot) listas.get(1);

            for (DocumentSnapshot d : res1.getDocuments()) idsAmigos.add(d.getString("receptorId"));
            for (DocumentSnapshot d : res2.getDocuments()) idsAmigos.add(d.getString("remitenteId"));

            db.collection("Usuarios").get().addOnSuccessListener(snapshots -> {
                userList.clear();
                for (DocumentSnapshot doc : snapshots) {
                    if (!doc.getId().equals(miId)) {
                        Usuario u = new Usuario(
                                doc.getId(),
                                doc.getString("nombre"),
                                doc.getString("apellidos"),
                                doc.getString("titular"),
                                doc.getString("fotoUrl")
                        );
                        if (idsAmigos.contains(u.getId())) u.setEsContacto(true);
                        userList.add(u);
                    }
                }
                adapterRed.notifyDataSetChanged();
            });
        });
    }

    @SuppressLint("NotifyDataSetChanged")
    private void cargarSolicitudesPendientes() {
        if (miId == null) return;
        db.collection("Solicitudes")
                .whereEqualTo("receptorId", miId)
                .whereEqualTo("estado", "pendiente")
                .get()
                .addOnSuccessListener(snapshots -> {
                    listaSolicitudes.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        String remitenteId = doc.getString("remitenteId");
                        String idDoc = doc.getId();

                        db.collection("Usuarios").document(remitenteId).get().addOnSuccessListener(dUser -> {
                            if (dUser.exists()) {
                                Usuario r = new Usuario(dUser.getId(), dUser.getString("nombre"), dUser.getString("apellidos"), dUser.getString("titular"), dUser.getString("fotoUrl"));
                                listaSolicitudes.add(new Solicitud(idDoc, r));
                                adapterSolicitudes.notifyDataSetChanged();
                                tvTituloInvitaciones.setVisibility(View.VISIBLE);
                            }
                        });
                    }
                    if (snapshots.isEmpty()) tvTituloInvitaciones.setVisibility(View.GONE);
                });
    }

    private void responderSolicitud(Solicitud s, String estado) {
        db.collection("Solicitudes").document(s.getIdDocumento()).update("estado", estado)
                .addOnSuccessListener(v -> {
                    listaSolicitudes.remove(s);
                    adapterSolicitudes.notifyDataSetChanged();
                    if (listaSolicitudes.isEmpty()) tvTituloInvitaciones.setVisibility(View.GONE);
                    cargarUsuariosYVerificarContactos();
                });
    }

    private void enviarSolicitudAmistad(Usuario u) {
        if (miId == null) return;
        java.util.Map<String, Object> sol = new java.util.HashMap<>();
        sol.put("remitenteId", miId);
        sol.put("receptorId", u.getId());
        sol.put("estado", "pendiente");
        sol.put("timestamp", com.google.firebase.firestore.FieldValue.serverTimestamp());

        db.collection("Solicitudes").add(sol).addOnSuccessListener(ref ->
                Toast.makeText(getContext(), "Solicitud enviada", Toast.LENGTH_SHORT).show());
    }
}