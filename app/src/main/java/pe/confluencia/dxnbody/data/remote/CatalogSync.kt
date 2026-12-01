package pe.confluencia.dxnbody.data.remote

import androidx.room.withTransaction
import pe.confluencia.dxnbody.data.local.AppDatabase
import pe.confluencia.dxnbody.data.local.InstitutionalEntity
import pe.confluencia.dxnbody.data.local.ProductEntity
import pe.confluencia.dxnbody.data.local.ProductLinkEntity
import pe.confluencia.dxnbody.data.prefs.SettingsRepository

data class SyncResult(val products: Int, val links: Int, val institutional: Int) {
    val message get() = "$products productos, $links relaciones y $institutional textos actualizados"
}

/** Aplica y genera catálogos JSON. Usado por la sincronización remota y por importar/exportar. */
class CatalogSync(
    private val db: AppDatabase,
    private val settings: SettingsRepository,
    private val api: CatalogApi?,
) {
    suspend fun syncFromRemote(): SyncResult {
        val url = settings.current().catalogUrl
        require(url.startsWith("https://")) { "Configura una URL https del catálogo en el panel administrativo." }
        val dto = requireNotNull(api) { "Sin cliente remoto" }.fetchCatalog(url)
        val result = apply(dto)
        settings.setSyncResult(System.currentTimeMillis(), result.message)
        return result
    }

    fun parse(json: String): CatalogDto = CatalogApi.json.decodeFromString(CatalogDto.serializer(), json)

    suspend fun apply(dto: CatalogDto): SyncResult {
        require(dto.schemaVersion <= 1) { "Versión de catálogo no compatible: ${dto.schemaVersion}" }
        var links = 0
        db.withTransaction {
            val dao = db.productDao()
            dto.products.forEach { p ->
                require(p.code.isNotBlank() && p.name.isNotBlank()) { "Cada producto requiere 'code' y 'name'" }
                val existing = dao.byCode(p.code)
                val entity = ProductEntity(
                    id = existing?.id ?: 0, code = p.code.trim(), name = p.name.trim(), category = p.category,
                    mainIngredients = p.mainIngredients, description = p.description, nutritionInfo = p.nutritionInfo,
                    presentation = p.presentation, usage = p.usage, warnings = p.warnings,
                    sanitaryRegistry = p.sanitaryRegistry,
                    // Conserva la foto local si el catálogo remoto no trae una URL.
                    imageUri = p.imageUrl.ifBlank { existing?.imageUri ?: "" },
                    infoUrl = p.infoUrl, source = p.source, verified = p.verified, active = p.active,
                    updatedAt = System.currentTimeMillis(),
                )
                val id = if (existing == null) dao.insert(entity) else { dao.upsert(entity); existing.id }
                val valid = p.links.filter { it.type in setOf("organ", "system") && it.id.isNotBlank() && it.basis.isNotBlank() }
                dao.replaceLinks(id, valid.map { ProductLinkEntity(id, it.type, it.id, it.basis) })
                links += valid.size
            }
            if (dto.institutional.isNotEmpty()) {
                db.contentDao().upsertInstitutional(dto.institutional.map {
                    InstitutionalEntity(it.key, it.section, it.title, it.body, it.order)
                })
            }
        }
        dto.whatsappNumber?.takeIf { it.isNotBlank() }?.let {
            settings.setWhatsapp(it, settings.current().advisorName)
        }
        return SyncResult(dto.products.size, links, dto.institutional.size)
    }

    suspend fun export(): CatalogDto {
        val dao = db.productDao()
        val links = dao.allLinksOnce().groupBy { it.productId }
        return CatalogDto(
            schemaVersion = 1,
            updatedAt = java.time.LocalDate.now().toString(),
            products = dao.allProductsOnce().map { p ->
                ProductDto(
                    code = p.code, name = p.name, category = p.category, mainIngredients = p.mainIngredients,
                    description = p.description, nutritionInfo = p.nutritionInfo, presentation = p.presentation,
                    usage = p.usage, warnings = p.warnings, sanitaryRegistry = p.sanitaryRegistry,
                    imageUrl = p.imageUri.takeIf { it.startsWith("http") } ?: "", infoUrl = p.infoUrl,
                    source = p.source, verified = p.verified, active = p.active,
                    links = links[p.id].orEmpty().map { LinkDto(it.targetType, it.targetId, it.basis) },
                )
            },
            institutional = db.contentDao().allInstitutionalOnce().map {
                InstitutionalDto(it.key, it.section, it.title, it.body, it.sortOrder)
            },
            whatsappNumber = settings.current().whatsappNumber.ifBlank { null },
        )
    }

    fun toJson(dto: CatalogDto): String = CatalogApi.json.encodeToString(CatalogDto.serializer(), dto)
}
