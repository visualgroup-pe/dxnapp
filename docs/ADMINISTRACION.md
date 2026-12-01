# Guía del panel administrativo

Acceso: **Menú › ⚙ Ajustes › Panel administrativo**. La primera vez se crea un PIN de 4 a 8 dígitos
(se guarda cifrado con hash; si lo olvida, borre los datos de la app desde Ajustes de Android).

## Qué puede hacer
| Función | Dónde |
|---|---|
| Agregar, editar, ocultar o eliminar productos | Productos DXN |
| Subir fotografías (galería) o indicar una URL https | Editar producto |
| Ingredientes, descripción, información nutricional, presentación, modo de consumo, advertencias, registro sanitario, fuente | Editar producto |
| Marcar «Información verificada con la etiqueta oficial» (requiere indicar la fuente) | Editar producto |
| Relacionar el producto con órganos y sistemas (cada relación exige un **fundamento**) | Editar producto › Relaciones |
| Editar «Conoce DXN» y «Confluencia de Liderazgo» o agregar secciones | Textos institucionales |
| Cambiar el número de WhatsApp y el nombre del asesor | Inicio del panel |
| Actualizar el catálogo desde internet sin reinstalar | Catálogo remoto |
| Respaldar / editar / publicar el catálogo en JSON | Importar / exportar |

Las notas entre corchetes que empiezan con `[Administrador: …]` en los textos institucionales **no se
muestran al público**: indican qué información oficial falta completar.

## Estado del catálogo inicial
El catálogo viene como **borrador**: 8 productos con su nombre comercial y, cuando se desprende del propio
nombre, su ingrediente principal. **Ninguno está verificado** y no tienen modo de consumo, advertencias,
información nutricional ni relaciones con órganos: deben completarse con la etiqueta oficial de DXN Perú.
«Lion's Mane» está oculto hasta confirmar su disponibilidad en el catálogo oficial.

## Catálogo remoto
1. Exporte el catálogo (o parta de `docs/catalogo-ejemplo.json`), complételo y súbalo a un alojamiento con
   enlace https directo al archivo (p. ej. GitHub, Firebase Hosting o su web).
2. Pegue la URL en «Catálogo remoto» y pulse **Sincronizar ahora**. Luego la app se actualizará sola cada
   12 horas cuando haya internet, en todos los teléfonos que tengan configurada esa URL.
3. Los productos se identifican por `code`; las relaciones sin `basis` (fundamento) se descartan.

## Reglas de contenido (responsabilidad sanitaria)
- Transcriba ingredientes, modo de consumo y advertencias **exactamente** de la etiqueta oficial.
- No escriba que un producto cura, previene, trata o revierte enfermedades, ni que reemplaza medicamentos.
- Relacione productos con órganos o sistemas solo por su composición o aporte nutricional verificable,
  nunca como tratamiento.
- Haga revisar los textos comerciales por una persona con conocimiento de la normativa peruana de publicidad
  de alimentos/suplementos y protección al consumidor antes de publicar la app.

## Fotografías incluidas
La app trae fotos **referenciales** de 4 productos (Reishi Gano, Lingzhi Coffee 3 en 1, Spirulina y Pasta dental
Ganozhi), tomadas de pngwing.com, sin fondo y optimizadas (`app/src/main/assets/products/`). Se muestran con la
nota «Imagen referencial» y solo se aplican a productos que no tengan una foto propia; cualquier foto subida
desde el panel las reemplaza. Se recomienda sustituirlas por fotografías oficiales de DXN Perú: las imágenes de
pngwing provienen de terceros y su licencia de uso no está garantizada para fines comerciales.

En `docs/imagenes-productos/` hay más imágenes de productos DXN que aún no están en el catálogo
(Lingzhi Black Coffee, Cream Coffee, Vita Café, aceite de masaje Gano) para usarlas si se agregan.
