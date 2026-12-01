package pe.confluencia.dxnbody.ui.feature.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pe.confluencia.dxnbody.data.repo.ContentRepository
import pe.confluencia.dxnbody.data.repo.ProductRepository
import pe.confluencia.dxnbody.domain.search.AnswerKind
import pe.confluencia.dxnbody.domain.search.SearchAnswer
import pe.confluencia.dxnbody.domain.search.SmartSearchEngine
import pe.confluencia.dxnbody.ui.appViewModel
import pe.confluencia.dxnbody.ui.components.AppScaffold
import pe.confluencia.dxnbody.ui.components.BulletList
import pe.confluencia.dxnbody.ui.components.DisclaimerBanner
import pe.confluencia.dxnbody.ui.components.InfoCard
import pe.confluencia.dxnbody.ui.components.MedicalNoticeCard
import pe.confluencia.dxnbody.ui.components.ProductRow
import pe.confluencia.dxnbody.ui.components.SectionTitle

class SearchViewModel(content: ContentRepository, products: ProductRepository, handle: SavedStateHandle) : ViewModel() {
    val initialQuery: String? = handle.get<String>("q")
    val query = MutableStateFlow(initialQuery.orEmpty())
    val answer = MutableStateFlow<SearchAnswer?>(null)

    private val engine = combine(content.organs(), content.systems(), products.activeProducts()) { o, s, p ->
        SmartSearchEngine(o, s, p)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun ask(q: String = query.value) {
        if (q.isBlank()) return
        query.value = q
        viewModelScope.launch {
            val e = engine.value ?: engine.first { it != null }!!
            answer.value = e.answer(q)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    onBack: () -> Unit,
    openOrgan: (String) -> Unit,
    openSystem: (String) -> Unit,
    openProduct: (Long) -> Unit,
) {
    val vm = appViewModel { c, h -> SearchViewModel(c.content, c.products, h) }
    val query by vm.query.collectAsStateWithLifecycle()
    val answer by vm.answer.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    LaunchedEffect(Unit) { if (!vm.initialQuery.isNullOrBlank() && vm.answer.value == null) vm.ask() }

    AppScaffold(title = "Buscador inteligente", onBack = onBack) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).imePadding(),
            contentPadding = PaddingValues(16.dp),
        ) {
            item {
                OutlinedTextField(
                    value = query, onValueChange = { vm.query.value = it },
                    placeholder = { Text("Escribe tu pregunta…") },
                    leadingIcon = { Icon(Icons.Rounded.AutoAwesome, null, tint = MaterialTheme.colorScheme.tertiary) },
                    trailingIcon = {
                        if (query.isNotEmpty()) IconButton(onClick = { vm.query.value = ""; vm.answer.value = null }) { Icon(Icons.Rounded.Close, "Borrar") }
                        else IconButton(onClick = { vm.ask() }) { Icon(Icons.AutoMirrored.Rounded.Send, "Preguntar") }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focus.clearFocus(); vm.ask() }),
                    singleLine = true, shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().testTag("search_field"),
                )
                Spacer(Modifier.height(12.dp))
            }
            val a = answer
            if (a == null) {
                item {
                    Text("PREGUNTAS FRECUENTES", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmartSearchEngine.SUGGESTIONS.forEach { s -> SuggestionChip(onClick = { focus.clearFocus(); vm.ask(s) }, label = { Text(s) }) }
                    }
                    Spacer(Modifier.height(16.dp))
                    DisclaimerBanner("Las respuestas son educativas y se basan en la información verificada almacenada en la aplicación. Si tu consulta trata sobre síntomas o enfermedades, te orientaremos a un profesional de salud.")
                }
            } else {
                item { AnswerCard(a) }
                if (a.organs.isNotEmpty()) item {
                    SectionTitle("Órganos", icon = Icons.Rounded.MonitorHeart)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        a.organs.forEach { o -> AssistChip(onClick = { openOrgan(o.id) }, label = { Text(o.name) }) }
                    }
                }
                if (a.systems.isNotEmpty()) item {
                    SectionTitle("Sistemas", icon = Icons.Rounded.Hub)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        a.systems.forEach { s -> AssistChip(onClick = { openSystem(s.id) }, label = { Text(s.name) }) }
                    }
                }
                if (a.products.isNotEmpty() && a.kind != AnswerKind.MEDICAL_REFERRAL) {
                    item { SectionTitle("Productos DXN", icon = Icons.Rounded.Spa, color = MaterialTheme.colorScheme.secondary) }
                    items(a.products, key = { it.id }) { p -> ProductRow(p, onClick = { openProduct(p.id) }, modifier = Modifier.padding(bottom = 8.dp)) }
                }
                if (a.kind == AnswerKind.NO_RESULT) item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                        SmartSearchEngine.SUGGESTIONS.forEach { s -> SuggestionChip(onClick = { vm.ask(s) }, label = { Text(s) }) }
                    }
                }
                item { Spacer(Modifier.navigationBarsPadding().height(24.dp)) }
            }
        }
    }
}

@Composable
private fun AnswerCard(a: SearchAnswer) {
    Column(Modifier.testTag("search_answer")) {
        if (a.medicalNotice) {
            MedicalNoticeCard(text = a.paragraphs.joinToString("\n\n"))
            a.note?.let { Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 10.dp)) }
            return
        }
        InfoCard {
            Text(a.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            a.paragraphs.forEach { p ->
                Spacer(Modifier.height(8.dp)); Text(p, style = MaterialTheme.typography.bodyMedium)
            }
            if (a.bullets.isNotEmpty() && a.kind != AnswerKind.NO_RESULT) {
                Spacer(Modifier.height(12.dp)); BulletList(a.bullets)
            }
            a.note?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
