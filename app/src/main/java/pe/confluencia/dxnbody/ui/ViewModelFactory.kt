package pe.confluencia.dxnbody.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import pe.confluencia.dxnbody.AppContainer
import pe.confluencia.dxnbody.DxnBodyApp

@Composable
fun appContainer(): AppContainer = (LocalContext.current.applicationContext as DxnBodyApp).container

/** Crea un ViewModel con acceso al contenedor de dependencias y al SavedStateHandle (argumentos de navegación). */
@Composable
inline fun <reified VM : ViewModel> appViewModel(
    key: String? = null,
    crossinline create: (AppContainer, SavedStateHandle) -> VM,
): VM {
    val container = appContainer()
    return viewModel(key = key, factory = viewModelFactory { initializer { create(container, createSavedStateHandle()) } })
}
