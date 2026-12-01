package pe.confluencia.dxnbody.ui.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import pe.confluencia.dxnbody.body.BodyCanvas
import pe.confluencia.dxnbody.body.BodyLayer
import pe.confluencia.dxnbody.body.BodyScene
import pe.confluencia.dxnbody.body.BodySex
import pe.confluencia.dxnbody.body.rememberBodyViewerState
import pe.confluencia.dxnbody.data.local.OrganEntity
import pe.confluencia.dxnbody.data.repo.ContentRepository
import pe.confluencia.dxnbody.data.repo.UserDataRepository
import pe.confluencia.dxnbody.ui.appViewModel
import pe.confluencia.dxnbody.ui.components.BrandFooter
import pe.confluencia.dxnbody.ui.components.BrandLogos
import pe.confluencia.dxnbody.ui.components.heroBrush
import pe.confluencia.dxnbody.ui.components.stageBrush
import pe.confluencia.dxnbody.ui.navigation.Routes
import pe.confluencia.dxnbody.ui.theme.ConfluenciaTeal
import pe.confluencia.dxnbody.ui.theme.DxnBlue
import pe.confluencia.dxnbody.ui.theme.DxnGreen
import pe.confluencia.dxnbody.ui.theme.DxnRed
import pe.confluencia.dxnbody.ui.theme.Gold
import pe.confluencia.dxnbody.ui.theme.GoldLight
import pe.confluencia.dxnbody.ui.theme.WhatsAppGreen

class HomeViewModel(content: ContentRepository, userData: UserDataRepository) : ViewModel() {
    val recent = combine(content.organs(), userData.history()) { organs, history ->
        val byId = organs.associateBy { it.id }
        history.mapNotNull { byId[it.organId] }.take(8)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

private data class MenuItem(val number: Int, val title: String, val subtitle: String, val icon: ImageVector, val color: Color, val route: String)

private val menu = listOf(
    MenuItem(2, "Sistemas del cuerpo humano", "11 sistemas que trabajan en equipo", Icons.Rounded.Hub, Color(0xFF5B4FD6), Routes.SYSTEMS),
    MenuItem(3, "Órganos y funciones", "Fichas educativas ilustradas", Icons.Rounded.MonitorHeart, DxnRed, Routes.ORGANS),
    MenuItem(4, "Catálogo DXN", "Productos y sus fichas", Icons.Rounded.Storefront, DxnGreen, Routes.CATALOG),
    MenuItem(5, "Buscador inteligente", "Pregunta lo que quieras saber", Icons.Rounded.AutoAwesome, Gold, Routes.search()),
    MenuItem(6, "Conoce DXN", "Historia, filosofía y Ganoderma", Icons.Rounded.Public, DxnBlue, Routes.DXN),
    MenuItem(7, "Confluencia de Liderazgo", "Yuriko Rivas Cuba · DXN Pichanaki", Icons.Rounded.Groups, ConfluenciaTeal, Routes.CONFLUENCIA),
    MenuItem(8, "Contactar a un asesor", "Atención por WhatsApp", Icons.Rounded.SupportAgent, WhatsAppGreen, Routes.contact()),
)

@Composable
fun HomeScreen(navigate: (String) -> Unit) {
    val vm = appViewModel { c, _ -> HomeViewModel(c.content, c.userData) }
    val recent by vm.recent.collectAsStateWithLifecycle()

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item { Header(navigate) }
        item { ExploreHero(onClick = { navigate(Routes.explore()) }) }
        items(menu.chunked(2)) { row ->
            Row(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { MenuTile(it, Modifier.weight(1f)) { navigate(it.route) } }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        if (recent.isNotEmpty()) item { RecentRow(recent) { navigate(Routes.organ(it.id)) } }
        item { BrandFooter(Modifier.navigationBarsPadding()) }
    }
}

@Composable
private fun Header(navigate: (String) -> Unit) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)).background(heroBrush()),
    ) {
        Column(Modifier.statusBarsPadding().padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandLogos(height = 42.dp)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { navigate(Routes.FAVORITES) }) { Icon(Icons.Rounded.Favorite, "Favoritos", tint = Color.White) }
                IconButton(onClick = { navigate(Routes.HISTORY) }) { Icon(Icons.Rounded.History, "Historial", tint = Color.White) }
                IconButton(onClick = { navigate(Routes.SETTINGS) }) { Icon(Icons.Rounded.Settings, "Ajustes", tint = Color.White) }
            }
            Spacer(Modifier.height(18.dp))
            Text("DXN BODY", color = GoldLight, style = MaterialTheme.typography.labelLarge)
            Text(
                "Conoce tu cuerpo,\ndescubre el bienestar", color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(Modifier.height(16.dp))
            Surface(
                onClick = { navigate(Routes.search()) },
                shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
            ) {
                Row(Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Search, null, tint = GoldLight)
                    Spacer(Modifier.width(10.dp))
                    Text("¿Cómo funciona el hígado?", color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun ExploreHero(onClick: () -> Unit) {
    val viewer = rememberBodyViewerState()
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(16.dp).height(250.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    ) {
        Row(Modifier.fillMaxSize().background(stageBrush())) {
            Column(Modifier.weight(1.15f).padding(20.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("1 · EXPLORA TU CUERPO", color = GoldLight, style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(8.dp))
                    Text("Cuerpo humano interactivo", color = Color.White, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Toca cada órgano, gira la figura y descubre cómo funciona tu cuerpo.",
                        color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.bodySmall,
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = GoldLight) {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AccessibilityNew, null, tint = DxnBlue, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Explorar", color = DxnBlue, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = DxnBlue, modifier = Modifier.size(18.dp))
                    }
                }
            }
            BodyCanvas(
                state = viewer, scene = BodyScene(BodyLayer.ORGANS, BodySex.FEMALE), onTap = {},
                modifier = Modifier.weight(0.85f).fillMaxSize().padding(vertical = 8.dp), interactive = false,
            )
        }
    }
}

@Composable
private fun MenuTile(item: MenuItem, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier.heightIn(min = 138.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Column(Modifier.padding(16.dp)) {
            Box(
                Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(item.color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) { Icon(item.icon, null, tint = item.color, modifier = Modifier.size(26.dp)) }
            Spacer(Modifier.height(12.dp))
            Text(item.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun RecentRow(recent: List<OrganEntity>, onClick: (OrganEntity) -> Unit) {
    Column(Modifier.padding(top = 18.dp)) {
        Text(
            "EXPLORADOS RECIENTEMENTE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
        )
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(recent, key = { it.id }) { organ ->
                Surface(
                    shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.clickable(role = Role.Button) { onClick(organ) }.clip(RoundedCornerShape(50)),
                ) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondary))
                        Spacer(Modifier.width(8.dp))
                        Text(organ.name, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
        }
    }
}
