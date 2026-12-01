package pe.confluencia.dxnbody.ui.feature.info

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.confluencia.dxnbody.R
import pe.confluencia.dxnbody.data.local.InstitutionalEntity
import pe.confluencia.dxnbody.data.seed.InstitutionalSeed
import pe.confluencia.dxnbody.ui.appContainer
import pe.confluencia.dxnbody.ui.components.AppScaffold
import pe.confluencia.dxnbody.ui.components.BrandFooter
import pe.confluencia.dxnbody.ui.components.DisclaimerBanner
import pe.confluencia.dxnbody.ui.components.GoldDivider
import pe.confluencia.dxnbody.ui.components.WhatsAppButton
import pe.confluencia.dxnbody.ui.components.heroBrush
import pe.confluencia.dxnbody.ui.theme.ConfluenciaSky
import pe.confluencia.dxnbody.ui.theme.ConfluenciaTeal
import pe.confluencia.dxnbody.ui.theme.DxnRed
import pe.confluencia.dxnbody.ui.theme.Gold
import pe.confluencia.dxnbody.ui.theme.GoldLight
import pe.confluencia.dxnbody.util.ShareUtils

// --------------------------------------------------------------------------- Conoce DXN

@Composable
fun DxnInfoScreen(onBack: () -> Unit, openCatalog: () -> Unit, contact: () -> Unit) {
    val items by appContainer().content.institutional(InstitutionalSeed.SECTION_DXN).collectAsStateWithLifecycle(emptyList())
    AppScaffold(title = "Conoce DXN", onBack = onBack) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(heroBrush()).padding(22.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFF0F3FA)) {
                            Image(painterResource(R.drawable.logo_dxn), "Logotipo DXN", Modifier.size(96.dp), contentScale = ContentScale.Fit)
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text("DXN", color = Color.White, style = MaterialTheme.typography.headlineMedium)
                            Text("One World One Market", color = GoldLight, style = MaterialTheme.typography.titleSmall, fontStyle = FontStyle.Italic)
                            Spacer(Modifier.height(6.dp))
                            Text("Información institucional", color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            items(items.filter { publicText(it.body).isNotBlank() }, key = { it.key }) { ExpandableSection(it, startExpanded = it.sortOrder == 0) }
            item {
                Spacer(Modifier.height(6.dp))
                androidx.compose.material3.OutlinedButton(onClick = openCatalog, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
                    Text("Ver la línea de productos")
                }
                Spacer(Modifier.height(10.dp))
                WhatsAppButton("Quiero conocer el modelo de negocio", onClick = contact)
            }
            item { BrandFooter(Modifier.navigationBarsPadding()) }
        }
    }
}

@Composable
private fun ExpandableSection(item: InstitutionalEntity, startExpanded: Boolean) {
    var expanded by rememberSaveable(item.key) { mutableStateOf(startExpanded) }
    Card(
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(DxnRed))
                Spacer(Modifier.width(10.dp))
                Text(item.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null)
            }
            if (expanded) {
                Spacer(Modifier.height(10.dp))
                Text(publicText(item.body), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** Oculta al público las notas internas del tipo "[Administrador: ...]". */
fun publicText(body: String): String =
    body.replace(Regex("\\[Administrador:[^\\]]*\\]"), "").replace(Regex("\\n{3,}"), "\n\n").trim()

// --------------------------------------------------------------------------- Confluencia

@Composable
fun ConfluenciaScreen(onBack: () -> Unit) {
    val container = appContainer()
    val items by container.content.institutional(InstitutionalSeed.SECTION_CONFLUENCIA).collectAsStateWithLifecycle(emptyList())
    val settings by container.settings.settings.collectAsStateWithLifecycle(null)
    val context = LocalContext.current
    val message = items.firstOrNull { it.key == "conf_message" }
    val leader = items.firstOrNull { it.key == "conf_leader" }

    AppScaffold(title = "Confluencia de Liderazgo", onBack = onBack) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                Image(
                    painterResource(R.drawable.logo_confluencia), "Logotipo de Confluencia de Liderazgo",
                    Modifier.padding(18.dp).fillMaxWidth().aspectRatio(2000f / 676f), contentScale = ContentScale.Fit,
                )
            }
            Spacer(Modifier.height(22.dp))
            Text("CONFLUENCIA DE LIDERAZGO", style = MaterialTheme.typography.titleLarge, color = if (isDark()) ConfluenciaSky else ConfluenciaTeal, textAlign = TextAlign.Center)
            Text("EXPANDIENDO EL PROPÓSITO", style = MaterialTheme.typography.labelLarge, color = Gold, letterSpacing = 2.sp)
            GoldDivider(Modifier.padding(vertical = 16.dp))
            Text(
                (leader?.body ?: "Impulsado por la líder YURIKO RIVAS CUBA.\nDXN PICHANAKI."),
                style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(heroBrush()).padding(22.dp)) {
                Column {
                    Icon(Icons.Rounded.FormatQuote, null, tint = GoldLight, modifier = Modifier.size(36.dp))
                    Text(
                        message?.body ?: InstitutionalSeed.all.first { it.key == "conf_message" }.body, color = Color.White, style = MaterialTheme.typography.titleMedium.copy(lineHeight = 28.sp),
                        fontStyle = FontStyle.Italic,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("— Confluencia de Liderazgo", color = GoldLight, style = MaterialTheme.typography.labelLarge)
                }
            }
            items.filter { it.key !in setOf("conf_message", "conf_leader") && publicText(it.body).isNotBlank() }.forEach { item ->
                Spacer(Modifier.height(16.dp))
                Column(Modifier.fillMaxWidth()) {
                    Text(item.title.uppercase(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text(publicText(item.body), style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(22.dp))
            WhatsAppButton("Contactar por WhatsApp", onClick = {
                ShareUtils.contactAdvisor(context, settings?.whatsappNumber.orEmpty(), "Hola, me gustaría comunicarme con Confluencia de Liderazgo (DXN Pichanaki).")
            })
            BrandFooter(Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun isDark() = MaterialTheme.colorScheme.background.let { (it.red + it.green + it.blue) / 3f < 0.5f }

// --------------------------------------------------------------------------- Contactar

private val QUICK_MESSAGES = listOf(
    "Quiero información de un producto",
    "Quiero conocer el modelo de negocio DXN",
    "Quiero hacer un pedido",
    "Quiero ser parte de Confluencia de Liderazgo",
)

@Composable
fun ContactScreen(onBack: () -> Unit, productName: String?) {
    val settings by appContainer().settings.settings.collectAsStateWithLifecycle(null)
    val context = LocalContext.current
    var selected by rememberSaveable { mutableStateOf(if (productName != null) -1 else 0) }
    var custom by rememberSaveable { mutableStateOf(productName?.let { "Quiero conocer el producto $it" } ?: "") }
    val configured = !settings?.whatsappNumber.isNullOrBlank()

    AppScaffold(title = "Contactar a un asesor", onBack = onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(heroBrush()).padding(22.dp)) {
                Column {
                    Text("ASESORÍA PERSONALIZADA", color = GoldLight, style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(settings?.advisorName ?: "Confluencia de Liderazgo", color = Color.White, style = MaterialTheme.typography.headlineSmall)
                    Text("DXN Pichanaki · Atención por WhatsApp", color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("¿EN QUÉ PODEMOS AYUDARTE?", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            QUICK_MESSAGES.forEachIndexed { i, m ->
                FilterChip(selected = selected == i, onClick = { selected = i }, label = { Text(m) }, modifier = Modifier.fillMaxWidth())
            }
            OutlinedTextField(
                value = custom, onValueChange = { custom = it; selected = -1 },
                label = { Text("Escribe tu mensaje (opcional)") },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp), minLines = 2, shape = RoundedCornerShape(16.dp),
            )
            Spacer(Modifier.height(12.dp))
            DisclaimerBanner(
                "Por tu privacidad, no compartas diagnósticos, resultados médicos ni otra información de salud sensible por este medio. Nuestros asesores no brindan consejo médico.",
                icon = Icons.Rounded.Lock,
            )
            Spacer(Modifier.height(16.dp))
            WhatsAppButton("Escribir por WhatsApp", onClick = {
                val text = if (selected >= 0) QUICK_MESSAGES[selected] else custom.ifBlank { QUICK_MESSAGES[0] }
                ShareUtils.contactAdvisor(context, settings?.whatsappNumber.orEmpty(), "Hola, $text. (Mensaje enviado desde la app DXN Body)")
            })
            if (!configured) Text(
                "El administrador aún no ha configurado el número de WhatsApp (Ajustes › Panel administrativo).",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp),
            )
            BrandFooter(Modifier.navigationBarsPadding())
        }
    }
}
