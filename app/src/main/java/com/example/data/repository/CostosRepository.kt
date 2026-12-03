package com.example.data.repository

import com.example.data.backup.BackupImportResult
import com.example.data.backup.JsonBackupManager
import com.example.data.local.MaterialEntity
import com.example.data.local.ProductDao
import com.example.data.local.SettingsDataStore
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.domain.AppSettings
import com.example.domain.ProductRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class CostosRepository(
    private val productDao: ProductDao,
    private val settingsDataStore: SettingsDataStore
) {
    val productsFlow: Flow<List<ProductRecord>> = productDao.observeAllProductsWithMaterials()
        .map { list -> list.map { it.toDomain() } }

    val settingsFlow: Flow<AppSettings> = settingsDataStore.settingsFlow

    suspend fun getProductById(productId: Long): ProductRecord? {
        return productDao.getProductWithMaterialsById(productId)?.toDomain()
    }

    suspend fun saveProduct(record: ProductRecord): Long {
        val now = System.currentTimeMillis()
        val normalized = record.copy(
            createdAt = if (record.id == 0L) now else record.createdAt,
            updatedAt = now
        )
        val materialEntities = normalized.materials.mapIndexed { index, item ->
            MaterialEntity(
                id = 0L,
                productId = normalized.id,
                name = item.name,
                quantity = item.quantity,
                unitPrice = item.unitPrice,
                totalCost = item.totalCost,
                sortOrder = index
            )
        }
        return productDao.upsertProductWithMaterials(normalized.toEntity(), materialEntities)
    }

    suspend fun duplicateProduct(record: ProductRecord): Long {
        val now = System.currentTimeMillis()
        val duplicated = record.copy(
            id = 0L,
            name = "${record.name} (Copia)",
            createdAt = now,
            updatedAt = now
        )
        return saveProduct(duplicated)
    }

    suspend fun deleteProduct(productId: Long) {
        productDao.deleteProductById(productId)
    }

    suspend fun updateSettings(settings: AppSettings) {
        settingsDataStore.updateSettings(settings)
    }

    suspend fun exportBackupJson(): String {
        val products = productsFlow.first()
        val settings = settingsFlow.first()
        return JsonBackupManager.exportToJson(products, settings)
    }

    suspend fun importBackupJson(jsonString: String, replaceExisting: Boolean): BackupImportResult {
        val result = JsonBackupManager.importFromJson(jsonString)
        if (result is BackupImportResult.Success) {
            val entities = result.products.map { product ->
                val mats = product.materials.mapIndexed { idx, m ->
                    MaterialEntity(
                        id = 0L,
                        productId = 0L,
                        name = m.name,
                        quantity = m.quantity,
                        unitPrice = m.unitPrice,
                        totalCost = m.totalCost,
                        sortOrder = idx
                    )
                }
                product.toEntity() to mats
            }
            productDao.importProducts(entities, replaceExisting = replaceExisting)
            if (replaceExisting && result.settings != null) {
                settingsDataStore.updateSettings(result.settings)
            }
        }
        return result
    }
}
