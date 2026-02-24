package com.example.proyectolinkelind;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();

        EditText etNombres = findViewById(R.id.etNombres);
        EditText etApellidoPaterno = findViewById(R.id.etApellidoPaterno);
        EditText etEmail = findViewById(R.id.etEmailRegister);
        EditText etPassword = findViewById(R.id.etPasswordRegister);
        Button btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String nombres = etNombres.getText().toString().trim();
            String apellidos = etApellidoPaterno.getText().toString().trim();
            String nombreCompleto = nombres + " " + apellidos;

            if (!email.isEmpty() && !password.isEmpty() && !nombreCompleto.trim().isEmpty()) {

                // 1. Creamos el usuario en Firebase
                mAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(this, task -> {
                            if (task.isSuccessful()) {
                                FirebaseUser user = mAuth.getCurrentUser();

                                if (user != null) {
                                    // ¡AQUÍ ES EL LUGAR SEGURO! El usuario ya existe, sacamos su ID.
                                    String userId = user.getUid();
                                    FirebaseFirestore db = FirebaseFirestore.getInstance();

                                    // 2. Armamos el paquete de datos para la base de datos
                                    Map<String, Object> datosUsuario = new HashMap<>();
                                    datosUsuario.put("nombre", nombres);
                                    datosUsuario.put("apellidos", apellidos);
                                    datosUsuario.put("titular", "Titular profesional o carrera");
                                    datosUsuario.put("ubicacion", "Ubicación");

                                    // 3. Lo guardamos en Firestore en la colección "Usuarios"
                                    db.collection("Usuarios").document(userId).set(datosUsuario)
                                            .addOnCompleteListener(dbTask -> {
                                                if (dbTask.isSuccessful()) {

                                                    // 4. Actualizamos el perfil básico y cambiamos de pantalla
                                                    UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                                            .setDisplayName(nombreCompleto)
                                                            .build();

                                                    user.updateProfile(profileUpdates).addOnCompleteListener(updateTask -> {
                                                        Toast.makeText(this, "¡Registro Exitoso!", Toast.LENGTH_SHORT).show();
                                                        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                                                        startActivity(intent);
                                                        finish();
                                                    });
                                                } else {
                                                    Toast.makeText(this, "Error al guardar datos: " + dbTask.getException().getMessage(), Toast.LENGTH_LONG).show();
                                                }
                                            });
                                }
                            } else {
                                Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
            } else {
                Toast.makeText(this, "Por favor llena los campos principales", Toast.LENGTH_SHORT).show();
            }
        });
    }
}