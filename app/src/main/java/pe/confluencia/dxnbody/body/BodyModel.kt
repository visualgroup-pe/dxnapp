package pe.confluencia.dxnbody.body

/** Una forma anatómica lista para dibujar y para pruebas de impacto. */
class BodyShape internal constructor(raw: RawShape) {
    val structureId = raw.structureId
    val view: BodyView = if (raw.view == "back") BodyView.BACK else BodyView.FRONT
    val layer: BodyLayer = BodyLayer.fromKey(raw.layer)
    val target: BodyTarget = BodyTarget.parse(raw.target)
    val isStroke = raw.isStroke
    val strokeWidth = raw.strokeWidth
    val color: Long = raw.color
    val subPaths: List<SubPath> = SvgPath.parse(raw.d)

    /** Tolerancia táctil mínima (en unidades del lienzo) para trazos finos. */
    fun hit(p: Pt, touchSlop: Float): Boolean = subPaths.any { sp ->
        if (isStroke) SvgPath.distanceTo(sp.polyline, p) <= maxOf(strokeWidth / 2f, touchSlop)
        else SvgPath.contains(sp.polyline, p) || SvgPath.distanceTo(sp.polyline, p) <= touchSlop * 0.35f
    }

    fun visibleFor(sex: BodySex): Boolean = when (structureId) {
        "male_reproductive" -> sex == BodySex.MALE
        "female_reproductive" -> sex == BodySex.FEMALE
        else -> true
    }
}

/**
 * Modelo anatómico 2D. Es independiente del motor gráfico: un futuro renderizador 3D
 * puede reutilizar los mismos identificadores de órganos y sistemas.
 */
object BodyModel {
    const val WIDTH = BodyGeometryData.CANVAS_WIDTH
    const val HEIGHT = BodyGeometryData.CANVAS_HEIGHT

    val silhouette: List<SubPath> by lazy { SvgPath.parse(BodyGeometryData.SILHOUETTE) }
    val shapes: List<BodyShape> by lazy { BodyGeometryData.shapes.map(::BodyShape) }

    fun shapesFor(view: BodyView, layer: BodyLayer, sex: BodySex) =
        shapes.filter { it.view == view && it.layer == layer && it.visibleFor(sex) }

    /** Formas que representan a un objetivo (para resaltar o ilustrar). */
    fun shapesOf(target: BodyTarget, view: BodyView, sex: BodySex): List<BodyShape> =
        shapes.filter { it.view == view && it.visibleFor(sex) && it.target == target }

    fun inSilhouette(p: Pt) = silhouette.any { SvgPath.contains(it.polyline, p) }

    /**
     * Devuelve el objetivo tocado. Se prueba en orden inverso de dibujo (lo de arriba primero)
     * y si no hay coincidencia pero el toque está dentro del cuerpo, se devuelve la estructura
     * por defecto de la capa (p. ej. la piel en la capa de órganos).
     */
    fun hitTest(view: BodyView, layer: BodyLayer, sex: BodySex, p: Pt, touchSlop: Float = 9f): BodyTarget? {
        val candidates = shapesFor(view, layer, sex)
        candidates.asReversed().firstOrNull { it.hit(p, touchSlop) }?.let { return it.target }
        return if (inSilhouette(p)) BodyTarget.Organ(layer.defaultOrganId) else null
    }

    /** Vista y capa más adecuadas para mostrar un órgano. */
    fun bestPlacement(organId: String, sex: BodySex): Pair<BodyView, BodyLayer> {
        val target = BodyTarget.Organ(organId)
        if (organId == "skin") return BodyView.FRONT to BodyLayer.ORGANS
        val matches = shapes.filter { it.target == target && it.visibleFor(sex) }
        val best = matches.groupBy { it.view to it.layer }
            .maxByOrNull { (key, list) -> list.size * 10 + (if (key.first == BodyView.FRONT) 1 else 0) }
        return best?.key ?: (BodyView.FRONT to BodyLayer.ORGANS)
    }
}
