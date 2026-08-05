package com.tareasneon.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.tareasneon.app.R;
import com.tareasneon.app.utils.SesionHelper;

/**
 * AdminDashboardActivity - Pantalla 3: Panel Administrador
 */
public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvUsuarioHeader, tvUsuariosCount, tvTareasPendientes, tvCompletadas, tvVencidas;
    private MaterialCardView cardUsuarios, cardTareasPendientes, cardCompletadas, cardVencidas;
    private Button btnUsuarios, btnTareas, btnCerrarSesion;
    
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private String uidActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        
        inicializarVistas();
        configurarListeners();
        cargarDatosUsuario();
        configurarSnapshotsTiempoReal();
    }

    private void inicializarVistas() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        uidActual = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";
        
        tvUsuarioHeader = findViewById(R.id.tvUsuarioHeader);
        tvUsuariosCount = findViewById(R.id.tvUsuariosCount);
        tvTareasPendientes = findViewById(R.id.tvTareasPendientes);
        tvCompletadas = findViewById(R.id.tvCompletadas);
        tvVencidas = findViewById(R.id.tvVencidas);
        
        cardUsuarios = findViewById(R.id.cardUsuarios);
        cardTareasPendientes = findViewById(R.id.cardTareasPendientes);
        cardCompletadas = findViewById(R.id.cardCompletadas);
        cardVencidas = findViewById(R.id.cardVencidas);
        
        btnUsuarios = findViewById(R.id.btnUsuarios);
        btnTareas = findViewById(R.id.btnTareas);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
    }

    private void configurarListeners() {
        btnUsuarios.setOnClickListener(v -> {
            startActivity(new Intent(this, UsuariosActivity.class));
        });
        
        btnTareas.setOnClickListener(v -> {
            startActivity(new Intent(this, TareasAdminActivity.class));
        });
        
        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());
    }

    private void cargarDatosUsuario() {
        if (uidActual.isEmpty()) return;
        
        db.collection("usuarios").document(uidActual)
            .addSnapshotListener(new EventListener<DocumentSnapshot>() {
                @Override
                public void onEvent(@Nullable DocumentSnapshot value, @Nullable Exception error) {
                    if (error != null) return;
                    
                    if (value != null && value.exists()) {
                        String nombre = value.getString("nombre");
                        tvUsuarioHeader.setText(nombre != null ? nombre : "Administrador");
                    }
                }
            });
    }

    private void configurarSnapshotsTiempoReal() {
        // Contar usuarios
        db.collection("usuarios")
            .addSnapshotListener(new EventListener<QuerySnapshot>() {
                @Override
                public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable Exception error) {
                    if (error != null) return;
                    if (snapshots != null) {
                        tvUsuariosCount.setText(String.valueOf(snapshots.size()));
                    }
                }
            });
        
        // Contar tareas pendientes
        db.collection("tareas")
            .whereEqualTo("estado", "Pendiente")
            .addSnapshotListener(new EventListener<QuerySnapshot>() {
                @Override
                public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable Exception error) {
                    if (error != null) return;
                    if (snapshots != null) {
                        tvTareasPendientes.setText(String.valueOf(snapshots.size()));
                    }
                }
            });
        
        // Contar tareas completadas
        db.collection("tareas")
            .whereEqualTo("estado", "Completada")
            .addSnapshotListener(new EventListener<QuerySnapshot>() {
                @Override
                public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable Exception error) {
                    if (error != null) return;
                    if (snapshots != null) {
                        tvCompletadas.setText(String.valueOf(snapshots.size()));
                    }
                }
            });
        
        // Contar tareas vencidas (fecha_limite < hoy y estado != Completada)
        db.collection("tareas")
            .whereLessThan("estado", "Completada")
            .addSnapshotListener(new EventListener<QuerySnapshot>() {
                @Override
                public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable Exception error) {
                    if (error != null) return;
                    if (snapshots != null) {
                        // Filtrar las vencidas en el cliente
                        long vencidas = 0;
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            // Lógica simplificada - en producción verificar fecha
                            vencidas++;
                        }
                        tvVencidas.setText(String.valueOf(vencidas));
                    }
                }
            });
    }

    private void cerrarSesion() {
        SesionHelper.limpiarSesion(this);
        auth.signOut();
        
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
