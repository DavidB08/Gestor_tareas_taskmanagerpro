# 🚀 Tareas Neón - Gestión de Tareas con Roles

Aplicación Android de **Gestión de Tareas con Roles** desarrollada en **Java + Firebase** con diseño **Neón Transparente (Glassmorphism)** en paleta **Azul/Blanco**.

## 📋 Características Principales

- ✅ **Autenticación Firebase** (Email/Password)
- ✅ **3 Roles**: Administrador, Colaborador, Usuario
- ✅ **CRUD en Tiempo Real** con Firestore
- ✅ **Auto-Login** con SharedPreferences
- ✅ **UI Glassmorphism** futurista neón
- ✅ **8 Pantallas** completas
- ✅ **Validaciones** y manejo de errores
- ✅ **Soporte Landscape**

## 🔥 Configuración de Firebase (¡IMPORTANTE!)

### Paso 1: Crear proyecto en Firebase
1. Ve a [console.firebase.google.com](https://console.firebase.google.com/)
2. Crea un nuevo proyecto o selecciona uno existente
3. El nombre del proyecto puede ser cualquiera (ej: "TareasNeon")

### Paso 2: Registrar aplicación Android
1. Haz clic en el icono **Android** (🤖)
2. **Nombre del paquete Android**: `com.tareasneon.app` ⚠️ **DEBE SER EXACTO**
3. No es necesario ingresar SHA-1 inicialmente
4. Haz clic en **Registrar app**

### Paso 3: Descargar google-services.json
1. En el siguiente paso, haz clic en **Descargar google-services.json**
2. Guarda el archivo descargado
3. **Copia el archivo** a la carpeta `app/` de tu proyecto:
   ```
   Gestor_tareas_taskmanagerpro/app/google-services.json
   ```

### Paso 4: Habilitar Authentication
1. En Firebase Console, ve a **Authentication**
2. Haz clic en **Comenzar**
3. Habilita el método **Correo electrónico/Contraseña**
4. Guarda los cambios

### Paso 5: Crear base de datos Firestore
1. Ve a **Firestore Database**
2. Haz clic en **Crear base de datos**
3. Selecciona **Modo prueba** (para desarrollo)
4. Elige una ubicación cercana
5. Haz clic en **Habilitar**

### Paso 6: Aplicar reglas de seguridad
Ve a **Firestore Database > Reglas** y pega el contenido de `REGLAS_FIRESTORE.md`

## 📦 Estructura del Proyecto

```
com.tareasneon.app
├── models/
│   ├── Usuario.java
│   └── Tarea.java
├── adapters/
│   ├── UsuarioAdapter.java
│   └── TareaAdapter.java
├── activities/
│   ├── SplashActivity.java
│   ├── LoginActivity.java
│   ├── RegistroActivity.java
│   ├── AdminDashboardActivity.java
│   ├── UsuariosActivity.java
│   ├── TareasAdminActivity.java
│   ├── TareasColaboradorActivity.java
│   ├── MisTareasActivity.java
│   └── FormularioTareaActivity.java
├── utils/
│   ├── Constants.java
│   ├── SesionHelper.java
│   └── Validaciones.java
└── res/
    ├── layout/ (9 archivos XML)
    ├── drawable/ (16 archivos XML)
    └── values/ (colors.xml, strings.xml, themes.xml)
```

## 🎨 Diseño Neón Transparente

### Paleta de Colores
- **Fondo**: #050D1A → #0A1428 (degradado oscuro)
- **Cian Neón**: #00E5FF
- **Azul Brillante**: #00BFFF
- **Azul Suave**: #4DA6FF
- **Texto Blanco**: #FFFFFF
- **Texto Secundario**: #B3FFFFFF (70%)
- **Vidrio**: #14FFFFFF (8%)

### Elementos UI
- Cards con efecto glass ( esquinas 20dp, stroke cian)
- Botones píldora con degradado y glow
- Inputs de vidrio con underline neón
- Iconos vectoriales blancos con tinte cian

## 👥 Roles y Permisos

### Administrador
- ✅ Ver dashboard con estadísticas
- ✅ Gestionar usuarios (crear, editar rol, eliminar)
- ✅ Gestionar TODAS las tareas
- ✅ Asignar tareas a colaboradores

### Colaborador
- ✅ Ver tareas asignadas
- ✅ Cambiar estado (En progreso / Completada)
- ❌ NO puede crear/editar/eliminar tareas

### Usuario
- ✅ Ver SUS tareas creadas
- ✅ Crear, editar y eliminar sus tareas
- ✅ Marcar como completada

## 🧪 Checklist de Sustentación

- [x] Compila sin errores desde GitHub
- [x] Auto-Login funciona (SharedPreferences + getCurrentUser)
- [x] Contraseña visible/oculta con toggle Material
- [x] Cerrar sesión destruye caché y token
- [x] Colaborador NO ve funciones críticas (View.GONE)
- [x] Admin cambia rol y elimina usuarios en tiempo real
- [x] CRUD reacciona en tiempo real (addSnapshotListener)
- [x] setError() bloquea formularios inválidos
- [x] Sin crash al rotar a landscape
- [x] Código Java limpio con métodos separados

## 🛠 Requisitos Técnicos

- **Android Studio**: Hedgehog o superior
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Gradle**: 8.4
- **Java**: 8+

## 🚀 Primeros Pasos

1. **Configura Firebase** (ver sección anterior)
2. **Sincroniza Gradle**: File > Sync Project with Gradle Files
3. **Ejecuta**: Click en ▶ Run (Shift+F10)
4. **Crea usuario admin** en RegistroActivity
5. **Explora** todas las funcionalidades

## 📝 Credenciales de Prueba

Para crear un administrador:
1. Abre la app
2. Ve a "Crear cuenta"
3. Ingresa tus datos
4. Selecciona rol: **Administrador**
5. Activa el switch "Activo"
6. Click en "Crear Usuario"

## 🔒 Reglas de Seguridad Firestore

Consulta el archivo `REGLAS_FIRESTORE.md` para las reglas recomendadas por rol.

## 📄 Licencia

Proyecto académico para el curso "Programación de Aplicaciones Móviles II" - Momento 3 (Sustentación).

---

**¡Listo para compilar!** Solo falta colocar tu archivo `google-services.json` en la carpeta `app/`.
