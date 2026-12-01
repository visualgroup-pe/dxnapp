package pe.confluencia.dxnbody.domain.search

import pe.confluencia.dxnbody.data.local.BodySystemEntity
import pe.confluencia.dxnbody.data.local.OrganEntity
import pe.confluencia.dxnbody.data.local.ProductEntity

enum class AnswerKind { MEDICAL_REFERRAL, ORGAN, SYSTEM, PRODUCTS, ASK_PRODUCT, NO_RESULT }

enum class Intent { FUNCTION, CARE, PRODUCTS, INGREDIENTS, USAGE }

data class SearchAnswer(
    val query: String,
    val kind: AnswerKind,
    val title: String,
    val paragraphs: List<String> = emptyList(),
    val bullets: List<String> = emptyList(),
    val medicalNotice: Boolean = false,
    val organs: List<OrganEntity> = emptyList(),
    val systems: List<BodySystemEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList(),
    val note: String? = null,
)

/**
 * Buscador educativo local (funciona sin conexión).
 *
 * Responde SOLO con la información almacenada en la app (fichas de órganos y sistemas y
 * catálogo administrado). Si detecta síntomas, enfermedades o tratamientos, deriva a un
 * profesional de salud y no muestra productos.
 */
class SmartSearchEngine(
    private val organs: List<OrganEntity>,
    private val systems: List<BodySystemEntity>,
    products: List<ProductEntity>,
) {
    private val products = products.filter { it.active }

    fun answer(rawQuery: String): SearchAnswer {
        val query = rawQuery.trim()
        val norm = TextNormalizer.normalize(query)
        val tokens = norm.split(' ').filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return noResult(query)

        val medical = isMedical(tokens, norm)
        val intents = detectIntents(tokens, norm)
        val organHits = rank(organs, norm, tokens) { it.name to it.keywords }
        val systemHits = rank(systems, norm, tokens) { it.name to it.keywords }
        val productHits = matchProducts(tokens)
        val mentionsSystem = "sistema" in tokens || "sistemas" in tokens

        if (medical) {
            return SearchAnswer(
                query = query,
                kind = AnswerKind.MEDICAL_REFERRAL,
                title = "Consulta con un profesional de salud",
                paragraphs = listOf(
                    "Tu pregunta menciona síntomas, enfermedades, tratamientos o medicamentos. DXN Body es una herramienta educativa: no diagnostica, no indica tratamientos y no recomienda productos para tratar enfermedades.",
                    "Te recomendamos acudir a un médico o a un establecimiento de salud. No suspendas ni modifiques medicamentos sin indicación médica. Ante una emergencia, acude al servicio de emergencia más cercano.",
                ),
                medicalNotice = true,
                organs = organHits.take(2),
                systems = systemHits.take(1),
                note = if (organHits.isNotEmpty()) "Puedes revisar información educativa general sobre el órgano mencionado." else null,
            )
        }

        val productIntent = Intent.PRODUCTS in intents || Intent.INGREDIENTS in intents || Intent.USAGE in intents

        // 1) Preguntas sobre productos
        if (productIntent || (productHits.isNotEmpty() && organHits.isEmpty() && systemHits.isEmpty())) {
            if (productHits.isNotEmpty()) return productAnswer(query, intents, productHits, tokens)
            if (Intent.INGREDIENTS in intents || Intent.USAGE in intents || "este" in tokens || "producto" in tokens && organHits.isEmpty() && systemHits.isEmpty()) {
                if (organHits.isEmpty() && systemHits.isEmpty()) {
                    return SearchAnswer(
                        query, AnswerKind.ASK_PRODUCT, "¿Sobre qué producto quieres saber?",
                        paragraphs = listOf("Elige un producto del catálogo para ver sus ingredientes, presentación y modo de consumo según la etiqueta oficial."),
                        products = products,
                    )
                }
            }
            if (Intent.PRODUCTS in intents && organHits.isEmpty() && systemHits.isEmpty()) {
                val term = searchTerms(tokens).joinToString(" ")
                return SearchAnswer(
                    query, AnswerKind.PRODUCTS,
                    if (term.isBlank()) "Catálogo DXN" else "No encontramos productos con «$term»",
                    paragraphs = listOf("Estos son los productos disponibles en el catálogo. Revisa cada ficha para conocer sus ingredientes según la etiqueta oficial."),
                    products = products,
                    note = DISCLAIMER_PRODUCTS,
                )
            }
        }

        // 2) Sistemas (si la pregunta dice "sistema" se prioriza)
        val system = systemHits.firstOrNull()
        val organ = organHits.firstOrNull()
        if (system != null && (mentionsSystem || organ == null)) return systemAnswer(query, system, intents)
        if (organ != null) return organAnswer(query, organ, intents)
        if (productHits.isNotEmpty()) return productAnswer(query, intents, productHits, tokens)
        return noResult(query)
    }

    // ------------------------------------------------------------------ respuestas

    private fun organAnswer(query: String, organ: OrganEntity, intents: Set<Intent>): SearchAnswer {
        val relatedSystems = systems.filter { it.id in organ.systemIdList }
        return if (Intent.CARE in intents) {
            SearchAnswer(
                query, AnswerKind.ORGAN, "¿Cómo cuidar: ${organ.name.lowercase().replaceFirstChar { it.uppercase() }}?",
                paragraphs = listOf(organ.summary),
                bullets = organ.careList,
                organs = listOf(organ), systems = relatedSystems,
                note = DISCLAIMER_GENERAL,
            )
        } else {
            SearchAnswer(
                query, AnswerKind.ORGAN, "¿Cómo funciona: ${organ.name}?",
                paragraphs = listOf(organ.summary) + organ.function.split("\n\n"),
                bullets = emptyList(),
                organs = listOf(organ), systems = relatedSystems,
                note = "Dato curioso: ${organ.curiosity}",
            )
        }
    }

    private fun systemAnswer(query: String, system: BodySystemEntity, intents: Set<Intent>): SearchAnswer {
        val members = organs.filter { it.id in system.organIdList }
        return if (Intent.CARE in intents) {
            SearchAnswer(
                query, AnswerKind.SYSTEM, "¿Cómo cuidar el ${system.name.lowercase()}?",
                paragraphs = listOf(system.summary),
                bullets = (system.careList + members.flatMap { it.careList.take(2) }).distinct(),
                organs = members, systems = listOf(system), note = DISCLAIMER_GENERAL,
            )
        } else {
            SearchAnswer(
                query, AnswerKind.SYSTEM, system.name,
                paragraphs = listOf(system.summary, system.howItWorks),
                organs = members, systems = listOf(system),
            )
        }
    }

    private fun productAnswer(query: String, intents: Set<Intent>, hits: List<ProductEntity>, tokens: List<String>): SearchAnswer {
        val single = hits.size == 1
        return when {
            Intent.USAGE in intents -> SearchAnswer(
                query, AnswerKind.PRODUCTS, if (single) "Modo de consumo: ${hits[0].name}" else "Modo de consumo",
                paragraphs = listOf("El modo de consumo debe seguir exclusivamente la etiqueta oficial del producto."),
                bullets = hits.map { p -> "${p.name}: ${p.usage.ifBlank { "consulta la etiqueta oficial (información pendiente en la app)" }}" },
                products = hits, note = DISCLAIMER_PRODUCTS,
            )
            Intent.INGREDIENTS in intents && single -> SearchAnswer(
                query, AnswerKind.PRODUCTS, "Ingredientes: ${hits[0].name}",
                bullets = listOf("Ingredientes principales: ${hits[0].mainIngredients.ifBlank { "pendiente de información oficial" }}") +
                    listOfNotNull(hits[0].nutritionInfo.takeIf { it.isNotBlank() }?.let { "Información nutricional: $it" }),
                products = hits,
                note = if (hits[0].verified) DISCLAIMER_PRODUCTS else "$UNVERIFIED $DISCLAIMER_PRODUCTS",
            )
            else -> {
                val term = searchTerms(tokens).joinToString(" ")
                SearchAnswer(
                    query, AnswerKind.PRODUCTS,
                    if (term.isNotBlank()) "Productos DXN relacionados con «$term»" else "Productos DXN",
                    bullets = hits.map { p -> "${p.name} — ${p.mainIngredients.ifBlank { "ingredientes pendientes de información oficial" }}" },
                    products = hits,
                    note = if (hits.any { !it.verified }) "$UNVERIFIED $DISCLAIMER_PRODUCTS" else DISCLAIMER_PRODUCTS,
                )
            }
        }
    }

    private fun noResult(query: String) = SearchAnswer(
        query, AnswerKind.NO_RESULT, "No encontramos una respuesta",
        paragraphs = listOf("Prueba con el nombre de un órgano, un sistema del cuerpo o un producto del catálogo. Por ejemplo:"),
        bullets = SUGGESTIONS,
    )

    // ------------------------------------------------------------------ análisis

    private fun isMedical(tokens: List<String>, norm: String): Boolean =
        tokens.any { t -> MEDICAL_STEMS.any { t.startsWith(it) } } || MEDICAL_PHRASES.any { norm.contains(it) }

    private fun detectIntents(tokens: List<String>, norm: String): Set<Intent> = buildSet {
        if (tokens.any { it.startsWith("cuid") || it.startsWith("proteg") || it == "habitos" || it.startsWith("saludabl") || it == "mantener" }) add(Intent.CARE)
        if (tokens.any { it.startsWith("funcion") || it == "sirve" || it == "sirven" || it == "hace" || it == "hacen" } || norm.startsWith("que es") || norm.contains(" que es ")) add(Intent.FUNCTION)
        if (tokens.any { it.startsWith("producto") || it == "catalogo" || it.startsWith("contien") || it == "dxn" }) add(Intent.PRODUCTS)
        if (tokens.any { it.startsWith("ingrediente") || it.startsWith("componente") || it == "composicion" }) add(Intent.INGREDIENTS)
        if (tokens.any { it == "dosis" || it == "tomar" || it == "tomo" || it.startsWith("consum") || it == "preparar" } || norm.contains("modo de uso") || norm.contains("como se toma")) add(Intent.USAGE)
    }

    private fun <T> rank(items: List<T>, norm: String, tokens: List<String>, fields: (T) -> Pair<String, String>): List<T> {
        val padded = " $norm "
        return items.mapNotNull { item ->
            val (name, keywords) = fields(item)
            val terms = (keywords.split(",") + name).map { TextNormalizer.normalize(it) }.filter { it.isNotBlank() }
            var best = 0
            terms.forEach { term ->
                val score = when {
                    term.contains(' ') && padded.contains(" $term ") -> term.length + 10
                    !term.contains(' ') && tokens.any { tok -> tok == term || (term.length >= 5 && tok.length >= 5 && (tok.startsWith(term) || term.startsWith(tok))) } -> term.length
                    else -> 0
                }
                if (score > best) best = score
            }
            if (best > 0) item to best else null
        }.sortedByDescending { it.second }.map { it.first }
    }

    private fun searchTerms(tokens: List<String>) = tokens.filter { it.length >= 3 && it !in STOPWORDS }

    private fun matchProducts(tokens: List<String>): List<ProductEntity> {
        val terms = searchTerms(tokens).filter { it.length >= 4 }
        if (terms.isEmpty()) return emptyList()
        return products.mapNotNull { p ->
            val nameN = TextNormalizer.normalize("${p.name} ${p.code}")
            val ingN = TextNormalizer.normalize("${p.mainIngredients} ${p.category}")
            val score = terms.sumOf { t ->
                when {
                    Regex("\\b$t").containsMatchIn(nameN) -> 3
                    Regex("\\b$t").containsMatchIn(ingN) -> 2
                    else -> 0
                }.toInt()
            }
            if (score > 0) p to score else null
        }.sortedByDescending { it.second }.map { it.first }
    }

    companion object {
        const val DISCLAIMER_GENERAL = "Información educativa general. No reemplaza la consulta con un profesional de salud."
        const val DISCLAIMER_PRODUCTS = "Los productos DXN no son medicamentos y no sustituyen tratamientos médicos. Sigue siempre la etiqueta oficial."
        const val UNVERIFIED = "Algunos datos están pendientes de verificación con la etiqueta oficial."

        val SUGGESTIONS = listOf(
            "¿Cómo funciona el hígado?",
            "¿Qué función cumplen los riñones?",
            "¿Cómo cuidar el sistema digestivo?",
            "¿Qué es el sistema inmunológico?",
            "¿Qué productos DXN contienen Ganoderma?",
            "¿Qué ingredientes tiene este producto?",
        )

        private val MEDICAL_STEMS = listOf(
            "dolor", "duele", "duelen", "sintoma", "enferm", "diagnost", "cancer", "tumor", "diabet", "hipertens",
            "infecc", "fiebre", "sangra", "sangrado", "curar", "cura", "curan", "tratamient", "tratar", "medicament",
            "medicina", "pastilla", "receta", "embaraz", "lactan", "gastritis", "ulcera", "hepatitis", "cirrosis",
            "calculo", "mareo", "vomit", "diarrea", "inflama", "covid", "artritis", "artrosis", "anemia", "depresion",
            "ansiedad", "insomnio", "migrana", "asma", "alergi", "quimioterapia", "operacion", "cirugia", "hinchaz",
            "estrenimiento", "colitis", "quiste", "insuficiencia", "arritmia", "infarto", "derrame", "covid19",
        )
        private val MEDICAL_PHRASES = listOf("me siento mal", "tengo un", "tengo una", "tengo dolor", "presion alta", "colesterol alto", "azucar alta", "previene", "prevenir", "revierte")

        private val STOPWORDS = setOf(
            "que", "cual", "cuales", "como", "los", "las", "del", "una", "uno", "unos", "unas", "son", "por", "para", "con",
            "sin", "este", "esta", "estos", "estas", "ese", "esa", "cumple", "cumplen", "hace", "hacen", "tiene", "tienen",
            "contiene", "contienen", "funcion", "funciones", "funciona", "productos", "producto", "dxn", "ingredientes",
            "ingrediente", "sistema", "sirve", "sirven", "cuidar", "cuido", "mas", "hay", "tienes", "quiero", "saber",
            "informacion", "sobre", "modo", "uso", "dosis", "tomar", "consumir", "consumo", "catalogo", "cuanto", "cuantos",
        )
    }
}
