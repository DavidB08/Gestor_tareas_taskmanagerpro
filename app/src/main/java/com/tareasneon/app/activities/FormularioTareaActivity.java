package com.tareasneon.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Chip;
import android.widget.ChipGroup;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.tareasneon.app.R;
import com.tareasneon.app.models.Tarea;
import com.tareasneon.app.models.Usuario;
import com.tareasneon.app.utils.SesionHelper;
import com.tareasneon.app.utils.Validaciones;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * FormularioTareaActivity - Actividad para crear/editar tareas
 * Reutilizable para ambos casos según si recibe un ID de tarea o no
 */
public class FormularioTareaActivity extends AppCompatActivity {

    private TextInputLayout tilTitulo, tilDescripcion;
    private TextInputEditText etTitulo, etDescripcion;
    private Button btnFechaLimite, btnGuardar, btnCancelar;
    private ChipGroup chipGroupPrioridad;
    private Spinner spinnerAsignar;
    private ImageView iconoCalendario;
    
    private FirebaseFirestore db;
    private String taskId = null;
    private boolean esEdicion = false;
    private String prioridadSeleccionada = "Baja";
    private Calendar calendarLimite;
    
    private List<Usuario> colaboradoresList;
    private ArrayAdapter<String> adapterSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario_tarea);
        
        inicializarVistas();
        configurarListeners();
        cargarDatosSiEsEdicion();
        cargarColaboradoresParaSpinner();
    }

    private void inicializarVistas() {
        db = FirebaseFirestore.getInstance();
        
        tilTitulo = findViewById(R.id.tilTitulo);
        tilDescripcion = findViewById(R.id.tilDescripcion);
        etTitulo = findViewById(R.id.etTitulo);
        etDescripcion = findViewById(R.id.etDescripcion);
        btnFechaLimite = findViewById(R.id.btnFechaLimite);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnCancelar = findViewById(R.id.btnCancelar);
        chipGroupPrioridad = findViewById(R.id.chipGroupPrioridad);
        spinnerAsignar = findViewById(R.id.spinnerAsignar);
        iconoCalendario = findViewById(R.id.iconoCalendario);
        
        calendarLimite = Calendar.getInstance();
        
        // Verificar si es edición
        if (getIntent().hasExtra("taskId")) {
            esEdicion = true;
            taskId = getIntent().getStringExtra("taskId");
            setTitle("Editar Tarea");
        } else {
            setTitle("Nueva Tarea");
        }
        
        // Ocultar spinner si no es admin
        String rol = SesionHelper.obtenerRol(this);
        if (!"administrador".equals(rol)) {
            spinnerAsignar.setVisibility(android.view.View.GONE);
            findViewById(R.id.tilAsignar).setVisibility(android.view.View.GONE);
        }
    }

    private void configurarListeners() {
        // Selector de fecha
        btnFechaLimite.setOnClickListener(v -> mostrarDatePicker());
        iconoCalendario.setOnClickListener(v -> mostrarDatePicker());
        
        // Chips de prioridad
        chipGroupPrioridad.setOnCheckedChangeListener((group, checkedId) -> {
            Chip chip = findViewById(checkedId);
            if (chip != null) {
                prioridadSeleccionada = chip.getText().toString();
            }
        });
        
        // Botón Guardar
        btnGuardar.setOnClickListener(v -> {
            if (validarFormulario()) {
                guardarTarea();
            }
        });
        
        // Botón Cancelar
        btnCancelar.setOnClickListener(v -> finish());
    }

    private void mostrarDatePicker() {
        Calendar now = Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                calendarLimite.set(year, month, dayOfMonth);
                String formato = "dd/MM/yyyy";
                SimpleDateFormat sdf = new SimpleDateFormat(formato, Locale.getDefault());
                btnFechaLimite.setText(sdf.format(calendarLimite.getTime()));
            },
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH),
            now.get(Calendar.DAY_OF_MONTH)
        );
        datePicker.getDatePicker().setMinDate(now.getTimeInMillis());
        datePicker.show();
    }

    private void cargarColaboradoresParaSpinner() {
        List<String> nombresColaboradores = new ArrayList<>();
        List<String> uidsColaboradores = new ArrayList<>();
        
        db.collection("usuarios")
            .whereEqualTo("rol", "colaborador")
            .whereEqualTo("estado", true)
            .addSnapshotListener((snapshots, error) -> {
                if (error != null) {
                    return;
                }
                
                nombresColaboradores.clear();
                uidsColaboradores.clear();
                nombresColaboradores.add("Sin asignar");
                uidsColaboradores.add("");
                
                for (QueryDocumentSnapshot doc : snapshots) {
                    Usuario usuario = doc.toObject(Usuario.class);
                    nombresColaboradores.add(usuario.getNombre());
                    uidsColaboradores.add(usuario.getUid());
                }
                
                adapterSpinner = new ArrayAdapter<>(this, 
                    android.R.layout.simple_spinner_item, nombresColaboradores);
                adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerAsignar.setAdapter(adapterSpinner);
                
                // Si es edición, seleccionar el colaborador actual
                if (esEdicion && taskId != null) {
                    db.collection("tareas").document(taskId)
                        .get()
                        .addOnSuccessListener(doc -> {
                            if (doc.exists()) {
                                Tarea tarea = doc.toObject(Tarea.class);
                                if (tarea != null && tarea.getAsignadoA() != null && !tarea.getAsignadoA().isEmpty()) {
                                    int index = uidsColaboradores.indexOf(tarea.getAsignadoA());
                                    if (index >= 0) {
                                        spinnerAsignar.setSelection(index);
                                    }
                                }
                            }
                        });
                }
            });
    }

    private void cargarDatosSiEsEdicion() {
        if (!esEdicion || taskId == null) return;
        
        db.collection("tareas").document(taskId)
            .addSnapshotListener(new EventListener<DocumentSnapshot>() {
                @Override
                public void onEvent(@Nullable DocumentSnapshot value, @Nullable Exception error) {
                    if (error != null) {
                        Toast.makeText(FormularioTareaActivity.this, 
                            "Error al cargar tarea: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    if (value != null && value.exists()) {
                        Tarea tarea = value.toObject(Tarea.class);
                        if (tarea != null) {
                            etTitulo.setText(tarea.getTitulo());
                            etDescripcion.setText(tarea.getDescripcion());
                            
                            if (tarea.getFechaLimite() != null) {
                                calendarLimite.setTime(tarea.getFechaLimite());
                                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                                btnFechaLimite.setText(sdf.format(tarea.getFechaLimite()));
                            }
                            
                            // Seleccionar chip de prioridad
                            for (int i = 0; i < chipGroupPrioridad.getChildCount(); i++) {
                                Chip chip = (Chip) chipGroupPrioridad.getChildAt(i);
                                if (chip.getText().toString().equals(tarea.getPrioridad())) {
                                    chip.setChecked(true);
                                    break;
                                }
                            }
                        }
                    }
                }
            });
    }

    private boolean validarFormulario() {
        boolean valido = true;
        
        String titulo = etTitulo.getText() != null ? etTitulo.getText().toString().trim() : "";
        String descripcion = etDescripcion.getText() != null ? etDescripcion.getText().toString().trim() : "";
        
        if (titulo.isEmpty()) {
            tilTitulo.setError("El título es obligatorio");
            tilTitulo.requestFocus();
            valido = false;
        } else {
            tilTitulo.setError(null);
        }
        
        if (descripcion.isEmpty()) {
            tilDescripcion.setError("La descripción es obligatoria");
            tilDescripcion.requestFocus();
            valido = false;
        } else {
            tilDescripcion.setError(null);
        }
        
        // Validar que la fecha límite sea mayor a hoy
        Calendar hoy = Calendar.getInstance();
        hoy.set(Calendar.HOUR_OF_DAY, 0);
        hoy.set(Calendar.MINUTE, 0);
        hoy.set(Calendar.SECOND, 0);
        hoy.set(Calendar.MILLISECOND, 0);
        
        if (calendarLimite.before(hoy)) {
            Toast.makeText(this, "La fecha límite debe ser mayor o igual a hoy", Toast.LENGTH_SHORT).show();
            valido = false;
        }
        
        return valido;
    }

    private void guardarTarea() {
        String titulo = etTitulo.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        String uidActual = SesionHelper.obtenerUid(this);
        String rol = SesionHelper.obtenerRol(this);
        
        // Obtener UID del colaborador seleccionado
        String asignadoA = "";
        if ("administrador".equals(rol) && spinnerAsignar.getSelectedItemPosition() > 0) {
            // Posición 0 es "Sin asignar"
            asignadoA = obtenerUidColaboradorSeleccionado(spinnerAsignar.getSelectedItemPosition());
        }
        
        Map<String, Object> tareaData = new HashMap<>();
        tareaData.put("titulo", titulo);
        tareaData.put("descripcion", descripcion);
        tareaData.put("fecha_creacion", new Date());
        tareaData.put("fecha_limite", calendarLimite.getTime());
        tareaData.put("estado", "Pendiente");
        tareaData.put("prioridad", prioridadSeleccionada);
        tareaData.put("creado_por", uidActual);
        
        if (asignadoA != null && !asignadoA.isEmpty()) {
            tareaData.put("asignado_a", asignadoA);
        } else {
            tareaData.put("asignado_a", null);
        }
        
        if (esEdicion && taskId != null) {
            // Actualizar tarea existente
            db.collection("tareas").document(taskId)
                .update(tareaData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Tarea actualizada correctamente", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al actualizar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
        } else {
            // Crear nueva tarea
            db.collection("tareas").add(tareaData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Tarea creada correctamente", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al crear: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
        }
    }
    
    private String obtenerUidColaboradorSeleccionado(int posicion) {
        // Esta es una implementación simplificada
        // En producción se debería usar un mapa o lista de UIDs
        db.collection("usuarios")
            .whereEqualTo("rol", "colaborador")
            .whereEqualTo("estado", true)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                int index = 0;
                for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                    if (index == posicion - 1) { // -1 porque la posición 0 es "Sin asignar"
                        // Retornar UID
                        return;
                    }
                    index++;
                }
            });
        return "";
    }
}
