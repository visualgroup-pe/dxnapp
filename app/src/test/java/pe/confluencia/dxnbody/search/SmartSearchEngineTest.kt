package pe.confluencia.dxnbody.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pe.confluencia.dxnbody.data.seed.OrganSeed
import pe.confluencia.dxnbody.data.seed.ProductSeed
import pe.confluencia.dxnbody.data.seed.SystemSeed
import pe.confluencia.dxnbody.domain.search.AnswerKind
import pe.confluencia.dxnbody.domain.search.SmartSearchEngine
import pe.confluencia.dxnbody.domain.search.TextNormalizer

class SmartSearchEngineTest {
    private val engine = SmartSearchEngine(OrganSeed.all, SystemSeed.all, ProductSeed.all.mapIndexed { i, p -> p.copy(id = i + 1L) })

    @Test fun normalizer() {
        assertEquals("que funcion cumplen los rinones", TextNormalizer.normalize("¿Qué función cumplen los riñones?"))
    }

    @Test fun howDoesTheLiverWork() {
        val a = engine.answer("¿Cómo funciona el hígado?")
        assertEquals(AnswerKind.ORGAN, a.kind)
        assertEquals("liver", a.organs.first().id)
        assertTrue(a.paragraphs.joinToString().contains("bilis"))
    }

    @Test fun kidneysFunction() {
        val a = engine.answer("¿Qué función cumplen los riñones?")
        assertEquals(AnswerKind.ORGAN, a.kind)
        assertEquals("kidneys", a.organs.first().id)
    }

    @Test fun careDigestiveSystem() {
        val a = engine.answer("¿Cómo cuidar el sistema digestivo?")
        assertEquals(AnswerKind.SYSTEM, a.kind)
        assertEquals("digestive", a.systems.first().id)
        assertTrue(a.bullets.isNotEmpty())
    }

    @Test fun immuneSystem() {
        val a = engine.answer("¿Qué es el sistema inmunológico?")
        assertEquals(AnswerKind.SYSTEM, a.kind)
        assertEquals("immune_system", a.systems.first().id)
    }

    @Test fun productsWithGanoderma() {
        val a = engine.answer("¿Qué productos DXN contienen Ganoderma?")
        assertEquals(AnswerKind.PRODUCTS, a.kind)
        val names = a.products.map { it.name }
        assertTrue(names.toString(), names.contains("Reishi Gano (RG)"))
        assertTrue(names.contains("Ganocelium (GL)"))
        assertTrue(names.contains("Lingzhi Coffee 3 en 1"))
        assertTrue(names.none { it.contains("Spirulina") })
    }

    @Test fun ingredientsOfThisProductAsksWhich() {
        val a = engine.answer("¿Qué ingredientes tiene este producto?")
        assertEquals(AnswerKind.ASK_PRODUCT, a.kind)
        assertTrue(a.products.isNotEmpty())
        // los productos inactivos (no confirmados) no se muestran
        assertTrue(a.products.none { it.code == "dxn-lions-mane" })
    }

    @Test fun ingredientsOfSpecificProduct() {
        val a = engine.answer("ingredientes de Spirulina")
        assertEquals(AnswerKind.PRODUCTS, a.kind)
        assertEquals("Spirulina", a.products.single().name)
    }

    @Test fun medicalQuestionsAreReferredAndShowNoProducts() {
        listOf(
            "Tengo dolor en el hígado, ¿qué producto tomo?",
            "¿Qué producto cura la diabetes?",
            "¿El Ganoderma previene el cáncer?",
            "Tengo gastritis",
        ).forEach { q ->
            val a = engine.answer(q)
            assertEquals(q, AnswerKind.MEDICAL_REFERRAL, a.kind)
            assertTrue(a.medicalNotice)
            assertTrue(a.products.isEmpty())
        }
    }

    @Test fun unknownQuestion() {
        assertEquals(AnswerKind.NO_RESULT, engine.answer("xyz qwerty").kind)
    }
}
