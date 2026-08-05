package com.tareasneon.app.models;

import java.io.Serializable;
import java.util.Date;

/**
 * Modelo POJO para Usuario almacenado en Firestore.
 * Contiene información básica del usuario con su rol y estado.
 */
public class Usuario implements Serializable {
    private String uid;
    private String nombre;
    private String correo;
    private String rol; // "administrador", "colaborador", "usuario"
    private boolean estado; // true = activo, false = inactivo
    private Date fechaCreacion;

    // Constructor vacío requerido por Firestore
    public Usuario() {}

    // Constructor completo
    public Usuario(String uid, String nombre, String correo, String rol, boolean estado, Date fechaCreacion) {
        this.uid = uid;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
    }

    // Getters y Setters
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }

    public Date getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Date fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    /**
     * Verifica si el usuario es administrador.
     */
    public boolean esAdministrador() {
        return "administrador".equals(rol);
    }

    /**
     * Verifica si el usuario es colaborador.
     */
    public boolean esColaborador() {
        return "colaborador".equals(rol);
    }

    /**
     * Verifica si el usuario es usuario normal.
     */
    public boolean esUsuarioNormal() {
        return "usuario".equals(rol);
    }
}
