package pe.confluencia.dxnbody.ui.feature.welcome

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.confluencia.dxnbody.body.BodyCanvas
import pe.confluencia.dxnbody.body.BodyLayer
import pe.confluencia.dxnbody.body.BodyScene
import pe.confluencia.dxnbody.body.BodySex
import pe.confluencia.dxnbody.body.rememberBodyViewerState
import pe.confluencia.dxnbody.ui.components.BrandLogos
import pe.confluencia.dxnbody.ui.components.GoldDivider
import pe.confluencia.dxnbody.ui.components.heroBrush
import pe.confluencia.dxnbody.ui.theme.DxnBlueDeep
import pe.confluencia.dxnbody.ui.theme.GoldLight

@Composable
fun WelcomeScreen(disclaimerAccepted: Boolean, onAccept: () -> Unit, onStart: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    var accepted by rememberSaveable { mutableStateOf(disclaimerAccepted) }
    LaunchedEffect(Unit) { visible = true }
    val viewer = rememberBodyViewerState()

    Box(Modifier.fillMaxSize().background(heroBrush())) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnimatedVisibility(visible, enter = fadeIn(tween(700)) + slideInVertically(tween(700)) { -it / 3 }) {
                BrandLogos(Modifier.padding(top = 12.dp), height = 60.dp)
            }
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                BodyCanvas(
                    state = viewer,
                    scene = BodyScene(BodyLayer.ORGANS, BodySex.FEMALE),
                    onTap = {},
                    modifier = Modifier.fillMaxSize(),
                    interactive = false,
                )
            }
            AnimatedVisibility(visible, enter = fadeIn(tween(900, 300))) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("DXN BODY", color = Color.White, style = MaterialTheme.typography.displaySmall, letterSpacing = 4.sp)
                    Text(
                        "EXPLORA TU CUERPO, DESCUBRE EL BIENESTAR",
                        color = GoldLight, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    GoldDivider(Modifier.padding(vertical = 14.dp))
                    Text(
                        "«Conoce tu cuerpo, descubre el bienestar»",
                        color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "CONFLUENCIA DE LIDERAZGO\nImpulsado por Yuriko Rivas Cuba · DXN Pichanaki",
                        color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center, lineHeight = 18.sp,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            if (!disclaimerAccepted) {
                Surface(
                    shape = RoundedCornerShape(18.dp), color = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Uso responsable", color = GoldLight, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "DXN Body es una aplicación educativa e informativa. No diagnostica enfermedades ni reemplaza la consulta con un profesional de salud. Los productos DXN no son medicamentos, no curan ni previenen enfermedades y no sustituyen tratamientos médicos. Sigue siempre las indicaciones de la etiqueta oficial y, ante cualquier síntoma, consulta a un profesional.",
                            color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 6.dp).fillMaxWidth()
                                .toggleable(value = accepted, role = Role.Checkbox, onValueChange = { accepted = it }),
                        ) {
                            Checkbox(
                                checked = accepted, onCheckedChange = null,
                                colors = CheckboxDefaults.colors(checkedColor = GoldLight, uncheckedColor = Color.White, checkmarkColor = DxnBlueDeep),
                            )
                            Text("He leído y entiendo este aviso", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { if (!disclaimerAccepted) onAccept(); onStart() },
                enabled = accepted || disclaimerAccepted,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldLight, contentColor = DxnBlueDeep,
                    disabledContainerColor = Color.White.copy(alpha = 0.14f), disabledContentColor = Color.White.copy(alpha = 0.55f),
                ),
            ) {
                Text("COMENZAR", style = MaterialTheme.typography.labelLarge, letterSpacing = 2.sp)
                Spacer(Modifier.padding(4.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
