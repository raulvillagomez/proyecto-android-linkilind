package com.example.proyectolinkelind;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth; // IMPORTANTE

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth; // El motor de Firebase

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvGoToRegister = findViewById(R.id.tvGoToRegister);

        // Botón de Iniciar Sesión
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (!email.isEmpty() && !password.isEmpty()) {
                // AQUÍ FIREBASE REVISA TUS DATOS
                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(this, task -> {
                            if (task.isSuccessful()) {
                                // CAMBIO: Ahora nos manda a MainActivity para cargar las barras y el inicio
                                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(this, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                            }
                        });
            } else {
                Toast.makeText(this, "Por favor llena todos los campos", Toast.LENGTH_SHORT).show();
            }
        });

        // Texto para ir a Registrarse
        tvGoToRegister.setOnClickListener(v -> {
            // CAMBIO: Ahora te lleva a la pantalla de registro correctamente
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            finish();
        });
    }
    @Override
    protected void onStart() {
        super.onStart();
        // Revisamos si Firebase recuerda que este usuario ya entró antes
        com.google.firebase.auth.FirebaseUser currentUser = mAuth.getCurrentUser();

        if(currentUser != null){
            // Si ya tiene sesión activa, lo mandamos directo a la sala principal
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }
}