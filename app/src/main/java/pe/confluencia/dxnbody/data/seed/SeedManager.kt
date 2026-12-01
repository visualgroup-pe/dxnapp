package pe.confluencia.dxnbody.data.seed

import pe.confluencia.dxnbody.data.local.AppDatabase
import pe.confluencia.dxnbody.data.prefs.SettingsRepository

/**
 * Inicializa la base de datos local.
 * - El contenido educativo (órganos y sistemas) pertenece a la app y se actualiza al subir
 *   [CONTENT_VERSION].
 * - Productos y textos institucionales pertenecen al administrador: solo se siembran si
 *   las tablas están vacías, para no sobrescribir sus cambios.
 */
class SeedManager(private val db: AppDatabase, private val settings: SettingsRepository) {

    suspend fun ensureSeeded() {
        val content = db.contentDao()
        if (settings.contentVersion() < CONTENT_VERSION || content.organsOnce().isEmpty()) {
            content.upsertOrgans(OrganSeed.all)
            content.upsertSystems(SystemSeed.all)
            settings.setContentVersion(CONTENT_VERSION)
        }
        if (content.institutionalCount() == 0) content.upsertInstitutional(InstitutionalSeed.all)
        val products = db.productDao()
        if (products.count() == 0) ProductSeed.all.forEach { products.insert(it) }
        ProductSeed.DEFAULT_IMAGES.forEach { (code, uri) -> products.setDefaultImage(code, uri) }
    }

    companion object { const val CONTENT_VERSION = 1 }
}
