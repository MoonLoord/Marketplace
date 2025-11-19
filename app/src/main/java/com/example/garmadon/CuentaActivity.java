package com.example.garmadon;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class CuentaActivity extends AppCompatActivity {

    // Vistas para los datos
    private TextView tvValorNombres;
    private TextView tvValorEmail;
    private TextView tvValorMiembro;
    private TextView tvValorTelefono;
    private TextView tvValorEstado;

    // Botones de Opciones
    private MaterialButton btnEditarPerfil;
    private MaterialButton btnCambiarPassword;
    private MaterialButton btnEliminarAnuncios;
    private MaterialButton btnCerrarSesion;

    // --- AGREGADO: Firebase Auth ---
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cuenta);

        // --- AGREGADO: Inicializar Firebase Auth ---
        mAuth = FirebaseAuth.getInstance();

        // 1. Configurar la Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar_cuenta);
        setSupportActionBar(toolbar);

        // 2. Inicializar Vistas de Información
        inicializarVistasInformacion();

        // 3. Cargar Datos desde Firebase (remplaza los datos estáticos)
        cargarDatosPerfil();

        // 4. Inicializar y Configurar Listeners para los Botones
        inicializarBotonesOpciones();
        configurarListenersBotones();

        // Configuración de la Cabecera
        configurarCabecera();
    }

    private void inicializarVistasInformacion() {
        tvValorNombres = findViewById(R.id.tv_valor_nombres);
        tvValorEmail = findViewById(R.id.tv_valor_email);
        tvValorMiembro = findViewById(R.id.tv_valor_miembro);
        tvValorTelefono = findViewById(R.id.tv_valor_telefono);
        tvValorEstado = findViewById(R.id.tv_valor_estado);
    }

    // --- AGREGADO COMPLETO: Cargar datos reales desde Firebase ---
    private void cargarDatosPerfil() {

        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) {
            tvValorEstado.setText("No autenticado");
            return;
        }

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("users");
        ref.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                String nombres = snapshot.child("nombre").getValue(String.class);
                String email = snapshot.child("email").getValue(String.class);
                String tiempoStr = snapshot.child("tiempo").getValue(String.class);
                String telefono = snapshot.child("telefono").getValue(String.class);
                String codTelefono = snapshot.child("codigoTelefono").getValue(String.class);

                // Manejo de nulos
                nombres = nombres != null ? nombres : "No disponible";
                email = email != null ? email : "No disponible";
                telefono = telefono != null ? telefono : "No disponible";
                codTelefono = codTelefono != null ? codTelefono : "";

                String estado = "Verificado";

                // Parse de fecha
                if (tiempoStr == null || tiempoStr.equals("null") || tiempoStr.isEmpty()) {
                    tiempoStr = "0";
                }
                long tiempoLong;
                try {
                    tiempoLong = Long.parseLong(tiempoStr);
                } catch (NumberFormatException e) {
                    tiempoLong = 0L;
                }

                // Si tienes método de fecha -> agregar aquí
                // String fechaMiembro = Constantes.obtenerFecha(tiempoLong);

                String cod_tel_completo = codTelefono + telefono;
                if (cod_tel_completo.isEmpty()) cod_tel_completo = "No disponible";

                // Colocar valores
                tvValorNombres.setText(nombres);
                tvValorEmail.setText(email);
                tvValorTelefono.setText(cod_tel_completo);
                tvValorEstado.setText(estado);
                // tvValorMiembro.setText(fechaMiembro);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tvValorNombres.setText("Error al cargar datos.");
                tvValorEstado.setText("Error");
            }
        });
    }

    private void inicializarBotonesOpciones() {
        btnEditarPerfil = findViewById(R.id.btn_editar_perfil);
        btnCambiarPassword = findViewById(R.id.btn_cambiar_password);
        btnEliminarAnuncios = findViewById(R.id.btn_eliminar_anuncios);
        btnCerrarSesion = findViewById(R.id.btn_cerrar_sesion);
    }

    private void configurarListenersBotones() {

        btnEditarPerfil.setOnClickListener(v -> {
            startActivity(new Intent(CuentaActivity.this, EditarPerfilActivity.class));
        });

        btnCambiarPassword.setOnClickListener(v -> {
            startActivity(new Intent(CuentaActivity.this, CambiarPasswordActivity.class));
        });

        btnEliminarAnuncios.setOnClickListener(v -> {
            Toast.makeText(this, "Mostrar diálogo de confirmación para eliminar anuncios", Toast.LENGTH_SHORT).show();
        });

        // --- AGREGADO: cerrar sesión real ---
        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());
    }

    private void configurarCabecera() {
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }

    // --- AGREGADO: lógica completa de cierre de sesión ---
    private void cerrarSesion() {
        mAuth.signOut();
        Toast.makeText(this, "Sesión cerrada con éxito.", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(CuentaActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
