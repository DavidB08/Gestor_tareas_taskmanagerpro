# Reglas de Seguridad para Firebase Firestore

## Instrucciones:
1. Ve a Firebase Console → Firestore Database → Rules
2. Copia y pega las siguientes reglas
3. Publica las reglas

## Reglas sugeridas por rol:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Función auxiliar para verificar autenticación
    function estaAutenticado() {
      return request.auth != null;
    }
    
    // Función para obtener el rol del usuario
    function obtenerRol() {
      let userData = get(/databases/$(database)/documents/usuarios/$(request.auth.uid)).data;
      return userData.rol;
    }
    
    // Colección de usuarios
    match /usuarios/{userId} {
      // Cualquier usuario autenticado puede leer su propio perfil
      allow read: if estaAutenticado() && (resource.data.uid == request.auth.uid || obtenerRol() == 'administrador');
      
      // Solo admin puede crear/actualizar/eliminar usuarios
      allow create, update, delete: if estaAutenticado() && obtenerRol() == 'administrador';
    }
    
    // Colección de tareas
    match /tareas/{tareaId} {
      // Admin puede hacer todo
      allow read, write: if estaAutenticado() && obtenerRol() == 'administrador';
      
      // Colaborador puede leer tareas asignadas y actualizar estado
      allow read: if estaAutenticado() && 
        (obtenerRol() == 'colaborador' && resource.data.asignado_a == request.auth.uid);
      allow update: if estaAutenticado() && 
        (obtenerRol() == 'colaborador' && resource.data.asignado_a == request.auth.uid)
        && request.resource.data.diff(resource.data).affectedKeys().hasOnly(['estado', 'fecha_terminacion']);
      
      // Usuario normal puede leer y escribir sus propias tareas
      allow read, write: if estaAutenticado() && 
        (obtenerRol() == 'usuario' && resource.data.creado_por == request.auth.uid);
    }
  }
}
```

## Notas importantes:
- Estas reglas aseguran que cada rol solo tenga acceso a lo que le corresponde
- El administrador tiene acceso total
- El colaborador solo ve tareas asignadas a él
- El usuario normal solo ve tareas que creó
- Las actualizaciones de estado están restringidas para colaboradores
