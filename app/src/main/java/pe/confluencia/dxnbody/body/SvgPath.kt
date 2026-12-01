package pe.confluencia.dxnbody.body

import kotlin.math.hypot

/** Punto en coordenadas del lienzo anatómico (400 x 900). */
data class Pt(val x: Float, val y: Float)

/** Segmento cúbico de Bézier. */
data class Cubic(val p0: Pt, val c1: Pt, val c2: Pt, val p3: Pt) {
    fun at(t: Float): Pt {
        val u = 1 - t
        val a = u * u * u
        val b = 3 * u * u * t
        val c = 3 * u * t * t
        val d = t * t * t
        return Pt(a * p0.x + b * c1.x + c * c2.x + d * p3.x, a * p0.y + b * c1.y + c * c2.y + d * p3.y)
    }
}

/** Subtrazado: lista de cúbicas + si está cerrado. */
data class SubPath(val start: Pt, val cubics: List<Cubic>, val closed: Boolean) {
    /** Aproximación poligonal para pruebas de impacto (sin dependencias de Android). */
    val polyline: List<Pt> by lazy {
        buildList {
            add(start)
            cubics.forEach { c -> for (i in 1..STEPS) add(c.at(i / STEPS.toFloat())) }
        }
    }

    companion object { private const val STEPS = 8 }
}

/**
 * Analizador mínimo de trazados SVG. El generador solo emite los comandos absolutos
 * M, C, L y Z, lo que permite un análisis rápido y comprobable en la JVM.
 */
object SvgPath {
    fun parse(d: String): List<SubPath> {
        val tokens = Regex("[MCLZ]|-?\\d*\\.?\\d+").findAll(d).map { it.value }.toList()
        val result = mutableListOf<SubPath>()
        var i = 0
        var start = Pt(0f, 0f)
        var current = start
        var cubics = mutableListOf<Cubic>()
        var cmd = ""
        fun num() = tokens[i++].toFloat()
        fun flush(closed: Boolean) {
            if (cubics.isNotEmpty()) result += SubPath(start, cubics, closed)
            cubics = mutableListOf()
        }
        while (i < tokens.size) {
            val t = tokens[i]
            if (t[0].isLetter()) { cmd = t; i++ }
            when (cmd) {
                "M" -> { flush(false); start = Pt(num(), num()); current = start }
                "C" -> {
                    val c = Cubic(current, Pt(num(), num()), Pt(num(), num()), Pt(num(), num()))
                    cubics += c; current = c.p3
                }
                "L" -> {
                    val p = Pt(num(), num())
                    cubics += Cubic(current, current, p, p); current = p
                }
                "Z" -> { flush(true); current = start }
                else -> i++
            }
        }
        flush(false)
        return result
    }

    /** Regla par-impar sobre el polígono. */
    fun contains(poly: List<Pt>, p: Pt): Boolean {
        var inside = false
        var j = poly.size - 1
        for (k in poly.indices) {
            val a = poly[k]; val b = poly[j]
            if ((a.y > p.y) != (b.y > p.y) &&
                p.x < (b.x - a.x) * (p.y - a.y) / (b.y - a.y + 1e-6f) + a.x
            ) inside = !inside
            j = k
        }
        return inside
    }

    /** Distancia mínima de un punto a una polilínea. */
    fun distanceTo(poly: List<Pt>, p: Pt): Float {
        var best = Float.MAX_VALUE
        for (k in 0 until poly.size - 1) {
            val a = poly[k]; val b = poly[k + 1]
            val dx = b.x - a.x; val dy = b.y - a.y
            val len2 = dx * dx + dy * dy
            val t = if (len2 == 0f) 0f else (((p.x - a.x) * dx + (p.y - a.y) * dy) / len2).coerceIn(0f, 1f)
            val d = hypot(p.x - (a.x + t * dx), p.y - (a.y + t * dy))
            if (d < best) best = d
        }
        return best
    }

    fun bounds(paths: List<SubPath>): FloatArray {
        var l = Float.MAX_VALUE; var t = Float.MAX_VALUE; var r = -Float.MAX_VALUE; var b = -Float.MAX_VALUE
        paths.forEach { sp -> sp.polyline.forEach { l = minOf(l, it.x); t = minOf(t, it.y); r = maxOf(r, it.x); b = maxOf(b, it.y) } }
        return floatArrayOf(l, t, r, b)
    }
}
