package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CostCalculatorEngine {

    private val argentinaLocale = Locale.Builder().setLanguage("es").setRegion("AR").build()
    private val argentinaSymbols = DecimalFormatSymbols(argentinaLocale).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    fun round2(value: Double): Double {
        if (value.isNaN() || value.isInfinite()) return 0.0
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toDouble()
    }

    /**
     * Parses Argentine or standard decimal strings cleanly.
     * Examples:
     * - "0,20" -> 0.2
     * - "4.500" -> 4500.0
     * - "4.500,75" -> 4500.75
     * - "4500.75" -> 4500.75
     * - "1.200.000,50" -> 1200000.5
     * - "-5" -> -5.0
     */
    fun parseDecimalInput(raw: String): Double? {
        val trimmed = raw.trim().replace(" ", "")
        if (trimmed.isEmpty()) return null

        val hasComma = trimmed.contains(',')
        val hasDot = trimmed.contains('.')

        val normalized = when {
            hasComma && hasDot -> {
                // Assume dots are thousands separators and comma is decimal (es-AR)
                // unless comma appears before dot (e.g. 1,200.50)
                val lastComma = trimmed.lastIndexOf(',')
                val lastDot = trimmed.lastIndexOf('.')
                if (lastComma > lastDot) {
                    trimmed.replace(".", "").replace(',', '.')
                } else {
                    trimmed.replace(",", "")
                }
            }
            hasComma -> {
                trimmed.replace(',', '.')
            }
            hasDot -> {
                // Single dot with 3 trailing digits and more than 1 group or e.g. "4.500"
                val parts = trimmed.split('.')
                if (parts.size > 2) {
                    // Multiple dots -> thousands separators (e.g. 1.200.000)
                    trimmed.replace(".", "")
                } else if (parts.size == 2 && parts[1].length == 3 && parts[0].isNotEmpty() && parts[0] != "0" && parts[0] != "-0") {
                    // Common Argentine input like "4.500" meaning four thousand five hundred
                    trimmed.replace(".", "")
                } else {
                    trimmed
                }
            }
            else -> trimmed
        }

        return normalized.toDoubleOrNull()
    }

    fun formatCurrency(amount: Double, symbol: String = "$"): String {
        val formatter = DecimalFormat("#,##0.00", argentinaSymbols)
        val safeAmount = round2(amount)
        val formattedNumber = formatter.format(safeAmount)
        return "$symbol $formattedNumber"
    }

    fun formatDecimal(value: Double, decimals: Int = 2): String {
        val pattern = if (decimals <= 0) "#,##0" else "#,##0.${"#".repeat(decimals)}"
        val formatter = DecimalFormat(pattern, argentinaSymbols)
        return formatter.format(value)
    }

    fun formatInputNumber(value: Double): String {
        if (value == 0.0) return "0"
        val bd = BigDecimal.valueOf(value).stripTrailingZeros()
        val plain = bd.toPlainString()
        return plain.replace('.', ',')
    }

    fun formatDate(timestampMillis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", argentinaLocale)
        return sdf.format(Date(timestampMillis))
    }

    fun formatShortDate(timestampMillis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", argentinaLocale)
        return sdf.format(Date(timestampMillis))
    }

    fun calculateMaterialCost(quantity: Double, unitPrice: Double): Double {
        if (quantity < 0.0 || unitPrice < 0.0) return 0.0
        return round2(quantity * unitPrice)
    }

    fun calculateProductSummary(
        materials: List<MaterialItem>,
        laborCost: Double,
        otherExpenses: Double,
        unitsProduced: Double,
        retailMarkupPercent: Double,
        wholesaleMarkupPercent: Double
    ): ProductCalculationResult {
        if (laborCost < 0.0 || otherExpenses < 0.0 || unitsProduced <= 0.0 ||
            retailMarkupPercent < 0.0 || wholesaleMarkupPercent < 0.0
        ) {
            return ProductCalculationResult(isValid = false)
        }

        val materialsTotal = round2(materials.sumOf { it.totalCost })
        val safeLabor = round2(laborCost)
        val safeOther = round2(otherExpenses)
        val totalProductionCost = round2(materialsTotal + safeLabor + safeOther)
        val unitCost = round2(totalProductionCost / unitsProduced)

        val retailPrice = round2(unitCost * (1.0 + retailMarkupPercent / 100.0))
        val wholesalePrice = round2(unitCost * (1.0 + wholesaleMarkupPercent / 100.0))

        val retailProfitPerUnit = round2(retailPrice - unitCost)
        val wholesaleProfitPerUnit = round2(wholesalePrice - unitCost)

        val retailMarginOnFinal = if (retailPrice > 0.0) round2((retailProfitPerUnit / retailPrice) * 100.0) else 0.0
        val wholesaleMarginOnFinal = if (wholesalePrice > 0.0) round2((wholesaleProfitPerUnit / wholesalePrice) * 100.0) else 0.0

        return ProductCalculationResult(
            materialsTotal = materialsTotal,
            laborCost = safeLabor,
            otherExpenses = safeOther,
            totalProductionCost = totalProductionCost,
            unitCost = unitCost,
            retailPrice = retailPrice,
            wholesalePrice = wholesalePrice,
            retailProfitPerUnit = retailProfitPerUnit,
            wholesaleProfitPerUnit = wholesaleProfitPerUnit,
            retailMarginOnFinalPricePercent = retailMarginOnFinal,
            wholesaleMarginOnFinalPricePercent = wholesaleMarginOnFinal,
            isValid = true
        )
    }
}
