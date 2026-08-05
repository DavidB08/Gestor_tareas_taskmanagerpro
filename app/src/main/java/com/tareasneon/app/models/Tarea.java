package com.tareasneon.app.models;

import java.io.Serializable;
import java.util.Date;

/**
 * Modelo POJO para Tarea almacenada en Firestore.
 * Contiene toda la información de una tarea incluyendo estado y prioridad.
 */
public class Tarea implements Serializable {
    private String id;
    private String titulo;
    private String descripcion;
    private Date fechaCreacion;
    private Date fechaLimite;
    private String estado; // "Pendiente", "En progreso", "Completada", "Vencida"
    private String prioridad; // "Baja", "Media", "Alta"
    private String creadoPor; // UID del creador
    private String asignadoA; // UID del asignado (null si no está asignada)
    private Date fechaTerminacion;

    // Constructor vacío requerido por Firestore
    public Tarea() {}

    // Constructor completo
    public Tarea(String id, String titulo, String descripcion, Date fechaCreacion, 
                 Date fechaLimite, String estado, String prioridad, 
                 String creadoPor, String asignadoA) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fechaCreacion = fechaCreacion;
        this.fechaLimite = fechaLimite;
        this.estado = estado;
        this.prioridad = prioridad;
        this.creadoPor = creadoPor;
        this.asignadoA = asignadoA;
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Date getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Date fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public Date getFechaLimite() { return fechaLimite; }
    public void setFechaLimite(Date fechaLimite) { this.fechaLimite = fechaLimite; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getPrioridad() { return prioridad; }
    public void setPrioridad(String prioridad) { this.prioridad = prioridad; }

    public String getCreadoPor() { return creadoPor; }
    public void setCreadoPor(String creadoPor) { this.creadoPor = creadoPor; }

    public String getAsignadoA() { return asignadoA; }
    public void setAsignadoA(String asignadoA) { this.asignadoA = asignadoA; }

    public Date getFechaTerminacion() { return fechaTerminacion; }
    public void setFechaTerminacion(Date fechaTerminacion) { this.fechaTerminacion = fechaTerminacion; }

    /**
     * Verifica si la tarea está completada.
     */
    public boolean estaCompletada() {
        return "Completada".equals(estado);
    }

    /**
     * Verifica si la tarea está vencida.
     */
    public boolean estaVencida() {
        if (fechaLimite == null) return false;
        return new Date().after(fechaLimite) && !estaCompletada();
    }
}
