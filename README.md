# DespiertaYa

Aplicación personal de alarma despertador para Android, 100% offline y sin anuncios, diseñada para obligar al usuario a completar retos antes de poder apagar el sonido.

## Qué incluye

- **Retos obligatorios para apagar la alarma** (de 1 a 5 repeticiones configurables):
  - **Matemáticas**: 3 niveles de dificultad (fácil, medio y difícil), con 3 operaciones consecutivas por cada ejercicio.
  - **Secuencia de memoria**: cuadrícula 3×3 donde se iluminan 5 casillas en orden aleatorio que debe repetirse exactamente.
  - **Agitar el teléfono**: conteo de 30 sacudidas firmes usando el acelerómetro (`SensorManager`).
  - **Escaneo de código de barras / QR**: lectura offline con CameraX y ML Kit para verificar el código de un objeto previamente registrado en Ajustes.
- **Motor de alarma**:
  - Programación exacta mediante `AlarmManager.setAlarmClock`.
  - `ForegroundService` con audio en bucle sobre el canal de alarma (`AudioAttributes.USAGE_ALARM`) y vibración continua.
  - Pantalla de alarma activa sobre pantalla de bloqueo (`setShowWhenLocked`, `setTurnScreenOn`) con bloqueo del botón Atrás y pausa temporal de 10 segundos para pensar.
  - Reprogramación automática tras reiniciar el dispositivo (`BOOT_COMPLETED`).
- **Interfaz nocturna**:
  - Tema oscuro por defecto (`#0D1117`) pensado para no encandilar de noche.
  - Selector de hora estilo rueda (formato 12h con `a.m.` / `p.m.`, ajuste magnético y feedback háptico) con cálculo en tiempo real del tiempo restante.
  - Selector de color de acento configurable y persistente (5 tonos nocturnos).
  - Verificación en pantalla principal de permisos críticos (alarmas exactas, notificaciones y pantalla completa).

## Stack técnico

- **Lenguaje**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Persistencia**: Room (con KSP) y DataStore Preferences
- **Cámara y escaneo**: CameraX + ML Kit Barcode Scanning (on-device)
- **SDK**: `minSdk 26` / `targetSdk 35`

## Cómo compilar el APK de prueba

Desde la raíz del proyecto, ejecuta:

```bash
./gradlew assembleDebug
```

El APK generado quedará en:

```text
app/build/outputs/apk/debug/app-debug.apk
```
