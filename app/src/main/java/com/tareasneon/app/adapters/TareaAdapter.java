package com.tareasneon.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.tareasneon.app.R;
import com.tareasneon.app.models.Tarea;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter para RecyclerView de tareas.
 * Muestra información de cada tarea con estado, prioridad y acciones.
 */
public class TareaAdapter extends RecyclerView.Adapter<TareaAdapter.TareaViewHolder> {
    
    private List<DocumentSnapshot> tareasList;
    private OnTareaClickListener listener;
    private boolean mostrarAcciones;
    
    public interface OnTareaClickListener {
        void onTareaClick(Tarea tarea, String documentId);
        void onEditarClick(Tarea tarea, String documentId);
        void onEliminarClick(Tarea tarea, String documentId);
        void onCompletarClick(Tarea tarea, String documentId);
    }
    
    public TareaAdapter(OnTareaClickListener listener, boolean mostrarAcciones) {
        this.tareasList = new ArrayList<>();
        this.listener = listener;
        this.mostrarAcciones = mostrarAcciones;
    }
    
    /**
     * Actualiza la lista de tareas.
     */
    public void actualizarLista(List<DocumentSnapshot> nuevaLista) {
        this.tareasList = nuevaLista != null ? nuevaLista : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public TareaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tarea, parent, false);
        return new TareaViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull TareaViewHolder holder, int position) {
        DocumentSnapshot snapshot = tareasList.get(position);
        Tarea tarea = snapshot.toObject(Tarea.class);
        
        if (tarea == null) return;
        
        holder.tvTitulo.setText(tarea.getTitulo());
        holder.tvDescripcion.setText(tarea.getDescripcion());
        holder.tvEstado.setText(tarea.getEstado());
        holder.tvPrioridad.setText(tarea.getPrioridad());
        
        // Fecha límite
        if (tarea.getFechaLimite() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            holder.tvFechaLimite.setText("Fecha límite: " + sdf.format(tarea.getFechaLimite()));
        } else {
            holder.tvFechaLimite.setText("");
        }
        
        // Color según estado
        int colorEstado = obtenerColorEstado(tarea.getEstado(), holder.itemView.getContext());
        holder.tvEstado.setTextColor(colorEstado);
        
        // Color según prioridad
        int colorPrioridad = obtenerColorPrioridad(tarea.getPrioridad(), holder.itemView.getContext());
        holder.tvPrioridad.setTextColor(colorPrioridad);
        
        // Mostrar u ocultar acciones
        if (mostrarAcciones) {
            holder.btnEditar.setVisibility(View.VISIBLE);
            holder.btnEliminar.setVisibility(View.VISIBLE);
            
            holder.btnEditar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditarClick(tarea, snapshot.getId());
                }
            });
            
            holder.btnEliminar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEliminarClick(tarea, snapshot.getId());
                }
            });
        } else {
            holder.btnEditar.setVisibility(View.GONE);
            holder.btnEliminar.setVisibility(View.GONE);
        }
        
        // Click en el item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTareaClick(tarea, snapshot.getId());
            }
        });
    }
    
    private int obtenerColorEstado(String estado, android.content.Context context) {
        switch (estado) {
            case "Completada":
                return context.getColor(R.color.estado_activo);
            case "Vencida":
                return context.getColor(R.color.estado_inactivo);
            case "En progreso":
                return context.getColor(R.color.prioridad_media);
            default:
                return context.getColor(R.color.cian_neon);
        }
    }
    
    private int obtenerColorPrioridad(String prioridad, android.content.Context context) {
        switch (prioridad) {
            case "Alta":
                return context.getColor(R.color.prioridad_alta);
            case "Media":
                return context.getColor(R.color.prioridad_media);
            case "Baja":
                return context.getColor(R.color.prioridad_baja);
            default:
                return context.getColor(R.color.texto_blanco);
        }
    }
    
    @Override
    public int getItemCount() {
        return tareasList.size();
    }
    
    static class TareaViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvDescripcion, tvEstado, tvPrioridad, tvFechaLimite;
        ImageButton btnEditar, btnEliminar;
        
        TareaViewHolder(View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTituloTarea);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcionTarea);
            tvEstado = itemView.findViewById(R.id.tvEstadoTarea);
            tvPrioridad = itemView.findViewById(R.id.tvPrioridadTarea);
            tvFechaLimite = itemView.findViewById(R.id.tvFechaLimiteTarea);
            btnEditar = itemView.findViewById(R.id.btnEditarTarea);
            btnEliminar = itemView.findViewById(R.id.btnEliminarTarea);
        }
    }
}
