package pe.confluencia.dxnbody

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.confluencia.dxnbody.data.prefs.AppSettings
import pe.confluencia.dxnbody.ui.navigation.AppNavHost
import pe.confluencia.dxnbody.ui.theme.DxnBodyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val app = application as DxnBodyApp
        installSplashScreen().setKeepOnScreenCondition { !app.ready.value }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by app.container.settings.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
            DxnBodyTheme(mode = settings.themeMode) {
                AppNavHost(settings = settings)
            }
        }
    }
}
