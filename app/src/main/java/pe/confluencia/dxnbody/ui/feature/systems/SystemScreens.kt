package pe.confluencia.dxnbody.ui.feature.systems

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.`_360`
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pe.confluencia.dxnbody.body.BodyCanvas
import pe.confluencia.dxnbody.body.BodyIllustration
import pe.confluencia.dxnbody.body.BodyLayer
import pe.confluencia.dxnbody.body.BodyScene
import pe.confluencia.dxnbody.body.BodySex
import pe.confluencia.dxnbody.body.BodyTarget
import pe.confluencia.dxnbody.body.BodyView
import pe.confluencia.dxnbody.body.rememberBodyViewerState
import pe.confluencia.dxnbody.data.local.BodySystemEntity
import pe.confluencia.dxnbody.data.repo.ContentRepository
import pe.confluencia.dxnbody.data.repo.FavoriteType
import pe.confluencia.dxnbody.data.repo.LinkType
import pe.confluencia.dxnbody.data.repo.ProductRepository
import pe.confluencia.dxnbody.data.repo.UserDataRepository
import pe.confluencia.dxnbody.ui.appContainer
import pe.confluencia.dxnbody.ui.appViewModel
import pe.confluencia.dxnbody.ui.components.AppScaffold
import pe.confluencia.dxnbody.ui.components.BrandFooter
import pe.confluencia.dxnbody.ui.components.BulletList
import pe.confluencia.dxnbody.ui.components.DisclaimerBanner
import pe.confluencia.dxnbody.ui.components.InfoCard
import pe.confluencia.dxnbody.ui.components.ProductRow
import pe.confluencia.dxnbody.ui.components.SectionTitle
import pe.confluencia.dxnbody.ui.components.stageBrush
import pe.confluencia.dxnbody.ui.feature.organs.LinkedProduct
import pe.confluencia.dxnbody.ui.theme.DxnGreen
import pe.confluencia.dxnbody.ui.theme.GoldLight
import pe.confluencia.dxnbody.util.ShareUtils

/** Cómo se presenta cada sistema en la figura: capa, vista y objetivos a iluminar. */
object SystemPresentation {
    fun layer(id: String) = when (id) {
        "cardiovascular" -> BodyLayer.CIRCULATORY
        "nervous_system" -> BodyLayer.NERVOUS
        "immune_system" -> BodyLayer.IMMUNE
        "skeletal" -> BodyLayer.SKELETON
        "muscular" -> BodyLayer.MUSCLES
        else -> BodyLayer.ORGANS
    }

    fun view(id: String) = if (id == "urinary") BodyView.BACK else BodyView.FRONT

    fun targets(system: BodySystemEntity): Set<BodyTarget> =
        system.organIdList.map { BodyTarget.Organ(it) }.toSet() + BodyTarget.System(system.id)

    fun color(system: BodySystemEntity): Color =
        runCatching { Color(android.graphics.Color.parseColor(system.colorHex)) }.getOrDefault(Color(0xFF5B4FD6))
}

@Composable
fun SystemsListScreen(onBack: () -> Unit, openSystem: (String) -> Unit) {
    val container = appContainer()
    val systems by container.content.systems().collectAsStateWithLifecycle(emptyList())
    val settings by container.settings.settings.collectAsStateWithLifecycle(null)
    val sex = settings?.bodySex ?: BodySex.FEMALE

    AppScaffold(title = "Sistemas del cuerpo humano", onBack = onBack) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    "Selecciona un sistema para iluminar sus estructuras en el cuerpo y conocer cómo funciona.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(systems, key = { it.id }) { s -> SystemCard(s, sex) { openSystem(s.id) } }
            item { BrandFooter(Modifier.navigationBarsPadding()) }
        }
    }
}

@Composable
private fun SystemCard(system: BodySystemEntity, sex: BodySex, onClick: () -> Unit) {
    val color = SystemPresentation.color(system)
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(132.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.width(96.dp).fillMaxHeight().background(stageBrush())) {
                BodyIllustration(
                    focus = SystemPresentation.targets(system), view = SystemPresentation.view(system.id),
                    layer = SystemPresentation.layer(system.id), sex = sex,
                    modifier = Modifier.fillMaxSize().padding(6.dp), cropToFocus = false,
                )
            }
            Column(Modifier.weight(1f).padding(16.dp)) {
                Box(Modifier.width(28.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(color))
                Spacer(Modifier.height(8.dp))
                Text(system.name, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    system.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

class SystemDetailViewModel(
    content: ContentRepository,
    products: ProductRepository,
    private val userData: UserDataRepository,
    handle: SavedStateHandle,
) : ViewModel() {
    val systemId: String = checkNotNull(handle["id"])
    val system = content.system(systemId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val organs = combine(content.organs(), system) { all, s -> all.filter { s != null && it.id in s.organIdList } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val linked = combine(products.productsForSystem(systemId), products.linksFor(LinkType.SYSTEM, systemId)) { list, links ->
        val basis = links.associate { it.productId to it.basis }
        list.map { LinkedProduct(it, basis[it.id].orEmpty()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val favorite = userData.isFavorite(FavoriteType.SYSTEM, systemId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
    fun toggleFavorite() = viewModelScope.launch { userData.setFavorite(FavoriteType.SYSTEM, systemId, !favorite.value) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SystemDetailScreen(onBack: () -> Unit, openOrgan: (String) -> Unit, openProduct: (Long) -> Unit) {
    val vm = appViewModel { c, h -> SystemDetailViewModel(c.content, c.products, c.userData, h) }
    val system by vm.system.collectAsStateWithLifecycle()
    val organs by vm.organs.collectAsStateWithLifecycle()
    val linked by vm.linked.collectAsStateWithLifecycle()
    val favorite by vm.favorite.collectAsStateWithLifecycle()
    val settings by appContainer().settings.settings.collectAsStateWithLifecycle(null)
    val context = LocalContext.current
    val s = system ?: run { AppScaffold("Sistema", onBack) {}; return }
    val viewer = rememberBodyViewerState()
    val scope = rememberCoroutineScope()
    val initialView = remember(s.id) { SystemPresentation.view(s.id) }
    androidx.compose.runtime.LaunchedEffect(s.id) { if (initialView == BodyView.BACK) viewer.show(BodyView.BACK) }
    val highlighted = remember(s) { SystemPresentation.targets(s) }

    AppScaffold(
        title = s.name.uppercase(),
        onBack = onBack,
        actions = {
            IconButton(onClick = vm::toggleFavorite) {
                Icon(if (favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, "Favorito", tint = MaterialTheme.colorScheme.secondary)
            }
            IconButton(onClick = { ShareUtils.shareViaWhatsApp(context, ShareUtils.systemText(s)) }) { Icon(Icons.Rounded.Share, "Compartir") }
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
            item {
                Box(Modifier.fillMaxWidth().height(400.dp).clip(RoundedCornerShape(28.dp)).background(stageBrush())) {
                    BodyCanvas(
                        state = viewer,
                        scene = BodyScene(SystemPresentation.layer(s.id), settings?.bodySex ?: BodySex.FEMALE, highlighted = highlighted),
                        onTap = { t -> if (t is BodyTarget.Organ && t.id in s.organIdList) openOrgan(t.id) },
                        modifier = Modifier.fillMaxSize().padding(10.dp),
                    )
                    SmallFloatingActionButton(
                        onClick = { scope.launch { viewer.flip() } },
                        containerColor = GoldLight, contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp),
                    ) { Icon(Icons.Rounded.`_360`, "Girar") }
                    Text(
                        "Toca una estructura iluminada para ver su ficha", color = Color.White.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.labelMedium, modifier = Modifier.align(Alignment.TopCenter).padding(12.dp),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(s.name, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(6.dp))
                Text(s.summary, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item {
                SectionTitle("¿Cómo funciona?", icon = Icons.Rounded.Science)
                InfoCard { Text(s.howItWorks, style = MaterialTheme.typography.bodyLarge) }
            }
            if (organs.isNotEmpty()) item {
                SectionTitle("Órganos y estructuras", icon = Icons.Rounded.MonitorHeart)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    organs.forEach { o -> AssistChip(onClick = { openOrgan(o.id) }, label = { Text(o.name) }) }
                }
            }
            item {
                SectionTitle("¿Cómo cuidarlo?", icon = Icons.Rounded.SelfImprovement, color = DxnGreen)
                InfoCard { BulletList(s.careList, accent = DxnGreen) }
            }
            item { SectionTitle("Productos DXN relacionados", icon = Icons.Rounded.Spa, color = MaterialTheme.colorScheme.secondary) }
            if (linked.isEmpty()) item {
                InfoCard {
                    Text(
                        "Todavía no se han registrado productos con información nutricional pertinente y fundamento verificado para este sistema.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else items(linked, key = { it.product.id }) { lp ->
                Column(Modifier.padding(bottom = 10.dp)) {
                    ProductRow(lp.product, onClick = { openProduct(lp.product.id) })
                    if (lp.basis.isNotBlank()) Text(
                        "Fundamento: ${lp.basis}", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 12.dp, top = 4.dp),
                    )
                }
            }
            item {
                Spacer(Modifier.height(10.dp))
                DisclaimerBanner(
                    "Información educativa. Los productos DXN no son medicamentos y no se les atribuyen efectos terapéuticos. Ante síntomas, consulta con un profesional de salud.",
                    icon = Icons.Rounded.Lightbulb,
                )
            }
            item { BrandFooter(Modifier.navigationBarsPadding()) }
        }
    }
}
