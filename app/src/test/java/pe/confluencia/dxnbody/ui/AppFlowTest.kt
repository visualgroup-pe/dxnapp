package pe.confluencia.dxnbody.ui

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.hasScrollAction
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import pe.confluencia.dxnbody.DxnBodyApp
import pe.confluencia.dxnbody.MainActivity
import java.io.File
import kotlin.math.min

/**
 * Prueba de extremo a extremo de los flujos principales (Robolectric) y captura de pantallas
 * en app/build/screenshots para revisión visual.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class AppFlowTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun shot(name: String) {
        rule.mainClock.advanceTimeBy(600)
        rule.waitForIdle()
        var captured: Bitmap? = null
        rule.runOnUiThread {
            val root = rule.activity.window.decorView
            captured = Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(android.graphics.Canvas(it)) }
        }
        val bmp = captured!!
        val dir = File("build/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun waitText(text: String, substring: Boolean = false) =
        rule.waitUntil(10_000) { rule.onAllNodes(hasText(text, substring = substring)).fetchSemanticsNodes().isNotEmpty() }

    /** Toca un punto del lienzo anatómico (coordenadas 400 x 900). */
    private fun SemanticsNodeInteraction.tapBody(x: Float, y: Float) = performTouchInput {
        val s = min(width / 400f, height / 900f) * 0.96f
        click(Offset((width - 400f * s) / 2f + x * s, (height - 900f * s) / 2f + y * s))
    }

    /** Desplaza el menú principal hasta la opción y la abre. */
    private fun openMenu(text: String) {
        rule.onNode(hasScrollAction()).performScrollToNode(hasText(text))
        rule.onNodeWithText(text).performClick()
    }

    private fun back() {
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
    }

    private fun enterHome() {
        val app = rule.activity.application as DxnBodyApp
        runBlocking { app.ready.first { it } }
        waitText("DXN BODY")
        shot("01_bienvenida")
        if (rule.onAllNodes(hasText("He leído y entiendo este aviso")).fetchSemanticsNodes().isNotEmpty()) {
            rule.onNodeWithText("He leído y entiendo este aviso").performScrollTo().performClick()
        }
        rule.onNodeWithText("COMENZAR").performScrollTo().performClick()
        rule.mainClock.advanceTimeBy(1000)
        shot("01b_despues_comenzar")
        waitText("Explorar")
    }

    @Test fun exploreBodySelectOrganAndOpenCard() {
        enterHome()
        shot("02_menu_principal")
        rule.onNodeWithText("Explorar").performClick()
        waitText("Toca un órgano")
        shot("03_explora_cuerpo")

        rule.onNodeWithTag("body_canvas").tapBody(216f, 270f)
        waitText("Ver ficha completa")
        rule.onNodeWithText("Corazón").assertExists()
        shot("04_corazon_seleccionado")

        rule.onNodeWithTag("layer_skeleton").performClick()
        rule.onNodeWithTag("body_canvas").tapBody(240f, 600f)
        waitText("Huesos y articulaciones")
        shot("05_capa_huesos")

        rule.onNodeWithTag("layer_organs").performClick()
        rule.onNodeWithTag("rotate_button").performClick()
        rule.mainClock.advanceTimeBy(1500)
        waitText("VISTA POSTERIOR")
        rule.onNodeWithTag("body_canvas").tapBody(172f, 425f)
        waitText("Riñones")
        shot("06_vista_posterior_rinones")

        rule.onNodeWithText("Ver ficha completa").performClick()
        waitText("¿QUÉ FUNCIÓN CUMPLE?")
        shot("07_ficha_rinones")
    }

    @Test fun searchCatalogAndSystems() {
        enterHome()
        openMenu("Buscador inteligente")
        waitText("PREGUNTAS FRECUENTES")
        rule.onNodeWithText("¿Qué productos DXN contienen Ganoderma?").performClick()
        waitText("Reishi Gano (RG)")
        shot("08_buscador_ganoderma")

        back()
        waitText("Explorar")

        openMenu("Catálogo DXN")
        waitText("Spirulina")
        shot("09_catalogo")
        rule.onNodeWithText("Spirulina").performClick()
        waitText("Pendiente de verificación oficial")
        shot("10_ficha_producto")
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("CONOCE ESTE PRODUCTO"))
        shot("10b_ficha_producto_botones")
        back(); back()

        waitText("Explorar")
        openMenu("Sistemas del cuerpo humano")
        waitText("Sistema digestivo")
        shot("11_sistemas")
        rule.onNodeWithText("Sistema digestivo").performClick()
        waitText("¿CÓMO FUNCIONA?")
        shot("12_sistema_digestivo")
    }

    @Test fun institutionalAndAdmin() {
        enterHome()
        openMenu("Confluencia de Liderazgo")
        waitText("EXPANDIENDO EL PROPÓSITO")
        shot("13_confluencia")
        back()
        waitText("Explorar")
        openMenu("Conoce DXN")
        waitText("Historia de la empresa")
        shot("14_conoce_dxn")
    }
}
