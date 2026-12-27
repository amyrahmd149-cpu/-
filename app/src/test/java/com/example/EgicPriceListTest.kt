package com.example

import com.example.data.repository.CustomListEntry
import com.example.data.repository.PlumbingMarketRepository
import com.example.ui.PlumbingMarketViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EgicPriceListTest {

    @Test
    fun `renewed 2026 catalogs have unique IDs and exact official prices`() {
        val repo = PlumbingMarketRepository()
        val products = repo.products.value

        // No duplicate product IDs across all Foundation & Finishing catalogs
        val uniqueIds = products.map { it.id }.toSet()
        assertEquals(products.size, uniqueIds.size)

        // Official Nov 19, 2026 EGIC B.R (tax-included) PN20 G 8200 pipe prices
        val pn20Pipe = products.find { it.id == "p_banninger_pipe_25" }
        assertNotNull(pn20Pipe)
        assertEquals("FOUNDATION", pn20Pipe!!.workStage)
        assertEquals(42.25, pn20Pipe.priceForSize("20 مم"), 0.01)
        assertEquals(70.5, pn20Pipe.priceForSize("25 مم"), 0.01)
        assertEquals(101.5, pn20Pipe.priceForSize("32 مم"), 0.01)
        assertEquals(3914.0, pn20Pipe.priceForSize("160 مم"), 0.01)

        // Official Nov 19, 2026 EGIC B.R G 8090 90-deg elbow prices
        val elbow90 = products.find { it.id == "p_banninger_elbow_90" }
        assertNotNull(elbow90)
        assertEquals(16.75, elbow90!!.priceForSize("20 مم"), 0.01)
        assertEquals(23.5, elbow90.priceForSize("25 مم"), 0.01)
        assertEquals(45.0, elbow90.priceForSize("32 مم"), 0.01)

        // Official Dima Therm 1/7/2026 PPR & PVC Foundation prices
        val dimaPprElbow = products.find { it.id == "p_dima_ppr_elbow" }
        assertNotNull(dimaPprElbow)
        assertEquals("FOUNDATION", dimaPprElbow!!.workStage)
        assertEquals(11.73, dimaPprElbow.priceForSize("20 مم"), 0.01)
        assertEquals(16.90, dimaPprElbow.priceForSize("25 مم"), 0.01)

        val dimaPvcElbow = products.find { it.id == "p_dima_pvc_elbow_90" }
        assertNotNull(dimaPvcElbow)
        assertEquals("FOUNDATION", dimaPvcElbow!!.workStage)
        assertEquals(15.79, dimaPvcElbow.priceForSize("1.5\""), 0.01)
        assertEquals(107.14, dimaPvcElbow.priceForSize("4\""), 0.01)

        // Official Finishing 2026 catalogs: Innova, Afro Juliet, HUAYE
        val innovaEcon = products.find { it.id == "p_innova_sets_econ" }
        assertNotNull(innovaEcon)
        assertEquals("FINISHING", innovaEcon!!.workStage)
        assertEquals(2800.0, innovaEcon.priceForSize("طقم ريو أبيض"), 0.01)
        assertEquals(2910.0, innovaEcon.priceForSize("طقم ريو برجمون"), 0.01)

        val afroJuliet = products.find { it.id == "p_afro_juliet_set" }
        assertNotNull(afroJuliet)
        assertEquals("FINISHING", afroJuliet!!.workStage)
        assertEquals(3782.0, afroJuliet.priceForSize("طقم كامل أبيض"), 0.01)
        assertEquals(3973.0, afroJuliet.priceForSize("طقم كامل برجمون"), 0.01)

        val huayeMixer = products.find { it.id == "p_huaye_mixer_set_hy11" }
        assertNotNull(huayeMixer)
        assertEquals("FINISHING", huayeMixer!!.workStage)
        assertEquals(5900.0, huayeMixer.priceForSize("طقم كامل (3 قطع)"), 0.01)
        assertEquals(2000.0, huayeMixer.priceForSize("خلاط حوض HY-11"), 0.01)

        val huayeValves = products.find { it.id == "p_huaye_angle_flush_valves" }
        assertNotNull(huayeValves)
        assertEquals(89.0, huayeValves!!.priceForSize("زاوية لايت بلس"), 0.01)
        assertEquals(135.0, huayeValves.priceForSize("عادي HY-5011"), 0.01)
    }

    @Test
    fun `bulk percentage update adjusts sizePrices and restores official Nov 2026 prices`() {
        val vm = PlumbingMarketViewModel()

        // Apply +10% to EGIC B.R list
        vm.applyBulkPercentageToEgicBr(10.0, includeAllEgicBrands = false)
        assertEquals(10.0, vm.egicPriceListMeta.value.adjustmentPercent, 0.01)

        val updatedPipe = vm.products.value.find { it.id == "p_banninger_pipe_25" }!!
        // 42.25 * 1.10 = 46.475 -> rounded to nearest 0.25 = 46.5
        assertEquals(46.5, updatedPipe.priceForSize("20 مم"), 0.01)
        // 70.5 * 1.10 = 77.55 -> rounded to nearest 0.25 = 77.5
        assertEquals(77.5, updatedPipe.priceForSize("25 مم"), 0.01)

        // Edit a single product manually
        vm.updateEgicProductPrices(
            productId = "p_banninger_elbow_90",
            newBasePrice = 18.0,
            newSizePrices = mapOf("20 مم" to 18.0, "25 مم" to 25.0)
        )
        val manualElbow = vm.products.value.find { it.id == "p_banninger_elbow_90" }!!
        assertEquals(18.0, manualElbow.priceForSize("20 مم"), 0.01)
        assertEquals(25.0, manualElbow.priceForSize("25 مم"), 0.01)

        // Add new item to EGIC B.R list
        val countBeforeAdd = vm.products.value.size
        vm.addEgicProductToPriceList(
            nameAr = "كوع اختبار بي ار إيجيك",
            sku = "EGIC-TEST-01",
            categoryId = "cat_elbows_90",
            categoryNameAr = "أكواع ولوازم",
            unit = "قطعة",
            sizePrices = mapOf("20 مم" to 30.0, "25 مم" to 42.5)
        )
        assertEquals(countBeforeAdd + 1, vm.products.value.size)
        val addedItem = vm.products.value.find { it.sku == "EGIC-TEST-01" }
        assertNotNull(addedItem)
        assertTrue(vm.repository.isEgicBrProduct(addedItem!!))
        assertEquals(42.5, addedItem.priceForSize("25 مم"), 0.01)

        // Restore official Nov 19, 2026 prices
        vm.restoreOfficialPriceLists()
        assertEquals(0.0, vm.egicPriceListMeta.value.adjustmentPercent, 0.01)
        val restoredPipe = vm.products.value.find { it.id == "p_banninger_pipe_25" }!!
        assertEquals(42.25, restoredPipe.priceForSize("20 مم"), 0.01)
        assertEquals(70.5, restoredPipe.priceForSize("25 مم"), 0.01)
    }

    @Test
    fun `custom price lists auto-classify between finishing and foundation`() {
        val vm = PlumbingMarketViewModel()

        // 1. Finishing keywords: قواعد، أحواض، خلاطات، محابس
        val finishingMeta = vm.addCustomPriceList(
            companyNameAr = "لستة الديكور الحديثة",
            versionLabel = "نوفمبر 2026",
            workStageOverride = null,
            items = listOf(
                CustomListEntry(
                    nameAr = "قاعدة حمام معلقة أبيض",
                    unit = "قطعة",
                    sizePrices = mapOf("أبيض" to 4200.0)
                ),
                CustomListEntry(
                    nameAr = "حوض رخام 55 سم",
                    unit = "قطعة",
                    sizePrices = mapOf("55 سم" to 1150.0)
                ),
                CustomListEntry(
                    nameAr = "خلاط شجرة + محبس زاوية",
                    unit = "طقم",
                    sizePrices = mapOf("طقم" to 2100.0)
                )
            )
        )
        assertEquals("FINISHING", finishingMeta.workStage)
        assertEquals(3, finishingMeta.itemCount)
        assertTrue(vm.priceLists.value.any { it.companyKey == finishingMeta.companyKey && it.workStage == "FINISHING" })
        assertTrue(
            vm.products.value.any {
                it.priceListId == finishingMeta.companyKey && it.workStage == "FINISHING" && it.baseReferencePrice == 4200.0
            }
        )

        // 2. Foundation keywords: كيعان، كوع، مواسير، لوازم
        val foundationMeta = vm.addCustomPriceList(
            companyNameAr = "شركة النيل للمواسير",
            versionLabel = "نوفمبر 2026",
            workStageOverride = null,
            items = listOf(
                CustomListEntry(
                    nameAr = "كوع لحام 90 درجة",
                    unit = "قطعة",
                    sizePrices = mapOf("25 مم" to 18.5)
                ),
                CustomListEntry(
                    nameAr = "مواسير تأسيس ضغط 20 بار",
                    unit = "متر",
                    sizePrices = mapOf("32 مم" to 95.0)
                )
            )
        )
        assertEquals("FOUNDATION", foundationMeta.workStage)
        assertEquals(2, foundationMeta.itemCount)
        assertTrue(vm.priceLists.value.any { it.companyKey == foundationMeta.companyKey && it.workStage == "FOUNDATION" })
        assertTrue(
            vm.products.value.any {
                it.priceListId == foundationMeta.companyKey && it.workStage == "FOUNDATION" && it.baseReferencePrice == 18.5
            }
        )
    }
}
