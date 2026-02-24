package com.example.proyectolinkelind;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    // ✨ NUEVO: Añadimos las variables para los nuevos campos
    private TextInputEditText etName, etLastName, etTitular, etEducacion, etPais, etCiudad;
    private Button btnSave;
    private ImageView ivEditProfilePhoto, ivAvatar1, ivAvatar2;

    private String urlParaFirestore = "";
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private ActivityResultLauncher<String> galleryLauncher;
    private Uri imageUri;

    private static final String AVATAR_1_URL = "https://cdn-icons-png.flaticon.com/512/3135/3135715.png";
    private static final String AVATAR_2_URL = "https://cdn-icons-png.flaticon.com/512/3135/3135768.png";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // Vincular vistas antiguas
        ivAvatar1 = findViewById(R.id.ivAvatar1);
        ivAvatar2 = findViewById(R.id.ivAvatar2);
        etName = findViewById(R.id.etEditName);
        etLastName = findViewById(R.id.etEditLastName);
        btnSave = findViewById(R.id.btnSaveProfile);
        ivEditProfilePhoto = findViewById(R.id.ivEditProfilePhoto);

        // ✨ NUEVO: Vincular las nuevas vistas
        etTitular = findViewById(R.id.etEditTitular);
        etEducacion = findViewById(R.id.etEditEducacion);
        etPais = findViewById(R.id.etEditPais);
        etCiudad = findViewById(R.id.etEditCiudad);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        Glide.with(this).load(AVATAR_1_URL).circleCrop().into(ivAvatar1);
        Glide.with(this).load(AVATAR_2_URL).circleCrop().into(ivAvatar2);

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        imageUri = uri;
                        ivEditProfilePhoto.setImageURI(uri);
                        Toast.makeText(this, "Foto seleccionada (Local)", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        ivEditProfilePhoto.setOnClickListener(v -> galleryLauncher.launch("image/*"));
        ivAvatar1.setOnClickListener(v -> seleccionarAvatar(AVATAR_1_URL));
        ivAvatar2.setOnClickListener(v -> seleccionarAvatar(AVATAR_2_URL));

        cargarDatosUsuario();

        btnSave.setOnClickListener(v -> {
            if (imageUri != null) {
                Toast.makeText(this, "La subida de galería requiere Plan Blaze. Usa los avatares.", Toast.LENGTH_LONG).show();
            } else {
                ejecutarGuardado();
            }
        });
    }

    private void seleccionarAvatar(String urlAvatar) {
        urlParaFirestore = urlAvatar;
        imageUri = null;
        Glide.with(this).load(urlAvatar).circleCrop().into(ivEditProfilePhoto);
    }

    private void cargarDatosUsuario() {
        if (mAuth.getCurrentUser() != null) {
            String userId = mAuth.getCurrentUser().getUid();
            db.collection("Usuarios").document(userId).get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            etName.setText(doc.getString("nombre"));
                            etLastName.setText(doc.getString("apellidos"));
                            urlParaFirestore = doc.getString("fotoUrl");

                            // ✨ NUEVO: Cargar los datos adicionales si ya existen
                            etTitular.setText(doc.getString("titular"));
                            etEducacion.setText(doc.getString("educacion"));
                            etPais.setText(doc.getString("pais"));
                            etCiudad.setText(doc.getString("ciudad"));

                            if (urlParaFirestore != null && !urlParaFirestore.isEmpty()) {
                                Glide.with(this).load(urlParaFirestore).circleCrop().into(ivEditProfilePhoto);
                            }
                        }
                    });
        }
    }

    private void ejecutarGuardado() {
        String nom = etName.getText().toString().trim();
        String ape = etLastName.getText().toString().trim();

        // ✨ NUEVO: Obtener los textos de los nuevos campos
        String titular = etTitular.getText().toString().trim();
        String educacion = etEducacion.getText().toString().trim();
        String pais = etPais.getText().toString().trim();
        String ciudad = etCiudad.getText().toString().trim();

        // Vamos a unir País y Ciudad en un solo texto llamado "ubicacion" para que sea
        // más fácil de mostrar en tu ProfileActivity (como "Culiacán, SIN, México")
        String ubicacionCompleta = "";
        if (!ciudad.isEmpty() && !pais.isEmpty()) {
            ubicacionCompleta = ciudad + ", " + pais;
        } else if (!ciudad.isEmpty()) {
            ubicacionCompleta = ciudad;
        } else {
            ubicacionCompleta = pais;
        }

        String userId = mAuth.getCurrentUser().getUid();

        Map<String, Object> datos = new HashMap<>();
        datos.put("nombre", nom);
        datos.put("apellidos", ape);
        datos.put("fotoUrl", urlParaFirestore);

        // ✨ NUEVO: Guardar en la base de datos
        datos.put("titular", titular);
        datos.put("educacion", educacion);
        datos.put("pais", pais);
        datos.put("ciudad", ciudad);
        datos.put("ubicacion", ubicacionCompleta); // Tu ProfileActivity leerá este campo

        db.collection("Usuarios").document(userId).update(datos)
                .addOnSuccessListener(aVoid -> {
                    setResult(RESULT_OK);
                    Toast.makeText(this, "¡Perfil actualizado!", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }
}