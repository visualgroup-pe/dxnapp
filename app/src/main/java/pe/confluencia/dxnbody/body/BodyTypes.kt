package pe.confluencia.dxnbody.body

/** Vista del cuerpo. */
enum class BodyView { FRONT, BACK }

/** Sexo de la figura (solo afecta a la representación del sistema reproductor). */
enum class BodySex { FEMALE, MALE }

/** Capas anatómicas explorables. */
enum class BodyLayer(val key: String, val label: String, val defaultOrganId: String) {
    ORGANS("organs", "Órganos", "skin"),
    SKELETON("skeleton", "Huesos", "bones"),
    MUSCLES("muscles", "Músculos", "muscles"),
    CIRCULATORY("circulatory", "Circulación", "circulatory"),
    NERVOUS("nervous", "Nervios", "nervous"),
    IMMUNE("immune", "Inmune", "immune");

    companion object {
        fun fromKey(key: String) = entries.first { it.key == key }
    }
}

/** Lo que se selecciona al tocar una zona del cuerpo. */
sealed interface BodyTarget {
    val id: String

    data class Organ(override val id: String) : BodyTarget
    data class System(override val id: String) : BodyTarget

    companion object {
        fun parse(raw: String): BodyTarget {
            val (type, id) = raw.split(":", limit = 2)
            return if (type == "system") System(id) else Organ(id)
        }
    }
}

/** Datos crudos generados (ver tools/body_geometry.py). */
internal data class RawShape(
    val structureId: String,
    val view: String,
    val layer: String,
    val target: String,
    val isStroke: Boolean,
    val strokeWidth: Float,
    val color: Long,
    val d: String,
)
