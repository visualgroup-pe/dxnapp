package pe.confluencia.dxnbody.body

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pe.confluencia.dxnbody.data.seed.OrganSeed
import pe.confluencia.dxnbody.data.seed.SystemSeed

class BodyModelTest {
    private fun hit(x: Float, y: Float, view: BodyView = BodyView.FRONT, layer: BodyLayer = BodyLayer.ORGANS, sex: BodySex = BodySex.FEMALE) =
        BodyModel.hitTest(view, layer, sex, Pt(x, y))

    @Test fun geometryParses() {
        assertTrue(BodyModel.shapes.size > 300)
        assertTrue(BodyModel.silhouette.isNotEmpty())
        BodyModel.shapes.forEach { assertTrue("${it.structureId} sin trazado", it.subPaths.isNotEmpty()) }
    }

    @Test fun tapsSelectTheRightOrgans() {
        assertEquals(BodyTarget.Organ("heart"), hit(216f, 270f))
        assertEquals(BodyTarget.Organ("lungs"), hit(155f, 260f))
        assertEquals(BodyTarget.Organ("liver"), hit(160f, 350f))
        assertEquals(BodyTarget.Organ("stomach"), hit(255f, 365f))
        assertEquals(BodyTarget.Organ("pancreas"), hit(240f, 405f))
        assertEquals(BodyTarget.Organ("small_intestine"), hit(200f, 465f))
        assertEquals(BodyTarget.Organ("large_intestine"), hit(147f, 470f))
        assertEquals(BodyTarget.Organ("brain"), hit(200f, 55f))
        assertEquals(BodyTarget.System("endocrine"), hit(200f, 143f))
        assertEquals(BodyTarget.Organ("bladder"), hit(200f, 532f))
    }

    @Test fun backViewShowsKidneys() {
        assertEquals(BodyTarget.Organ("kidneys"), hit(172f, 425f, BodyView.BACK))
        assertEquals(BodyTarget.Organ("kidneys"), hit(228f, 435f, BodyView.BACK))
    }

    @Test fun reproductiveDependsOnSex() {
        assertEquals(BodyTarget.Organ("female_reproductive"), hit(200f, 496f, sex = BodySex.FEMALE))
        assertEquals(BodyTarget.Organ("male_reproductive"), hit(191f, 575f, sex = BodySex.MALE))
    }

    @Test fun layersAndSkin() {
        assertEquals(BodyTarget.Organ("skin"), hit(300f, 300f))           // brazo, capa de órganos → piel
        assertEquals(BodyTarget.Organ("bones"), hit(240f, 600f, layer = BodyLayer.SKELETON))
        assertEquals(BodyTarget.Organ("muscles"), hit(245f, 590f, layer = BodyLayer.MUSCLES))
        assertEquals(BodyTarget.Organ("circulatory"), hit(160f, 700f, layer = BodyLayer.CIRCULATORY))
        assertEquals(BodyTarget.Organ("nervous"), hit(200f, 380f, layer = BodyLayer.NERVOUS))
        assertEquals(BodyTarget.Organ("immune"), hit(262f, 360f, layer = BodyLayer.IMMUNE))
        assertNull(hit(20f, 20f))                                          // fuera del cuerpo
    }

    @Test fun everyOrganHasGeometryAndEveryTargetExists() {
        val organIds = OrganSeed.all.map { it.id }.toSet()
        val systemIds = SystemSeed.all.map { it.id }.toSet()
        BodyModel.shapes.forEach { s ->
            when (val t = s.target) {
                is BodyTarget.Organ -> assertTrue("Órgano desconocido ${t.id}", t.id in organIds)
                is BodyTarget.System -> assertTrue("Sistema desconocido ${t.id}", t.id in systemIds)
            }
        }
        (organIds - "skin").forEach { id ->
            assertTrue("Sin geometría para $id", BodyModel.shapes.any { it.target == BodyTarget.Organ(id) })
        }
        SystemSeed.all.forEach { s -> s.organIdList.forEach { assertTrue("${s.id} → $it", it in organIds) } }
        OrganSeed.all.forEach { o -> o.systemIdList.forEach { assertTrue("${o.id} → $it", it in systemIds) } }
    }

    @Test fun bestPlacement() {
        assertEquals(BodyView.BACK to BodyLayer.ORGANS, BodyModel.bestPlacement("kidneys", BodySex.FEMALE))
        assertEquals(BodyView.FRONT to BodyLayer.ORGANS, BodyModel.bestPlacement("heart", BodySex.FEMALE))
        assertEquals(BodyLayer.SKELETON, BodyModel.bestPlacement("bones", BodySex.FEMALE).second)
        assertEquals(BodyLayer.CIRCULATORY, BodyModel.bestPlacement("circulatory", BodySex.FEMALE).second)
    }
}
