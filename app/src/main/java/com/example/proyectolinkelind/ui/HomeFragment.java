package com.example.proyectolinkelind.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectolinkelind.R;
import com.example.proyectolinkelind.adapter.PostAdapter;
import com.example.proyectolinkelind.model.Post;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private RecyclerView recyclerView;
    private PostAdapter postAdapter;
    private List<Post> postList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflar el diseño de fragment_home.xml
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Conectar el RecyclerView
        recyclerView = view.findViewById(R.id.recyclerViewHome);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setHasFixedSize(true);

        // Inicializar la lista y el adaptador
        postList = new ArrayList<>();
        postAdapter = new PostAdapter(postList);
        recyclerView.setAdapter(postAdapter);

        // Cargar datos de prueba (para ver si funciona)
        cargarDatosDePrueba();

        return view;
    }

    private void cargarDatosDePrueba() {
        // Creamos publicaciones falsas para probar
        postList.add(new Post("1", "user1", "Juan Pérez", "Android Developer | Java", "¡Hola red! Estoy buscando nuevas oportunidades en desarrollo móvil. #OpenToWork", null, System.currentTimeMillis()));
        postList.add(new Post("2", "user2", "María López", "Tech Recruiter", "Estamos contratando desarrolladores Junior. Envíame tu CV.", null, System.currentTimeMillis()));
        postList.add(new Post("3", "user3", "Carlos Ruiz", "Estudiante", "Acabo de terminar mi primer proyecto en Android Studio. ¡Miren qué genial!", null, System.currentTimeMillis()));

        // Avisamos al adaptador que hay datos nuevos
        postAdapter.notifyDataSetChanged();
    }
}