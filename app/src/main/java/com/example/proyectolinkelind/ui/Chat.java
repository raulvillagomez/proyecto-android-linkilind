package com.example.proyectolinkelind.ui;

import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectolinkelind.R;
import com.example.proyectolinkelind.model.Mensaje;
import com.example.proyectolinkelind.adapter.ChatAdapter;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class Chat extends AppCompatActivity {

    private String idDestino, nombreDestino;
    private String miId;
    private FirebaseFirestore db;

    private EditText etMensaje;
    private ImageButton btnEnviar;
    private RecyclerView rvMensajes;
    private ChatAdapter adapter;
    private List<Mensaje> listaMensajes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        db = FirebaseFirestore.getInstance();

        // 1. Validar Usuario Autenticado
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Sesión no válida", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        miId = user.getUid();

        // 2. Recuperar Datos del Intent
        idDestino = getIntent().getStringExtra("idDestino");
        nombreDestino = getIntent().getStringExtra("nombreDestino");

        // Log de ayuda para depuración
        Log.d("CHAT_DEBUG", "Mi ID: " + miId + " | Destino ID: " + idDestino);

        if (idDestino == null || idDestino.isEmpty()) {
            Toast.makeText(this, "Error: ID de destino no encontrado", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // 3. Configurar Toolbar
        Toolbar toolbar = findViewById(R.id.toolbarChat);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(nombreDestino != null ? nombreDestino : "Chat");
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
        }

        // 4. Inicializar Vistas y Adaptador
        rvMensajes = findViewById(R.id.rvMensajes);
        etMensaje = findViewById(R.id.etMensajeChat);
        btnEnviar = findViewById(R.id.btnEnviar);

        listaMensajes = new ArrayList<>();
        adapter = new ChatAdapter(listaMensajes, miId);

        rvMensajes.setLayoutManager(new LinearLayoutManager(this));
        rvMensajes.setAdapter(adapter);

        btnEnviar.setOnClickListener(v -> {
            String texto = etMensaje.getText().toString().trim();
            if (!texto.isEmpty()) {
                enviarMensaje(texto);
            }
        });

        escucharMensajes();
    }

    private void escucharMensajes() {
        // Escuchamos la colección "Mensajes" (tal cual tus reglas de Firebase)
        db.collection("Mensajes")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e("FIRESTORE_ERROR", "Error al leer mensajes: " + error.getMessage());
                        return;
                    }

                    if (value != null) {
                        listaMensajes.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            Mensaje m = doc.toObject(Mensaje.class);
                            if (m != null) {
                                String emisor = m.getEmisorId();
                                String receptor = m.getReceptorId();

                                // Solo mostramos mensajes que pertenecen a esta conversación específica
                                if (emisor != null && receptor != null) {
                                    boolean esMioParaTi = emisor.equals(miId) && receptor.equals(idDestino);
                                    boolean esTuyoParaMi = emisor.equals(idDestino) && receptor.equals(miId);

                                    if (esMioParaTi || esTuyoParaMi) {
                                        listaMensajes.add(m);
                                    }
                                }
                            }
                        }
                        adapter.notifyDataSetChanged();
                        // Autoscroll al último mensaje recibido
                        if (!listaMensajes.isEmpty()) {
                            rvMensajes.scrollToPosition(listaMensajes.size() - 1);
                        }
                    }
                });
    }

    private void enviarMensaje(String texto) {
        // Usamos el constructor de tu modelo Mensaje.java
        Mensaje m = new Mensaje(miId, idDestino, texto, System.currentTimeMillis());

        db.collection("Mensajes").add(m)
                .addOnSuccessListener(doc -> {
                    etMensaje.setText(""); // Limpiar el campo
                })
                .addOnFailureListener(e -> {
                    Log.e("ENVIO_ERROR", "Error: " + e.getMessage());
                    Toast.makeText(this, "Error al enviar", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}