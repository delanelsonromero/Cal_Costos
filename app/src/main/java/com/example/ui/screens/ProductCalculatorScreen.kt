package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Inventory
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.AppDefaults
import com.example.domain.AppSettings
import com.example.domain.CostCalculatorEngine
import com.example.ui.components.DecimalInputField
import com.example.ui.components.MarkupExplanationCard
import com.example.ui.components.MetricHighlightCard
import com.example.ui.components.SectionCard
import com.example.ui.state.MaterialRowUiState
import com.example.ui.state.ProductFormUiState

@Composable
fun ProductCalculatorScreen(
    formState: ProductFormUiState,
    settings: AppSettings,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onLaborChange: (String) -> Unit,
    onOtherExpensesChange: (String) -> Unit,
    onUnitsChange: (String) -> Unit,
    onRetailMarkupChange: (String) -> Unit,
    onWholesaleMarkupChange: (String) -> Unit,
    onAddMaterial: (name: String, qty: String, price: String) -> Unit,
    onUpdateMaterial: (localId: Long, name: String, qty: String, price: String) -> Unit,
    onDuplicateMaterial: (Long) -> Unit,
    onRemoveMaterial: (Long) -> Unit,
    onSaveProduct: () -> Unit,
    onPrintPdf: () -> Unit,
    onResetForm: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMaterialDialog by remember { mutableStateOf(false) }
    var editingMaterial by remember { mutableStateOf<MaterialRowUiState?>(null) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 880.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MI PRODUCTO",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (formState.editingProductId == 0L) {
                                "Nuevo cálculo de producción · ${settings.businessName}"
                            } else {
                                "Editando producto guardado · ${settings.businessName}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onResetForm,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("reset_product_form_button"),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Nuevo")
                    }
                }
            }

            if (isWideLayout) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1.1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ProductInfoSection(
                                formState = formState,
                                settings = settings,
                                onNameChange = onNameChange,
                                onDescriptionChange = onDescriptionChange,
                                onCategoryChange = onCategoryChange,
                                onLaborChange = onLaborChange,
                                onOtherExpensesChange = onOtherExpensesChange,
                                onUnitsChange = onUnitsChange
                            )
                            MaterialsSection(
                                materials = formState.materials,
                                materialsTotal = formState.calculation.materialsTotal,
                                currencySymbol = settings.currencySymbol,
                                onOpenAddDialog = {
                                    editingMaterial = null
                                    showMaterialDialog = true
                                },
                                onEditMaterial = { row ->
                                    editingMaterial = row
                                    showMaterialDialog = true
                                },
                                onDuplicateMaterial = onDuplicateMaterial,
                                onRemoveMaterial = onRemoveMaterial
                            )
                        }

                        Column(
                            modifier = Modifier.weight(0.9f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            PricingSection(
                                formState = formState,
                                onRetailMarkupChange = onRetailMarkupChange,
                                onWholesaleMarkupChange = onWholesaleMarkupChange
                            )
                            ResultsSummarySection(
                                formState = formState,
                                currencySymbol = settings.currencySymbol,
                                onSaveProduct = onSaveProduct,
                                onPrintPdf = onPrintPdf
                            )
                        }
                    }
                }
            } else {
                item {
                    ProductInfoSection(
                        formState = formState,
                        settings = settings,
                        onNameChange = onNameChange,
                        onDescriptionChange = onDescriptionChange,
                        onCategoryChange = onCategoryChange,
                        onLaborChange = onLaborChange,
                        onOtherExpensesChange = onOtherExpensesChange,
                        onUnitsChange = onUnitsChange
                    )
                }

                item {
                    MaterialsSection(
                        materials = formState.materials,
                        materialsTotal = formState.calculation.materialsTotal,
                        currencySymbol = settings.currencySymbol,
                        onOpenAddDialog = {
                            editingMaterial = null
                            showMaterialDialog = true
                        },
                        onEditMaterial = { row ->
                            editingMaterial = row
                            showMaterialDialog = true
                        },
                        onDuplicateMaterial = onDuplicateMaterial,
                        onRemoveMaterial = onRemoveMaterial
                    )
                }

                item {
                    PricingSection(
                        formState = formState,
                        onRetailMarkupChange = onRetailMarkupChange,
                        onWholesaleMarkupChange = onWholesaleMarkupChange
                    )
                }

                item {
                    ResultsSummarySection(
                        formState = formState,
                        currencySymbol = settings.currencySymbol,
                        onSaveProduct = onSaveProduct,
                        onPrintPdf = onPrintPdf
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showMaterialDialog) {
        MaterialEditorDialog(
            initial = editingMaterial,
            currencySymbol = settings.currencySymbol,
            onDismiss = { showMaterialDialog = false },
            onConfirm = { name, qty, price ->
                val currentEditing = editingMaterial
                if (currentEditing == null) {
                    onAddMaterial(name, qty, price)
                } else {
                    onUpdateMaterial(currentEditing.localId, name, qty, price)
                }
                showMaterialDialog = false
            }
        )
    }
}

@Composable
private fun ProductInfoSection(
    formState: ProductFormUiState,
    settings: AppSettings,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onLaborChange: (String) -> Unit,
    onOtherExpensesChange: (String) -> Unit,
    onUnitsChange: (String) -> Unit
) {
    SectionCard(
        title = "Datos del producto y costos fijos",
        subtitle = "Ingresá los datos básicos, mano de obra y unidades del lote",
        icon = Icons.Rounded.Inventory,
        accentColor = MaterialTheme.colorScheme.primary
    ) {
        OutlinedTextField(
            value = formState.name,
            onValueChange = onNameChange,
            label = { Text("Nombre del producto *") },
            placeholder = { Text("Ej: Mochila Urbana Cordura") },
            isError = formState.nameError != null,
            supportingText = formState.nameError?.let { err ->
                { Text(err, color = MaterialTheme.colorScheme.error) }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("product_name_input"),
            shape = MaterialTheme.shapes.small
        )

        OutlinedTextField(
            value = formState.description,
            onValueChange = onDescriptionChange,
            label = { Text("Descripción (opcional)") },
            placeholder = { Text("Medidas, terminación o detalles de confección") },
            minLines = 2,
            maxLines = 3,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("product_description_input"),
            shape = MaterialTheme.shapes.small
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Category,
                    contentDescription = "Categoría",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Categoría",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppDefaults.defaultCategories.forEach { cat ->
                    val selected = formState.category.equals(cat, ignoreCase = true)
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
                            .testTag("category_chip_$cat")
                    )
                }
            }
            OutlinedTextField(
                value = formState.category,
                onValueChange = onCategoryChange,
                label = { Text("Categoría personalizada") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_category_input"),
                shape = MaterialTheme.shapes.small
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DecimalInputField(
                value = formState.laborCostInput,
                onValueChange = onLaborChange,
                label = "Mano de obra",
                prefixText = settings.currencySymbol,
                errorMessage = formState.laborError,
                testTag = "product_labor_input",
                modifier = Modifier.weight(1f)
            )
            DecimalInputField(
                value = formState.otherExpensesInput,
                onValueChange = onOtherExpensesChange,
                label = "Otros gastos",
                prefixText = settings.currencySymbol,
                errorMessage = formState.otherExpensesError,
                testTag = "product_other_expenses_input",
                modifier = Modifier.weight(1f)
            )
        }

        DecimalInputField(
            value = formState.unitsProducedInput,
            onValueChange = onUnitsChange,
            label = "Cantidad de unidades producidas",
            suffixText = "unidades",
            placeholderText = "1",
            errorMessage = formState.unitsError,
            helperText = "Se usa para dividir el costo total y obtener el costo por unidad",
            testTag = "product_units_input",
            imeAction = ImeAction.Done
        )
    }
}

@Composable
private fun MaterialsSection(
    materials: List<MaterialRowUiState>,
    materialsTotal: Double,
    currencySymbol: String,
    onOpenAddDialog: () -> Unit,
    onEditMaterial: (MaterialRowUiState) -> Unit,
    onDuplicateMaterial: (Long) -> Unit,
    onRemoveMaterial: (Long) -> Unit
) {
    SectionCard(
        title = "Materiales utilizados",
        subtitle = "Ejemplo: Cordura 0,20 × $ 4.500 = $ 900,00",
        icon = Icons.Rounded.Handyman,
        accentColor = MaterialTheme.colorScheme.secondary,
        headerAction = {
            Button(
                onClick = onOpenAddDialog,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("add_material_button"),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Agregar")
            }
        }
    ) {
        if (materials.isEmpty()) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Sin materiales agregados todavía",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tocá \"Agregar\" para cargar telas, cierres, hilos, herrajes o insumos. Podés editar, duplicar o quitar cada uno.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                materials.forEach { item ->
                    MaterialItemCard(
                        item = item,
                        currencySymbol = currencySymbol,
                        onEdit = { onEditMaterial(item) },
                        onDuplicate = { onDuplicateMaterial(item.localId) },
                        onDelete = { onRemoveMaterial(item.localId) }
                    )
                }
            }
        }

        HorizontalDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Total materiales (${materials.size})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = CostCalculatorEngine.formatCurrency(materialsTotal, currencySymbol),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.testTag("materials_total_text")
            )
        }
    }
}

@Composable
private fun MaterialItemCard(
    item: MaterialRowUiState,
    currencySymbol: String,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    val hasError = item.nameError != null || item.quantityError != null || item.unitPriceError != null
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            1.dp,
            if (hasError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.name.ifBlank { "Material sin nombre" },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val qtyParsed = CostCalculatorEngine.parseDecimalInput(item.quantityInput) ?: 0.0
                val priceParsed = CostCalculatorEngine.parseDecimalInput(item.unitPriceInput) ?: 0.0
                Text(
                    text = "${CostCalculatorEngine.formatDecimal(qtyParsed, 2)} × ${CostCalculatorEngine.formatCurrency(priceParsed, currencySymbol)} = ${CostCalculatorEngine.formatCurrency(item.computedTotal, currencySymbol)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
                AnimatedVisibility(visible = hasError) {
                    Text(
                        text = listOfNotNull(item.nameError, item.quantityError, item.unitPriceError).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_material_${item.localId}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Editar ${item.name}",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onDuplicate,
                    modifier = Modifier.testTag("duplicate_material_${item.localId}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Duplicar ${item.name}",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_material_${item.localId}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Eliminar ${item.name}",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun PricingSection(
    formState: ProductFormUiState,
    onRetailMarkupChange: (String) -> Unit,
    onWholesaleMarkupChange: (String) -> Unit
) {
    SectionCard(
        title = "Precio de venta y ganancias",
        subtitle = "Definí porcentajes independientes para venta minorista y mayorista",
        icon = Icons.Rounded.Sell,
        accentColor = MaterialTheme.colorScheme.primary
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DecimalInputField(
                value = formState.wholesaleMarkupInput,
                onValueChange = onWholesaleMarkupChange,
                label = "Ganancia mayorista",
                suffixText = "%",
                errorMessage = formState.wholesaleMarkupError,
                testTag = "wholesale_markup_input",
                modifier = Modifier.weight(1f)
            )
            DecimalInputField(
                value = formState.retailMarkupInput,
                onValueChange = onRetailMarkupChange,
                label = "Ganancia minorista",
                suffixText = "%",
                errorMessage = formState.retailMarkupError,
                testTag = "retail_markup_input",
                modifier = Modifier.weight(1f),
                imeAction = ImeAction.Done
            )
        }

        MarkupExplanationCard(
            retailMarkupPercent = formState.retailMarkupInput,
            wholesaleMarkupPercent = formState.wholesaleMarkupInput,
            retailMarginOnPrice = formState.calculation.retailMarginOnFinalPricePercent,
            wholesaleMarginOnPrice = formState.calculation.wholesaleMarginOnFinalPricePercent
        )
    }
}

@Composable
private fun ResultsSummarySection(
    formState: ProductFormUiState,
    currencySymbol: String,
    onSaveProduct: () -> Unit,
    onPrintPdf: () -> Unit
) {
    val calc = formState.calculation

    SectionCard(
        title = "Resultados en tiempo real",
        subtitle = if (calc.isValid) "Valores actualizados automáticamente" else "Corregí los campos inválidos para calcular",
        icon = Icons.Rounded.TrendingUp,
        accentColor = MaterialTheme.colorScheme.secondary
    ) {
        // 9 Highlighted Result Cards requested in Module 3
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricHighlightCard(
                    title = "Costo materiales",
                    value = CostCalculatorEngine.formatCurrency(calc.materialsTotal, currencySymbol),
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                MetricHighlightCard(
                    title = "Mano de obra",
                    value = CostCalculatorEngine.formatCurrency(calc.laborCost, currencySymbol),
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricHighlightCard(
                    title = "Otros gastos",
                    value = CostCalculatorEngine.formatCurrency(calc.otherExpenses, currencySymbol),
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                MetricHighlightCard(
                    title = "Costo total",
                    value = CostCalculatorEngine.formatCurrency(calc.totalProductionCost, currencySymbol),
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    modifier = Modifier.weight(1f)
                )
            }

            MetricHighlightCard(
                title = "Costo por unidad",
                value = CostCalculatorEngine.formatCurrency(calc.unitCost, currencySymbol),
                subtitle = "Base para aplicar los recargos mayorista y minorista",
                accentColor = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                icon = Icons.Rounded.AttachMoney,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricHighlightCard(
                    title = "Precio mayorista",
                    value = CostCalculatorEngine.formatCurrency(calc.wholesalePrice, currencySymbol),
                    subtitle = "Recargo +${formState.wholesaleMarkupInput.ifBlank { "0" }}%",
                    accentColor = MaterialTheme.colorScheme.secondary,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    icon = Icons.Rounded.Storefront,
                    modifier = Modifier.weight(1f)
                )
                MetricHighlightCard(
                    title = "Precio minorista",
                    value = CostCalculatorEngine.formatCurrency(calc.retailPrice, currencySymbol),
                    subtitle = "Recargo +${formState.retailMarkupInput.ifBlank { "0" }}%",
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    icon = Icons.Rounded.Sell,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricHighlightCard(
                    title = "Ganancia mayorista / u.",
                    value = CostCalculatorEngine.formatCurrency(calc.wholesaleProfitPerUnit, currencySymbol),
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                MetricHighlightCard(
                    title = "Ganancia minorista / u.",
                    value = CostCalculatorEngine.formatCurrency(calc.retailProfitPerUnit, currencySymbol),
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onSaveProduct,
                enabled = !formState.isSaving,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("save_product_button"),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (formState.editingProductId == 0L) "Guardar" else "Actualizar",
                    style = MaterialTheme.typography.titleSmall
                )
            }

            Button(
                onClick = onPrintPdf,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("print_pdf_button"),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) {
                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "IMPRIMIR / PDF",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun MaterialEditorDialog(
    initial: MaterialRowUiState?,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, qty: String, price: String) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var qty by remember(initial) { mutableStateOf(initial?.quantityInput ?: "") }
    var price by remember(initial) { mutableStateOf(initial?.unitPriceInput ?: "") }
    var attemptedSubmit by remember { mutableStateOf(false) }

    val parsedQty = CostCalculatorEngine.parseDecimalInput(qty)
    val parsedPrice = CostCalculatorEngine.parseDecimalInput(price)

    val nameError = if (attemptedSubmit && name.isBlank()) "Ingresá el nombre del material" else null
    val qtyError = when {
        qty.isBlank() && attemptedSubmit -> "Ingresá la cantidad"
        qty.isNotBlank() && parsedQty == null -> "Número inválido"
        parsedQty != null && parsedQty < 0.0 -> "No se permiten cantidades negativas"
        else -> null
    }
    val priceError = when {
        price.isBlank() && attemptedSubmit -> "Ingresá el precio unitario"
        price.isNotBlank() && parsedPrice == null -> "Número inválido"
        parsedPrice != null && parsedPrice < 0.0 -> "No se permiten precios negativos"
        else -> null
    }

    val liveTotal = if (parsedQty != null && parsedPrice != null && parsedQty >= 0.0 && parsedPrice >= 0.0) {
        CostCalculatorEngine.calculateMaterialCost(parsedQty, parsedPrice)
    } else {
        0.0
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Agregar material" else "Editar material",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del material *") },
                    placeholder = { Text("Ej: Cordura, Silver, Cierre") },
                    isError = nameError != null,
                    supportingText = nameError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_material_name_input"),
                    shape = MaterialTheme.shapes.small
                )
                DecimalInputField(
                    value = qty,
                    onValueChange = { qty = it },
                    label = "Cantidad utilizada *",
                    placeholderText = "Ej: 0,20",
                    errorMessage = qtyError,
                    testTag = "dialog_material_qty_input"
                )
                DecimalInputField(
                    value = price,
                    onValueChange = { price = it },
                    label = "Precio por unidad *",
                    prefixText = currencySymbol,
                    placeholderText = "Ej: 4500",
                    errorMessage = priceError,
                    testTag = "dialog_material_price_input",
                    imeAction = ImeAction.Done
                )

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Costo total del material",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = CostCalculatorEngine.formatCurrency(liveTotal, currencySymbol),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    attemptedSubmit = true
                    val validName = name.isNotBlank()
                    val validQty = parsedQty != null && parsedQty >= 0.0
                    val validPrice = parsedPrice != null && parsedPrice >= 0.0
                    if (validName && validQty && validPrice) {
                        onConfirm(name, qty, price)
                    }
                },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("dialog_confirm_material_button")
            ) {
                Text(if (initial == null) "Agregar" else "Guardar cambios")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Cancelar")
            }
        }
    )
}
