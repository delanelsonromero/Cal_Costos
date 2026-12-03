package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Transaction
    @Query("SELECT * FROM products ORDER BY updatedAt DESC")
    fun observeAllProductsWithMaterials(): Flow<List<ProductWithMaterials>>

    @Transaction
    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    suspend fun getProductWithMaterialsById(productId: Long): ProductWithMaterials?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterials(materials: List<MaterialEntity>)

    @Query("DELETE FROM materials WHERE productId = :productId")
    suspend fun deleteMaterialsForProduct(productId: Long)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun deleteProductById(productId: Long)

    @Query("DELETE FROM products")
    suspend fun deleteAllProducts()

    @Transaction
    suspend fun upsertProductWithMaterials(
        product: ProductEntity,
        materials: List<MaterialEntity>
    ): Long {
        val savedProductId = insertProduct(product)
        deleteMaterialsForProduct(savedProductId)
        val linkedMaterials = materials.mapIndexed { index, item ->
            item.copy(id = 0L, productId = savedProductId, sortOrder = index)
        }
        if (linkedMaterials.isNotEmpty()) {
            insertMaterials(linkedMaterials)
        }
        return savedProductId
    }

    @Transaction
    suspend fun importProducts(
        items: List<Pair<ProductEntity, List<MaterialEntity>>>,
        replaceExisting: Boolean
    ) {
        if (replaceExisting) {
            deleteAllProducts()
        }
        for ((product, materials) in items) {
            val savedId = insertProduct(product.copy(id = 0L))
            val linkedMaterials = materials.mapIndexed { index, m ->
                m.copy(id = 0L, productId = savedId, sortOrder = index)
            }
            if (linkedMaterials.isNotEmpty()) {
                insertMaterials(linkedMaterials)
            }
        }
    }
}
