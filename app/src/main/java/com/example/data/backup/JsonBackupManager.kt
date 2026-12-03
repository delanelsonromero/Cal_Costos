package com.example.data.backup

import com.example.domain.AppSettings
import com.example.domain.CostCalculatorEngine
import com.example.domain.MaterialItem
import com.example.domain.ProductRecord
import com.example.domain.ThemeMode
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class BackupMaterialDto(
    val name: String,
    val quantity: Double,
    val unitPrice: Double,
    val totalCost: Double
)

@JsonClass(generateAdapter = true)
data class BackupProductDto(
    val name: String,
    val description: String = "",
    val category: String = "Otros",
    val laborCost: Double = 0.0,
    val otherExpenses: Double = 0.0,
    val unitsProduced: Double = 1.0,
    val retailMarkupPercent: Double = 100.0,
    val wholesaleMarkupPercent: Double = 50.0,
    val materials: List<BackupMaterialDto> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BackupSettingsDto(
    val businessName: String,
    val currencyCode: String,
    val currencySymbol: String,
    val defaultRetailMarkup: Double,
    val defaultWholesaleMarkup: Double,
    val contactInfo: String = "",
    val themeMode: String = ThemeMode.DARK.name
)

@JsonClass(generateAdapter = true)
data class BackupPayloadDto(
    val schemaVersion: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val settings: BackupSettingsDto? = null,
    val products: List<BackupProductDto> = emptyList()
)

sealed interface BackupImportResult {
    data class Success(
        val products: List<ProductRecord>,
        val settings: AppSettings?
    ) : BackupImportResult

    data class Error(val message: String) : BackupImportResult
}

object JsonBackupManager {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(BackupPayloadDto::class.java).indent("  ")

    fun exportToJson(products: List<ProductRecord>, settings: AppSettings): String {
        val payload = BackupPayloadDto(
            schemaVersion = 1,
            exportedAt = System.currentTimeMillis(),
            settings = BackupSettingsDto(
                businessName = settings.businessName,
                currencyCode = settings.currencyCode,
                currencySymbol = settings.currencySymbol,
                defaultRetailMarkup = settings.defaultRetailMarkup,
                defaultWholesaleMarkup = settings.defaultWholesaleMarkup,
                contactInfo = settings.contactInfo,
                themeMode = settings.themeMode.name
            ),
            products = products.map { p ->
                BackupProductDto(
                    name = p.name,
                    description = p.description,
                    category = p.category,
                    laborCost = p.laborCost,
                    otherExpenses = p.otherExpenses,
                    unitsProduced = p.unitsProduced,
                    retailMarkupPercent = p.retailMarkupPercent,
                    wholesaleMarkupPercent = p.wholesaleMarkupPercent,
                    materials = p.materials.map { m ->
                        BackupMaterialDto(
                            name = m.name,
                            quantity = m.quantity,
                            unitPrice = m.unitPrice,
                            totalCost = m.totalCost
                        )
                    },
                    createdAt = p.createdAt,
                    updatedAt = p.updatedAt
                )
            }
        )
        return adapter.toJson(payload)
    }

    fun importFromJson(jsonString: String): BackupImportResult {
        return try {
            val payload = adapter.fromJson(jsonString)
                ?: return BackupImportResult.Error("El archivo JSON está vacío o no tiene el formato esperado.")

            val validatedProducts = mutableListOf<ProductRecord>()
            for ((index, dto) in payload.products.withIndex()) {
                val cleanName = dto.name.trim()
                if (cleanName.isEmpty()) {
                    return BackupImportResult.Error("El producto #${index + 1} del respaldo no tiene nombre.")
                }
                if (dto.unitsProduced <= 0.0) {
                    return BackupImportResult.Error("El producto \"$cleanName\" tiene unidades producidas inválidas (debe ser mayor a 0).")
                }
                if (dto.laborCost < 0.0 || dto.otherExpenses < 0.0 ||
                    dto.retailMarkupPercent < 0.0 || dto.wholesaleMarkupPercent < 0.0
                ) {
                    return BackupImportResult.Error("El producto \"$cleanName\" contiene montos o porcentajes negativos.")
                }

                val materials = dto.materials.map { m ->
                    if (m.quantity < 0.0 || m.unitPrice < 0.0) {
                        return BackupImportResult.Error("Un material de \"$cleanName\" tiene valores negativos.")
                    }
                    val totalCost = CostCalculatorEngine.calculateMaterialCost(m.quantity, m.unitPrice)
                    MaterialItem(
                        name = m.name.ifBlank { "Material" },
                        quantity = m.quantity,
                        unitPrice = m.unitPrice,
                        totalCost = totalCost
                    )
                }

                val summary = CostCalculatorEngine.calculateProductSummary(
                    materials = materials,
                    laborCost = dto.laborCost,
                    otherExpenses = dto.otherExpenses,
                    unitsProduced = dto.unitsProduced,
                    retailMarkupPercent = dto.retailMarkupPercent,
                    wholesaleMarkupPercent = dto.wholesaleMarkupPercent
                )

                validatedProducts.add(
                    ProductRecord(
                        id = 0L,
                        name = cleanName,
                        description = dto.description.trim(),
                        category = dto.category.ifBlank { "Otros" },
                        laborCost = dto.laborCost,
                        otherExpenses = dto.otherExpenses,
                        unitsProduced = dto.unitsProduced,
                        retailMarkupPercent = dto.retailMarkupPercent,
                        wholesaleMarkupPercent = dto.wholesaleMarkupPercent,
                        materials = materials,
                        materialsTotal = summary.materialsTotal,
                        totalProductionCost = summary.totalProductionCost,
                        unitCost = summary.unitCost,
                        retailPrice = summary.retailPrice,
                        wholesalePrice = summary.wholesalePrice,
                        retailProfitPerUnit = summary.retailProfitPerUnit,
                        wholesaleProfitPerUnit = summary.wholesaleProfitPerUnit,
                        createdAt = dto.createdAt,
                        updatedAt = dto.updatedAt
                    )
                )
            }

            val restoredSettings = payload.settings?.let { s ->
                val theme = runCatching { ThemeMode.valueOf(s.themeMode) }.getOrDefault(ThemeMode.DARK)
                AppSettings(
                    businessName = s.businessName,
                    currencyCode = s.currencyCode,
                    currencySymbol = s.currencySymbol,
                    defaultRetailMarkup = s.defaultRetailMarkup.coerceAtLeast(0.0),
                    defaultWholesaleMarkup = s.defaultWholesaleMarkup.coerceAtLeast(0.0),
                    contactInfo = s.contactInfo,
                    themeMode = theme
                )
            }

            BackupImportResult.Success(
                products = validatedProducts,
                settings = restoredSettings
            )
        } catch (e: Exception) {
            BackupImportResult.Error("No se pudo leer el archivo JSON: ${e.localizedMessage ?: "formato inválido"}")
        }
    }
}
