package com.example.proyectolinkelind;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.MenuItem;
import android.widget.ImageView;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.FirebaseAuth;

// Importaciones de tus fragmentos
import com.example.proyectolinkelind.ui.HomeFragment;
import com.example.proyectolinkelind.NetworkFragment;
import com.example.proyectolinkelind.MessagesFragment; // ✨ Importamos tu nueva pantalla de mensajes

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ImageView profileIcon = findViewById(R.id.img_profile_top);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            String nombreUsuario = user.getDisplayName();

            if (nombreUsuario != null && !nombreUsuario.isEmpty()) {

                String nombreParaUrl = nombreUsuario.replace(" ", "+");

                Glide.with(this)
                        .load("https://ui-avatars.com/api/?name=" + nombreParaUrl + "&background=random&size=200&color=fff")
                        .circleCrop()
                        .into(profileIcon);
            }
        }

        profileIcon.setOnClickListener(v -> {
            showPopupMenu(v);
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selectedFragment = null;
                int itemId = item.getItemId();

                if (itemId == R.id.nav_inicio) {
                    selectedFragment = new HomeFragment();
                } else if (itemId == R.id.nav_red) {
                    selectedFragment = new NetworkFragment();
                } else if (itemId == R.id.navigation_messages) { // ✨ AQUÍ CONECTAMOS EL BOTÓN DE MENSAJES
                    selectedFragment = new MessagesFragment();
                } else if (itemId == R.id.nav_yo) {
                    Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                    startActivity(intent);
                    return false;
                }

                if (selectedFragment != null) {
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, selectedFragment)
                            .commit();
                }
                return true;
            }
        });

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
        }
    }

    private void showPopupMenu(View view) {
        android.widget.PopupMenu popup = new android.widget.PopupMenu(MainActivity.this, view);
        popup.getMenuInflater().inflate(R.menu.profile_popup_menu, popup.getMenu());

        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });

        popup.show();
    }
}