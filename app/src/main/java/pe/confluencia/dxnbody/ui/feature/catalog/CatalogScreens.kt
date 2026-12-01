package pe.confluencia.dxnbody.ui.feature.catalog

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pe.confluencia.dxnbody.data.repo.ContentRepository
import pe.confluencia.dxnbody.data.repo.FavoriteType
import pe.confluencia.dxnbody.data.repo.LinkType
import pe.confluencia.dxnbody.data.repo.ProductRepository
import pe.confluencia.dxnbody.data.repo.UserDataRepository
import pe.confluencia.dxnbody.domain.search.TextNormalizer
import pe.confluencia.dxnbody.ui.appContainer
import pe.confluencia.dxnbody.ui.appViewModel
import pe.confluencia.dxnbody.ui.components.AppScaffold
import pe.confluencia.dxnbody.ui.components.BrandFooter
import pe.confluencia.dxnbody.ui.components.DisclaimerBanner
import pe.confluencia.dxnbody.ui.components.EmptyState
import pe.confluencia.dxnbody.ui.components.InfoCard
import pe.confluencia.dxnbody.ui.components.PrimaryButton
import pe.confluencia.dxnbody.ui.components.ProductImage
import pe.confluencia.dxnbody.ui.components.ProductRow
import pe.confluencia.dxnbody.ui.components.SectionTitle
import pe.confluencia.dxnbody.ui.components.Tag
import pe.confluencia.dxnbody.ui.components.VerificationBadge
import pe.confluencia.dxnbody.ui.components.WhatsAppButton
import pe.confluencia.dxnbody.util.ShareUtils

@Composable
fun CatalogScreen(onBack: () -> Unit, openProduct: (Long) -> Unit) {
    val products by appContainer().products.activeProducts().collectAsStateWithLifecycle(emptyList())
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    val categories = remember(products) { products.map { it.category }.filter { it.isNotBlank() }.distinct().sorted() }
    val filtered = remember(products, query, category) {
        val q = TextNormalizer.normalize(query)
        products.filter { p ->
            (category == null || p.category == category) &&
                (q.isBlank() || TextNormalizer.normalize("${p.name} ${p.mainIngredients} ${p.category} ${p.description}").contains(q))
        }
    }

    AppScaffold(title = "Catálogo DXN", onBack = onBack) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    placeholder = { Text("Buscar por nombre o ingrediente") },
                    shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(),
                )
            }
            if (categories.isNotEmpty()) item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(selected = category == null, onClick = { category = null }, label = { Text("Todos") }) }
                    items(categories) { c -> FilterChip(selected = category == c, onClick = { category = if (category == c) null else c }, label = { Text(c) }) }
                }
            }
            if (filtered.isEmpty()) item {
                EmptyState(Icons.Rounded.Inventory2, "Sin productos", "No hay productos que coincidan. El administrador puede agregarlos desde el panel.")
            }
            items(filtered, key = { it.id }) { p -> ProductRow(p, onClick = { openProduct(p.id) }) }
            item {
                DisclaimerBanner(
                    "La información de cada producto proviene de su etiqueta y documentación oficial. Los productos marcados como «pendiente de verificación» aún deben contrastarse con la etiqueta.",
                    Modifier.padding(top = 8.dp),
                )
            }
            item { BrandFooter(Modifier.navigationBarsPadding()) }
        }
    }
}

data class ProductRelation(val label: String, val type: String, val id: String, val basis: String)

class ProductDetailViewModel(
    content: ContentRepository,
    products: ProductRepository,
    private val userData: UserDataRepository,
    handle: SavedStateHandle,
) : ViewModel() {
    val productId: Long = checkNotNull(handle.get<String>("id")).toLong()
    val product = products.product(productId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val relations = combine(products.linksOfProduct(productId), content.organs(), content.systems()) { links, organs, systems ->
        val o = organs.associateBy { it.id }; val s = systems.associateBy { it.id }
        links.mapNotNull { l ->
            val label = if (l.targetType == LinkType.ORGAN) o[l.targetId]?.name else s[l.targetId]?.name
            label?.let { ProductRelation(it, l.targetType, l.targetId, l.basis) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val favorite = userData.isFavorite(FavoriteType.PRODUCT, productId.toString())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun toggleFavorite() = viewModelScope.launch { userData.setFavorite(FavoriteType.PRODUCT, productId.toString(), !favorite.value) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(onBack: () -> Unit, openOrgan: (String) -> Unit, openSystem: (String) -> Unit) {
    val vm = appViewModel { c, h -> ProductDetailViewModel(c.content, c.products, c.userData, h) }
    val product by vm.product.collectAsStateWithLifecycle()
    val relations by vm.relations.collectAsStateWithLifecycle()
    val favorite by vm.favorite.collectAsStateWithLifecycle()
    val settings by appContainer().settings.settings.collectAsStateWithLifecycle(null)
    val context = LocalContext.current
    val p = product ?: run { AppScaffold("Producto", onBack) {}; return }

    AppScaffold(
        title = p.name,
        onBack = onBack,
        actions = {
            IconButton(onClick = vm::toggleFavorite) {
                Icon(if (favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, "Favorito", tint = MaterialTheme.colorScheme.secondary)
            }
            IconButton(onClick = { ShareUtils.shareViaWhatsApp(context, ShareUtils.productText(p)) }) { Icon(Icons.Rounded.Share, "Compartir") }
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
            item {
                ProductImage(p, Modifier.fillMaxWidth().aspectRatio(1.25f), rounded = 28.dp)
                if (p.imageUri.startsWith(pe.confluencia.dxnbody.data.seed.ProductSeed.ASSET_PREFIX)) Text(
                    "Imagen referencial. El envase puede variar según el país o el lote.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(top = 6.dp),
                )
                Spacer(Modifier.height(16.dp))
                if (p.category.isNotBlank()) Tag(p.category, color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(8.dp))
                Text(p.name, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(8.dp))
                VerificationBadge(p.verified)
            }
            item {
                InfoCard(Modifier.padding(top = 16.dp)) {
                    Field("Ingredientes principales", p.mainIngredients)
                    Field("Descripción del producto", p.description)
                    Field("Información nutricional", p.nutritionInfo)
                    Field("Presentación", p.presentation)
                    Field("Modo de consumo (según etiqueta oficial)", p.usage)
                    Field("Advertencias y precauciones", p.warnings)
                    Field("Registro sanitario", p.sanitaryRegistry, last = p.source.isBlank())
                    if (p.source.isNotBlank()) Field("Fuente de la información", p.source, last = true)
                }
            }
            if (relations.isNotEmpty()) item {
                SectionTitle("Información nutricional pertinente para", icon = Icons.Rounded.Spa)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    relations.forEach { r ->
                        AssistChip(
                            onClick = { if (r.type == LinkType.ORGAN) openOrgan(r.id) else openSystem(r.id) },
                            label = { Text(r.label) },
                        )
                    }
                }
                relations.forEach { r ->
                    Text("• ${r.label}: ${r.basis}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item {
                Spacer(Modifier.height(18.dp))
                PrimaryButton(
                    "CONOCE ESTE PRODUCTO",
                    onClick = {
                        if (p.infoUrl.startsWith("http")) ShareUtils.openUri(context, Uri.parse(p.infoUrl))
                        else ShareUtils.contactAdvisor(context, settings?.whatsappNumber.orEmpty(), "Hola, quiero conocer el producto ${p.name} de DXN.")
                    },
                    icon = Icons.Rounded.Spa,
                )
                Spacer(Modifier.height(10.dp))
                WhatsAppButton("Compartir por WhatsApp", onClick = { ShareUtils.shareViaWhatsApp(context, ShareUtils.productText(p)) })
                Spacer(Modifier.height(14.dp))
                DisclaimerBanner(
                    "Este producto no es un medicamento. No cura, previene, trata ni revierte enfermedades y no sustituye tratamientos médicos. Consume según la etiqueta oficial y consulta con un profesional de salud si estás embarazada, en periodo de lactancia, tomas medicamentos o tienes alguna condición de salud.",
                    icon = Icons.Rounded.Lightbulb,
                )
            }
            item { BrandFooter(Modifier.navigationBarsPadding()) }
        }
    }
}

@Composable
private fun Field(label: String, value: String, last: Boolean = false) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(4.dp))
        if (value.isBlank()) Text(
            "Pendiente de información oficial", style = MaterialTheme.typography.bodyMedium,
            fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.outline,
        ) else Text(value, style = MaterialTheme.typography.bodyMedium)
    }
    if (!last) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
}
