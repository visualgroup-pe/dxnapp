package pe.confluencia.dxnbody.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Ficha educativa de un órgano o estructura anatómica. */
@Entity(tableName = "organs")
data class OrganEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val summary: String,
    val function: String,
    /** Hábitos saludables, uno por línea. */
    val care: String,
    val curiosity: String,
    /** IDs de sistemas separados por coma. */
    val systemIds: String,
    /** Sinónimos y palabras clave para el buscador, separados por coma. */
    val keywords: String,
    val sortOrder: Int,
) {
    val careList get() = care.lines().filter { it.isNotBlank() }
    val systemIdList get() = systemIds.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

/** Sistema del cuerpo humano. */
@Entity(tableName = "body_systems")
data class BodySystemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val summary: String,
    val howItWorks: String,
    val care: String,
    /** Órganos que se iluminan al seleccionar el sistema (IDs separados por coma). */
    val organIds: String,
    val keywords: String,
    val colorHex: String,
    val sortOrder: Int,
) {
    val careList get() = care.lines().filter { it.isNotBlank() }
    val organIdList get() = organIds.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

/**
 * Producto DXN. Todos los campos de contenido son editables desde el panel administrativo
 * o mediante sincronización remota. Los campos vacíos se muestran como
 * "Pendiente de información oficial".
 */
@Entity(tableName = "products", indices = [Index(value = ["code"], unique = true)])
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Código estable (para sincronizar e importar). */
    val code: String,
    val name: String,
    val category: String = "",
    val mainIngredients: String = "",
    val description: String = "",
    val nutritionInfo: String = "",
    val presentation: String = "",
    /** Modo de consumo, transcrito exclusivamente de la etiqueta oficial. */
    val usage: String = "",
    val warnings: String = "",
    val sanitaryRegistry: String = "",
    /** URI local (content:// o file://) o URL https de la fotografía. */
    val imageUri: String = "",
    /** Enlace oficial para "Conoce este producto" (opcional). */
    val infoUrl: String = "",
    /** Fuente de la información (etiqueta, ficha técnica, web oficial…). */
    val source: String = "",
    /** true solo cuando un administrador ha verificado la información con la etiqueta oficial. */
    val verified: Boolean = false,
    val active: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis(),
)

/** Relación editable producto ↔ órgano/sistema, con su fundamento obligatorio. */
@Entity(
    tableName = "product_links",
    primaryKeys = ["productId", "targetType", "targetId"],
    indices = [Index("targetType", "targetId")],
)
data class ProductLinkEntity(
    val productId: Long,
    /** "organ" o "system". */
    val targetType: String,
    val targetId: String,
    /** Fundamento verificable (p. ej. "Contiene Spirulina según etiqueta; aporte nutricional"). */
    val basis: String,
)

@Entity(tableName = "favorites", primaryKeys = ["type", "refId"])
data class FavoriteEntity(
    /** "organ", "system" o "product". */
    val type: String,
    val refId: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey val organId: String,
    val lastViewedAt: Long,
    val count: Int,
)

/** Textos institucionales editables (Conoce DXN, Confluencia de Liderazgo…). */
@Entity(tableName = "institutional")
data class InstitutionalEntity(
    @PrimaryKey val key: String,
    val section: String,
    val title: String,
    val body: String,
    val sortOrder: Int,
)
