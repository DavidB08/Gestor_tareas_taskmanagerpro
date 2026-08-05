package com.tareasneon.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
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
    private OnTareaClickListener listener;
    private boolean mostrarAcciones;
    
    public interface OnTareaClickListener {
        void onTareaClick(Tarea tarea);
        void onTareaEdit(Tarea tarea);
        void onTareaDelete(Tarea tarea);
    }
    
    public TareaAdapter(Context context, List<Tarea> tareasList, OnTareaClickListener listener, boolean mostrarAcciones) {
        this.context = context;
        this.tareasList = tareasList;
        this.listener = listener;
        this.mostrarAcciones = mostrarAcciones;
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
        holder.tvEstadoChip.setText(tarea.getEstado());
        holder.tvPrioridadChip.setText(tarea.getPrioridad());
        
        // Fecha límite
        if (tarea.getFechaLimite() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            holder.tvFechaLimite.setText("Fecha límite: " + sdf.format(tarea.getFechaLimite()));
        } else {
            holder.tvFechaLimite.setText("");
        }
        
        // Color según estado
        int colorEstado = obtenerColorEstado(tarea.getEstado(), holder.itemView.getContext());
        holder.tvEstadoChip.setTextColor(colorEstado);
        
        // Color según prioridad
        int colorPrioridad = obtenerColorPrioridad(tarea.getPrioridad(), holder.itemView.getContext());
        holder.tvPrioridadChip.setTextColor(colorPrioridad);
        
        // Mostrar u ocultar acciones
        if (mostrarAcciones && listener != null) {
            holder.actionButtonsContainer.setVisibility(View.VISIBLE);
            
            holder.btnEditar.setOnClickListener(v -> listener.onTareaEdit(tarea));
            holder.btnEliminar.setOnClickListener(v -> listener.onTareaDelete(tarea));
        } else {
            holder.actionButtonsContainer.setVisibility(View.GONE);
        }
        
        // Click en el item
        holder.cardView.setOnClickListener(v -> {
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
                return context.getColor(R.color.blanco);
        }
    }
    
    @Override
    public int getItemCount() {
        return tareasList.size();
    }
    
    static class TareaViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvDescripcion, tvEstadoChip, tvPrioridadChip, tvFechaLimite;
        ImageView btnEditar, btnEliminar;
        LinearLayout actionButtonsContainer;
        MaterialCardView cardView;
        
        TareaViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardViewTarea);
            tvTitulo = itemView.findViewById(R.id.tareaTitulo);
            tvDescripcion = itemView.findViewById(R.id.tareaDescripcion);
            tvEstadoChip = itemView.findViewById(R.id.tareaEstadoChip);
            tvPrioridadChip = itemView.findViewById(R.id.tareaPrioridadChip);
            tvFechaLimite = itemView.findViewById(R.id.tareaFechaLimite);
            btnEditar = itemView.findViewById(R.id.btnEditarTarea);
            btnEliminar = itemView.findViewById(R.id.btnEliminarTarea);
            actionButtonsContainer = itemView.findViewById(R.id.actionButtonsContainer);
        }
    }
}
