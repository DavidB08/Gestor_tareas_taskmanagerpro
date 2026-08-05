package com.tareasneon.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.tareasneon.app.R;
import com.tareasneon.app.adapters.TareaAdapter;
import com.tareasneon.app.models.Tarea;
import com.tareasneon.app.utils.SesionHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Actividad para que el Usuario vea SUS tareas creadas.
 * Puede crear, editar y eliminar solo sus propias tareas.
 */
public class MisTareasActivity extends AppCompatActivity implements TareaAdapter.OnTareaClickListener {

    private RecyclerView recyclerView;
    private TareaAdapter adapter;
    private List<Tarea> tareaList;
    
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String currentUserId;
    
    private TextView emptyStateText;
    private ImageView emptyStateIcon;
    private FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_tareas);
        
        inicializarVistas();
        configurarRecyclerView();
        cargarDatos();
    }
    
    private void inicializarVistas() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        currentUserId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";
        
        recyclerView = findViewById(R.id.recyclerViewMisTareas);
        emptyStateText = findViewById(R.id.emptyStateTextMisTareas);
        emptyStateIcon = findViewById(R.id.emptyStateIconMisTareas);
        fabAdd = findViewById(R.id.fabAddMisTareas);
        
        // Botón cerrar sesión
        findViewById(R.id.btnCerrarSesionMisTareas).setOnClickListener(v -> cerrarSesion());
        
        // FAB para crear nueva tarea
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MisTareasActivity.this, FormularioTareaActivity.class);
            intent.putExtra("modo_creacion", true);
            startActivity(intent);
        });
    }
    
    private void configurarRecyclerView() {
        tareaList = new ArrayList<>();
        // true = mostrar botones editar/eliminar (usuario puede gestionar sus tareas)
        adapter = new TareaAdapter(this, tareaList, this, true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }
    
    private void cargarDatos() {
        if (currentUserId.isEmpty()) {
            Toast.makeText(this, "Error: Usuario no identificado", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Escuchar cambios en tiempo real para tareas creadas por el usuario
        db.collection("tareas")
                .whereEqualTo("creado_por", currentUserId)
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
            emptyStateText.setText("Aún no has creado tareas");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyStateText.setVisibility(View.GONE);
            emptyStateIcon.setVisibility(View.GONE);
        }
    }
    
    @Override
    public void onTareaClick(Tarea tarea) {
        // Mostrar detalles o marcar como completada
        mostrarDialogoCompletar(tarea);
    }
    
    @Override
    public void onTareaEdit(Tarea tarea) {
        // Ir al formulario para editar
        Intent intent = new Intent(MisTareasActivity.this, FormularioTareaActivity.class);
        intent.putExtra("modo_creacion", false);
        intent.putExtra("tarea_id", tarea.getId());
        intent.putExtra("tarea_titulo", tarea.getTitulo());
        intent.putExtra("tarea_descripcion", tarea.getDescripcion());
        intent.putExtra("tarea_prioridad", tarea.getPrioridad());
        intent.putExtra("tarea_estado", tarea.getEstado());
        intent.putExtra("tarea_fecha_limite", tarea.getFechaLimite());
        startActivity(intent);
    }
    
    @Override
    public void onTareaDelete(Tarea tarea) {
        confirmarEliminacion(tarea);
    }
    
    private void mostrarDialogoCompletar(Tarea tarea) {
        String[] opciones = {"Marcar como Completada", "Ver detalles"};
        
        new AlertDialog.Builder(this)
                .setTitle("Opciones")
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) {
                        actualizarEstadoTarea(tarea, "Completada");
                    } else {
                        mostrarDetallesTarea(tarea);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
    
    private void actualizarEstadoTarea(Tarea tarea, String nuevoEstado) {
        db.collection("tareas").document(tarea.getId())
                .update("estado", nuevoEstado)
                .addOnSuccessListener(aVoid -> 
                    Toast.makeText(this, "Tarea completada", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e -> 
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
    
    private void mostrarDetallesTarea(Tarea tarea) {
        new AlertDialog.Builder(this)
                .setTitle(tarea.getTitulo())
                .setMessage("Descripción: " + tarea.getDescripcion() + 
                           "\n\nEstado: " + tarea.getEstado() +
                           "\nPrioridad: " + tarea.getPrioridad() +
                           "\nFecha límite: " + tarea.getFechaLimite())
                .setPositiveButton("Aceptar", null)
                .show();
    }
    
    private void confirmarEliminacion(Tarea tarea) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Tarea")
                .setMessage("¿Estás seguro de eliminar \"" + tarea.getTitulo() + "\"?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    db.collection("tareas").document(tarea.getId())
                            .delete()
                            .addOnSuccessListener(aVoid -> 
                                Toast.makeText(this, "Tarea eliminada", Toast.LENGTH_SHORT).show()
                            )
                            .addOnFailureListener(e -> 
                                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                            );
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
    
    private void cerrarSesion() {
        new AlertDialog.Builder(this)
                .setTitle("Cerrar Sesión")
                .setMessage("¿Estás seguro de que deseas cerrar sesión?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    auth.signOut();
                    SesionHelper.limpiarSesion(this);
                    Intent intent = new Intent(MisTareasActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }
}
