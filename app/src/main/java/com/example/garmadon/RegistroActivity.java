package com.example.garmadon;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class RegistroActivity extends AppCompatActivity {

    private TextInputEditText etNombre;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private Button btnRegistro;
    private TextView tvIrLogin;

    // 🔹 Instancias de Firebase añadidas del segundo código
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        // 🔹 Inicialización de Firebase (añadido)
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // 1. Inicialización de Vistas
        etNombre = findViewById(R.id.et_nombre);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnRegistro = findViewById(R.id.btn_registro);
        tvIrLogin = findViewById(R.id.tv_link_login);

        // A. Botón de Registro
        btnRegistro.setOnClickListener(v -> {
            if (validarCampos()) {
                // 🔹 En lugar de solo mostrar un Toast, ahora llamamos a Firebase
                registrarUsuario();
            }
        });

        // B. Navegación a la pantalla de Login
        tvIrLogin.setOnClickListener(v -> irALogin());
    }

    // 🔹 Nueva función: Registrar usuario en Firebase Authentication + Database
    private void registrarUsuario() {
        final String nombre = etNombre.getText().toString().trim();
        final String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Crear usuario en Firebase Authentication
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Registro exitoso en FirebaseAuth
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            guardarDatosUsuario(user.getUid(), nombre, email);
                        }

                        Toast.makeText(RegistroActivity.this,
                                "¡Registro exitoso! Bienvenido.",
                                Toast.LENGTH_SHORT).show();

                        irALogin();
                    } else {
                        // Si falla el registro
                        String errorMessage = task.getException() != null
                                ? task.getException().getMessage()
                                : "Error de registro desconocido.";
                        Toast.makeText(RegistroActivity.this,
                                "Falló el registro: " + errorMessage,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // 🔹 Nueva función: Guardar datos del usuario en Realtime Database
    private void guardarDatosUsuario(String uid, String nombre, String email) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("nombre", nombre);
        userData.put("email", email);
        userData.put("fecha_creacion", System.currentTimeMillis());

        mDatabase.child("users").child(uid).setValue(userData)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Toast.makeText(RegistroActivity.this,
                                "Advertencia: No se pudieron guardar los datos del perfil.",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // Validación de campos (se mantiene tu versión original)
    private boolean validarCampos() {
        String nombre = etNombre.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)) {
            etNombre.setError("El nombre es obligatorio.");
            return false;
        }

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Ingrese un email válido.");
            return false;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            etPassword.setError("La contraseña debe tener al menos 6 caracteres.");
            return false;
        }

        return true;
    }

    // Navegación al LoginActivity (manteniendo tu estructura)
    private void irALogin() {
        Intent intent = new Intent(RegistroActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}
