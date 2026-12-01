package pe.confluencia.dxnbody.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import pe.confluencia.dxnbody.body.BodySex
import pe.confluencia.dxnbody.ui.theme.ThemeMode
import java.security.MessageDigest
import java.security.SecureRandom

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val disclaimerAccepted: Boolean = false,
    val whatsappNumber: String = "",
    val advisorName: String = "Confluencia de Liderazgo",
    val catalogUrl: String = "",
    val lastSyncAt: Long = 0L,
    val lastSyncMessage: String = "",
    val bodySex: BodySex = BodySex.FEMALE,
    val adminPinSet: Boolean = false,
)

class SettingsRepository(private val context: Context) {
    private object K {
        val theme = stringPreferencesKey("theme")
        val disclaimer = booleanPreferencesKey("disclaimer_accepted")
        val whatsapp = stringPreferencesKey("whatsapp_number")
        val advisor = stringPreferencesKey("advisor_name")
        val catalogUrl = stringPreferencesKey("catalog_url")
        val lastSync = longPreferencesKey("last_sync")
        val lastSyncMsg = stringPreferencesKey("last_sync_msg")
        val sex = stringPreferencesKey("body_sex")
        val pinHash = stringPreferencesKey("admin_pin_hash")
        val pinSalt = stringPreferencesKey("admin_pin_salt")
        val contentVersion = intPreferencesKey("content_version")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            themeMode = p[K.theme]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            disclaimerAccepted = p[K.disclaimer] ?: false,
            whatsappNumber = p[K.whatsapp] ?: "",
            advisorName = p[K.advisor] ?: "Confluencia de Liderazgo",
            catalogUrl = p[K.catalogUrl] ?: "",
            lastSyncAt = p[K.lastSync] ?: 0L,
            lastSyncMessage = p[K.lastSyncMsg] ?: "",
            bodySex = p[K.sex]?.let { runCatching { BodySex.valueOf(it) }.getOrNull() } ?: BodySex.FEMALE,
            adminPinSet = p[K.pinHash] != null,
        )
    }

    suspend fun current(): AppSettings = settings.first()

    suspend fun setThemeMode(mode: ThemeMode) = context.dataStore.edit { it[K.theme] = mode.name }
    suspend fun acceptDisclaimer() = context.dataStore.edit { it[K.disclaimer] = true }
    suspend fun setBodySex(sex: BodySex) = context.dataStore.edit { it[K.sex] = sex.name }

    suspend fun setWhatsapp(number: String, advisorName: String) = context.dataStore.edit {
        it[K.whatsapp] = normalizePhone(number)
        it[K.advisor] = advisorName.trim().ifEmpty { "Confluencia de Liderazgo" }
    }

    suspend fun setCatalogUrl(url: String) = context.dataStore.edit { it[K.catalogUrl] = url.trim() }

    suspend fun setSyncResult(at: Long, message: String) = context.dataStore.edit {
        it[K.lastSync] = at; it[K.lastSyncMsg] = message
    }

    suspend fun contentVersion(): Int = context.dataStore.data.first()[K.contentVersion] ?: 0
    suspend fun setContentVersion(v: Int) = context.dataStore.edit { it[K.contentVersion] = v }

    // ----------------------------------------------------------------- PIN de administración
    suspend fun setAdminPin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) }
        context.dataStore.edit { it[K.pinSalt] = salt; it[K.pinHash] = hash(pin, salt) }
    }

    suspend fun verifyAdminPin(pin: String): Boolean {
        val p = context.dataStore.data.first()
        val salt = p[K.pinSalt] ?: return false
        return p[K.pinHash] == hash(pin, salt)
    }

    private fun hash(pin: String, salt: String): String =
        MessageDigest.getInstance("SHA-256").digest("$salt:$pin".toByteArray()).joinToString("") { "%02x".format(it) }

    companion object {
        /** Deja solo dígitos; si es un celular peruano de 9 dígitos, antepone el código 51. */
        fun normalizePhone(raw: String): String {
            val digits = raw.filter { it.isDigit() }
            return if (digits.length == 9 && digits.startsWith("9")) "51$digits" else digits
        }
    }
}
