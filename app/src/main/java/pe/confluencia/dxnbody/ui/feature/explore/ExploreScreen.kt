package pe.confluencia.dxnbody.ui.feature.explore

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.Pinch
import androidx.compose.material.icons.rounded.`_360`
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.ZoomInMap
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pe.confluencia.dxnbody.body.BodyLayer
import pe.confluencia.dxnbody.body.BodyModel
import pe.confluencia.dxnbody.body.BodyScene
import pe.confluencia.dxnbody.body.BodySex
import pe.confluencia.dxnbody.body.BodyTarget
import pe.confluencia.dxnbody.body.BodyView
import pe.confluencia.dxnbody.body.LocalBodyRenderer
import pe.confluencia.dxnbody.body.rememberBodyViewerState
import pe.confluencia.dxnbody.data.local.BodySystemEntity
import pe.confluencia.dxnbody.data.local.OrganEntity
import pe.confluencia.dxnbody.data.prefs.SettingsRepository
import pe.confluencia.dxnbody.data.repo.ContentRepository
import pe.confluencia.dxnbody.data.repo.FavoriteType
import pe.confluencia.dxnbody.data.repo.UserDataRepository
import pe.confluencia.dxnbody.ui.appViewModel
import pe.confluencia.dxnbody.ui.components.AppScaffold
import pe.confluencia.dxnbody.ui.components.Tag
import pe.confluencia.dxnbody.ui.components.stageBrush
import pe.confluencia.dxnbody.ui.theme.GoldLight
import pe.confluencia.dxnbody.ui.theme.Hologram

class ExploreViewModel(
    content: ContentRepository,
    private val userData: UserDataRepository,
    private val settings: SettingsRepository,
    handle: SavedStateHandle,
) : ViewModel() {
    val initialOrgan: String? = handle.get<String>("organ")

    val organs = content.organs().map { list -> list.associateBy { it.id } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())
    val systems = content.systems().map { list -> list.associateBy { it.id } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())
    val sex = settings.settings.map { it.bodySex }.stateIn(viewModelScope, SharingStarted.Eagerly, BodySex.FEMALE)

    private val _selected = MutableStateFlow<BodyTarget?>(null)
    val selected = _selected.asStateFlow()
    private val _layer = MutableStateFlow(BodyLayer.ORGANS)
    val layer = _layer.asStateFlow()

    fun select(target: BodyTarget?) {
        _selected.value = target
        if (target is BodyTarget.Organ) viewModelScope.launch { userData.recordVisit(target.id) }
    }

    fun setLayer(layer: BodyLayer) {
        _layer.value = layer
        _selected.value = null
    }

    /** Selecciona un órgano desde la lista y devuelve la vista donde se aprecia mejor. */
    fun focusOrgan(organId: String): BodyView {
        val (view, layer) = BodyModel.bestPlacement(organId, sex.value)
        _layer.value = layer
        select(BodyTarget.Organ(organId))
        return view
    }

    fun toggleSex() = viewModelScope.launch {
        val next = if (sex.value == BodySex.FEMALE) BodySex.MALE else BodySex.FEMALE
        settings.setBodySex(next)
        val sel = _selected.value
        if (sel?.id == "female_reproductive" || sel?.id == "male_reproductive") {
            select(BodyTarget.Organ(if (next == BodySex.MALE) "male_reproductive" else "female_reproductive"))
        }
    }

    fun favoriteFlow(id: String) = userData.isFavorite(FavoriteType.ORGAN, id)
    fun setFavorite(id: String, fav: Boolean) = viewModelScope.launch { userData.setFavorite(FavoriteType.ORGAN, id, fav) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(onBack: () -> Unit, openOrgan: (String) -> Unit, openSystem: (String) -> Unit) {
    val vm = appViewModel { c, h -> ExploreViewModel(c.content, c.userData, c.settings, h) }
    val organs by vm.organs.collectAsStateWithLifecycle()
    val systems by vm.systems.collectAsStateWithLifecycle()
    val sex by vm.sex.collectAsStateWithLifecycle()
    val selected by vm.selected.collectAsStateWithLifecycle()
    val layer by vm.layer.collectAsStateWithLifecycle()
    val viewer = rememberBodyViewerState()
    val scope = rememberCoroutineScope()
    val renderer = LocalBodyRenderer.current
    var showList by remember { mutableStateOf(false) }

    LaunchedEffect(vm.initialOrgan) {
        vm.initialOrgan?.let { id -> if (vm.selected.value == null) viewer.show(vm.focusOrgan(id)) }
    }

    AppScaffold(
        title = "Explora tu cuerpo",
        onBack = onBack,
        scrollBehavior = null,
        actions = {
            IconButton(onClick = { vm.toggleSex() }) {
                Icon(if (sex == BodySex.FEMALE) Icons.Rounded.Female else Icons.Rounded.Male, "Cambiar figura femenina/masculina")
            }
            IconButton(onClick = { showList = true }) { Icon(Icons.AutoMirrored.Rounded.ListAlt, "Lista de órganos") }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Box(
                Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(28.dp)).background(stageBrush()),
            ) {
                renderer.Render(
                    state = viewer,
                    scene = BodyScene(layer, sex, selected),
                    onTap = { vm.select(it) },
                    modifier = Modifier.fillMaxSize().padding(top = 56.dp, bottom = 8.dp).testTag("body_canvas"),
                    interactive = true,
                )
                LayerChips(layer, onSelect = vm::setLayer, modifier = Modifier.align(Alignment.TopCenter))
                Surface(
                    shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.1f),
                    modifier = Modifier.align(Alignment.TopStart).padding(start = 14.dp, top = 60.dp),
                ) {
                    Text(
                        if (viewer.view == BodyView.FRONT) "VISTA FRONTAL" else "VISTA POSTERIOR",
                        color = GoldLight, style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
                Column(
                    Modifier.align(Alignment.BottomEnd).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (viewer.scale > 1.01f) {
                        SmallFloatingActionButton(onClick = { viewer.resetZoom() }, containerColor = Color.White.copy(alpha = 0.16f), contentColor = Color.White) {
                            Icon(Icons.Rounded.ZoomInMap, "Restablecer zoom")
                        }
                    }
                    SmallFloatingActionButton(
                        onClick = { scope.launch { viewer.flip() } },
                        containerColor = GoldLight, contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("rotate_button"),
                    ) { Icon(Icons.Rounded.`_360`, "Girar el cuerpo") }
                }
            }
            SelectionPanel(
                selected = selected,
                organs = organs,
                systems = systems,
                vm = vm,
                openOrgan = openOrgan,
                openSystem = openSystem,
                onClose = { vm.select(null) },
            )
        }
    }

    if (showList) {
        ModalBottomSheet(onDismissRequest = { showList = false }) {
            Text(
                "ÓRGANOS Y ESTRUCTURAS", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            )
            LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
                items(organs.values.toList().filter {
                    !(sex == BodySex.FEMALE && it.id == "male_reproductive") && !(sex == BodySex.MALE && it.id == "female_reproductive")
                }, key = { it.id }) { organ ->
                    ListItem(
                        headlineContent = { Text(organ.name) },
                        supportingContent = { Text(organ.category) },
                        modifier = Modifier.clickable {
                            showList = false
                            scope.launch { viewer.resetZoom(); viewer.show(vm.focusOrgan(organ.id)) }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun LayerChips(current: BodyLayer, onSelect: (BodyLayer) -> Unit, modifier: Modifier) {
    LazyRow(
        modifier.fillMaxWidth().padding(top = 10.dp),
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(BodyLayer.entries) { layer ->
            FilterChip(
                selected = layer == current,
                onClick = { onSelect(layer) },
                label = { Text(layer.label) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.White.copy(alpha = 0.08f),
                    labelColor = Color.White,
                    selectedContainerColor = GoldLight,
                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true, selected = layer == current,
                    borderColor = Color.White.copy(alpha = 0.25f), selectedBorderColor = GoldLight,
                ),
                modifier = Modifier.testTag("layer_${layer.key}"),
            )
        }
    }
}

@Composable
private fun SelectionPanel(
    selected: BodyTarget?,
    organs: Map<String, OrganEntity>,
    systems: Map<String, BodySystemEntity>,
    vm: ExploreViewModel,
    openOrgan: (String) -> Unit,
    openSystem: (String) -> Unit,
    onClose: () -> Unit,
) {
    AnimatedContent(
        targetState = selected,
        transitionSpec = { (fadeIn() + slideInVertically { it / 4 }) togetherWith fadeOut() },
        label = "selection",
        modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
    ) { target ->
        when (target) {
            is BodyTarget.Organ -> organs[target.id]?.let { organ ->
                val fav by vm.favoriteFlow(organ.id).collectAsStateWithLifecycle(false)
                InfoPanel(
                    tag = organ.category, title = organ.name, text = organ.summary,
                    button = "Ver ficha completa", onButton = { openOrgan(organ.id) }, onClose = onClose,
                    favorite = fav, onFavorite = { vm.setFavorite(organ.id, !fav) },
                )
            } ?: HintPanel()
            is BodyTarget.System -> systems[target.id]?.let { sys ->
                InfoPanel(
                    tag = "Glándulas · ${sys.name}", title = sys.name, text = sys.summary,
                    button = "Ver sistema", onButton = { openSystem(sys.id) }, onClose = onClose,
                )
            } ?: HintPanel()
            null -> HintPanel()
        }
    }
}

@Composable
private fun InfoPanel(
    tag: String, title: String, text: String, button: String, onButton: () -> Unit, onClose: () -> Unit,
    favorite: Boolean? = null, onFavorite: () -> Unit = {},
) {
    Surface(
        Modifier.fillMaxWidth().padding(12.dp).testTag("selection_panel"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 4.dp,
    ) {
        Column(Modifier.padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Tag(tag, color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.weight(1f))
                if (favorite != null) {
                    IconButton(onClick = onFavorite) {
                        Icon(
                            if (favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            "Favorito", tint = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
                IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, "Cerrar") }
            }
            Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(end = 10.dp))
            Spacer(Modifier.height(4.dp))
            Text(
                text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(end = 10.dp),
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onButton, shape = RoundedCornerShape(14.dp), modifier = Modifier.padding(end = 10.dp).fillMaxWidth().height(50.dp)) {
                Text(button)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null)
            }
        }
    }
}

@Composable
private fun HintPanel() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        Hint(Icons.Rounded.TouchApp, "Toca un órgano")
        Hint(Icons.Rounded.Pinch, "Pellizca para ampliar")
        Hint(Icons.Rounded.`_360`, "Desliza para girar")
    }
}

@Composable
private fun Hint(icon: ImageVector, text: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) }
        Spacer(Modifier.height(6.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

