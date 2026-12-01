package pe.confluencia.dxnbody

import android.content.Context
import pe.confluencia.dxnbody.data.local.AppDatabase
import pe.confluencia.dxnbody.data.prefs.SettingsRepository
import pe.confluencia.dxnbody.data.remote.CatalogApi
import pe.confluencia.dxnbody.data.remote.CatalogSync
import pe.confluencia.dxnbody.data.repo.ContentRepository
import pe.confluencia.dxnbody.data.repo.ProductRepository
import pe.confluencia.dxnbody.data.repo.UserDataRepository
import pe.confluencia.dxnbody.data.seed.SeedManager

/** Inyección de dependencias manual (simple y sin generación de código). */
class AppContainer(context: Context, inMemoryDb: Boolean = false) {
    private val appContext = context.applicationContext
    val db: AppDatabase = AppDatabase.create(appContext, inMemoryDb)
    val settings = SettingsRepository(appContext)
    val content = ContentRepository(db)
    val products = ProductRepository(db, appContext)
    val userData = UserDataRepository(db)
    val catalogApi: CatalogApi by lazy { CatalogApi.create() }
    val catalogSync by lazy { CatalogSync(db, settings, catalogApi) }
    val seedManager = SeedManager(db, settings)
}
