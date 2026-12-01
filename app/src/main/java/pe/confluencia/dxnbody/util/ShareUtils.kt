package pe.confluencia.dxnbody.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import pe.confluencia.dxnbody.data.local.BodySystemEntity
import pe.confluencia.dxnbody.data.local.OrganEntity
import pe.confluencia.dxnbody.data.local.ProductEntity

/** Utilidades para compartir y contactar por WhatsApp. */
object ShareUtils {
    private const val SIGNATURE = "\n\n— Compartido desde DXN Body · Confluencia de Liderazgo · DXN Pichanaki"
    const val EDU_NOTE = "Información educativa. No reemplaza la consulta con un profesional de salud."

    /** Abre un chat con el asesor configurado. Devuelve false si no hay número configurado. */
    fun contactAdvisor(context: Context, phone: String, message: String): Boolean {
        if (phone.isBlank()) {
            Toast.makeText(context, "El número de WhatsApp aún no ha sido configurado por el administrador.", Toast.LENGTH_LONG).show()
            return false
        }
        val uri = Uri.parse("https://wa.me/$phone?text=${Uri.encode(message)}")
        return openUri(context, uri)
    }

    /** Comparte texto priorizando WhatsApp; si no está instalado, abre el selector del sistema. */
    fun shareViaWhatsApp(context: Context, text: String) {
        val base = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
        for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b")) {
            try {
                context.startActivity(Intent(base).setPackage(pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return
            } catch (_: ActivityNotFoundException) { }
        }
        share(context, text)
    }

    fun share(context: Context, text: String) {
        context.startActivity(
            Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }, "Compartir")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    fun openUri(context: Context, uri: Uri): Boolean = try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); true
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No se encontró una aplicación para abrir el enlace.", Toast.LENGTH_LONG).show(); false
    }

    fun organText(o: OrganEntity) = buildString {
        append("🫀 *${o.name}* — ${o.category}\n\n")
        append(o.summary).append("\n\n")
        append("*¿Cómo cuidarlo?*\n")
        o.careList.forEach { append("• ").append(it).append('\n') }
        append('\n').append(EDU_NOTE).append(SIGNATURE)
    }

    fun systemText(s: BodySystemEntity) = buildString {
        append("🧬 *${s.name}*\n\n").append(s.summary).append("\n\n").append(s.howItWorks).append("\n\n")
        append(EDU_NOTE).append(SIGNATURE)
    }

    fun productText(p: ProductEntity) = buildString {
        append("🌿 *${p.name}* (DXN)\n")
        if (p.category.isNotBlank()) append(p.category).append('\n')
        append('\n')
        if (p.mainIngredients.isNotBlank()) append("*Ingredientes principales:* ").append(p.mainIngredients).append('\n')
        if (p.presentation.isNotBlank()) append("*Presentación:* ").append(p.presentation).append('\n')
        if (p.description.isNotBlank()) append('\n').append(p.description).append('\n')
        if (!p.verified) append("\n(Información pendiente de verificación con la etiqueta oficial.)\n")
        append("\nEste producto no es un medicamento y no sustituye tratamientos médicos.")
        if (p.infoUrl.isNotBlank()) append("\nMás información: ").append(p.infoUrl)
        append(SIGNATURE)
    }
}
