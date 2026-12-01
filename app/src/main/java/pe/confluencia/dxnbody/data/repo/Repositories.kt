package pe.confluencia.dxnbody.data.repo

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import pe.confluencia.dxnbody.data.local.AppDatabase
import pe.confluencia.dxnbody.data.local.FavoriteEntity
import pe.confluencia.dxnbody.data.local.HistoryEntity
import pe.confluencia.dxnbody.data.local.InstitutionalEntity
import pe.confluencia.dxnbody.data.local.ProductEntity
import pe.confluencia.dxnbody.data.local.ProductLinkEntity
import java.io.File
import java.util.UUID

class ContentRepository(private val db: AppDatabase) {
    private val dao = db.contentDao()
    fun organs() = dao.organs()
    fun organ(id: String) = dao.organ(id)
    fun systems() = dao.systems()
    fun system(id: String) = dao.system(id)
    suspend fun organsOnce() = dao.organsOnce()
    suspend fun systemsOnce() = dao.systemsOnce()
    fun institutional(section: String) = dao.institutional(section)
    fun allInstitutional() = dao.allInstitutional()
    suspend fun saveInstitutional(item: InstitutionalEntity) = dao.upsertInstitutional(listOf(item))
    suspend fun deleteInstitutional(item: InstitutionalEntity) = dao.deleteInstitutional(item)
}

object LinkType {
    const val ORGAN = "organ"
    const val SYSTEM = "system"
}

class ProductRepository(private val db: AppDatabase, private val context: Context) {
    private val dao = db.productDao()
    fun activeProducts() = dao.activeProducts()
    fun allProducts() = dao.allProducts()
    fun product(id: Long) = dao.product(id)
    suspend fun productOnce(id: Long) = dao.productOnce(id)
    fun productsForOrgan(organId: String) = dao.productsFor(LinkType.ORGAN, organId)
    fun productsForSystem(systemId: String) = dao.productsFor(LinkType.SYSTEM, systemId)
    fun linksFor(type: String, id: String) = dao.linksFor(type, id)
    fun linksOfProduct(productId: Long): Flow<List<ProductLinkEntity>> = dao.linksOfProduct(productId)
    suspend fun linksOfProductOnce(productId: Long) = dao.linksOfProductOnce(productId)
    suspend fun allProductsOnce() = dao.allProductsOnce()

    /** Guarda un producto con sus relaciones (cada relación debe tener fundamento). */
    suspend fun save(product: ProductEntity, links: List<ProductLinkEntity>): Long {
        require(product.name.isNotBlank()) { "El nombre comercial es obligatorio" }
        require(links.all { it.basis.isNotBlank() }) { "Cada relación con un órgano o sistema necesita un fundamento" }
        val code = product.code.ifBlank { slug(product.name) }
        val clash = dao.byCode(code)
        require(clash == null || clash.id == product.id) { "Ya existe un producto con el código $code" }
        val toSave = product.copy(code = code, updatedAt = System.currentTimeMillis())
        val id = if (product.id == 0L) dao.insert(toSave) else { dao.upsert(toSave); product.id }
        dao.replaceLinks(id, links)
        return id
    }

    suspend fun delete(id: Long) {
        dao.productOnce(id)?.imageUri?.takeIf { it.startsWith("file:") }?.let { runCatching { File(Uri.parse(it).path!!).delete() } }
        dao.clearLinks(id)
        dao.delete(id)
    }

    /** Copia la foto elegida al almacenamiento interno para que funcione sin conexión. */
    suspend fun importImage(source: Uri): String = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "products").apply { mkdirs() }
        val file = File(dir, "${UUID.randomUUID()}.img")
        context.contentResolver.openInputStream(source).use { input ->
            requireNotNull(input) { "No se pudo leer la imagen" }
            file.outputStream().use { input.copyTo(it) }
        }
        Uri.fromFile(file).toString()
    }

    companion object {
        fun slug(name: String): String = java.text.Normalizer.normalize(name.lowercase(), java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .replace(Regex("[^a-z0-9]+"), "-").trim('-')
            .let { "dxn-$it" }
    }
}

object FavoriteType {
    const val ORGAN = "organ"
    const val SYSTEM = "system"
    const val PRODUCT = "product"
}

class UserDataRepository(private val db: AppDatabase) {
    private val dao = db.userDataDao()
    fun favorites() = dao.favorites()
    fun isFavorite(type: String, refId: String) = dao.isFavorite(type, refId)
    suspend fun setFavorite(type: String, refId: String, favorite: Boolean) {
        if (favorite) dao.addFavorite(FavoriteEntity(type, refId)) else dao.removeFavorite(type, refId)
    }

    fun history() = dao.history()
    suspend fun recordVisit(organId: String) {
        val prev = dao.historyItem(organId)
        dao.upsertHistory(HistoryEntity(organId, System.currentTimeMillis(), (prev?.count ?: 0) + 1))
    }

    suspend fun clearHistory() = dao.clearHistory()
}
