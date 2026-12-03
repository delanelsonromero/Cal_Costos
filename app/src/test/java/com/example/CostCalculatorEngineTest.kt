package com.example

import com.example.data.backup.BackupImportResult
import com.example.data.backup.JsonBackupManager
import com.example.domain.AppSettings
import com.example.domain.CostCalculatorEngine
import com.example.domain.MaterialItem
import com.example.domain.ProductRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CostCalculatorEngineTest {

    @Test
    fun `prompt example materials calculate exactly 1700`() {
        val cordura = CostCalculatorEngine.calculateMaterialCost(0.20, 4500.0)
        val silver = CostCalculatorEngine.calculateMaterialCost(0.20, 3000.0)
        val cierre = CostCalculatorEngine.calculateMaterialCost(0.40, 500.0)

        assertEquals(900.0, cordura, 0.001)
        assertEquals(600.0, silver, 0.001)
        assertEquals(200.0, cierre, 0.001)

        val materials = listOf(
            MaterialItem(name = "Cordura", quantity = 0.20, unitPrice = 4500.0, totalCost = cordura),
            MaterialItem(name = "Silver", quantity = 0.20, unitPrice = 3000.0, totalCost = silver),
            MaterialItem(name = "Cierre", quantity = 0.40, unitPrice = 500.0, totalCost = cierre)
        )

        val summary = CostCalculatorEngine.calculateProductSummary(
            materials = materials,
            laborCost = 800.0,
            otherExpenses = 500.0,
            unitsProduced = 2.0,
            retailMarkupPercent = 100.0,
            wholesaleMarkupPercent = 50.0
        )

        assertTrue(summary.isValid)
        assertEquals(1700.0, summary.materialsTotal, 0.001)
        assertEquals(3000.0, summary.totalProductionCost, 0.001)
        assertEquals(1500.0, summary.unitCost, 0.001)
        assertEquals(3000.0, summary.retailPrice, 0.001)
        assertEquals(2250.0, summary.wholesalePrice, 0.001)
        assertEquals(1500.0, summary.retailProfitPerUnit, 0.001)
        assertEquals(750.0, summary.wholesaleProfitPerUnit, 0.001)
    }

    @Test
    fun `argentine decimal parsing handles commas and thousand dots`() {
        assertEquals(0.20, CostCalculatorEngine.parseDecimalInput("0,20")!!, 0.0001)
        assertEquals(4500.0, CostCalculatorEngine.parseDecimalInput("4.500")!!, 0.0001)
        assertEquals(4500.75, CostCalculatorEngine.parseDecimalInput("4.500,75")!!, 0.0001)
        assertEquals(1250.5, CostCalculatorEngine.parseDecimalInput("1250.5")!!, 0.0001)
    }

    @Test
    fun `argentine currency formatting matches expected format`() {
        val formatted = CostCalculatorEngine.formatCurrency(1700.0, "$")
        assertEquals("$ 1.700,00", formatted)
    }

    @Test
    fun `product calculator rejects zero units and negative values`() {
        val zeroUnits = CostCalculatorEngine.calculateProductSummary(
            materials = emptyList(),
            laborCost = 100.0,
            otherExpenses = 50.0,
            unitsProduced = 0.0,
            retailMarkupPercent = 50.0,
            wholesaleMarkupPercent = 30.0
        )
        assertFalse(zeroUnits.isValid)

        val negativeLabor = CostCalculatorEngine.calculateProductSummary(
            materials = emptyList(),
            laborCost = -10.0,
            otherExpenses = 50.0,
            unitsProduced = 1.0,
            retailMarkupPercent = 50.0,
            wholesaleMarkupPercent = 30.0
        )
        assertFalse(negativeLabor.isValid)
    }

    @Test
    fun `json backup export and import round trip preserves product and materials`() {
        val product = ProductRecord(
            id = 5L,
            name = "Mochila Cordura",
            description = "Confección reforzada",
            category = "Mochilas y Bolsos",
            laborCost = 1200.0,
            otherExpenses = 300.0,
            unitsProduced = 1.0,
            retailMarkupPercent = 100.0,
            wholesaleMarkupPercent = 50.0,
            materials = listOf(
                MaterialItem(1L, "Cordura", 0.20, 4500.0, 900.0)
            ),
            materialsTotal = 900.0,
            totalProductionCost = 2400.0,
            unitCost = 2400.0,
            retailPrice = 4800.0,
            wholesalePrice = 3600.0,
            retailProfitPerUnit = 2400.0,
            wholesaleProfitPerUnit = 1200.0,
            createdAt = 1000L,
            updatedAt = 2000L
        )
        val settings = AppSettings(businessName = "MR Confecciones")
        val json = JsonBackupManager.exportToJson(listOf(product), settings)
        val imported = JsonBackupManager.importFromJson(json)

        assertTrue(imported is BackupImportResult.Success)
        val success = imported as BackupImportResult.Success
        assertEquals(1, success.products.size)
        assertEquals("Mochila Cordura", success.products.first().name)
        assertEquals(4800.0, success.products.first().retailPrice, 0.001)
        assertEquals("MR Confecciones", success.settings?.businessName)
    }
}
