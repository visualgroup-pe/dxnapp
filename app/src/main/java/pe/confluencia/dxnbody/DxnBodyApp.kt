package pe.confluencia.dxnbody

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import pe.confluencia.dxnbody.data.remote.CatalogSyncWorker

class DxnBodyApp : Application() {
    lateinit var container: AppContainer
        private set

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _ready = MutableStateFlow(false)
    /** true cuando la base de datos local está lista (contenido sembrado). */
    val ready: StateFlow<Boolean> = _ready

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.seedManager.ensureSeeded()
            _ready.value = true
            if (container.settings.current().catalogUrl.isNotBlank()) CatalogSyncWorker.schedule(this@DxnBodyApp)
        }
    }
}
