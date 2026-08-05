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
import com.tareasneon.app.models.Usuario;

import java.util.List;

/**
 * Adapter para RecyclerView de usuarios.
 * Muestra información de cada usuario con opciones de editar y eliminar.
 */
public class UsuarioAdapter extends RecyclerView.Adapter<UsuarioAdapter.UsuarioViewHolder> {
    
    private List<Usuario> usuariosList;
    private UsuarioClickListener listener;
    private Context context;
    
    public interface UsuarioClickListener {
        void onEditarClick(Usuario usuario);
        void onEliminarClick(Usuario usuario);
    }
    
    public UsuarioAdapter(Context context, List<Usuario> usuariosList, UsuarioClickListener listener) {
        this.context = context;
        this.usuariosList = usuariosList;
        this.listener = listener;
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
        Usuario usuario = usuariosList.get(position);
        
        if (usuario == null) return;
        
        holder.tvNombre.setText(usuario.getNombre());
        holder.tvCorreo.setText(usuario.getCorreo());
        holder.tvRol.setText(usuario.getRol());
        
        // Estado del usuario
        holder.tvEstado.setText(usuario.isEstado() ? "Activo" : "Inactivo");
        holder.tvEstado.setTextColor(
            usuario.isEstado() ? 
            holder.itemView.getContext().getColor(R.color.cian_neon) :
            holder.itemView.getContext().getColor(android.R.color.darker_gray)
        );
        
        // Click en editar
        holder.btnEditar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditarClick(usuario);
            }
        });
        
        // Click en eliminar
        holder.btnEliminar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEliminarClick(usuario);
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
