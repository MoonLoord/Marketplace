package com.example.garmadon;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.textfield.TextInputEditText;

// 🔹 Firebase
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.AuthResult;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private Button btnLogin;
    private TextView tvIrRegistro;

    // 🔹 Firebase Auth
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 🔹 Inicialización de Firebase
        mAuth = FirebaseAuth.getInstance();

        // 1. Inicialización de Vistas
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvIrRegistro = findViewById(R.id.tv_link_registro);

        // A. Botón de Login (Ahora con Firebase Auth real)
        btnLogin.setOnClickListener(v -> {
            if (validarCampos()) {
                iniciarSesionConFirebase();
            }
        });

        // B. Navegación a la pantalla de Registro
        tvIrRegistro.setOnClickListener(v -> irARegistro());
    }

    // 🔹 Persistencia de sesión: si ya está logueado, lo lleva directo al Home
    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            irAHome();
        }
    }

    // 🔹 Función de inicio de sesión con Firebase
    private void iniciarSesionConFirebase() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(LoginActivity.this,
                                    "¡Bienvenido!", Toast.LENGTH_SHORT).show();
                            irAHome();
                        } else {
                            // Error al iniciar sesión
                            Toast.makeText(LoginActivity.this,
                                    "Fallo la autenticación: Usuario no registrado o contraseña incorrecta.",
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    // ✅ Validación de campos (mantiene tu estructura original)
    private boolean validarCampos() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validación de email
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Ingrese un email válido.");
            return false;
        }

        // Validación de contraseña
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("La contraseña es obligatoria.");
            return false;
        }

        return true;
    }

    // 🔹 Redirección a la pantalla principal (HomeActivity)
    public void irAHome() {
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // 🔹 Redirección a la pantalla de registro (RegistroActivity)
    private void irARegistro() {
        Intent intent = new Intent(LoginActivity.this, RegistroActivity.class);
        startActivity(intent);
    }
}
