package com.tareasneon.app.utils;

/**
 * Constantes de la aplicación.
 * Centraliza todas las cadenas y valores utilizados en múltiples lugares.
 */
public class Constants {
    
    // Colecciones de Firestore
    public static final String COLECCION_USUARIOS = "usuarios";
    public static final String COLECCION_TAREAS = "tareas";
    
    // Roles
    public static final String ROL_ADMINISTRADOR = "administrador";
    public static final String ROL_COLABORADOR = "colaborador";
    public static final String ROL_USUARIO = "usuario";
    
    // Estados de tarea
    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_EN_PROGRESO = "En progreso";
    public static final String ESTADO_COMPLETADA = "Completada";
    public static final String ESTADO_VENCIDA = "Vencida";
    
    // Prioridades
    public static final String PRIORIDAD_BAJA = "Baja";
    public static final String PRIORIDAD_MEDIA = "Media";
    public static final String PRIORIDAD_ALTA = "Alta";
    
    // SharedPreferences
    public static final String PREF_NAME = "sesion_activa";
    public static final String PREF_EMAIL = "user_email";
    public static final String PREF_ROLE = "user_role";
    public static final String PREF_SESION_ACTIVA = "sesion_activa";
    
    // Campos de Usuario en Firestore
    public static final String CAMPO_UID = "uid";
    public static final String CAMPO_NOMBRE = "nombre";
    public static final String CAMPO_CORREO = "correo";
    public static final String CAMPO_ROL = "rol";
    public static final String CAMPO_ESTADO = "estado";
    public static final String CAMPO_FECHA_CREACION = "fecha_creacion";
    
    // Campos de Tarea en Firestore
    public static final String CAMPO_TITULO = "titulo";
    public static final String CAMPO_DESCRIPCION = "descripcion";
    public static final String CAMPO_FECHA_LIMITE = "fecha_limite";
    public static final String CAMPO_PRIORIDAD = "prioridad";
    public static final String CAMPO_CREADO_POR = "creado_por";
    public static final String CAMPO_ASIGNADO_A = "asignado_a";
    public static final String CAMPO_FECHA_TERMINACION = "fecha_terminacion";
}
