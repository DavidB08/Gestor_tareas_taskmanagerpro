# Tareas Neón - Gestión de Tareas con Roles

Aplicación Android de **Gestión de Tareas con Roles** desarrollada en **Java** con estilo visual **NEÓN TRANSPARENTE** (Glassmorphism futurista) usando la paleta **AZUL y BLANCO**.

## 📋 Características

- ✅ Autenticación con Firebase Auth
- ✅ Base de datos en tiempo real con Cloud Firestore
- ✅ Caché local con SharedPreferences (auto-login)
- ✅ Sistema de roles: Administrador, Colaborador, Usuario
- ✅ UI/UX con Material Design y estilo Glassmorphism
- ✅ CRUD completo de tareas en tiempo real
- ✅ Validaciones de formularios
- ✅ Soporte para rotación de pantalla

## 🏗️ Estructura del Proyecto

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
    ├── layout/
    ├── layout-land/
    ├── drawable/
    └── values/
```

## 🔧 Configuración Requerida

### 1. Firebase Setup

1. Crea un proyecto en [Firebase Console](https://console.firebase.google.com/)
2. Agrega una app Android con package: `com.tareasneon.app`
3. Descarga `google-services.json` y colócalo en `app/`
4. Habilita **Authentication** (Email/Password)
5. Habilita **Firestore Database**
6. Aplica las reglas de seguridad (ver REGLAS_FIRESTORE.md)

### 2. Dependencias

El proyecto ya incluye en `build.gradle`:
- Firebase Auth
- Firebase Firestore
- Material Components
- AndroidX

## 🚀 Compilación

```bash
# Clonar repositorio
git clone <url-repositorio>

# Abrir en Android Studio
# Sync Gradle files
# Ejecutar en emulador o dispositivo físico
```

## 👥 Roles y Permisos

| Rol | Permisos |
|-----|----------|
| **Administrador** | CRUD completo de usuarios y tareas, asignar tareas, cambiar roles |
| **Colaborador** | Ver tareas asignadas, actualizar estado (En progreso/Completada) |
| **Usuario** | CRUD de sus propias tareas |

## 🎨 Estilo Visual

- **Fondo**: Degradado azul oscuro (#050D1A → #0A1428)
- **Cian Neón**: #00E5FF
- **Azul Brillante**: #00BFFF
- **Azul Suave**: #4DA6FF
- **Glassmorphism**: Fondos semitransparentes con bordes neón

## 📱 Pantallas

1. **Splash** - Auto-login
2. **Login** - Iniciar sesión
3. **Registro** - Crear usuario con rol
4. **Dashboard Admin** - Panel con estadísticas
5. **Usuarios** - Gestión de usuarios (Admin)
6. **Tareas Admin** - CRUD completo (Admin)
7. **Tareas Colaborador** - Solo lectura/estado
8. **Mis Tareas** - Tareas propias (Usuario)
9. **Formulario Tarea** - Crear/Editar tarea

## ✅ Checklist de Sustentación

- [x] Compila sin errores
- [x] Auto-Login funciona
- [x] Contraseña visible/oculta con toggle
- [x] Cerrar Sesión destruye caché
- [x] Roles con permisos correctos (View.GONE)
- [x] Admin cambia rol y elimina usuarios
- [x] CRUD en tiempo real (addSnapshotListener)
- [x] setError() en validaciones
- [x] Sin crash al rotar pantalla
- [x] Código limpio con métodos separados

## 📄 Licencia

Proyecto académico para el curso "Programación de Aplicaciones Móviles II"
