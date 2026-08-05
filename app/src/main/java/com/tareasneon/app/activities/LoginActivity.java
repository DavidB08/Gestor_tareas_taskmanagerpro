package com.tareasneon.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.tareasneon.app.R;
import com.tareasneon.app.utils.Constants;
import com.tareasneon.app.utils.SesionHelper;
import com.tareasneon.app.utils.Validaciones;

/**
 * LoginActivity - Pantalla 1
 * Permite iniciar sesión con correo y contraseña.
 */
public class LoginActivity extends AppCompatActivity {
    
    private TextInputLayout tilCorreo, tilPassword;
    private MaterialButton btnIngresar;
    private TextView tvCrearCuenta, tvRecuperarPassword;
    
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        
        inicializarVistas();
        configurarListeners();
    }
    
    /**
     * Inicializa las vistas del layout.
     */
    private void inicializarVistas() {
        tilCorreo = findViewById(R.id.tilCorreo);
        tilPassword = findViewById(R.id.tilPassword);
        btnIngresar = findViewById(R.id.btnIngresar);
        tvCrearCuenta = findViewById(R.id.tvCrearCuenta);
        tvRecuperarPassword = findViewById(R.id.tvRecuperarPassword);
        
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }
    
    /**
     * Configura los listeners de los elementos UI.
     */
    private void configurarListeners() {
        btnIngresar.setOnClickListener(v -> intentarLogin());
        
        tvCrearCuenta.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegistroActivity.class));
        });
        
        tvRecuperarPassword.setOnClickListener(v -> recuperarPassword());
    }
    
    /**
     * Intenta iniciar sesión con las credenciales ingresadas.
     */
    private void intentarLogin() {
        // Limpiar errores previos
        Validaciones.limpiarErrores(tilCorreo, tilPassword);
        
        // Validar campos
        if (!Validaciones.validarCorreo(tilCorreo, getString(R.string.msg_correo_invalido))) return;
        if (!Validaciones.validarCampoVacio(tilPassword, getString(R.string.msg_campo_vacio))) return;
        
        String correo = tilCorreo.getEditText().getText().toString().trim();
        String password = tilPassword.getEditText().getText().toString().trim();
        
        btnIngresar.setEnabled(false);
        btnIngresar.setText("Ingresando...");
        
        auth.signInWithEmailAndPassword(correo, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    // Login exitoso - guardar sesión y leer rol
                    guardarSesionYRedirigir(correo);
                } else {
                    // Error en login
                    String mensaje = task.getException() != null ? 
                        task.getException().getMessage() : getString(R.string.msg_error);
                    Toast.makeText(LoginActivity.this, mensaje, Toast.LENGTH_LONG).show();
                    tilPassword.setError(mensaje);
                    btnIngresar.setEnabled(true);
                    btnIngresar.setText(getString(R.string.login_btn_ingresar));
                }
            });
    }
    
    /**
     * Guarda la sesión y redirige según el rol.
     */
    private void guardarSesionYRedirigir(String correo) {
        String uid = auth.getCurrentUser().getUid();
        
        db.collection(Constants.COLECCION_USUARIOS).document(uid)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String rol = documentSnapshot.getString(Constants.CAMPO_ROL);
                    
                    // Guardar en SharedPreferences
                    SesionHelper.guardarSesion(correo, rol);
                    
                    Toast.makeText(LoginActivity.this, 
                        getString(R.string.msg_sesion_iniciada), Toast.LENGTH_SHORT).show();
                    
                    redirigirSegunRol(rol);
                } else {
                    Toast.makeText(LoginActivity.this, 
                        "Usuario no encontrado en Firestore", Toast.LENGTH_SHORT).show();
                    btnIngresar.setEnabled(true);
                    btnIngresar.setText(getString(R.string.login_btn_ingresar));
                }
            })
            .addOnFailureListener(e -> {
                Toast.makeText(LoginActivity.this, 
                    "Error al obtener datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                btnIngresar.setEnabled(true);
                btnIngresar.setText(getString(R.string.login_btn_ingresar));
            });
    }
    
    /**
     * Redirige según el rol del usuario.
     */
    private void redirigirSegunRol(String rol) {
        Intent intent;
        switch (rol) {
            case Constants.ROL_ADMINISTRADOR:
                intent = new Intent(this, AdminDashboardActivity.class);
                break;
            case Constants.ROL_COLABORADOR:
                intent = new Intent(this, TareasColaboradorActivity.class);
                break;
            default:
                intent = new Intent(this, MisTareasActivity.class);
                break;
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    /**
     * Envía email para recuperar contraseña.
     */
    private void recuperarPassword() {
        if (!Validaciones.validarCorreo(tilCorreo, getString(R.string.msg_correo_invalido))) {
            tilCorreo.setError("Ingresa tu correo para recuperar contraseña");
            return;
        }
        
        String correo = tilCorreo.getEditText().getText().toString().trim();
        
        auth.sendPasswordResetEmail(correo)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(LoginActivity.this, 
                        "Correo de recuperación enviado", Toast.LENGTH_LONG).show();
                } else {
                    String mensaje = task.getException() != null ? 
                        task.getException().getMessage() : "Error al enviar correo";
                    Toast.makeText(LoginActivity.this, mensaje, Toast.LENGTH_SHORT).show();
                }
            });
    }
}
