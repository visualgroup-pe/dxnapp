package pe.confluencia.dxnbody.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import pe.confluencia.dxnbody.R
import pe.confluencia.dxnbody.data.local.ProductEntity
import pe.confluencia.dxnbody.ui.theme.DxnBlue
import pe.confluencia.dxnbody.ui.theme.DxnBlueDeep
import pe.confluencia.dxnbody.ui.theme.DxnGreen
import pe.confluencia.dxnbody.ui.theme.Gold
import pe.confluencia.dxnbody.ui.theme.GoldLight
import pe.confluencia.dxnbody.ui.theme.StageBottom
import pe.confluencia.dxnbody.ui.theme.StageTop
import pe.confluencia.dxnbody.ui.theme.WhatsAppGreen

private const val CONFLUENCIA_RATIO = 2000f / 676f

/** Ambos logotipos, sin deformar sus proporciones originales. */
@Composable
fun BrandLogos(modifier: Modifier = Modifier, height: Dp = 56.dp) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFFF0F3FA), shadowElevation = 2.dp) {
            Image(
                painterResource(R.drawable.logo_dxn), stringResource(R.string.cd_logo_dxn),
                Modifier.size(height), contentScale = ContentScale.Fit,
            )
        }
        Box(
            Modifier.padding(horizontal = 12.dp).width(1.5.dp).height(height * 0.7f)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Gold, Color.Transparent))),
        )
        Surface(shape = RoundedCornerShape(14.dp), color = Color.White, shadowElevation = 2.dp) {
            Image(
                painterResource(R.drawable.logo_confluencia), stringResource(R.string.cd_logo_confluencia),
                Modifier.padding(horizontal = 8.dp, vertical = 4.dp).height(height - 8.dp).aspectRatio(CONFLUENCIA_RATIO),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

/** Pie de página institucional. */
@Composable
fun BrandFooter(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GoldDivider(Modifier.padding(bottom = 18.dp))
        BrandLogos(height = 40.dp)
        Spacer(Modifier.height(12.dp))
        Text("CONFLUENCIA DE LIDERAZGO", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(
            "Impulsado por Yuriko Rivas Cuba · DXN Pichanaki",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
        )
        Text(
            "«${stringResource(R.string.tagline)}»",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary,
            fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp),
        )
        Text(
            "Aplicación educativa. No diagnostica ni reemplaza la atención de un profesional de salud. Los productos DXN no son medicamentos.",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.2.sp, fontWeight = FontWeight.Normal),
            color = MaterialTheme.colorScheme.outline, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp),
        )
    }
}

@Composable
fun GoldDivider(modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxWidth(0.6f).height(1.5.dp)
            .background(Brush.horizontalGradient(listOf(Color.Transparent, Gold, GoldLight, Gold, Color.Transparent))),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    title: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = TopAppBarDefaults.pinnedScrollBehavior(),
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = if (scrollBehavior != null) modifier.nestedScroll(scrollBehavior.nestedScrollConnection) else modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    if (onBack != null) IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = actions,
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            )
        },
        floatingActionButton = floatingActionButton,
        containerColor = MaterialTheme.colorScheme.background,
        content = content,
    )
}

/** Fondo oscuro tipo escenario para la anatomía. */
fun stageBrush() = Brush.verticalGradient(listOf(StageTop, StageBottom))

fun heroBrush() = Brush.linearGradient(listOf(DxnBlue, DxnBlueDeep, Color(0xFF0A0830)))

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null, color: Color = MaterialTheme.colorScheme.primary) {
    Row(modifier.padding(top = 20.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Box(Modifier.size(30.dp).clip(CircleShape).background(color.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
        }
        Text(text.uppercase(), style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp), color = color)
    }
}

@Composable
fun InfoCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) { Column(Modifier.padding(18.dp), content = content) }
}

@Composable
fun BulletList(items: List<String>, modifier: Modifier = Modifier, accent: Color = MaterialTheme.colorScheme.secondary) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEach { item ->
            Row {
                Icon(Icons.Rounded.CheckCircle, null, tint = accent, modifier = Modifier.padding(top = 2.dp).size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(item, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
fun DisclaimerBanner(text: String, modifier: Modifier = Modifier, icon: ImageVector = Icons.Rounded.HealthAndSafety) {
    Surface(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
        }
    }
}

@Composable
fun MedicalNoticeCard(modifier: Modifier = Modifier, text: String) {
    Surface(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
    ) {
        Row(Modifier.padding(16.dp)) {
            Icon(Icons.Rounded.WarningAmber, null, tint = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.width(12.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
    }
}

@Composable
fun VerificationBadge(verified: Boolean, modifier: Modifier = Modifier) {
    val (bg, fg, label) = if (verified) Triple(DxnGreen.copy(alpha = 0.14f), DxnGreen, "Verificado con etiqueta oficial")
    else Triple(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer, "Pendiente de verificación oficial")
    Surface(modifier, shape = RoundedCornerShape(50), color = bg) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(if (verified) Icons.Rounded.CheckCircle else Icons.Rounded.Info, null, tint = fg, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.3.sp), color = fg)
        }
    }
}

/** Fotografía del producto o un marcador elegante si aún no se ha cargado la foto oficial. */
@Composable
fun ProductImage(product: ProductEntity, modifier: Modifier = Modifier, rounded: Dp = 16.dp) {
    val shape = RoundedCornerShape(rounded)
    Box(
        modifier.clip(shape).then(
            if (product.imageUri.isNotBlank()) Modifier.background(Brush.radialGradient(listOf(Color.White, Color(0xFFE9ECF6))))
            else Modifier,
        ),
    ) {
        if (product.imageUri.isNotBlank()) {
            SubcomposeAsyncImage(
                model = product.imageUri, contentDescription = "Fotografía de ${product.name}",
                contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize(),
                loading = { ProductPlaceholder(product.name) }, error = { ProductPlaceholder(product.name) },
            )
        } else ProductPlaceholder(product.name)
    }
}

@Composable
private fun ProductPlaceholder(name: String) {
    Box(
        Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF2B2180), DxnBlueDeep))),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Spa, null, tint = GoldLight, modifier = Modifier.size(28.dp))
            Text(
                name.split(" ", "(").filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1).uppercase() },
                color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp,
            )
        }
    }
}

@Composable
fun ProductRow(product: ProductEntity, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ProductImage(product, Modifier.size(64.dp), rounded = 14.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (product.category.isNotBlank()) Text(product.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (product.mainIngredients.isNotBlank()) Text(
                    product.mainIngredients, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun WhatsAppButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
    ) {
        Icon(Icons.Rounded.Chat, null)
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null, enabled: Boolean = true) {
    Button(
        onClick = onClick, enabled = enabled,
        modifier = modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(16.dp),
    ) {
        if (icon != null) { Icon(icon, null); Spacer(Modifier.width(10.dp)) }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun EmptyState(icon: ImageVector, title: String, message: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Column(modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(72.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp)) }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (action != null) { Spacer(Modifier.height(16.dp)); action() }
    }
}

/** Pequeña etiqueta tipo "chip" de texto. */
@Composable
fun Tag(text: String, color: Color = MaterialTheme.colorScheme.primary, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.4.sp), color = color,
    )
}
