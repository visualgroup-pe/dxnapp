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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pe.confluencia.dxnbody.AppContainer
import pe.confluencia.dxnbody.data.local.BodySystemEntity
import pe.confluencia.dxnbody.data.local.InstitutionalEntity
import pe.confluencia.dxnbody.data.local.OrganEntity
import pe.confluencia.dxnbody.data.local.ProductEntity
import pe.confluencia.dxnbody.data.local.ProductLinkEntity
import pe.confluencia.dxnbody.data.remote.CatalogSyncWorker
import pe.confluencia.dxnbody.data.repo.LinkType
import pe.confluencia.dxnbody.data.seed.InstitutionalSeed
import pe.confluencia.dxnbody.ui.appContainer
import pe.confluencia.dxnbody.ui.appViewModel
import pe.confluencia.dxnbody.ui.components.AppScaffold
import pe.confluencia.dxnbody.ui.components.DisclaimerBanner
import pe.confluencia.dxnbody.ui.components.InfoCard
import pe.confluencia.dxnbody.ui.components.PrimaryButton
import pe.confluencia.dxnbody.ui.components.ProductImage
import pe.confluencia.dxnbody.ui.components.SectionTitle
import pe.confluencia.dxnbody.ui.components.VerificationBadge
import java.text.DateFormat
import java.util.Date

/** Sesión de administración en memoria (se cierra al cerrar la app). */
object AdminSession { var unlocked by mutableStateOf(false) }

// --------------------------------------------------------------------------- acceso + inicio

@Composable
fun AdminScreen(onBack: () -> Unit, openProducts: () -> Unit, openTexts: () -> Unit) {
    if (!AdminSession.unlocked) AdminGate(onBack) else AdminHome(onBack, openProducts, openTexts)
}

@Composable
private fun AdminGate(onBack: () -> Unit) {
    val c = appContainer()
    val settings by c.settings.settings.collectAsStateWithLifecycle(null)
    val scope = rememberCoroutineScope()
    var pin by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val creating = settings?.adminPinSet == false

    AppScaffold(title = "Panel administrativo", onBack = onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Lock, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(12.dp))
            Text(if (creating) "Crea un PIN de administrador" else "Ingresa el PIN de administrador", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                if (creating) "Usa entre 4 y 8 dígitos. Lo necesitarás para editar productos, textos y el número de WhatsApp."
                else "Acceso exclusivo para el administrador de Confluencia de Liderazgo.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(20.dp))
            PinField(pin, { pin = it.filter(Char::isDigit).take(8) }, "PIN")
            if (creating) { Spacer(Modifier.height(10.dp)); PinField(confirm, { confirm = it.filter(Char::isDigit).take(8) }, "Confirmar PIN") }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
            Spacer(Modifier.height(20.dp))
            PrimaryButton(if (creating) "Crear PIN y entrar" else "Entrar", icon = Icons.Rounded.LockOpen, onClick = {
                scope.launch {
                    error = when {
                        pin.length < 4 -> "El PIN debe tener al menos 4 dígitos"
                        creating && pin != confirm -> "Los PIN no coinciden"
                        creating -> { c.settings.setAdminPin(pin); AdminSession.unlocked = true; null }
                        c.settings.verifyAdminPin(pin) -> { AdminSession.unlocked = true; null }
                        else -> "PIN incorrecto"
                    }
                }
            })
        }
    }
}

@Composable
private fun PinField(value: String, onChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun AdminHome(onBack: () -> Unit, openProducts: () -> Unit, openTexts: () -> Unit) {
    val c = appContainer()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by c.settings.settings.collectAsStateWithLifecycle(null)
    val products by c.products.allProducts().collectAsStateWithLifecycle(emptyList())
    val s = settings ?: return
    var phone by rememberSaveable(s.whatsappNumber) { mutableStateOf(s.whatsappNumber) }
    var advisor by rememberSaveable(s.advisorName) { mutableStateOf(s.advisorName) }
    var url by rememberSaveable(s.catalogUrl) { mutableStateOf(s.catalogUrl) }
    var busy by remember { mutableStateOf(false) }
    var newPin by rememberSaveable { mutableStateOf("") }
    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_LONG).show()

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val json = c.catalogSync.toJson(c.catalogSync.export())
                withContext(Dispatchers.IO) { context.contentResolver.openOutputStream(uri)!!.use { it.write(json.toByteArray()) } }
            }.onSuccess { toast("Catálogo exportado") }.onFailure { toast("Error al exportar: ${it.message}") }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val json = withContext(Dispatchers.IO) { context.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() } }
                c.catalogSync.apply(c.catalogSync.parse(json))
            }.onSuccess { toast("Importado: ${it.message}") }.onFailure { toast("Error al importar: ${it.message}") }
        }
    }

    AppScaffold(
        title = "Panel administrativo", onBack = onBack,
        actions = { IconButton(onClick = { AdminSession.unlocked = false }) { Icon(Icons.Rounded.Lock, "Cerrar sesión") } },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp)) {
            AdminNav("Productos DXN", "${products.size} productos · ${products.count { it.verified }} verificados", Icons.Rounded.Inventory2, openProducts)
            AdminNav("Textos institucionales", "Conoce DXN y Confluencia de Liderazgo", Icons.Rounded.Article, openTexts)

            SectionTitle("Contacto por WhatsApp")
            InfoCard {
                OutlinedTextField(
                    phone, { phone = it }, label = { Text("Número de WhatsApp") },
                    supportingText = { Text("Ej.: 987654321 (se agrega 51 automáticamente) o 51987654321") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(advisor, { advisor = it }, label = { Text("Nombre del asesor u organización") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = { scope.launch { c.settings.setWhatsapp(phone, advisor); toast("WhatsApp guardado") } }) {
                    Icon(Icons.Rounded.Save, null); Spacer(Modifier.width(6.dp)); Text("Guardar contacto")
                }
            }

            SectionTitle("Catálogo remoto (actualización sin reinstalar)")
            InfoCard {
                OutlinedTextField(
                    url, { url = it }, label = { Text("URL https del catálogo JSON") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    supportingText = { Text("Se sincroniza automáticamente cada 12 h cuando hay internet.") },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                    OutlinedButton(onClick = {
                        scope.launch {
                            c.settings.setCatalogUrl(url)
                            if (url.isNotBlank()) CatalogSyncWorker.schedule(context)
                            toast("URL guardada")
                        }
                    }) { Text("Guardar") }
                    OutlinedButton(enabled = !busy && url.startsWith("https://"), onClick = {
                        scope.launch {
                            busy = true
                            c.settings.setCatalogUrl(url)
                            runCatching { c.catalogSync.syncFromRemote() }
                                .onSuccess { toast("Sincronizado: ${it.message}") }
                                .onFailure { toast("No se pudo sincronizar: ${it.message}") }
                            busy = false
                        }
                    }) { Icon(Icons.Rounded.Sync, null); Spacer(Modifier.width(6.dp)); Text(if (busy) "Sincronizando…" else "Sincronizar ahora") }
                }
                if (s.lastSyncAt > 0) Text(
                    "Última sincronización: ${DateFormat.getDateTimeInstance().format(Date(s.lastSyncAt))}\n${s.lastSyncMessage}",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp),
                )
            }

            SectionTitle("Importar / exportar catálogo")
            InfoCard {
                Text("Exporta el catálogo y sus relaciones en JSON para respaldarlo, editarlo o publicarlo como catálogo remoto.", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 10.dp)) {
                    OutlinedButton(onClick = { exportLauncher.launch("catalogo-dxn-body.json") }) {
                        Icon(Icons.Rounded.FileDownload, null); Spacer(Modifier.width(6.dp)); Text("Exportar")
                    }
                    OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }) {
                        Icon(Icons.Rounded.FileUpload, null); Spacer(Modifier.width(6.dp)); Text("Importar")
                    }
                }
            }

            SectionTitle("Seguridad")
            InfoCard {
                PinField(newPin, { newPin = it.filter(Char::isDigit).take(8) }, "Nuevo PIN")
                Spacer(Modifier.height(8.dp))
                OutlinedButton(enabled = newPin.length >= 4, onClick = { scope.launch { c.settings.setAdminPin(newPin); newPin = ""; toast("PIN actualizado") } }) {
                    Icon(Icons.Rounded.Password, null); Spacer(Modifier.width(6.dp)); Text("Cambiar PIN")
                }
            }
            Spacer(Modifier.height(12.dp))
            DisclaimerBanner("Recuerda: registra solo información verificada en la etiqueta y documentación oficial de DXN. No incluyas afirmaciones de curación, prevención o tratamiento de enfermedades.")
            Spacer(Modifier.navigationBarsPadding().height(24.dp))
        }
    }
}

@Composable
private fun AdminNav(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title, style = MaterialTheme.typography.titleMedium) },
        supportingContent = { Text(subtitle) },
        leadingContent = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) },
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    )
}
