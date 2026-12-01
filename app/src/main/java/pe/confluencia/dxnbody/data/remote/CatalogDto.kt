package pe.confluencia.dxnbody.data.remote

import kotlinx.serialization.Serializable

/**
 * Formato JSON del catálogo editable (sincronización remota, importación y exportación).
 * Ver docs/catalogo-ejemplo.json.
 */
@Serializable
data class CatalogDto(
    val schemaVersion: Int = 1,
    val updatedAt: String = "",
    val products: List<ProductDto> = emptyList(),
    val institutional: List<InstitutionalDto> = emptyList(),
    val whatsappNumber: String? = null,
)

@Serializable
data class ProductDto(
    val code: String,
    val name: String,
    val category: String = "",
    val mainIngredients: String = "",
    val description: String = "",
    val nutritionInfo: String = "",
    val presentation: String = "",
    val usage: String = "",
    val warnings: String = "",
    val sanitaryRegistry: String = "",
    val imageUrl: String = "",
    val infoUrl: String = "",
    val source: String = "",
    val verified: Boolean = false,
    val active: Boolean = true,
    val links: List<LinkDto> = emptyList(),
)

@Serializable
data class LinkDto(val type: String, val id: String, val basis: String)

@Serializable
data class InstitutionalDto(val key: String, val section: String, val title: String, val body: String, val order: Int = 0)
