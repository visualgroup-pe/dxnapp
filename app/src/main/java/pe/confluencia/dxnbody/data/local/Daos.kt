package pe.confluencia.dxnbody.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentDao {
    @Query("SELECT * FROM organs ORDER BY sortOrder")
    fun organs(): Flow<List<OrganEntity>>

    @Query("SELECT * FROM organs ORDER BY sortOrder")
    suspend fun organsOnce(): List<OrganEntity>

    @Query("SELECT * FROM organs WHERE id = :id")
    fun organ(id: String): Flow<OrganEntity?>

    @Query("SELECT * FROM body_systems ORDER BY sortOrder")
    fun systems(): Flow<List<BodySystemEntity>>

    @Query("SELECT * FROM body_systems ORDER BY sortOrder")
    suspend fun systemsOnce(): List<BodySystemEntity>

    @Query("SELECT * FROM body_systems WHERE id = :id")
    fun system(id: String): Flow<BodySystemEntity?>

    @Upsert
    suspend fun upsertOrgans(items: List<OrganEntity>)

    @Upsert
    suspend fun upsertSystems(items: List<BodySystemEntity>)

    @Query("SELECT * FROM institutional WHERE section = :section ORDER BY sortOrder")
    fun institutional(section: String): Flow<List<InstitutionalEntity>>

    @Query("SELECT * FROM institutional ORDER BY section, sortOrder")
    fun allInstitutional(): Flow<List<InstitutionalEntity>>

    @Query("SELECT * FROM institutional ORDER BY section, sortOrder")
    suspend fun allInstitutionalOnce(): List<InstitutionalEntity>

    @Query("SELECT COUNT(*) FROM institutional")
    suspend fun institutionalCount(): Int

    @Upsert
    suspend fun upsertInstitutional(items: List<InstitutionalEntity>)

    @Delete
    suspend fun deleteInstitutional(item: InstitutionalEntity)
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE active = 1 ORDER BY name COLLATE NOCASE")
    fun activeProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE")
    fun allProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE")
    suspend fun allProductsOnce(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE id = :id")
    fun product(id: Long): Flow<ProductEntity?>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun productOnce(id: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE code = :code")
    suspend fun byCode(code: String): ProductEntity?

    @Query("SELECT COUNT(*) FROM products")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(p: ProductEntity): Long

    @Upsert
    suspend fun upsert(p: ProductEntity): Long

    /** Asigna una foto solo si el producto aún no tiene una (no sobrescribe las del administrador). */
    @Query("UPDATE products SET imageUri = :uri WHERE code = :code AND imageUri = ''")
    suspend fun setDefaultImage(code: String, uri: String)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun delete(id: Long)

    @Query(
        """SELECT p.* FROM products p INNER JOIN product_links l ON l.productId = p.id
           WHERE p.active = 1 AND l.targetType = :type AND l.targetId = :targetId
           ORDER BY p.name COLLATE NOCASE""",
    )
    fun productsFor(type: String, targetId: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM product_links WHERE targetType = :type AND targetId = :targetId")
    fun linksFor(type: String, targetId: String): Flow<List<ProductLinkEntity>>

    @Query("SELECT * FROM product_links WHERE productId = :productId")
    fun linksOfProduct(productId: Long): Flow<List<ProductLinkEntity>>

    @Query("SELECT * FROM product_links WHERE productId = :productId")
    suspend fun linksOfProductOnce(productId: Long): List<ProductLinkEntity>

    @Query("SELECT * FROM product_links")
    suspend fun allLinksOnce(): List<ProductLinkEntity>

    @Query("DELETE FROM product_links WHERE productId = :productId")
    suspend fun clearLinks(productId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLinks(links: List<ProductLinkEntity>)

    @Transaction
    suspend fun replaceLinks(productId: Long, links: List<ProductLinkEntity>) {
        clearLinks(productId)
        insertLinks(links.map { it.copy(productId = productId) })
    }
}

@Dao
interface UserDataDao {
    @Query("SELECT * FROM favorites ORDER BY createdAt DESC")
    fun favorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE type = :type AND refId = :refId)")
    fun isFavorite(type: String, refId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(f: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE type = :type AND refId = :refId")
    suspend fun removeFavorite(type: String, refId: String)

    @Query("SELECT * FROM history ORDER BY lastViewedAt DESC")
    fun history(): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM history WHERE organId = :organId")
    suspend fun historyItem(organId: String): HistoryEntity?

    @Upsert
    suspend fun upsertHistory(h: HistoryEntity)

    @Query("DELETE FROM history")
    suspend fun clearHistory()
}
