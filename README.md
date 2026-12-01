# DXN BODY – Explora tu cuerpo, descubre el bienestar

**Confluencia de Liderazgo · Impulsado por Yuriko Rivas Cuba · DXN Pichanaki**

Aplicación Android educativa e interactiva para explorar el cuerpo humano, aprender cómo funcionan sus órganos
y sistemas, y conocer el catálogo de productos DXN de forma responsable.

| Bienvenida | Menú | Explora tu cuerpo | Órgano seleccionado | Vista posterior |
|---|---|---|---|---|
| ![](docs/capturas/bienvenida.jpg) | ![](docs/capturas/menu.jpg) | ![](docs/capturas/explora.jpg) | ![](docs/capturas/corazon.jpg) | ![](docs/capturas/posterior.jpg) |
| **Capa de huesos** | **Ficha del órgano** | **Sistema digestivo** | **Buscador** | **Producto** |
| ![](docs/capturas/huesos.jpg) | ![](docs/capturas/ficha.jpg) | ![](docs/capturas/sistema.jpg) | ![](docs/capturas/buscador.jpg) | ![](docs/capturas/producto.jpg) |

## APK de prueba
`dist/DXN-Body-1.0.0-prueba.apk` — Android 8.0 o superior. Instrucciones en [docs/COMPILACION.md](docs/COMPILACION.md).

## Funcionalidades
- **Cuerpo humano interactivo** (2D vectorial, arquitectura preparada para 3D): vistas frontal y posterior, giro
  deslizando, zoom con pellizco, figura femenina/masculina y 6 capas (órganos, huesos, músculos, circulación,
  nervios, sistema inmune). Al tocar, el órgano se ilumina y se muestra su nombre, descripción y acceso a la ficha.
- **18 fichas de órganos y estructuras**: ilustración, ¿qué función cumple?, dato curioso, ¿cómo cuidarlo?,
  sistemas a los que pertenece y productos DXN relacionados (solo con fundamento registrado).
- **11 sistemas del cuerpo**, que se iluminan sobre la figura, con su explicación.
- **Catálogo DXN** editable: foto, ingredientes, descripción, información nutricional, presentación, modo de
  consumo según etiqueta, advertencias, registro sanitario, estado de verificación y botón «CONOCE ESTE PRODUCTO».
- **Buscador inteligente** sin conexión, con derivación a un profesional de salud ante síntomas o enfermedades.
- **Conoce DXN**, **Confluencia de Liderazgo** y **Contactar a un asesor** por WhatsApp (número configurable).
- Compartir fichas y productos por WhatsApp, favoritos, historial, modo oscuro, funcionamiento sin conexión y
  actualización del catálogo por internet.
- **Panel administrativo** con PIN: productos, fotos, relaciones, textos institucionales, WhatsApp,
  catálogo remoto e importación/exportación JSON. Ver [docs/ADMINISTRACION.md](docs/ADMINISTRACION.md).

## Responsabilidad sanitaria
La app es educativa: no diagnostica, no promete curaciones y no presenta productos como tratamiento. Los productos
se muestran por su composición según la etiqueta oficial; el catálogo inicial es un **borrador sin verificar**
que el administrador debe completar con la información oficial de DXN Perú.

## Tecnología
Kotlin · Jetpack Compose · Material 3 · MVVM · Room · DataStore · Navigation Compose · Retrofit · WorkManager · Coil.
Detalles en [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md).
