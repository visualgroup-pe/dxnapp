package pe.confluencia.dxnbody.ui.feature.organs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pe.confluencia.dxnbody.body.BodyIllustration
import pe.confluencia.dxnbody.body.BodyModel
import pe.confluencia.dxnbody.body.BodySex
import pe.confluencia.dxnbody.body.BodyTarget
import pe.confluencia.dxnbody.data.local.BodySystemEntity
import pe.confluencia.dxnbody.data.local.OrganEntity
import pe.confluencia.dxnbody.data.local.ProductEntity
import pe.confluencia.dxnbody.data.repo.ContentRepository
import pe.confluencia.dxnbody.data.repo.FavoriteType
import pe.confluencia.dxnbody.data.repo.LinkType
import pe.confluencia.dxnbody.data.repo.ProductRepository
import pe.confluencia.dxnbody.data.repo.UserDataRepository
import pe.confluencia.dxnbody.domain.search.TextNormalizer
import pe.confluencia.dxnbody.ui.appViewModel
import pe.confluencia.dxnbody.ui.components.AppScaffold
import pe.confluencia.dxnbody.ui.components.BrandFooter
import pe.confluencia.dxnbody.ui.components.BulletList
import pe.confluencia.dxnbody.ui.components.DisclaimerBanner
import pe.confluencia.dxnbody.ui.components.InfoCard
import pe.confluencia.dxnbody.ui.components.ProductRow
import pe.confluencia.dxnbody.ui.components.SectionTitle
import pe.confluencia.dxnbody.ui.components.Tag
import pe.confluencia.dxnbody.ui.components.stageBrush
import pe.confluencia.dxnbody.ui.theme.DxnGreen
import pe.confluencia.dxnbody.ui.theme.Gold
import pe.confluencia.dxnbody.ui.theme.GoldLight
import pe.confluencia.dxnbody.util.ShareUtils

// --------------------------------------------------------------------------- lista

@Composable
fun OrgansListScreen(onBack: () -> Unit, openOrgan: (String) -> Unit) {
    val container = pe.confluencia.dxnbody.ui.appContainer()
    val organs by container.content.organs().collectAsStateWithLifecycle(emptyList())
    val settings by container.settings.settings.collectAsStateWithLifecycle(null)
    val sex = settings?.bodySex ?: BodySex.FEMALE
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(organs, query) {
        val q = TextNormalizer.normalize(query)
        organs.filter { q.isBlank() || TextNormalizer.normalize("${it.name} ${it.category} ${it.keywords}").contains(q) }
    }

    AppScaffold(title = "Órganos y funciones", onBack = onBack) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(158.dp),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    placeholder = { Text("Buscar órgano…") },
                    shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(),
                )
            }
            items(filtered, key = { it.id }) { organ ->
                OrganCard(organ, sex) { openOrgan(organ.id) }
            }
            item(span = { GridItemSpan(maxLineSpan) }) { BrandFooter(Modifier.navigationBarsPadding()) }
        }
    }
}

@Composable
private fun OrganCard(organ: OrganEntity, sex: BodySex, onClick: () -> Unit) {
    val (view, layer) = remember(organ.id, sex) { BodyModel.bestPlacement(organ.id, sex) }
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Box(Modifier.fillMaxWidth().height(130.dp).background(stageBrush())) {
            BodyIllustration(
                focus = setOf(BodyTarget.Organ(organ.id)), view = view, layer = layer, sex = sex,
                modifier = Modifier.fillMaxSize(),
                cropToFocus = organ.id !in WHOLE_BODY,
            )
        }
        Column(Modifier.padding(12.dp)) {
            Text(organ.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Text(organ.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private val WHOLE_BODY = setOf("bones", "muscles", "circulatory", "nervous", "immune", "skin")

// --------------------------------------------------------------------------- ficha

data class LinkedProduct(val product: ProductEntity, val basis: String)

class OrganDetailViewModel(
    content: ContentRepository,
    products: ProductRepository,
    private val userData: UserDataRepository,
    handle: SavedStateHandle,
) : ViewModel() {
    val organId: String = checkNotNull(handle["id"])
    val organ = content.organ(organId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val systems = combine(content.systems(), organ) { all, o -> all.filter { o != null && it.id in o.systemIdList } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val linked = combine(products.productsForOrgan(organId), products.linksFor(LinkType.ORGAN, organId)) { list, links ->
        val basis = links.associate { it.productId to it.basis }
        list.map { LinkedProduct(it, basis[it.id].orEmpty()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val favorite = userData.isFavorite(FavoriteType.ORGAN, organId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    init { viewModelScope.launch { userData.recordVisit(organId) } }

    fun toggleFavorite() = viewModelScope.launch { userData.setFavorite(FavoriteType.ORGAN, organId, !favorite.value) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrganDetailScreen(
    onBack: () -> Unit,
    openSystem: (String) -> Unit,
    openProduct: (Long) -> Unit,
    openCatalog: () -> Unit,
    showInBody: (String) -> Unit,
) {
    val vm = appViewModel { c, h -> OrganDetailViewModel(c.content, c.products, c.userData, h) }
    val organ by vm.organ.collectAsStateWithLifecycle()
    val systems by vm.systems.collectAsStateWithLifecycle()
    val linked by vm.linked.collectAsStateWithLifecycle()
    val favorite by vm.favorite.collectAsStateWithLifecycle()
    val settings by pe.confluencia.dxnbody.ui.appContainer().settings.settings.collectAsStateWithLifecycle(null)
    val context = LocalContext.current
    val o = organ ?: run { AppScaffold("Ficha", onBack) {}; return }
    val sex = settings?.bodySex ?: if (o.id == "male_reproductive") BodySex.MALE else BodySex.FEMALE
    val effectiveSex = when (o.id) { "male_reproductive" -> BodySex.MALE; "female_reproductive" -> BodySex.FEMALE; else -> sex }
    val (view, layer) = remember(o.id, effectiveSex) { BodyModel.bestPlacement(o.id, effectiveSex) }

    AppScaffold(
        title = o.name.uppercase(),
        onBack = onBack,
        actions = {
            IconButton(onClick = vm::toggleFavorite) {
                Icon(if (favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, "Favorito", tint = MaterialTheme.colorScheme.secondary)
            }
            IconButton(onClick = { ShareUtils.shareViaWhatsApp(context, ShareUtils.organText(o)) }) { Icon(Icons.Rounded.Share, "Compartir ficha") }
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
            item {
                Box(Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(28.dp)).background(stageBrush())) {
                    BodyIllustration(
                        focus = setOf(BodyTarget.Organ(o.id)), view = view, layer = layer, sex = effectiveSex,
                        modifier = Modifier.fillMaxSize(), cropToFocus = o.id !in WHOLE_BODY,
                    )
                    Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                        Tag(o.category, color = GoldLight)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(o.name, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(6.dp))
                Text(o.summary, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = { showInBody(o.id) }, shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Rounded.AccessibilityNew, null); Spacer(Modifier.padding(4.dp)); Text("Ver en el cuerpo")
                }
            }
            item {
                SectionTitle("¿Qué función cumple?", icon = Icons.Rounded.Science)
                InfoCard { Text(o.function, style = MaterialTheme.typography.bodyLarge) }
            }
            item {
                Surface(
                    Modifier.fillMaxWidth().padding(top = 14.dp), shape = RoundedCornerShape(20.dp),
                    color = Gold.copy(alpha = 0.12f), border = BorderStroke(1.dp, Gold.copy(alpha = 0.35f)),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("¿SABÍAS QUE…?", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
                        Spacer(Modifier.height(6.dp))
                        Text(o.curiosity, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            item {
                SectionTitle("¿Cómo cuidarlo?", icon = Icons.Rounded.SelfImprovement, color = DxnGreen)
                InfoCard { BulletList(o.careList, accent = DxnGreen) }
                Spacer(Modifier.height(10.dp))
                DisclaimerBanner("Recomendaciones generales de hábitos saludables. Ante síntomas o molestias, consulta con un profesional de salud.")
            }
            if (systems.isNotEmpty()) item {
                SectionTitle("Forma parte de", icon = Icons.Rounded.Hub)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    systems.forEach { s: BodySystemEntity ->
                        AssistChip(onClick = { openSystem(s.id) }, label = { Text(s.name) })
                    }
                }
            }
            item { SectionTitle("Productos DXN relacionados", icon = Icons.Rounded.Spa, color = MaterialTheme.colorScheme.secondary) }
            if (linked.isEmpty()) item {
                InfoCard {
                    Text(
                        "Todavía no se han registrado productos con un fundamento verificado para esta área.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = openCatalog, shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Rounded.Storefront, null); Spacer(Modifier.padding(4.dp)); Text("Ver catálogo DXN")
                    }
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
                    "Los productos DXN se presentan por su composición y valor nutricional según su etiqueta. No son medicamentos, no curan, previenen ni tratan enfermedades y no sustituyen tratamientos médicos.",
                    icon = Icons.Rounded.Lightbulb,
                )
            }
            item { BrandFooter(Modifier.navigationBarsPadding()) }
        }
    }
}
