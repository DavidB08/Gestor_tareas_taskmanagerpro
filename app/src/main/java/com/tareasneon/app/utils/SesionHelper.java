package com.tareasneon.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Helper para manejar la sesión del usuario con SharedPreferences.
 * Permite guardar y recuperar datos de sesión para auto-login.
 */
public class SesionHelper {
    
    private static SharedPreferences prefs;
    private static SharedPreferences.Editor editor;
    
    /**
     * Inicializa el helper con el contexto de la aplicación.
     */
    public static void inicializar(Context context) {
        prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }
    
    /**
     * Guarda los datos de sesión del usuario.
     */
    public static void guardarSesion(String email, String rol) {
        if (editor == null) return;
        editor.putBoolean(Constants.PREF_SESION_ACTIVA, true);
        editor.putString(Constants.PREF_EMAIL, email);
        editor.putString(Constants.PREF_ROLE, rol);
        editor.apply();
    }
    
    /**
     * Verifica si hay una sesión activa.
     */
    public static boolean haySesionActiva() {
        if (prefs == null) return false;
        return prefs.getBoolean(Constants.PREF_SESION_ACTIVA, false);
    }
    
    /**
     * Obtiene el email del usuario guardado.
     */
    public static String getEmailUsuario() {
        if (prefs == null) return "";
        return prefs.getString(Constants.PREF_EMAIL, "");
    }
    
    /**
     * Obtiene el rol del usuario guardado.
     */
    public static String getRolUsuario() {
        if (prefs == null) return "";
        return prefs.getString(Constants.PREF_ROLE, "");
    }
    
    /**
     * Limpia todos los datos de sesión.
     */
    public static void limpiarSesion() {
        if (editor == null) return;
        editor.clear();
        editor.apply();
    }
}
