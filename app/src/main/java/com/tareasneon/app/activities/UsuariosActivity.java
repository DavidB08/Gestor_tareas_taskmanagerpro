package com.tareasneon.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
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
import com.tareasneon.app.adapters.UsuarioAdapter;
import com.tareasneon.app.models.Usuario;
import com.tareasneon.app.utils.SesionHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * UsuariosActivity - Pantalla 4: Gestión de Usuarios (Solo Admin)
 */
public class UsuariosActivity extends AppCompatActivity implements UsuarioAdapter.UsuarioClickListener {

    private RecyclerView recyclerView;
    private EditText etBusqueda;
    private ImageButton btnBuscar;
    private FloatingActionButton fabAgregar;
    private Button btnVolver;
    
    private UsuarioAdapter adapter;
    private List<Usuario> usuariosList;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usuarios);
        
        inicializarVistas();
        configurarRecyclerView();
        configurarListeners();
        cargarUsuariosTiempoReal();
    }

    private void inicializarVistas() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        
        recyclerView = findViewById(R.id.recyclerViewUsuarios);
        etBusqueda = findViewById(R.id.etBusqueda);
        btnBuscar = findViewById(R.id.btnBuscar);
        fabAgregar = findViewById(R.id.fabAgregar);
        btnVolver = findViewById(R.id.btnVolver);
    }

    private void configurarRecyclerView() {
        usuariosList = new ArrayList<>();
        adapter = new UsuarioAdapter(this, usuariosList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void configurarListeners() {
        btnBuscar.setOnClickListener(v -> {
            String query = etBusqueda.getText().toString().trim();
            // Implementar búsqueda si se requiere
            Toast.makeText(this, "Búsqueda: " + query, Toast.LENGTH_SHORT).show();
        });
        
        fabAgregar.setOnClickListener(v -> {
            startActivity(new Intent(this, RegistroActivity.class));
        });
        
        btnVolver.setOnClickListener(v -> finish());
    }

    private void cargarUsuariosTiempoReal() {
        db.collection("usuarios")
            .addSnapshotListener(new EventListener<QuerySnapshot>() {
                @Override
                public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable Exception error) {
                    if (error != null) {
                        Toast.makeText(UsuariosActivity.this, 
                            "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    if (snapshots != null) {
                        usuariosList.clear();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Usuario usuario = doc.toObject(Usuario.class);
                            if (usuario != null) {
                                usuariosList.add(usuario);
                            }
                        }
                        adapter.notifyDataSetChanged();
                        
                        if (usuariosList.isEmpty()) {
                            Toast.makeText(UsuariosActivity.this, 
                                "Aún no hay usuarios registrados", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });
    }

    @Override
    public void onEditarClick(Usuario usuario) {
        // Diálogo para cambiar rol
        String[] roles = {"administrador", "colaborador", "usuario"};
        int indiceActual = 0;
        
        if ("colaborador".equals(usuario.getRol())) indiceActual = 1;
        else if ("usuario".equals(usuario.getRol())) indiceActual = 2;
        
        new AlertDialog.Builder(this)
            .setTitle("Cambiar Rol")
            .setSingleChoiceItems(roles, indiceActual, (dialog, which) -> {
                String nuevoRol = roles[which];
                actualizarRol(usuario.getUid(), nuevoRol);
                dialog.dismiss();
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    @Override
    public void onEliminarClick(Usuario usuario) {
        new AlertDialog.Builder(this)
            .setTitle("Eliminar Usuario")
            .setMessage("¿Estás seguro de eliminar a " + usuario.getNombre() + "?")
            .setPositiveButton("Eliminar", (dialog, which) -> {
                eliminarUsuario(usuario.getUid());
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    private void actualizarRol(String uid, String nuevoRol) {
        db.collection("usuarios").document(uid)
            .update("rol", nuevoRol)
            .addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Rol actualizado a " + nuevoRol, Toast.LENGTH_SHORT).show();
            })
            .addOnFailureListener(e -> {
                Toast.makeText(this, "Error al actualizar rol: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }

    private void eliminarUsuario(String uid) {
        db.collection("usuarios").document(uid)
            .delete()
            .addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Usuario eliminado", Toast.LENGTH_SHORT).show();
            })
            .addOnFailureListener(e -> {
                Toast.makeText(this, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }
}
