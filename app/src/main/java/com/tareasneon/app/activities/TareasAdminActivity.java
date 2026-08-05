package com.tareasneon.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.tareasneon.app.R;
import com.tareasneon.app.adapters.TareaAdapter;
import com.tareasneon.app.models.Tarea;

import java.util.ArrayList;
import java.util.List;

/**
 * TareasAdminActivity - Pantalla 5: Gestión de Tareas (Admin)
 */
public class TareasAdminActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvEstadoVacio;
    private FloatingActionButton fabAgregar;
    private Button btnVolver;
    
    private TareaAdapter adapter;
    private List<Tarea> tareasList;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tareas_admin);
        
        inicializarVistas();
        configurarRecyclerView();
        configurarListeners();
        cargarTareasTiempoReal();
    }

    private void inicializarVistas() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        
        recyclerView = findViewById(R.id.recyclerViewTareas);
        tvEstadoVacio = findViewById(R.id.tvEstadoVacio);
        fabAgregar = findViewById(R.id.fabAgregar);
        btnVolver = findViewById(R.id.btnVolver);
    }

    private void configurarRecyclerView() {
        tareasList = new ArrayList<>();
        adapter = new TareaAdapter(this, tareasList, true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void configurarListeners() {
        fabAgregar.setOnClickListener(v -> {
            startActivity(new Intent(this, FormularioTareaActivity.class));
        });
        
        btnVolver.setOnClickListener(v -> finish());
    }

    private void cargarTareasTiempoReal() {
        db.collection("tareas")
            .addSnapshotListener(new EventListener<QuerySnapshot>() {
                @Override
                public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable Exception error) {
                    if (error != null) {
                        Toast.makeText(TareasAdminActivity.this, 
                            "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    if (snapshots != null) {
                        tareasList.clear();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Tarea tarea = doc.toObject(Tarea.class);
                            if (tarea != null) {
                                tarea.setId(doc.getId());
                                tareasList.add(tarea);
                            }
                        }
                        adapter.notifyDataSetChanged();
                        
                        if (tareasList.isEmpty()) {
                            tvEstadoVacio.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        } else {
                            tvEstadoVacio.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.VISIBLE);
                        }
                    }
                }
            });
    }
}
