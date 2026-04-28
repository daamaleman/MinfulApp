# Mindful

App Android de meditación y bienestar creada con Jetpack Compose + Material 3.

## Flujo
- Login local con validación de correo y contraseña.
- La sesión se guarda en almacenamiento interno del dispositivo.
- Si existe una sesión guardada, la app entra directamente a Home.
- Navegación principal: Home, Detail y Profile.

## Ejecutar
```powershell
.\gradlew.bat :app:assembleDebug
```

## Credenciales
No hay backend. Puedes iniciar sesión con un correo válido y una contraseña de al menos 6 caracteres.
