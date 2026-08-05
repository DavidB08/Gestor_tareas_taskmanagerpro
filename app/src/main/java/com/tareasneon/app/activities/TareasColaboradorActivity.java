package com.tareasneon.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.tareasneon.app.R;
import com.tareasneon.app.adapters.TareaAdapter;
import com.tareasneon.app.models.Tarea;
import com.tareasneon.app.models.Usuario;
import com.tareasneon.app.utils.SesionHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Actividad para que el Colaborador vea sus tareas asignadas.
 * Solo puede cambiar estado (En progreso / Completada).
 * NO puede crear, editar ni eliminar tareas.
 */
public class TareasColaboradorActivity extends AppCompatActivity implements TareaAdapter.OnTareaClickListener {

    private RecyclerView recyclerView;
    private TareaAdapter adapter;
    private List<Tarea> tareaList;
    
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String currentUserId;
    
    private TextView emptyStateText;
    private ImageView emptyStateIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tareas_colaborador);
        
        inicializarVistas();
        configurarRecyclerView();
        cargarDatos();
    }
    
    private void inicializarVistas() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        currentUserId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";
        
        recyclerView = findViewById(R.id.recyclerViewTareasColaborador);
        emptyStateText = findViewById(R.id.emptyStateTextColaborador);
        emptyStateIcon = findViewById(R.id.emptyStateIconColaborador);
        
        // Botón cerrar sesión
        findViewById(R.id.btnCerrarSesionColaborador).setOnClickListener(v -> cerrarSesion());
    }
    
    private void configurarRecyclerView() {
        tareaList = new ArrayList<>();
        adapter = new TareaAdapter(this, tareaList, this, false); // false = no mostrar botones editar/eliminar
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }
    
    private void cargarDatos() {
        if (currentUserId.isEmpty()) {
            Toast.makeText(this, "Error: Usuario no identificado", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Escuchar cambios en tiempo real para tareas asignadas al colaborador
        db.collection("tareas")
                .whereEqualTo("asignado_a", currentUserId)
                .orderBy("fecha_creacion", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error al cargar tareas: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    tareaList.clear();
                    if (snapshots != null && !snapshots.isEmpty()) {
                        for (QueryDocumentSnapshot doc : snapshots) {
                            Tarea tarea = doc.toObject(Tarea.class);
                            tarea.setId(doc.getId());
                            tareaList.add(tarea);
                        }
                        mostrarEstadoVacio(false);
                    } else {
                        mostrarEstadoVacio(true);
                    }
                    adapter.notifyDataSetChanged();
                });
    }
    
    private void mostrarEstadoVacio(boolean vacio) {
        if (vacio) {
            recyclerView.setVisibility(View.GONE);
            emptyStateText.setVisibility(View.VISIBLE);
            emptyStateIcon.setVisibility(View.VISIBLE);
            emptyStateText.setText("No tienes tareas asignadas");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyStateText.setVisibility(View.GONE);
            emptyStateIcon.setVisibility(View.GONE);
        }
    }
    
    @Override
    public void onTareaClick(Tarea tarea) {
        // Mostrar detalles o permitir cambio de estado
        mostrarDialogoCambioEstado(tarea);
    }
    
    @Override
    public void onTareaEdit(Tarea tarea) {
        // No hacer nada - colaborador no puede editar
        Toast.makeText(this, "Solo puedes cambiar el estado", Toast.LENGTH_SHORT).show();
    }
    
    @Override
    public void onTareaDelete(Tarea tarea) {
        // No hacer nada - colaborador no puede eliminar
        Toast.makeText(this, "No tienes permiso para eliminar", Toast.LENGTH_SHORT).show();
    }
    
    private void mostrarDialogoCambioEstado(Tarea tarea) {
        String[] opciones = {"En progreso", "Completada"};
        
        new AlertDialog.Builder(this)
                .setTitle("Actualizar estado")
                .setItems(opciones, (dialog, which) -> {
                    String nuevoEstado = which == 0 ? "En progreso" : "Completada";
                    actualizarEstadoTarea(tarea, nuevoEstado);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
    
    private void actualizarEstadoTarea(Tarea tarea, String nuevoEstado) {
        db.collection("tareas").document(tarea.getId())
                .update("estado", nuevoEstado)
                .addOnSuccessListener(aVoid -> 
                    Toast.makeText(this, "Estado actualizado", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e -> 
                    Toast.makeText(this, "Error al actualizar: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
    
    private void cerrarSesion() {
        new AlertDialog.Builder(this)
                .setTitle("Cerrar Sesión")
                .setMessage("¿Estás seguro de que deseas cerrar sesión?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    auth.signOut();
                    SesionHelper.limpiarSesion(this);
                    Intent intent = new Intent(TareasColaboradorActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }
}
