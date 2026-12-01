package pe.confluencia.dxnbody.ui.feature.user

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import pe.confluencia.dxnbody.BuildConfig
import pe.confluencia.dxnbody.body.BodySex
import pe.confluencia.dxnbody.data.repo.FavoriteType
import pe.confluencia.dxnbody.ui.appContainer
import pe.confluencia.dxnbody.ui.components.AppScaffold
import pe.confluencia.dxnbody.ui.components.BrandFooter
import pe.confluencia.dxnbody.ui.components.EmptyState
import pe.confluencia.dxnbody.ui.components.InfoCard
import pe.confluencia.dxnbody.ui.components.SectionTitle
import pe.confluencia.dxnbody.ui.theme.ThemeMode
import java.text.DateFormat
import java.util.Date

@Composable
fun FavoritesScreen(onBack: () -> Unit, openOrgan: (String) -> Unit, openSystem: (String) -> Unit, openProduct: (Long) -> Unit) {
    val c = appContainer()
    val favorites by c.userData.favorites().collectAsStateWithLifecycle(emptyList())
    val organs by c.content.organs().collectAsStateWithLifecycle(emptyList())
    val systems by c.content.systems().collectAsStateWithLifecycle(emptyList())
    val products by c.products.activeProducts().collectAsStateWithLifecycle(emptyList())
    val o = organs.associateBy { it.id }; val s = systems.associateBy { it.id }; val p = products.associateBy { it.id.toString() }

    AppScaffold(title = "Favoritos", onBack = onBack) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp)) {
            if (favorites.isEmpty()) item {
                EmptyState(Icons.Rounded.FavoriteBorder, "Aún no tienes favoritos", "Toca el corazón en una ficha de órgano, sistema o producto para guardarla aquí.")
            }
            items(favorites, key = { "${it.type}:${it.refId}" }) { f ->
                val (title, icon, action) = when (f.type) {
                    FavoriteType.ORGAN -> Triple(o[f.refId]?.name, Icons.Rounded.MonitorHeart) { openOrgan(f.refId) }
                    FavoriteType.SYSTEM -> Triple(s[f.refId]?.name, Icons.Rounded.Hub) { openSystem(f.refId) }
                    else -> Triple(p[f.refId]?.name, Icons.Rounded.Spa) { f.refId.toLongOrNull()?.let(openProduct); Unit }
                }
                if (title != null) NavRow(title, typeLabel(f.type), icon, action)
            }
        }
    }
}

private fun typeLabel(type: String) = when (type) {
    FavoriteType.ORGAN -> "Órgano"
    FavoriteType.SYSTEM -> "Sistema"
    else -> "Producto DXN"
}

@Composable
private fun NavRow(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle) },
        leadingContent = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) },
        trailingContent = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) },
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.padding(bottom = 8.dp).clip(RoundedCornerShape(16.dp))
            .fillMaxWidth()
            .clickable(onClick = onClick),
    )
}

@Composable
fun HistoryScreen(onBack: () -> Unit, openOrgan: (String) -> Unit) {
    val c = appContainer()
    val history by c.userData.history().collectAsStateWithLifecycle(emptyList())
    val organs by c.content.organs().collectAsStateWithLifecycle(emptyList())
    val o = organs.associateBy { it.id }
    val scope = rememberCoroutineScope()
    val fmt = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)

    AppScaffold(
        title = "Historial de exploración", onBack = onBack,
        actions = {
            if (history.isNotEmpty()) IconButton(onClick = { scope.launch { c.userData.clearHistory() } }) {
                Icon(Icons.Rounded.DeleteSweep, "Borrar historial")
            }
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp)) {
            if (history.isEmpty()) item {
                EmptyState(Icons.Rounded.History, "Sin historial", "Los órganos que explores aparecerán aquí. Esta información se guarda solo en tu teléfono.")
            }
            items(history, key = { it.organId }) { h ->
                o[h.organId]?.let { organ ->
                    NavRow(organ.name, "${fmt.format(Date(h.lastViewedAt))} · ${h.count} ${if (h.count == 1) "visita" else "visitas"}", Icons.Rounded.MonitorHeart) { openOrgan(organ.id) }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit, openAdmin: () -> Unit) {
    val c = appContainer()
    val settings by c.settings.settings.collectAsStateWithLifecycle(null)
    val scope = rememberCoroutineScope()
    val s = settings ?: return

    AppScaffold(title = "Ajustes", onBack = onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
            SectionTitle("Apariencia")
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf(ThemeMode.SYSTEM to "Sistema", ThemeMode.LIGHT to "Claro", ThemeMode.DARK to "Oscuro").forEachIndexed { i, (mode, label) ->
                    SegmentedButton(
                        selected = s.themeMode == mode, onClick = { scope.launch { c.settings.setThemeMode(mode) } },
                        shape = SegmentedButtonDefaults.itemShape(i, 3),
                    ) { Text(label) }
                }
            }
            SectionTitle("Figura anatómica")
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf(BodySex.FEMALE to "Femenina", BodySex.MALE to "Masculina").forEachIndexed { i, (sex, label) ->
                    SegmentedButton(
                        selected = s.bodySex == sex, onClick = { scope.launch { c.settings.setBodySex(sex) } },
                        shape = SegmentedButtonDefaults.itemShape(i, 2),
                    ) { Text(label) }
                }
            }
            SectionTitle("Administración")
            NavRow("Panel administrativo", "Productos, relaciones, textos y WhatsApp (requiere PIN)", Icons.Rounded.AdminPanelSettings, openAdmin)
            SectionTitle("Aviso legal y uso responsable", icon = Icons.Rounded.Gavel)
            InfoCard {
                Text(LEGAL_TEXT, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(12.dp))
            Row { Text("Versión ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline) }
            BrandFooter(Modifier.navigationBarsPadding())
        }
    }
}

val LEGAL_TEXT = """
DXN Body es una aplicación educativa e informativa sobre el cuerpo humano y de presentación de productos DXN.

• No es una herramienta de diagnóstico médico y no reemplaza la consulta con un profesional de salud.
• Los productos DXN no son medicamentos: no curan, no previenen, no tratan ni revierten enfermedades y no sustituyen tratamientos médicos.
• No se presentan productos como tratamiento de órganos enfermos ni se recomienda suspender medicamentos.
• El modo de consumo debe seguir exclusivamente la etiqueta oficial del producto y sus advertencias.
• Ante síntomas o enfermedades, consulta con un profesional de salud.
• La app no solicita ni almacena información médica personal. Los favoritos y el historial se guardan solo en este dispositivo.
• La comunicación comercial de esta app procura cumplir la normativa peruana aplicable a la publicidad de alimentos y suplementos y a la protección del consumidor.
""".trimIndent()
