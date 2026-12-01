# Compilar DXN Body y generar el APK

## Requisitos
- **Android Studio** Ladybug (2024.2) o superior, o bien JDK 17+ y el Android SDK (plataforma 35, build-tools 35.0.0).
- Conexión a internet la primera vez (descarga de Gradle 8.11.1 y dependencias).

## Abrir en Android Studio
1. `File › Open…` y elegir la carpeta raíz del proyecto (la que contiene `settings.gradle.kts`).
2. Esperar la sincronización de Gradle.
3. Elegir un dispositivo o emulador y pulsar **Run ▶**.

## Desde la línea de comandos
```bash
./gradlew assembleDebug
```
APK de prueba: `app/build/outputs/apk/debug/app-debug.apk` (se instala como «DXN Body», id `pe.confluencia.dxnbody.debug`).

```bash
./gradlew testDebugUnitTest
```
Ejecuta las 24 pruebas (geometría y toques del cuerpo, buscador, base de datos, sincronización y flujos de pantalla con Robolectric). Las capturas se guardan en `app/build/screenshots/`.

## APK final firmado (para distribuir)
1. Crear una clave de firma (una sola vez, **guárdela en un lugar seguro**: sin ella no podrá publicar actualizaciones):
   ```bash
   keytool -genkeypair -v -keystore dxnbody.jks -alias dxnbody -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Crear `keystore.properties` en la raíz del proyecto (está excluido de git):
   ```properties
   storeFile=dxnbody.jks
   storePassword=SU_CLAVE
   keyAlias=dxnbody
   keyPassword=SU_CLAVE
   ```
3. Generar:
   ```bash
   ./gradlew assembleRelease     # APK  → app/build/outputs/apk/release/app-release.apk
   ./gradlew bundleRelease       # AAB para Google Play → app/build/outputs/bundle/release/
   ```
   La versión release está optimizada con R8 (≈2,5 MB).

Antes de cada nueva versión, aumente `versionCode` y `versionName` en `app/build.gradle.kts`.

## Instalar el APK de prueba en un teléfono
1. Copiar `dist/DXN-Body-1.0.0-prueba.apk` al teléfono (o enviarlo por WhatsApp/Drive).
2. Abrirlo y permitir «Instalar apps de origen desconocido» cuando Android lo solicite.
