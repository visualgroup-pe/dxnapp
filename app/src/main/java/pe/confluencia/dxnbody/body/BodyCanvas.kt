package pe.confluencia.dxnbody.body

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.launch
import pe.confluencia.dxnbody.ui.theme.Hologram
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/** Estado del visor: rotación (en grados), zoom y desplazamiento. */
@Stable
class BodyViewerState {
    val rotation = Animatable(0f)
    var scale by mutableFloatStateOf(1f)
    var offset by mutableStateOf(Offset.Zero)

    private val normalized get() = ((rotation.value % 360f) + 360f) % 360f

    val view: BodyView get() = if (normalized in 90f..270f) BodyView.BACK else BodyView.FRONT

    /** Ángulo efectivo para el efecto de giro (−90..90). */
    val layerRotation: Float
        get() = normalized.let { if (view == BodyView.FRONT) (if (it > 270f) it - 360f else it) else it - 180f }

    val isSettled: Boolean get() = abs(layerRotation) < 4f && !rotation.isRunning

    suspend fun flip() {
        val target = (rotation.value / 180f).roundToInt() * 180f + 180f
        rotation.animateTo(target, tween(900, easing = FastOutSlowInEasing))
    }

    suspend fun show(view: BodyView) {
        if (this.view != view) flip()
    }

    suspend fun settle() {
        val target = (rotation.value / 180f).roundToInt() * 180f
        rotation.animateTo(target, spring(dampingRatio = 0.75f, stiffness = 120f))
    }

    fun resetZoom() {
        scale = 1f; offset = Offset.Zero
    }
}

@Composable
fun rememberBodyViewerState() = remember { BodyViewerState() }

/** Lo que se dibuja: capa activa, sexo, selección y resaltados (modo sistema). */
data class BodyScene(
    val layer: BodyLayer,
    val sex: BodySex,
    val selected: BodyTarget? = null,
    val highlighted: Set<BodyTarget> = emptySet(),
) {
    val focus: Set<BodyTarget> get() = buildSet { selected?.let(::add); addAll(highlighted) }
}

/**
 * Cuerpo humano interactivo en 2D. Admite: toque para seleccionar, pellizco para zoom,
 * arrastre horizontal para girar (frontal/posterior) y doble toque para acercar/restablecer.
 */
@Composable
fun BodyCanvas(
    state: BodyViewerState,
    scene: BodyScene,
    onTap: (BodyTarget?) -> Unit,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
) {
    val scope = rememberCoroutineScope()
    val slop = LocalViewConfiguration.current.touchSlop
    val currentScene by rememberUpdatedState(scene)
    val currentOnTap by rememberUpdatedState(onTap)
    val cache = remember { PathCache() }

    val transition = rememberInfiniteTransition(label = "pulse")
    val pulse by transition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "p",
    )
    val scan by transition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart), label = "s",
    )

    var gestureModifier: Modifier = Modifier
    if (interactive) {
        gestureModifier = Modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { pos ->
                        if (!state.isSettled) return@detectTapGestures
                        val p = toCanvas(pos, Size(size.width.toFloat(), size.height.toFloat()), state)
                        val s = currentScene
                        currentOnTap(BodyModel.hitTest(state.view, s.layer, s.sex, p, touchSlop = 10f / state.scale))
                    },
                    onDoubleTap = { pos ->
                        if (state.scale > 1.05f) state.resetZoom() else {
                            state.scale = 2.2f
                            val c = Offset(size.width / 2f, size.height / 2f)
                            state.offset = (c - pos) * 1.2f
                        }
                    },
                )
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var pastSlop = false
                    var acc = Offset.Zero
                    var rotated = false
                    do {
                        val event = awaitPointerEvent()
                        val canceled = event.changes.any { it.isConsumed }
                        if (!canceled) {
                            val zoom = event.calculateZoom()
                            val pan = event.calculatePan()
                            if (!pastSlop) {
                                acc += pan
                                if (acc.getDistance() > slop || abs(zoom - 1f) > 0.02f) pastSlop = true
                            }
                            if (pastSlop) {
                                val multi = event.changes.count { it.pressed } >= 2
                                if (multi || state.scale > 1.02f) {
                                    state.scale = (state.scale * zoom).coerceIn(1f, 4f)
                                    val maxX = size.width * (state.scale - 1f) / 2f + 40f
                                    val maxY = size.height * (state.scale - 1f) / 2f + 40f
                                    val o = state.offset + pan
                                    state.offset = Offset(o.x.coerceIn(-maxX, maxX), o.y.coerceIn(-maxY, maxY))
                                    if (state.scale <= 1.001f) state.offset = Offset.Zero
                                } else {
                                    rotated = true
                                    scope.launch { state.rotation.snapTo(state.rotation.value + pan.x * 0.5f) }
                                }
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                        }
                    } while (!canceled && event.changes.any { it.pressed })
                    if (rotated) scope.launch { state.settle() }
                }
            }
    }

    Canvas(
        modifier = modifier
            .semantics { contentDescription = "Cuerpo humano interactivo, vista ${if (state.view == BodyView.FRONT) "frontal" else "posterior"}" }
            .then(gestureModifier)
            .graphicsLayer {
                rotationY = state.layerRotation
                cameraDistance = 14f * density
            },
    ) {
        val fit = fitTransform(size, state)
        withTransform({
            translate(fit.dx, fit.dy)
            scale(fit.scale, fit.scale, pivot = Offset.Zero)
        }) {
            drawBody(cache, state.view, scene, pulse, if (interactive) scan else -1f, fit.scale)
        }
    }
}

/** Ilustración estática de una o varias estructuras, recortada a su tamaño. */
@Composable
fun BodyIllustration(
    focus: Set<BodyTarget>,
    view: BodyView,
    layer: BodyLayer,
    sex: BodySex,
    modifier: Modifier = Modifier,
    cropToFocus: Boolean = true,
) {
    val cache = remember { PathCache() }
    val transition = rememberInfiniteTransition(label = "pulse")
    val pulse by transition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "p",
    )
    val scene = BodyScene(layer = layer, sex = sex, highlighted = focus)
    val crop: Rect = remember(focus, view, sex, cropToFocus) {
        val shapes = focus.flatMap { BodyModel.shapesOf(it, view, sex) }
        if (!cropToFocus || shapes.isEmpty() || focus.any { it.id == "skin" }) Rect(0f, 0f, BodyModel.WIDTH, BodyModel.HEIGHT)
        else {
            val b = SvgPath.bounds(shapes.flatMap { it.subPaths })
            val pad = 40f
            Rect(b[0] - pad, b[1] - pad, b[2] + pad, b[3] + pad)
        }
    }
    Canvas(modifier) {
        val s = min(size.width / crop.width, size.height / crop.height)
        val dx = (size.width - crop.width * s) / 2f - crop.left * s
        val dy = (size.height - crop.height * s) / 2f - crop.top * s
        clipRect {
            withTransform({ translate(dx, dy); scale(s, s, pivot = Offset.Zero) }) {
                drawBody(cache, view, scene, pulse, -1f, s)
            }
        }
    }
}

// --------------------------------------------------------------------------- dibujo

private data class Fit(val scale: Float, val dx: Float, val dy: Float)

private fun fitTransform(size: Size, state: BodyViewerState): Fit {
    val base = min(size.width / BodyModel.WIDTH, size.height / BodyModel.HEIGHT) * 0.96f
    val s = base * state.scale
    val dx = (size.width - BodyModel.WIDTH * s) / 2f + state.offset.x
    val dy = (size.height - BodyModel.HEIGHT * s) / 2f + state.offset.y
    return Fit(s, dx, dy)
}

private fun toCanvas(pos: Offset, size: Size, state: BodyViewerState): Pt {
    val f = fitTransform(size, state)
    return Pt((pos.x - f.dx) / f.scale, (pos.y - f.dy) / f.scale)
}

private class PathCache {
    private val paths = HashMap<Any, Path>()
    private val bounds = HashMap<Any, Rect>()

    fun path(key: Any, subPaths: List<SubPath>): Path = paths.getOrPut(key) {
        Path().apply {
            subPaths.forEach { sp ->
                moveTo(sp.start.x, sp.start.y)
                sp.cubics.forEach { c -> cubicTo(c.c1.x, c.c1.y, c.c2.x, c.c2.y, c.p3.x, c.p3.y) }
                if (sp.closed) close()
            }
        }
    }

    fun bounds(key: Any, subPaths: List<SubPath>): Rect = bounds.getOrPut(key) {
        val b = SvgPath.bounds(subPaths); Rect(b[0], b[1], b[2], b[3])
    }
}

private fun DrawScope.drawBody(
    cache: PathCache,
    view: BodyView,
    scene: BodyScene,
    pulse: Float,
    scan: Float,
    pxPerUnit: Float,
) {
    val focus = scene.focus
    val hasFocus = focus.isNotEmpty()
    val silhouette = cache.path("silhouette", BodyModel.silhouette)
    val skinFocused = focus.any { it.id == "skin" }

    // Sombra en el suelo y halo
    drawOval(
        brush = Brush.radialGradient(listOf(Hologram.copy(alpha = 0.35f), Color.Transparent), center = Offset(200f, 893f), radius = 110f),
        topLeft = Offset(90f, 878f), size = Size(220f, 30f),
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(Hologram.copy(alpha = 0.16f), Color.Transparent), center = Offset(200f, 330f), radius = 330f),
        radius = 330f, center = Offset(200f, 330f),
    )

    // Silueta (piel)
    val skinTop = if (skinFocused) Color(0xFFFFD9C2) else Color(0xFFB9CCFF)
    val skinAlpha = if (skinFocused) 0.55f + 0.2f * pulse else 0.20f
    if (skinFocused) {
        drawPath(silhouette, Color(0xFFFFC7A6).copy(alpha = 0.35f * (0.5f + pulse)), style = Stroke(width = 14f, join = StrokeJoin.Round))
    }
    drawPath(
        silhouette,
        Brush.verticalGradient(listOf(skinTop.copy(alpha = skinAlpha + 0.08f), skinTop.copy(alpha = skinAlpha * 0.45f)), startY = 0f, endY = 900f),
    )
    drawPath(
        silhouette,
        (if (skinFocused) Color(0xFFFFE4D3) else Hologram).copy(alpha = if (hasFocus && !skinFocused) 0.45f else 0.9f),
        style = Stroke(width = 1.6f, join = StrokeJoin.Round),
    )

    // Guía de órganos tenue cuando se explora otra capa
    if (scene.layer != BodyLayer.ORGANS && !skinFocused) {
        BodyModel.shapesFor(view, BodyLayer.ORGANS, scene.sex).forEach { shape ->
            drawShape(cache, shape, Color(shape.color).copy(alpha = 0.10f), false, 0f, pxPerUnit)
        }
    }

    // Capa activa
    val layerShapes = BodyModel.shapesFor(view, scene.layer, scene.sex)
    layerShapes.forEach { shape ->
        val focused = shape.target in focus
        val alpha = when {
            !hasFocus -> 0.95f
            focused -> 1f
            else -> 0.26f
        }
        drawShape(cache, shape, Color(shape.color).copy(alpha = alpha), focused, pulse, pxPerUnit)
    }

    // En modo sistema se añaden las estructuras resaltadas de otras capas
    if (scene.highlighted.isNotEmpty()) {
        BodyModel.shapes.filter {
            it.view == view && it.layer != scene.layer && it.visibleFor(scene.sex) && it.target in scene.highlighted
        }.forEach { drawShape(cache, it, Color(it.color), true, pulse, pxPerUnit) }
    }

    // Línea de escaneo holográfica
    if (scan >= 0f && !hasFocus) {
        val y = scan * 960f - 30f
        clipPathSafe(silhouette) {
            drawRect(
                Brush.verticalGradient(listOf(Color.Transparent, Hologram.copy(alpha = 0.22f), Color.Transparent), startY = y - 26f, endY = y + 26f),
                topLeft = Offset(0f, y - 26f), size = Size(400f, 52f),
            )
        }
    }
}

private inline fun DrawScope.clipPathSafe(path: Path, block: DrawScope.() -> Unit) {
    drawContext.canvas.save()
    drawContext.canvas.clipPath(path)
    block()
    drawContext.canvas.restore()
}

private fun DrawScope.drawShape(
    cache: PathCache,
    shape: BodyShape,
    color: Color,
    focused: Boolean,
    pulse: Float,
    pxPerUnit: Float,
) {
    val path = cache.path(shape, shape.subPaths)
    val hairline = 1f / pxPerUnit.coerceAtLeast(0.1f)
    if (shape.isStroke) {
        if (focused) {
            drawPath(path, color.copy(alpha = 0.28f + 0.22f * pulse), style = Stroke(width = shape.strokeWidth + 9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        drawPath(path, color, style = Stroke(width = shape.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
        if (shape.strokeWidth >= 6f) {
            drawPath(path, Color.White.copy(alpha = 0.25f * color.alpha), style = Stroke(width = shape.strokeWidth * 0.3f, cap = StrokeCap.Round))
        }
    } else {
        val b = cache.bounds(shape, shape.subPaths)
        if (focused) {
            drawPath(path, color.copy(alpha = 0.22f + 0.25f * pulse), style = Stroke(width = 12f, join = StrokeJoin.Round))
            drawPath(path, color.copy(alpha = 0.35f), style = Stroke(width = 5f, join = StrokeJoin.Round))
        }
        val light = lerp(color, Color.White, if (focused) 0.45f else 0.32f).copy(alpha = color.alpha)
        val dark = lerp(color, Color.Black, 0.22f).copy(alpha = color.alpha)
        drawPath(path, Brush.linearGradient(listOf(light, color, dark), start = Offset(b.left, b.top), end = Offset(b.right, b.bottom)))
        drawPath(
            path,
            (if (focused) Color.White else Color.Black.copy(alpha = 0.35f)).copy(alpha = if (focused) 0.9f else 0.3f * color.alpha),
            style = Stroke(width = if (focused) 1.6f else hairline.coerceAtMost(1.2f), join = StrokeJoin.Round),
        )
    }
}
