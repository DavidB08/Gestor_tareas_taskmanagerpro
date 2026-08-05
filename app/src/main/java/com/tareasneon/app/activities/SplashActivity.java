package com.tareasneon.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.tareasneon.app.utils.Constants;
import com.tareasneon.app.utils.SesionHelper;

/**
 * Actividad de inicio (Splash).
 * Verifica si hay sesión activa para auto-login.
 */
public class SplashActivity extends AppCompatActivity {
    
    private static final int TIEMPO_SPLASH = 2000; // 2 segundos
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Inicializar SesionHelper
        SesionHelper.inicializar(this);
        
        setContentView(R.layout.activity_splash);
        
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            verificarSesion();
        }, TIEMPO_SPLASH);
    }
    
    /**
     * Verifica si hay usuario logueado y sesión activa.
     */
    private void verificarSesion() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        
        if (auth.getCurrentUser() != null && SesionHelper.haySesionActiva()) {
            // Auto-login: leer rol desde Firestore
            String uid = auth.getCurrentUser().getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            
            DocumentReference docRef = db.collection(Constants.COLECCION_USUARIOS).document(uid);
            docRef.get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String rol = documentSnapshot.getString(Constants.CAMPO_ROL);
                    redirigirSegunRol(rol);
                } else {
                    irALogin();
                }
            }).addOnFailureListener(e -> irALogin());
        } else {
            irALogin();
        }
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
     * Redirige a LoginActivity.
     */
    private void irALogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
