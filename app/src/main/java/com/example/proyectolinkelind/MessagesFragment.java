package com.example.proyectolinkelind;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectolinkelind.adapter.InboxAdapter;
import com.example.proyectolinkelind.model.Usuario;
import com.example.proyectolinkelind.ui.Chat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MessagesFragment extends Fragment {

    private InboxAdapter inboxAdapter;
    private List<Usuario> listaContactos;
    private String miId;
    private FirebaseFirestore db;

    public MessagesFragment() { }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_messages, container, false);

        db = FirebaseFirestore.getInstance();
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            miId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }

        Button btnPrioritarios = view.findViewById(R.id.btnPrioritarios);
        btnPrioritarios.setOnClickListener(this::mostrarMenuPopup);

        RecyclerView recyclerView = view.findViewById(R.id.rvMessagesList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        listaContactos = new ArrayList<>();

        // Conectamos el Fragmento con el Adaptador y definimos qué pasa al hacer clic
        inboxAdapter = new InboxAdapter(listaContactos, usuario -> {
            Intent intent = new Intent(getContext(), Chat.class);
            intent.putExtra("idDestino", usuario.getId());
            intent.putExtra("nombreDestino", usuario.getNombre() + " " + usuario.getApellidos());
            startActivity(intent);
        });

        recyclerView.setAdapter(inboxAdapter);
        cargarContactosDesdeFirebase();

        return view;
    }

    private void mostrarMenuPopup(View v) {
        PopupMenu popup = new PopupMenu(getContext(), v);
        popup.getMenuInflater().inflate(R.menu.menu_prioritarios, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            Toast.makeText(getContext(), "Filtro: " + item.getTitle(), Toast.LENGTH_SHORT).show();
            return true;
        });
        popup.show();
    }

    private void cargarContactosDesdeFirebase() {
        db.collection("Usuarios").addSnapshotListener((value, error) -> {
            if (error != null) return;
            if (value != null) {
                listaContactos.clear();
                for (QueryDocumentSnapshot doc : value) {
                    Usuario usuario = doc.toObject(Usuario.class);
                    usuario.setId(doc.getId());
                    if (!usuario.getId().equals(miId)) {
                        listaContactos.add(usuario);
                    }
                }
                inboxAdapter.notifyDataSetChanged();
            }
        });
    }
}