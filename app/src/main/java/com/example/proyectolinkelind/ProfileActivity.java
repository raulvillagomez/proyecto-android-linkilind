package com.example.proyectolinkelind;

import android.content.Intent;
import android.os.Bundle;
import android.view.View; // ✨ Importante para poder ocultar/mostrar textos
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    // ✨ Corregimos los nombres de las variables para que coincidan perfectamente
    private TextView tvProfileName, tvProfileHeadline, tvProfileLocation, tvProfileEducation, tvProfileInitial;
    private ImageView ivProfilePhoto;
    private ActivityResultLauncher<Intent> editProfileLauncher;

    private String nombreActual = "";
    private String apellidoActual = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // 1. Vincular vistas usando las variables correctas
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileHeadline = findViewById(R.id.tvProfileHeadline);
        tvProfileLocation = findViewById(R.id.tvProfileLocation);
        tvProfileEducation = findViewById(R.id.tvProfileEducation); // Nuestra nueva vista
        tvProfileInitial = findViewById(R.id.tvProfileInitial);
        ivProfilePhoto = findViewById(R.id.ivProfileImage);

        ImageView ivEdit = findViewById(R.id.ivEditProfile);

        // 2. Cargar datos por primera vez 📥
        cargarDatosDesdeFirestore();

        // 3. Configurar el launcher para cuando volvemos de editar
        editProfileLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        // Al volver con éxito, refrescamos TODO desde la nube
                        cargarDatosDesdeFirestore();
                    }
                }
        );

        ivEdit.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
            intent.putExtra("key_nombre", nombreActual);
            intent.putExtra("key_apellido", apellidoActual);
            editProfileLauncher.launch(intent);
        });
    }

    // Método para consultar la base de datos 🔄
    private void cargarDatosDesdeFirestore() {
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        if (mAuth.getCurrentUser() != null) {
            String userId = mAuth.getCurrentUser().getUid();

            db.collection("Usuarios").document(userId).get()
                    .addOnSuccessListener(documento -> {
                        if (documento.exists()) {
                            nombreActual = documento.getString("nombre");
                            apellidoActual = documento.getString("apellidos");
                            String urlFoto = documento.getString("fotoUrl");

                            // Mostrar nombre y apellido
                            if (nombreActual != null && apellidoActual != null) {
                                tvProfileName.setText(String.format("%s %s", nombreActual, apellidoActual));
                            }

                            // Mostrar titular y ubicación
                            tvProfileHeadline.setText(documento.getString("titular"));
                            tvProfileLocation.setText(documento.getString("ubicacion"));

                            // ✨ AQUÍ SE MANEJA LA EDUCACIÓN ✨
                            String educacion = documento.getString("educacion");
                            if (educacion != null && !educacion.isEmpty()) {
                                tvProfileEducation.setText(educacion);
                                tvProfileEducation.setVisibility(View.VISIBLE); // Se muestra si hay texto
                            } else {
                                tvProfileEducation.setVisibility(View.GONE); // Se oculta si está vacío
                            }

                            // 🖼️ Actualizar la inicial o la foto con Glide
                            if (urlFoto != null && !urlFoto.isEmpty()) {
                                // Si hay URL, usamos Glide
                                if (ivProfilePhoto != null) {
                                    Glide.with(this).load(urlFoto).circleCrop().into(ivProfilePhoto);
                                    ivProfilePhoto.setVisibility(View.VISIBLE);
                                }
                                // Ocultamos la inicial
                                if (tvProfileInitial != null) {
                                    tvProfileInitial.setVisibility(View.GONE);
                                }
                            } else if (nombreActual != null && !nombreActual.isEmpty()) {
                                // Si no hay foto, mostramos la inicial
                                if (tvProfileInitial != null) {
                                    tvProfileInitial.setText(nombreActual.substring(0, 1).toUpperCase());
                                    tvProfileInitial.setVisibility(View.VISIBLE);
                                }
                                if (ivProfilePhoto != null) {
                                    ivProfilePhoto.setVisibility(View.GONE);
                                }
                            }
                        }
                    });
        }
    }
}