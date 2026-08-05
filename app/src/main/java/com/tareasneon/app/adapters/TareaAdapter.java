package com.tareasneon.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tareasneon.app.R;
import com.tareasneon.app.models.Tarea;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

/**
 * Adapter para RecyclerView de tareas.
 * Muestra información de cada tarea con estado, prioridad y acciones.
 */
public class TareaAdapter extends RecyclerView.Adapter<TareaAdapter.TareaViewHolder> {
    
    private List<Tarea> tareasList;
    private Context context;
    private boolean mostrarAcciones;
    
    public interface TareaClickListener {
        void onTareaClick(Tarea tarea);
        void onEditarClick(Tarea tarea);
        void onEliminarClick(Tarea tarea);
        void onCompletarClick(Tarea tarea);
    }
    
    private TareaClickListener listener;
    
    public TareaAdapter(Context context, List<Tarea> tareasList, boolean mostrarAcciones) {
        this.context = context;
        this.tareasList = tareasList;
        this.mostrarAcciones = mostrarAcciones;
    }
    
    public void setOnTareaClickListener(TareaClickListener listener) {
        this.listener = listener;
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
        Tarea tarea = tareasList.get(position);
        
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
        if (mostrarAcciones && listener != null) {
            holder.btnEditar.setVisibility(View.VISIBLE);
            holder.btnEliminar.setVisibility(View.VISIBLE);
            
            holder.btnEditar.setOnClickListener(v -> listener.onEditarClick(tarea));
            holder.btnEliminar.setOnClickListener(v -> listener.onEliminarClick(tarea));
        } else {
            holder.btnEditar.setVisibility(View.GONE);
            holder.btnEliminar.setVisibility(View.GONE);
        }
        
        // Click en el item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTareaClick(tarea);
            }
        });
    }
    
    private int obtenerColorEstado(String estado, Context context) {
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
    
    private int obtenerColorPrioridad(String prioridad, Context context) {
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
