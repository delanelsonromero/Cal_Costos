package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.domain.MaterialItem
import com.example.domain.ProductRecord

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val description: String,
    val category: String,
    val laborCost: Double,
    val otherExpenses: Double,
    val unitsProduced: Double,
    val retailMarkupPercent: Double,
    val wholesaleMarkupPercent: Double,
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

@Entity(
    tableName = "materials",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["productId"])]
)
data class MaterialEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val productId: Long,
    val name: String,
    val quantity: Double,
    val unitPrice: Double,
    val totalCost: Double,
    val sortOrder: Int
)

data class ProductWithMaterials(
    @Embedded val product: ProductEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "productId"
    )
    val materials: List<MaterialEntity>
)

fun ProductWithMaterials.toDomain(): ProductRecord {
    return ProductRecord(
        id = product.id,
        name = product.name,
        description = product.description,
        category = product.category,
        laborCost = product.laborCost,
        otherExpenses = product.otherExpenses,
        unitsProduced = product.unitsProduced,
        retailMarkupPercent = product.retailMarkupPercent,
        wholesaleMarkupPercent = product.wholesaleMarkupPercent,
        materials = materials
            .sortedBy { it.sortOrder }
            .map {
                MaterialItem(
                    id = it.id,
                    name = it.name,
                    quantity = it.quantity,
                    unitPrice = it.unitPrice,
                    totalCost = it.totalCost
                )
            },
        materialsTotal = product.materialsTotal,
        totalProductionCost = product.totalProductionCost,
        unitCost = product.unitCost,
        retailPrice = product.retailPrice,
        wholesalePrice = product.wholesalePrice,
        retailProfitPerUnit = product.retailProfitPerUnit,
        wholesaleProfitPerUnit = product.wholesaleProfitPerUnit,
        createdAt = product.createdAt,
        updatedAt = product.updatedAt
    )
}

fun ProductRecord.toEntity(): ProductEntity {
    return ProductEntity(
        id = id,
        name = name,
        description = description,
        category = category,
        laborCost = laborCost,
        otherExpenses = otherExpenses,
        unitsProduced = unitsProduced,
        retailMarkupPercent = retailMarkupPercent,
        wholesaleMarkupPercent = wholesaleMarkupPercent,
        materialsTotal = materialsTotal,
        totalProductionCost = totalProductionCost,
        unitCost = unitCost,
        retailPrice = retailPrice,
        wholesalePrice = wholesalePrice,
        retailProfitPerUnit = retailProfitPerUnit,
        wholesaleProfitPerUnit = wholesaleProfitPerUnit,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
