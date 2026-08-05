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
import com.tareasneon.app.models.Usuario;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter para RecyclerView de usuarios.
 * Muestra información de cada usuario con opciones de editar y eliminar.
 */
public class UsuarioAdapter extends RecyclerView.Adapter<UsuarioAdapter.UsuarioViewHolder> {
    
    private List<DocumentSnapshot> usuariosList;
    private OnUsuarioClickListener listener;
    
    public interface OnUsuarioClickListener {
        void onEditarClick(Usuario usuario, String documentId);
        void onEliminarClick(Usuario usuario, String documentId);
    }
    
    public UsuarioAdapter(OnUsuarioClickListener listener) {
        this.usuariosList = new ArrayList<>();
        this.listener = listener;
    }
    
    /**
     * Actualiza la lista de usuarios.
     */
    public void actualizarLista(List<DocumentSnapshot> nuevaLista) {
        this.usuariosList = nuevaLista != null ? nuevaLista : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public UsuarioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_usuario, parent, false);
        return new UsuarioViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull UsuarioViewHolder holder, int position) {
        DocumentSnapshot snapshot = usuariosList.get(position);
        Usuario usuario = snapshot.toObject(Usuario.class);
        
        if (usuario == null) return;
        
        holder.tvNombre.setText(usuario.getNombre());
        holder.tvCorreo.setText(usuario.getCorreo());
        holder.tvRol.setText(usuario.getRol());
        
        // Estado del usuario
        holder.tvEstado.setText(usuario.isEstado() ? "Activo" : "Inactivo");
        holder.tvEstado.setTextColor(
            usuario.isEstado() ? 
            holder.itemView.getContext().getColor(R.color.estado_activo) :
            holder.itemView.getContext().getColor(R.color.estado_inactivo)
        );
        
        // Click en editar
        holder.btnEditar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditarClick(usuario, snapshot.getId());
            }
        });
        
        // Click en eliminar
        holder.btnEliminar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEliminarClick(usuario, snapshot.getId());
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return usuariosList.size();
    }
    
    static class UsuarioViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvCorreo, tvRol, tvEstado;
        ImageButton btnEditar, btnEliminar;
        
        UsuarioViewHolder(View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreUsuario);
            tvCorreo = itemView.findViewById(R.id.tvCorreoUsuario);
            tvRol = itemView.findViewById(R.id.tvRolUsuario);
            tvEstado = itemView.findViewById(R.id.tvEstadoUsuario);
            btnEditar = itemView.findViewById(R.id.btnEditarUsuario);
            btnEliminar = itemView.findViewById(R.id.btnEliminarUsuario);
        }
    }
}
