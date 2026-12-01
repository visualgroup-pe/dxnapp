package pe.confluencia.dxnbody.body

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

/**
 * Contrato del motor de visualización anatómica.
 *
 * La versión 1.0 usa [Body2DRenderer] (ilustración vectorial interactiva).
 * Para incorporar 3D (p. ej. SceneView/Filament con un modelo glTF), basta con crear
 * otra implementación cuyos nodos del modelo se llamen igual que los IDs de órganos
 * ("heart", "lungs", "liver"...) y emitan el mismo [BodyTarget] al tocarlos.
 * Ver docs/ARQUITECTURA.md.
 */
interface BodyRenderer {
    val supports3D: Boolean

    @Composable
    fun Render(
        state: BodyViewerState,
        scene: BodyScene,
        onTap: (BodyTarget?) -> Unit,
        modifier: Modifier,
        interactive: Boolean,
    )
}

object Body2DRenderer : BodyRenderer {
    override val supports3D = false

    @Composable
    override fun Render(
        state: BodyViewerState,
        scene: BodyScene,
        onTap: (BodyTarget?) -> Unit,
        modifier: Modifier,
        interactive: Boolean,
    ) = BodyCanvas(state, scene, onTap, modifier, interactive)
}

val LocalBodyRenderer = staticCompositionLocalOf<BodyRenderer> { Body2DRenderer }
