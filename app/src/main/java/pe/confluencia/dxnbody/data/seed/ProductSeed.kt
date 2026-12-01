package pe.confluencia.dxnbody.data.seed

import pe.confluencia.dxnbody.data.local.ProductEntity

/**
 * Catálogo INICIAL EN BORRADOR.
 *
 * - Solo incluye el nombre comercial, la categoría y el ingrediente que se desprende
 *   de la propia denominación del producto.
 * - Todos los productos están marcados como NO verificados (verified = false).
 * - Descripción, información nutricional, presentación, modo de consumo, advertencias
 *   y registro sanitario quedan VACÍOS para completarse con la etiqueta oficial desde el
 *   panel administrativo o mediante sincronización del catálogo.
 * - No se crean relaciones con órganos ni sistemas: deben definirse por un administrador
 *   indicando su fundamento.
 */
object ProductSeed {
    private const val DRAFT =
        "Borrador inicial: ingrediente indicado según la denominación comercial. Verificar con la etiqueta oficial de DXN Perú."

    /** Fotografías referenciales incluidas en la app (assets/products). */
    const val ASSET_PREFIX = "file:///android_asset/products/"
    val DEFAULT_IMAGES: Map<String, String> = listOf(
        "dxn-reishi-gano", "dxn-lingzhi-coffee-3in1", "dxn-spirulina", "dxn-ganozhi-toothpaste",
    ).associateWith { "$ASSET_PREFIX$it.webp" }

    val all get() = baseProducts.map { p -> DEFAULT_IMAGES[p.code]?.let { p.copy(imageUri = it) } ?: p }

    private val baseProducts = listOf(
        ProductEntity(code = "dxn-reishi-gano", name = "Reishi Gano (RG)", category = "Suplementos alimenticios",
            mainIngredients = "Ganoderma lucidum", source = DRAFT),
        ProductEntity(code = "dxn-ganocelium", name = "Ganocelium (GL)", category = "Suplementos alimenticios",
            mainIngredients = "Micelio de Ganoderma lucidum", source = DRAFT),
        ProductEntity(code = "dxn-lingzhi-coffee-3in1", name = "Lingzhi Coffee 3 en 1", category = "Bebidas",
            mainIngredients = "Café instantáneo, extracto de Ganoderma", source = DRAFT),
        ProductEntity(code = "dxn-spirulina", name = "Spirulina", category = "Suplementos alimenticios",
            mainIngredients = "Spirulina (microalga)", source = DRAFT),
        ProductEntity(code = "dxn-cordyceps", name = "Cordyceps (Cordypine)", category = "Suplementos alimenticios",
            mainIngredients = "Cordyceps", source = DRAFT),
        ProductEntity(code = "dxn-lions-mane", name = "Lion's Mane (Melena de león)", category = "Suplementos alimenticios",
            mainIngredients = "Hericium erinaceus (melena de león)",
            source = "$DRAFT Confirmar disponibilidad en el catálogo oficial de DXN Perú antes de activarlo.",
            active = false),
        ProductEntity(code = "dxn-ganozhi-toothpaste", name = "Pasta dental Ganozhi", category = "Cuidado personal",
            source = DRAFT),
        ProductEntity(code = "dxn-ganozhi-soap", name = "Jabón Ganozhi", category = "Cuidado personal",
            source = DRAFT),
    )
}
