package com.example.domain

enum class ThemeMode(val label: String) {
    SYSTEM("Automático (sistema)"),
    DARK("Oscuro"),
    LIGHT("Claro")
}

data class CurrencyPreset(
    val code: String,
    val symbol: String,
    val label: String
)

object AppDefaults {
    const val VISIBLE_APP_TITLE = "CALCULADORA DE COSTOS PRO"
    const val DEFAULT_BUSINESS_NAME = "MR Confecciones"
    const val DEFAULT_CURRENCY_CODE = "ARS"
    const val DEFAULT_CURRENCY_SYMBOL = "$"
    const val DEFAULT_RETAIL_MARKUP = 100.0
    const val DEFAULT_WHOLESALE_MARKUP = 50.0

    val currencyPresets = listOf(
        CurrencyPreset("ARS", "$", "ARS ($) - Peso Argentino"),
        CurrencyPreset("USD", "US$", "USD (US$) - Dólar Estadounidense"),
        CurrencyPreset("EUR", "€", "EUR (€) - Euro"),
        CurrencyPreset("UYU", "\$U", "UYU (\$U) - Peso Uruguayo"),
        CurrencyPreset("CLP", "CLP$", "CLP ($) - Peso Chileno"),
        CurrencyPreset("BRL", "R$", "BRL (R$) - Real Brasileño")
    )

    val defaultCategories = listOf(
        "Mochilas y Bolsos",
        "Indumentaria",
        "Marroquinería",
        "Accesorios",
        "Hogar y Deco",
        "Otros"
    )
}

data class AppSettings(
    val businessName: String = AppDefaults.DEFAULT_BUSINESS_NAME,
    val currencyCode: String = AppDefaults.DEFAULT_CURRENCY_CODE,
    val currencySymbol: String = AppDefaults.DEFAULT_CURRENCY_SYMBOL,
    val defaultRetailMarkup: Double = AppDefaults.DEFAULT_RETAIL_MARKUP,
    val defaultWholesaleMarkup: Double = AppDefaults.DEFAULT_WHOLESALE_MARKUP,
    val contactInfo: String = "",
    val themeMode: ThemeMode = ThemeMode.DARK
)

data class MaterialItem(
    val id: Long = 0L,
    val name: String,
    val quantity: Double,
    val unitPrice: Double,
    val totalCost: Double
)

data class ProductRecord(
    val id: Long = 0L,
    val name: String,
    val description: String,
    val category: String,
    val laborCost: Double,
    val otherExpenses: Double,
    val unitsProduced: Double,
    val retailMarkupPercent: Double,
    val wholesaleMarkupPercent: Double,
    val materials: List<MaterialItem>,
    val materialsTotal: Double,
    val totalProductionCost: Double,
    val unitCost: Double,
    val retailPrice: Double,
    val wholesalePrice: Double,
    val retailProfitPerUnit: Double,
    val wholesaleProfitPerUnit: Double,
    val createdAt: Long,
    val updatedAt: Long
)

data class ProductCalculationResult(
    val materialsTotal: Double = 0.0,
    val laborCost: Double = 0.0,
    val otherExpenses: Double = 0.0,
    val totalProductionCost: Double = 0.0,
    val unitCost: Double = 0.0,
    val retailPrice: Double = 0.0,
    val wholesalePrice: Double = 0.0,
    val retailProfitPerUnit: Double = 0.0,
    val wholesaleProfitPerUnit: Double = 0.0,
    val retailMarginOnFinalPricePercent: Double = 0.0,
    val wholesaleMarginOnFinalPricePercent: Double = 0.0,
    val isValid: Boolean = false
)
