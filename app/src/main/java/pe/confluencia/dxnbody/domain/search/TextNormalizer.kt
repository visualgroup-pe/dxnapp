package pe.confluencia.dxnbody.domain.search

import java.text.Normalizer

object TextNormalizer {
    private val marks = Regex("\\p{M}+")
    private val nonAlnum = Regex("[^a-z0-9]+")

    /** Minúsculas, sin tildes ni signos: "¿Qué función cumplen los riñones?" → "que funcion cumplen los rinones". */
    fun normalize(text: String): String =
        Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
            .replace(marks, "")
            .replace(nonAlnum, " ")
            .trim()

    fun tokens(text: String): List<String> = normalize(text).split(' ').filter { it.isNotEmpty() }
}
