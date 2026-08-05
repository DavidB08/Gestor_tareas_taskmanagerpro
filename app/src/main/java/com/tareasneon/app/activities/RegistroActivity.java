package com.tareasneon.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Chip;
import android.widget.ChipGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.tareasneon.app.R;
import com.tareasneon.app.utils.Validaciones;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * RegistroActivity - Pantalla 2: Crear Usuario
 */
public class RegistroActivity extends AppCompatActivity {

    private TextInputLayout tilNombre, tilCorreo, tilContrasena;
    private TextInputEditText etNombre, etCorreo, etContrasena;
    private ChipGroup chipGroupRol;
    private SwitchMaterial switchActivo;
    private Button btnCrearUsuario;
    private TextView tvVolverLogin;
    
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private String rolSeleccionado = "usuario";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);
        
        inicializarVistas();
        configurarListeners();
    }

    private void inicializarVistas() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        
        tilNombre = findViewById(R.id.tilNombre);
        tilCorreo = findViewById(R.id.tilCorreo);
        tilContrasena = findViewById(R.id.tilContrasena);
        etNombre = findViewById(R.id.etNombre);
        etCorreo = findViewById(R.id.etCorreo);
        etContrasena = findViewById(R.id.etContrasena);
        chipGroupRol = findViewById(R.id.chipGroupRol);
        switchActivo = findViewById(R.id.switchActivo);
        btnCrearUsuario = findViewById(R.id.btnCrearUsuario);
        tvVolverLogin = findViewById(R.id.tvVolverLogin);
        
        // Chip inicial seleccionado
        Chip chipUsuario = findViewById(R.id.chipUsuario);
        if (chipUsuario != null) {
            chipUsuario.setChecked(true);
        }
    }

    private void configurarListeners() {
        // Selector de rol
        chipGroupRol.setOnCheckedChangeListener((group, checkedId) -> {
            Chip chip = findViewById(checkedId);
            if (chip != null) {
                rolSeleccionado = chip.getText().toString().toLowerCase();
            }
        });
        
        // Botón Crear Usuario
        btnCrearUsuario.setOnClickListener(v -> {
            if (validarFormulario()) {
                crearUsuario();
            }
        });
        
        // Volver al Login
        tvVolverLogin.setOnClickListener(v -> finish());
    }

    private boolean validarFormulario() {
        boolean valido = true;
        
        String nombre = etNombre.getText() != null ? etNombre.getText().toString().trim() : "";
        String correo = etCorreo.getText() != null ? etCorreo.getText().toString().trim() : "";
        String contrasena = etContrasena.getText() != null ? etContrasena.getText().toString().trim() : "";
        
        if (nombre.isEmpty()) {
            tilNombre.setError("El nombre es obligatorio");
            tilNombre.requestFocus();
            valido = false;
        } else {
            tilNombre.setError(null);
        }
        
        if (!Validaciones.validarCorreo(correo)) {
            tilCorreo.setError("Correo inválido");
            tilCorreo.requestFocus();
            valido = false;
        } else {
            tilCorreo.setError(null);
        }
        
        if (!Validaciones.validarContrasena(contrasena)) {
            tilContrasena.setError("Contraseña debe tener al menos 6 caracteres");
            tilContrasena.requestFocus();
            valido = false;
        } else {
            tilContrasena.setError(null);
        }
        
        return valido;
    }

    private void crearUsuario() {
        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String contrasena = etContrasena.getText().toString().trim();
        boolean estado = switchActivo.isChecked();
        
        auth.createUserWithEmailAndPassword(correo, contrasena)
            .addOnSuccessListener(authResult -> {
                String uid = authResult.getUser().getUid();
                
                Map<String, Object> usuarioData = new HashMap<>();
                usuarioData.put("uid", uid);
                usuarioData.put("nombre", nombre);
                usuarioData.put("correo", correo);
                usuarioData.put("rol", rolSeleccionado);
                usuarioData.put("estado", estado);
                usuarioData.put("fecha_creacion", new Date());
                
                db.collection("usuarios").document(uid)
                    .set(usuarioData)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Usuario creado exitosamente", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error al guardar datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
            })
            .addOnFailureListener(e -> {
                Toast.makeText(this, "Error al crear usuario: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }
}
