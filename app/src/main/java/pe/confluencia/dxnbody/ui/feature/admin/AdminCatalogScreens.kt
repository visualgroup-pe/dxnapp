package pe.confluencia.dxnbody.ui.feature.admin

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pe.confluencia.dxnbody.AppContainer
import pe.confluencia.dxnbody.data.local.InstitutionalEntity
import pe.confluencia.dxnbody.data.local.ProductEntity
import pe.confluencia.dxnbody.data.local.ProductLinkEntity
import pe.confluencia.dxnbody.data.repo.LinkType
import pe.confluencia.dxnbody.data.seed.InstitutionalSeed
import pe.confluencia.dxnbody.ui.appContainer
import pe.confluencia.dxnbody.ui.appViewModel
import pe.confluencia.dxnbody.ui.components.AppScaffold
import pe.confluencia.dxnbody.ui.components.DisclaimerBanner
import pe.confluencia.dxnbody.ui.components.EmptyState
import pe.confluencia.dxnbody.ui.components.ProductImage
import pe.confluencia.dxnbody.ui.components.SectionTitle
import pe.confluencia.dxnbody.ui.components.VerificationBadge

// --------------------------------------------------------------------------- lista de productos

@Composable
fun AdminProductsScreen(onBack: () -> Unit, edit: (Long) -> Unit) {
    if (!AdminSession.unlocked) { androidx.compose.runtime.LaunchedEffect(Unit) { onBack() }; return }
    val products by appContainer().products.allProducts().collectAsStateWithLifecycle(emptyList())
    AppScaffold(
        title = "Productos DXN", onBack = onBack,
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { edit(0L) }, icon = { Icon(Icons.Rounded.Add, null) }, text = { Text("Agregar producto") })
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp)) {
            if (products.isEmpty()) item { EmptyState(Icons.Rounded.Add, "Sin productos", "Agrega el primer producto del catálogo.") }
            items(products, key = { it.id }) { p ->
                ListItem(
                    headlineContent = { Text(p.name) },
                    supportingContent = {
                        Column {
                            Text(listOf(p.category, if (p.active) "Visible" else "Oculto").filter { it.isNotBlank() }.joinToString(" · "))
                            Spacer(Modifier.height(4.dp)); VerificationBadge(p.verified)
                        }
                    },
                    leadingContent = { ProductImage(p, Modifier.size(52.dp), rounded = 12.dp) },
                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.padding(bottom = 8.dp).clip(RoundedCornerShape(16.dp)).clickable { edit(p.id) },
                )
            }
        }
    }
}

// --------------------------------------------------------------------------- edición de producto

class AdminProductEditViewModel(private val c: AppContainer, handle: SavedStateHandle) : ViewModel() {
    val productId: Long = handle.get<String>("id")?.toLongOrNull() ?: 0L
    var form by mutableStateOf(ProductEntity(code = "", name = ""))
    /** clave "organ:id" / "system:id" → fundamento */
    val links = mutableStateMapOf<String, String>()
    var loaded by mutableStateOf(productId == 0L)
    val organs = c.content.organs().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val systems = c.content.systems().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        if (productId != 0L) viewModelScope.launch {
            c.products.productOnce(productId)?.let { form = it }
            c.products.linksOfProductOnce(productId).forEach { links["${it.targetType}:${it.targetId}"] = it.basis }
            loaded = true
        }
    }

    fun setImage(uri: Uri, onError: (String) -> Unit) = viewModelScope.launch {
        runCatching { c.products.importImage(uri) }.onSuccess { form = form.copy(imageUri = it) }.onFailure { onError(it.message ?: "Error") }
    }

    fun save(onDone: () -> Unit, onError: (String) -> Unit) = viewModelScope.launch {
        if (form.verified && form.source.isBlank()) { onError("Para marcar como verificado indica la fuente (etiqueta, ficha técnica…)"); return@launch }
        val linkEntities = links.map { (key, basis) ->
            val (type, id) = key.split(":", limit = 2)
            ProductLinkEntity(form.id, type, id, basis.trim())
        }
        runCatching { c.products.save(form, linkEntities) }.onSuccess { onDone() }.onFailure { onError(it.message ?: "Error") }
    }

    fun delete(onDone: () -> Unit) = viewModelScope.launch { c.products.delete(productId); onDone() }
}

@Composable
fun AdminProductEditScreen(onBack: () -> Unit) {
    if (!AdminSession.unlocked) { androidx.compose.runtime.LaunchedEffect(Unit) { onBack() }; return }
    val vm = appViewModel { c, h -> AdminProductEditViewModel(c, h) }
    val context = LocalContext.current
    val organs by vm.organs.collectAsStateWithLifecycle()
    val systems by vm.systems.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    val f = vm.form
    fun toast(m: String) = Toast.makeText(context, m, Toast.LENGTH_LONG).show()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> uri?.let { vm.setImage(it, ::toast) } }

    AppScaffold(
        title = if (vm.productId == 0L) "Nuevo producto" else "Editar producto",
        onBack = onBack,
        actions = {
            if (vm.productId != 0L) IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Rounded.Delete, "Eliminar") }
            IconButton(onClick = { vm.save(onDone = { toast("Producto guardado"); onBack() }, onError = ::toast) }) { Icon(Icons.Rounded.Save, "Guardar") }
        },
    ) { padding ->
        if (!vm.loaded) return@AppScaffold
        LazyColumn(Modifier.fillMaxSize().padding(padding).imePadding(), contentPadding = PaddingValues(16.dp)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProductImage(f, Modifier.size(96.dp), rounded = 18.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                            Icon(Icons.Rounded.PhotoLibrary, null); Spacer(Modifier.width(6.dp)); Text("Subir fotografía")
                        }
                        if (f.imageUri.isNotBlank()) TextButton(onClick = { vm.form = f.copy(imageUri = "") }) { Text("Quitar foto") }
                    }
                }
                Field("URL de la fotografía (opcional, https)", f.imageUri.takeIf { it.startsWith("http") } ?: "") { vm.form = f.copy(imageUri = it.trim()) }
                Field("Nombre comercial *", f.name) { vm.form = f.copy(name = it) }
                Field("Código (se genera si se deja vacío)", f.code) { vm.form = f.copy(code = it.trim()) }
                Field("Categoría", f.category) { vm.form = f.copy(category = it) }
                Field("Ingredientes principales", f.mainIngredients, lines = 2) { vm.form = f.copy(mainIngredients = it) }
                Field("Descripción del producto", f.description, lines = 3) { vm.form = f.copy(description = it) }
                Field("Información nutricional", f.nutritionInfo, lines = 3) { vm.form = f.copy(nutritionInfo = it) }
                Field("Presentación", f.presentation) { vm.form = f.copy(presentation = it) }
                Field("Modo de consumo (transcribir de la etiqueta oficial)", f.usage, lines = 2) { vm.form = f.copy(usage = it) }
                Field("Advertencias y precauciones", f.warnings, lines = 2) { vm.form = f.copy(warnings = it) }
                Field("Registro sanitario", f.sanitaryRegistry) { vm.form = f.copy(sanitaryRegistry = it) }
                Field("Enlace oficial «Conoce este producto» (https)", f.infoUrl) { vm.form = f.copy(infoUrl = it.trim()) }
                Field("Fuente de la información", f.source, lines = 2) { vm.form = f.copy(source = it) }
                SwitchRow("Información verificada con la etiqueta oficial", f.verified) { vm.form = f.copy(verified = it) }
                SwitchRow("Visible en el catálogo", f.active) { vm.form = f.copy(active = it) }
            }
            item {
                SectionTitle("Relaciones con órganos y sistemas")
                DisclaimerBanner("Relaciona el producto solo cuando exista información verificable (p. ej., un ingrediente declarado en la etiqueta con aporte nutricional). Cada relación requiere un fundamento. No indiques efectos terapéuticos.")
                Spacer(Modifier.height(8.dp))
                Text("ÓRGANOS", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(vertical = 6.dp))
            }
            items(organs, key = { "o:${it.id}" }) { o -> LinkRow(vm, "${LinkType.ORGAN}:${o.id}", o.name) }
            item { Text("SISTEMAS", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)) }
            items(systems, key = { "s:${it.id}" }) { s -> LinkRow(vm, "${LinkType.SYSTEM}:${s.id}", s.name) }
            item {
                Spacer(Modifier.height(16.dp))
                pe.confluencia.dxnbody.ui.components.PrimaryButton("Guardar producto", icon = Icons.Rounded.Save, onClick = {
                    vm.save(onDone = { toast("Producto guardado"); onBack() }, onError = ::toast)
                })
                Spacer(Modifier.navigationBarsPadding().height(24.dp))
            }
        }
    }

    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text("Eliminar producto") },
        text = { Text("¿Eliminar «${f.name}» y sus relaciones? Esta acción no se puede deshacer.") },
        confirmButton = { TextButton(onClick = { confirmDelete = false; vm.delete { toast("Producto eliminado"); onBack() } }) { Text("Eliminar") } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } },
    )
}

@Composable
private fun Field(label: String, value: String, lines: Int = 1, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) },
        singleLine = lines == 1, minLines = lines, shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    )
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun LinkRow(vm: AdminProductEditViewModel, key: String, label: String) {
    val checked = key in vm.links
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable {
            if (checked) vm.links.remove(key) else vm.links[key] = ""
        }) {
            Checkbox(checked = checked, onCheckedChange = { if (it) vm.links[key] = "" else vm.links.remove(key) })
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
        if (checked) OutlinedTextField(
            value = vm.links[key].orEmpty(), onValueChange = { vm.links[key] = it },
            label = { Text("Fundamento verificable *") },
            placeholder = { Text("Ej.: Contiene X según la etiqueta oficial") },
            isError = vm.links[key].isNullOrBlank(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, bottom = 8.dp),
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    }
}

// --------------------------------------------------------------------------- textos institucionales

@Composable
fun AdminTextsScreen(onBack: () -> Unit) {
    if (!AdminSession.unlocked) { androidx.compose.runtime.LaunchedEffect(Unit) { onBack() }; return }
    val c = appContainer()
    val items by c.content.allInstitutional().collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<InstitutionalEntity?>(null) }

    AppScaffold(
        title = "Textos institucionales", onBack = onBack,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { editing = InstitutionalEntity("custom_${System.currentTimeMillis()}", InstitutionalSeed.SECTION_DXN, "", "", 99) },
                icon = { Icon(Icons.Rounded.Add, null) }, text = { Text("Nueva sección") },
            )
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp)) {
            items(items, key = { it.key }) { item ->
                ListItem(
                    overlineContent = { Text(if (item.section == InstitutionalSeed.SECTION_DXN) "CONOCE DXN" else "CONFLUENCIA DE LIDERAZGO") },
                    headlineContent = { Text(item.title) },
                    supportingContent = { Text(item.body, maxLines = 2) },
                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.padding(bottom = 8.dp).clip(RoundedCornerShape(16.dp)).clickable { editing = item },
                )
            }
        }
    }

    editing?.let { item ->
        var title by remember(item.key) { mutableStateOf(item.title) }
        var body by remember(item.key) { mutableStateOf(item.body) }
        var section by remember(item.key) { mutableStateOf(item.section) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Editar texto") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = section == InstitutionalSeed.SECTION_DXN, onClick = { section = InstitutionalSeed.SECTION_DXN }, label = { Text("Conoce DXN") })
                        FilterChip(selected = section == InstitutionalSeed.SECTION_CONFLUENCIA, onClick = { section = InstitutionalSeed.SECTION_CONFLUENCIA }, label = { Text("Confluencia") })
                    }
                    OutlinedTextField(title, { title = it }, label = { Text("Título") }, singleLine = true)
                    OutlinedTextField(body, { body = it }, label = { Text("Contenido") }, minLines = 6, maxLines = 12)
                }
            },
            confirmButton = {
                TextButton(enabled = title.isNotBlank(), onClick = {
                    scope.launch { c.content.saveInstitutional(item.copy(title = title.trim(), body = body.trim(), section = section)) }
                    editing = null
                }) { Text("Guardar") }
            },
            dismissButton = {
                Row {
                    if (item.key.startsWith("custom_")) TextButton(onClick = { scope.launch { c.content.deleteInstitutional(item) }; editing = null }) { Text("Eliminar") }
                    TextButton(onClick = { editing = null }) { Text("Cancelar") }
                }
            },
        )
    }
}
