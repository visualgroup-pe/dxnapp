# Arquitectura de DXN Body

**Kotlin · Jetpack Compose · Material 3 · MVVM · Room · DataStore · Navigation Compose · Retrofit · WorkManager · Coil**

```
app/src/main/java/pe/confluencia/dxnbody/
├── DxnBodyApp.kt / AppContainer.kt   Aplicación e inyección de dependencias manual
├── MainActivity.kt                   Splash + tema + navegación
├── body/                             MOTOR ANATÓMICO
│   ├── BodyGeometryData.kt           Trazados generados (tools/body_geometry.py)
│   ├── SvgPath.kt / BodyModel.kt     Análisis de trazados y prueba de toque (JVM pura, testeable)
│   ├── BodyCanvas.kt                 Render 2D: zoom, giro frontal/posterior, resaltado
│   └── BodyRenderer.kt               Contrato para un futuro renderizador 3D
├── data/
│   ├── local/                        Room: órganos, sistemas, productos, relaciones, favoritos, historial, textos
│   ├── seed/                         Contenido educativo inicial + catálogo borrador
│   ├── prefs/                        DataStore: tema, WhatsApp, PIN (hash SHA-256 con sal), URL del catálogo
│   ├── remote/                       Retrofit + formato JSON del catálogo + WorkManager (sincronización)
│   └── repo/                         Repositorios
├── domain/search/                    Buscador inteligente (local, sin conexión)
├── ui/                               Tema, componentes, navegación y pantallas (feature/*)
└── util/                             Compartir y WhatsApp
```

## Cuerpo humano interactivo
- Lienzo de referencia de 400 × 900 unidades con **333 estructuras** en 6 capas (órganos, huesos, músculos,
  circulación, nervios, inmune), vistas **frontal y posterior** y figura femenina o masculina.
- Cada estructura tiene un **objetivo** (`organ:heart`, `system:endocrine`…). Al tocar, `BodyModel.hitTest`
  busca la estructura más alta bajo el dedo (con tolerancia para trazos finos); si se toca el cuerpo fuera de
  un órgano, devuelve la estructura de la capa (p. ej. la piel).
- Gestos: toque = seleccionar · pellizco = zoom · arrastre horizontal = girar · doble toque = acercar/restablecer.
- Para modificar la anatomía, edite `tools/body_geometry.py` y ejecute `python3 tools/body_geometry.py`
  (regenera el Kotlin y vistas previas SVG en `tools/out/`).

## Camino a 3D
`BodyRenderer` define el contrato (`Render(state, scene, onTap, …)`). Para incorporar 3D:
1. Preparar un modelo glTF/GLB optimizado cuyos nodos se llamen como los IDs de órganos (`heart`, `lungs`, `liver`…).
2. Implementar `Body3DRenderer` (por ejemplo con SceneView/Filament), traduciendo el toque sobre un nodo al mismo
   `BodyTarget` y resaltando los nodos de `BodyScene.focus`.
3. Proveerlo con `CompositionLocalProvider(LocalBodyRenderer provides Body3DRenderer)`.
El resto de la app (fichas, sistemas, productos, buscador) no cambia.

## Datos y actualización sin recompilar
- Órganos y sistemas: contenido de la app, versionado con `SeedManager.CONTENT_VERSION`.
- Productos, relaciones y textos institucionales: pertenecen al administrador; se editan en el panel, se
  importan/exportan en JSON o se sincronizan desde una URL https (cada 12 h con conexión, o «Sincronizar ahora»).
- Todo se guarda en Room, por lo que funciona **sin conexión**; las fotos remotas quedan en la caché de Coil y
  las subidas desde el teléfono se copian al almacenamiento interno.

## Buscador inteligente
`SmartSearchEngine` normaliza el texto (sin tildes), detecta la intención (función, cuidado, productos,
ingredientes, modo de consumo) y localiza órganos, sistemas y productos. Si detecta síntomas, enfermedades,
tratamientos o promesas de prevención/curación, **deriva a un profesional de salud y no muestra productos**.
Está preparado para conectarse en el futuro a un servicio remoto mediante Retrofit si se desea.
