package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.AppDefaults
import com.example.domain.AppSettings
import com.example.domain.CostCalculatorEngine
import com.example.domain.ProductRecord
import com.example.ui.components.EmptyCatalogCard

@Composable
fun SavedProductsScreen(
    allProducts: List<ProductRecord>,
    filteredProducts: List<ProductRecord>,
    searchQuery: String,
    selectedCategory: String,
    settings: AppSettings,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onOpenCalculator: () -> Unit,
    onNewProduct: () -> Unit,
    onEditProduct: (ProductRecord) -> Unit,
    onDuplicateProduct: (ProductRecord) -> Unit,
    onDeleteProduct: (ProductRecord) -> Unit,
    onPrintPdf: (ProductRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    var productToDelete by remember { mutableStateOf<ProductRecord?>(null) }
    var productToInspect by remember { mutableStateOf<ProductRecord?>(null) }

    val availableCategories = remember(allProducts) {
        val dynamic = allProducts.map { it.category }.filter { it.isNotBlank() }
        listOf("Todas") + (AppDefaults.defaultCategories + dynamic).distinct()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "MIS PRODUCTOS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${allProducts.size} productos guardados en ${settings.businessName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onOpenCalculator,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("saved_products_calculator_button"),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            Icons.Rounded.Calculate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Calculadora",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Button(
                        onClick = onNewProduct,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("saved_products_new_button"),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Nuevo")
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                label = { Text("Buscar por nombre o descripción") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Buscar") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("products_search_input"),
                shape = MaterialTheme.shapes.small
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableCategories.forEach { cat ->
                    val selected = selectedCategory.equals(cat, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { onCategoryChange(cat) },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("filter_category_$cat")
                    )
                }
            }
        }

        if (filteredProducts.isEmpty()) {
            item {
                if (allProducts.isEmpty()) {
                    EmptyCatalogCard(
                        title = "Tu catálogo está vacío",
                        description = "Calculá un producto en Mi Producto y guardalo para consultarlo, duplicarlo o imprimir su ficha PDF cuando quieras.",
                        buttonLabel = "Crear primer producto",
                        onActionClick = onNewProduct
                    )
                } else {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Sin resultados para este filtro",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Probá cambiar el texto de búsqueda o seleccionar \"Todas\" las categorías.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = {
                                    onSearchChange("")
                                    onCategoryChange("Todas")
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Restablecer filtros")
                            }
                        }
                    }
                }
            }
        } else {
            items(filteredProducts, key = { it.id }) { product ->
                SavedProductCard(
                    product = product,
                    currencySymbol = settings.currencySymbol,
                    onInspect = { productToInspect = product },
                    onEdit = { onEditProduct(product) },
                    onDuplicate = { onDuplicateProduct(product) },
                    onDelete = { productToDelete = product },
                    onPdf = { onPrintPdf(product) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    productToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text("Eliminar producto") },
            text = {
                Text("¿Querés eliminar \"${target.name}\" de tu catálogo? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(target)
                        productToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("confirm_delete_product_button")
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { productToDelete = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    productToInspect?.let { detail ->
        ProductDetailDialog(
            product = detail,
            currencySymbol = settings.currencySymbol,
            onDismiss = { productToInspect = null },
            onEdit = {
                productToInspect = null
                onEditProduct(detail)
            },
            onPrintPdf = {
                productToInspect = null
                onPrintPdf(detail)
            }
        )
    }
}

@Composable
private fun SavedProductCard(
    product: ProductRecord,
    currencySymbol: String,
    onInspect: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onPdf: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_product_card_${product.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = product.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Creado: ${CostCalculatorEngine.formatDate(product.createdAt)} · ${product.materials.size} mat. · ${CostCalculatorEngine.formatDecimal(product.unitsProduced, 2)} u.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryBadge(
                    label = "Costo u.",
                    value = CostCalculatorEngine.formatCurrency(product.unitCost, currencySymbol),
                    modifier = Modifier.weight(1f)
                )
                SummaryBadge(
                    label = "Mayorista",
                    value = CostCalculatorEngine.formatCurrency(product.wholesalePrice, currencySymbol),
                    modifier = Modifier.weight(1f)
                )
                SummaryBadge(
                    label = "Minorista",
                    value = CostCalculatorEngine.formatCurrency(product.retailPrice, currencySymbol),
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider()

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onInspect,
                        modifier = Modifier.testTag("inspect_product_${product.id}")
                    ) {
                        Icon(
                            Icons.Rounded.Visibility,
                            contentDescription = "Ver detalle de ${product.name}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_product_${product.id}")
                    ) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = "Editar ${product.name}",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onDuplicate,
                        modifier = Modifier.testTag("duplicate_product_${product.id}")
                    ) {
                        Icon(
                            Icons.Rounded.ContentCopy,
                            contentDescription = "Duplicar ${product.name}",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_product_${product.id}")
                    ) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = "Eliminar ${product.name}",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("calculate_product_${product.id}"),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            Icons.Rounded.Calculate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Calcular",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Button(
                        onClick = onPdf,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("pdf_product_${product.id}"),
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PDF")
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryBadge(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProductDetailDialog(
    product: ProductRecord,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onPrintPdf: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(product.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${product.category} · ${CostCalculatorEngine.formatDate(product.createdAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (product.description.isNotBlank()) {
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "Materiales (${product.materials.size}): ${CostCalculatorEngine.formatCurrency(product.materialsTotal, currencySymbol)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                product.materials.take(5).forEach { mat ->
                    Text(
                        text = "• ${mat.name}: ${CostCalculatorEngine.formatDecimal(mat.quantity, 2)} × ${CostCalculatorEngine.formatCurrency(mat.unitPrice, currencySymbol)} = ${CostCalculatorEngine.formatCurrency(mat.totalCost, currencySymbol)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (product.materials.size > 5) {
                    Text(
                        text = "... y ${product.materials.size - 5} materiales más",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text("Mano de obra: ${CostCalculatorEngine.formatCurrency(product.laborCost, currencySymbol)}", style = MaterialTheme.typography.bodySmall)
                Text("Otros gastos: ${CostCalculatorEngine.formatCurrency(product.otherExpenses, currencySymbol)}", style = MaterialTheme.typography.bodySmall)
                Text("Costo total (${CostCalculatorEngine.formatDecimal(product.unitsProduced, 2)} u.): ${CostCalculatorEngine.formatCurrency(product.totalProductionCost, currencySymbol)}", style = MaterialTheme.typography.titleSmall)
                Text("Costo unitario: ${CostCalculatorEngine.formatCurrency(product.unitCost, currencySymbol)}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Text("Mayorista: ${CostCalculatorEngine.formatCurrency(product.wholesalePrice, currencySymbol)} (Ganancia ${CostCalculatorEngine.formatCurrency(product.wholesaleProfitPerUnit, currencySymbol)}/u)", style = MaterialTheme.typography.bodySmall)
                Text("Minorista: ${CostCalculatorEngine.formatCurrency(product.retailPrice, currencySymbol)} (Ganancia ${CostCalculatorEngine.formatCurrency(product.retailProfitPerUnit, currencySymbol)}/u)", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                onClick = onPrintPdf,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("IMPRIMIR / PDF")
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = onEdit,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Editar")
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Cerrar")
                }
            }
        }
    )
}
