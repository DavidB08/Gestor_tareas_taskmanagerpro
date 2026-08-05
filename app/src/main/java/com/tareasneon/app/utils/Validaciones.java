package com.tareasneon.app.utils;

import android.text.TextUtils;
import android.util.Patterns;

import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.Date;

/**
 * Clase utilitaria para validaciones de formularios.
 * Centraliza todas las validaciones con TextInputLayout.setError().
 */
public class Validaciones {
    
    /**
     * Valida que un campo no esté vacío.
     * @return true si es válido, false si está vacío
     */
    public static boolean validarCampoVacio(TextInputLayout inputLayout, String mensajeError) {
        String texto = inputLayout.getEditText().getText().toString().trim();
        if (TextUtils.isEmpty(texto)) {
            inputLayout.setError(mensajeError);
            return false;
        }
        inputLayout.setError(null);
        return true;
    }
    
    /**
     * Valida un correo electrónico.
     * @return true si es válido, false si no cumple el patrón
     */
    public static boolean validarCorreo(TextInputLayout inputLayout, String mensajeError) {
        String correo = inputLayout.getEditText().getText().toString().trim();
        if (TextUtils.isEmpty(correo)) {
            inputLayout.setError("Este campo es obligatorio");
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            inputLayout.setError(mensajeError);
            return false;
        }
        inputLayout.setError(null);
        return true;
    }
    
    /**
     * Valida que la contraseña tenga al menos 6 caracteres.
     * @return true si es válida, false si es muy corta
     */
    public static boolean validarPassword(TextInputLayout inputLayout, String mensajeError) {
        String password = inputLayout.getEditText().getText().toString().trim();
        if (TextUtils.isEmpty(password)) {
            inputLayout.setError("Este campo es obligatorio");
            return false;
        }
        if (password.length() < 6) {
            inputLayout.setError(mensajeError);
            return false;
        }
        inputLayout.setError(null);
        return true;
    }
    
    /**
     * Valida que la fecha límite sea mayor a hoy.
     * @return true si es válida, false si es menor o igual a hoy
     */
    public static boolean validarFechaLimite(Date fechaLimite, String mensajeError) {
        if (fechaLimite == null) {
            return false;
        }
        Calendar hoy = Calendar.getInstance();
        hoy.set(Calendar.HOUR_OF_DAY, 0);
        hoy.set(Calendar.MINUTE, 0);
        hoy.set(Calendar.SECOND, 0);
        hoy.set(Calendar.MILLISECOND, 0);
        
        Calendar fecha = Calendar.getInstance();
        fecha.setTime(fechaLimite);
        fecha.set(Calendar.HOUR_OF_DAY, 0);
        fecha.set(Calendar.MINUTE, 0);
        fecha.set(Calendar.SECOND, 0);
        fecha.set(Calendar.MILLISECOND, 0);
        
        if (fecha.before(hoy) || fecha.equals(hoy)) {
            return false;
        }
        return true;
    }
    
    /**
     * Limpia todos los errores de TextInputLayout.
     */
    public static void limpiarErrores(TextInputLayout... inputLayouts) {
        for (TextInputLayout layout : inputLayouts) {
            if (layout != null) {
                layout.setError(null);
            }
        }
    }
}
