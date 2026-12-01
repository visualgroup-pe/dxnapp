package pe.confluencia.dxnbody.data

import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pe.confluencia.dxnbody.DxnBodyApp
import pe.confluencia.dxnbody.data.local.ProductLinkEntity
import pe.confluencia.dxnbody.data.prefs.SettingsRepository
import pe.confluencia.dxnbody.data.remote.CatalogDto
import pe.confluencia.dxnbody.data.remote.LinkDto
import pe.confluencia.dxnbody.data.remote.ProductDto
import pe.confluencia.dxnbody.data.repo.FavoriteType
import pe.confluencia.dxnbody.data.repo.LinkType

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DataLayerTest {
    private val app = ApplicationProvider.getApplicationContext<DxnBodyApp>()
    private val c get() = app.container

    private fun ready() = runBlocking { app.ready.first { it } }

    @Test fun seedsEducationalContentAndDraftCatalog() = runBlocking {
        ready()
        assertEquals(18, c.content.organs().first().size)
        assertEquals(11, c.content.systems().first().size)
        val products = c.products.allProducts().first()
        assertEquals(8, products.size)
        assertTrue("Ningún producto debe venir marcado como verificado", products.none { it.verified })
        assertTrue("No se siembran usos ni advertencias inventadas", products.all { it.usage.isBlank() && it.warnings.isBlank() })
        assertFalse(c.products.activeProducts().first().any { it.code == "dxn-lions-mane" })
    }

    @Test fun productCrudWithLinksAndBasis() = runBlocking {
        ready()
        val spirulina = c.products.allProducts().first().first { it.code == "dxn-spirulina" }
        // una relación sin fundamento se rechaza
        try {
            c.products.save(spirulina, listOf(ProductLinkEntity(spirulina.id, LinkType.SYSTEM, "digestive", "")))
            fail("Debió exigir fundamento")
        } catch (_: IllegalArgumentException) { }

        c.products.save(
            spirulina.copy(presentation = "Frasco", verified = true, source = "Etiqueta oficial"),
            listOf(ProductLinkEntity(spirulina.id, LinkType.SYSTEM, "digestive", "Aporte nutricional declarado en etiqueta")),
        )
        assertEquals(listOf("Spirulina"), c.products.productsForSystem("digestive").first().map { it.name })
        assertEquals("Frasco", c.products.productOnce(spirulina.id)!!.presentation)

        val newId = c.products.save(pe.confluencia.dxnbody.data.local.ProductEntity(code = "", name = "Producto Prueba"), emptyList())
        assertEquals("dxn-producto-prueba", c.products.productOnce(newId)!!.code)
        c.products.delete(newId)
        assertEquals(null, c.products.productOnce(newId))
    }

    @Test fun catalogJsonRoundTripAndRemoteFormat() = runBlocking {
        ready()
        val dto = CatalogDto(
            products = listOf(
                ProductDto(
                    code = "dxn-reishi-gano", name = "Reishi Gano (RG)", mainIngredients = "Ganoderma lucidum",
                    presentation = "Frasco de prueba", verified = true, source = "Etiqueta",
                    links = listOf(LinkDto("organ", "liver", "Prueba de fundamento"), LinkDto("organ", "x", "")),
                ),
                ProductDto(code = "dxn-nuevo", name = "Nuevo producto"),
            ),
            whatsappNumber = "987 654 321",
        )
        val json = c.catalogSync.toJson(dto)
        val result = c.catalogSync.apply(c.catalogSync.parse(json))
        assertEquals(2, result.products)
        assertEquals(1, result.links) // la relación sin fundamento se descarta
        assertEquals(9, c.products.allProducts().first().size)
        assertEquals(listOf("Reishi Gano (RG)"), c.products.productsForOrgan("liver").first().map { it.name })
        assertEquals("51987654321", c.settings.current().whatsappNumber)

        val exported = c.catalogSync.export()
        assertEquals(9, exported.products.size)
        assertEquals("liver", exported.products.first { it.code == "dxn-reishi-gano" }.links.single().id)
    }

    @Test fun favoritesHistoryAndSettings() = runBlocking {
        ready()
        c.userData.setFavorite(FavoriteType.ORGAN, "heart", true)
        assertTrue(c.userData.isFavorite(FavoriteType.ORGAN, "heart").first())
        c.userData.recordVisit("heart"); c.userData.recordVisit("heart")
        assertEquals(2, c.userData.history().first().single { it.organId == "heart" }.count)

        c.settings.setAdminPin("4321")
        assertTrue(c.settings.verifyAdminPin("4321"))
        assertFalse(c.settings.verifyAdminPin("0000"))
        assertEquals("51912345678", SettingsRepository.normalizePhone("+51 912 345 678"))
        assertEquals("51912345678", SettingsRepository.normalizePhone("912345678"))
    }
}
