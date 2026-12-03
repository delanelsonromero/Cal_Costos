package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.backup.BackupImportResult
import com.example.data.repository.CostosRepository
import com.example.domain.AppDefaults
import com.example.domain.AppSettings
import com.example.domain.CostCalculatorEngine
import com.example.domain.MaterialItem
import com.example.domain.ProductCalculationResult
import com.example.domain.ProductRecord
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MaterialRowUiState(
    val localId: Long,
    val name: String = "",
    val quantityInput: String = "",
    val unitPriceInput: String = "",
    val quantityError: String? = null,
    val unitPriceError: String? = null,
    val nameError: String? = null,
    val computedTotal: Double = 0.0
)

data class ProductFormUiState(
    val editingProductId: Long = 0L,
    val createdAt: Long = 0L,
    val name: String = "",
    val description: String = "",
    val category: String = AppDefaults.defaultCategories.first(),
    val laborCostInput: String = "0",
    val otherExpensesInput: String = "0",
    val unitsProducedInput: String = "1",
    val retailMarkupInput: String = "100",
    val wholesaleMarkupInput: String = "50",
    val materials: List<MaterialRowUiState> = emptyList(),
    val nameError: String? = null,
    val laborError: String? = null,
    val otherExpensesError: String? = null,
    val unitsError: String? = null,
    val retailMarkupError: String? = null,
    val wholesaleMarkupError: String? = null,
    val calculation: ProductCalculationResult = ProductCalculationResult(isValid = true),
    val isSaving: Boolean = false
)

data class DashboardSummary(
    val savedCount: Int = 0,
    val totalRegisteredCosts: Double = 0.0,
    val totalEstimatedRetailProfit: Double = 0.0,
    val recentProducts: List<ProductRecord> = emptyList()
)

sealed interface UiEvent {
    data class ShowMessage(val message: String, val isError: Boolean = false) : UiEvent
    data class OpenPdfPreview(val product: ProductRecord) : UiEvent
}

class CostosViewModel(
    private val repository: CostosRepository
) : ViewModel() {

    private var nextMaterialLocalId = 1L

    val settings: StateFlow<AppSettings> = repository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings()
        )

    val savedProducts: StateFlow<List<ProductRecord>> = repository.productsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val dashboardSummary: StateFlow<DashboardSummary> = savedProducts
        .combine(settings) { products, _ ->
            val totalCosts = CostCalculatorEngine.round2(products.sumOf { it.totalProductionCost })
            val totalProfit = CostCalculatorEngine.round2(
                products.sumOf { it.retailProfitPerUnit * it.unitsProduced }
            )
            DashboardSummary(
                savedCount = products.size,
                totalRegisteredCosts = totalCosts,
                totalEstimatedRetailProfit = totalProfit,
                recentProducts = products.take(5)
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DashboardSummary()
        )

    private val _productForm = MutableStateFlow(ProductFormUiState())
    val productForm: StateFlow<ProductFormUiState> = _productForm.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow("Todas")
    val selectedCategoryFilter: StateFlow<String> = _selectedCategoryFilter.asStateFlow()

    val filteredProducts: StateFlow<List<ProductRecord>> = combine(
        savedProducts,
        _searchQuery,
        _selectedCategoryFilter
    ) { products, query, category ->
        val cleanQuery = query.trim().lowercase()
        products.filter { item ->
            val matchesCategory = category == "Todas" || item.category.equals(category, ignoreCase = true)
            val matchesQuery = cleanQuery.isEmpty() ||
                item.name.lowercase().contains(cleanQuery) ||
                item.description.lowercase().contains(cleanQuery) ||
                item.category.lowercase().contains(cleanQuery)
            matchesCategory && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _events = MutableSharedFlow<UiEvent>()
    val events = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            val initialSettings = repository.settingsFlow.first()
            _productForm.update { state ->
                if (state.editingProductId == 0L && state.name.isBlank() && state.materials.isEmpty()) {
                    recalculateProductForm(
                        state.copy(
                            retailMarkupInput = CostCalculatorEngine.formatInputNumber(initialSettings.defaultRetailMarkup),
                            wholesaleMarkupInput = CostCalculatorEngine.formatInputNumber(initialSettings.defaultWholesaleMarkup)
                        )
                    )
                } else {
                    recalculateProductForm(state)
                }
            }
        }
    }

    // region Product Calculator Actions

    fun updateProductName(value: String) {
        _productForm.update { state ->
            recalculateProductForm(
                state.copy(
                    name = value,
                    nameError = if (value.isBlank() && state.nameError != null) "Ingresá el nombre del producto." else null
                )
            )
        }
    }

    fun updateProductDescription(value: String) {
        _productForm.update { it.copy(description = value) }
    }

    fun updateProductCategory(value: String) {
        _productForm.update { it.copy(category = value) }
    }

    fun updateLaborCost(value: String) {
        _productForm.update { recalculateProductForm(it.copy(laborCostInput = value)) }
    }

    fun updateOtherExpenses(value: String) {
        _productForm.update { recalculateProductForm(it.copy(otherExpensesInput = value)) }
    }

    fun updateUnitsProduced(value: String) {
        _productForm.update { recalculateProductForm(it.copy(unitsProducedInput = value)) }
    }

    fun updateRetailMarkup(value: String) {
        _productForm.update { recalculateProductForm(it.copy(retailMarkupInput = value)) }
    }

    fun updateWholesaleMarkup(value: String) {
        _productForm.update { recalculateProductForm(it.copy(wholesaleMarkupInput = value)) }
    }

    fun addMaterial(name: String, quantityInput: String, unitPriceInput: String) {
        val localId = nextMaterialLocalId++
        val newRow = MaterialRowUiState(
            localId = localId,
            name = name.trim(),
            quantityInput = quantityInput.trim(),
            unitPriceInput = unitPriceInput.trim()
        )
        _productForm.update { state ->
            recalculateProductForm(state.copy(materials = state.materials + newRow))
        }
    }

    fun updateMaterial(localId: Long, name: String, quantityInput: String, unitPriceInput: String) {
        _productForm.update { state ->
            val updated = state.materials.map { row ->
                if (row.localId == localId) {
                    row.copy(
                        name = name.trim(),
                        quantityInput = quantityInput.trim(),
                        unitPriceInput = unitPriceInput.trim()
                    )
                } else {
                    row
                }
            }
            recalculateProductForm(state.copy(materials = updated))
        }
    }

    fun duplicateMaterial(localId: Long) {
        _productForm.update { state ->
            val index = state.materials.indexOfFirst { it.localId == localId }
            if (index == -1) return@update state
            val original = state.materials[index]
            val copy = original.copy(
                localId = nextMaterialLocalId++,
                name = if (original.name.isBlank()) "Material (Copia)" else "${original.name} (Copia)"
            )
            val mutable = state.materials.toMutableList()
            mutable.add(index + 1, copy)
            recalculateProductForm(state.copy(materials = mutable))
        }
    }

    fun removeMaterial(localId: Long) {
        _productForm.update { state ->
            recalculateProductForm(
                state.copy(materials = state.materials.filterNot { it.localId == localId })
            )
        }
    }

    fun resetProductForm() {
        val currentSettings = settings.value
        _productForm.value = recalculateProductForm(
            ProductFormUiState(
                retailMarkupInput = CostCalculatorEngine.formatInputNumber(currentSettings.defaultRetailMarkup),
                wholesaleMarkupInput = CostCalculatorEngine.formatInputNumber(currentSettings.defaultWholesaleMarkup)
            )
        )
    }

    fun loadProductIntoCalculator(record: ProductRecord) {
        val rows = record.materials.map { item ->
            MaterialRowUiState(
                localId = nextMaterialLocalId++,
                name = item.name,
                quantityInput = CostCalculatorEngine.formatInputNumber(item.quantity),
                unitPriceInput = CostCalculatorEngine.formatInputNumber(item.unitPrice),
                computedTotal = item.totalCost
            )
        }
        _productForm.value = recalculateProductForm(
            ProductFormUiState(
                editingProductId = record.id,
                createdAt = record.createdAt,
                name = record.name,
                description = record.description,
                category = record.category,
                laborCostInput = CostCalculatorEngine.formatInputNumber(record.laborCost),
                otherExpensesInput = CostCalculatorEngine.formatInputNumber(record.otherExpenses),
                unitsProducedInput = CostCalculatorEngine.formatInputNumber(record.unitsProduced),
                retailMarkupInput = CostCalculatorEngine.formatInputNumber(record.retailMarkupPercent),
                wholesaleMarkupInput = CostCalculatorEngine.formatInputNumber(record.wholesaleMarkupPercent),
                materials = rows
            )
        )
    }

    fun saveCurrentProduct() {
        val current = recalculateProductForm(_productForm.value)
        if (current.name.isBlank()) {
            _productForm.value = current.copy(nameError = "No podés guardar un producto sin nombre.")
            viewModelScope.launch {
                _events.emit(UiEvent.ShowMessage("Ingresá el nombre del producto antes de guardar.", isError = true))
            }
            return
        }

        val record = buildValidatedRecord(current)
        if (record == null) {
            _productForm.value = current
            viewModelScope.launch {
                _events.emit(UiEvent.ShowMessage("Revisá los valores marcados con error antes de guardar.", isError = true))
            }
            return
        }

        viewModelScope.launch {
            _productForm.update { it.copy(isSaving = true) }
            val savedId = repository.saveProduct(record)
            val savedRecord = repository.getProductById(savedId) ?: record.copy(id = savedId)
            _productForm.update {
                it.copy(
                    editingProductId = savedId,
                    createdAt = savedRecord.createdAt,
                    isSaving = false
                )
            }
            _events.emit(UiEvent.ShowMessage("Producto \"${savedRecord.name}\" guardado correctamente."))
        }
    }

    fun requestPdfForCurrentProduct() {
        val current = recalculateProductForm(_productForm.value)
        if (current.name.isBlank()) {
            _productForm.value = current.copy(nameError = "Ingresá un nombre para generar la ficha PDF.")
            viewModelScope.launch {
                _events.emit(UiEvent.ShowMessage("Ingresá el nombre del producto para generar el PDF.", isError = true))
            }
            return
        }

        val record = buildValidatedRecord(current)
        if (record == null) {
            _productForm.value = current
            viewModelScope.launch {
                _events.emit(UiEvent.ShowMessage("Corregí los errores numéricos antes de exportar el PDF.", isError = true))
            }
            return
        }

        viewModelScope.launch {
            _events.emit(UiEvent.OpenPdfPreview(record))
        }
    }

    fun requestPdfForSavedProduct(record: ProductRecord) {
        viewModelScope.launch {
            _events.emit(UiEvent.OpenPdfPreview(record))
        }
    }

    private fun buildValidatedRecord(state: ProductFormUiState): ProductRecord? {
        if (state.name.isBlank() ||
            state.laborError != null ||
            state.otherExpensesError != null ||
            state.unitsError != null ||
            state.retailMarkupError != null ||
            state.wholesaleMarkupError != null ||
            state.materials.any { it.nameError != null || it.quantityError != null || it.unitPriceError != null } ||
            !state.calculation.isValid
        ) {
            return null
        }

        val labor = CostCalculatorEngine.parseDecimalInput(state.laborCostInput) ?: 0.0
        val other = CostCalculatorEngine.parseDecimalInput(state.otherExpensesInput) ?: 0.0
        val units = CostCalculatorEngine.parseDecimalInput(state.unitsProducedInput) ?: return null
        val retailPct = CostCalculatorEngine.parseDecimalInput(state.retailMarkupInput) ?: 0.0
        val wholesalePct = CostCalculatorEngine.parseDecimalInput(state.wholesaleMarkupInput) ?: 0.0

        val materialItems = state.materials.map { row ->
            val qty = CostCalculatorEngine.parseDecimalInput(row.quantityInput) ?: 0.0
            val price = CostCalculatorEngine.parseDecimalInput(row.unitPriceInput) ?: 0.0
            MaterialItem(
                name = row.name.ifBlank { "Material" },
                quantity = qty,
                unitPrice = price,
                totalCost = CostCalculatorEngine.calculateMaterialCost(qty, price)
            )
        }

        val now = System.currentTimeMillis()
        return ProductRecord(
            id = state.editingProductId,
            name = state.name.trim(),
            description = state.description.trim(),
            category = state.category.ifBlank { "Otros" },
            laborCost = CostCalculatorEngine.round2(labor),
            otherExpenses = CostCalculatorEngine.round2(other),
            unitsProduced = units,
            retailMarkupPercent = CostCalculatorEngine.round2(retailPct),
            wholesaleMarkupPercent = CostCalculatorEngine.round2(wholesalePct),
            materials = materialItems,
            materialsTotal = state.calculation.materialsTotal,
            totalProductionCost = state.calculation.totalProductionCost,
            unitCost = state.calculation.unitCost,
            retailPrice = state.calculation.retailPrice,
            wholesalePrice = state.calculation.wholesalePrice,
            retailProfitPerUnit = state.calculation.retailProfitPerUnit,
            wholesaleProfitPerUnit = state.calculation.wholesaleProfitPerUnit,
            createdAt = if (state.createdAt == 0L) now else state.createdAt,
            updatedAt = now
        )
    }

    private fun recalculateProductForm(state: ProductFormUiState): ProductFormUiState {
        val validatedMaterials = state.materials.map { row ->
            val nameErr = if (row.name.isBlank()) "Ingresá el nombre del material" else null
            val qty = if (row.quantityInput.isBlank()) 0.0 else CostCalculatorEngine.parseDecimalInput(row.quantityInput)
            val price = if (row.unitPriceInput.isBlank()) 0.0 else CostCalculatorEngine.parseDecimalInput(row.unitPriceInput)

            val qtyErr = when {
                row.quantityInput.isBlank() -> "Ingresá cantidad"
                qty == null -> "Número inválido"
                qty < 0.0 -> "No puede ser negativa"
                else -> null
            }
            val priceErr = when {
                row.unitPriceInput.isBlank() -> "Ingresá precio"
                price == null -> "Número inválido"
                price < 0.0 -> "No puede ser negativo"
                else -> null
            }

            val total = if (qty != null && price != null && qty >= 0.0 && price >= 0.0) {
                CostCalculatorEngine.calculateMaterialCost(qty, price)
            } else {
                0.0
            }

            row.copy(
                nameError = nameErr,
                quantityError = qtyErr,
                unitPriceError = priceErr,
                computedTotal = total
            )
        }

        val laborVal = if (state.laborCostInput.isBlank()) 0.0 else CostCalculatorEngine.parseDecimalInput(state.laborCostInput)
        val laborErr = when {
            laborVal == null -> "Ingresá un número válido"
            laborVal < 0.0 -> "No se permiten montos negativos"
            else -> null
        }

        val otherVal = if (state.otherExpensesInput.isBlank()) 0.0 else CostCalculatorEngine.parseDecimalInput(state.otherExpensesInput)
        val otherErr = when {
            otherVal == null -> "Ingresá un número válido"
            otherVal < 0.0 -> "No se permiten montos negativos"
            else -> null
        }

        val unitsVal = CostCalculatorEngine.parseDecimalInput(state.unitsProducedInput)
        val unitsErr = when {
            state.unitsProducedInput.isBlank() -> "Ingresá las unidades"
            unitsVal == null -> "Ingresá un número válido"
            unitsVal < 0.0 -> "No se permiten cantidades negativas"
            unitsVal == 0.0 -> "Debe ser mayor a 0 (no se puede dividir por cero)"
            else -> null
        }

        val retailVal = if (state.retailMarkupInput.isBlank()) 0.0 else CostCalculatorEngine.parseDecimalInput(state.retailMarkupInput)
        val retailErr = when {
            retailVal == null -> "Porcentaje inválido"
            retailVal < 0.0 -> "No puede ser negativo"
            else -> null
        }

        val wholesaleVal = if (state.wholesaleMarkupInput.isBlank()) 0.0 else CostCalculatorEngine.parseDecimalInput(state.wholesaleMarkupInput)
        val wholesaleErr = when {
            wholesaleVal == null -> "Porcentaje inválido"
            wholesaleVal < 0.0 -> "No puede ser negativo"
            else -> null
        }

        val materialItemsForCalc = validatedMaterials.map {
            MaterialItem(
                name = it.name,
                quantity = CostCalculatorEngine.parseDecimalInput(it.quantityInput)?.coerceAtLeast(0.0) ?: 0.0,
                unitPrice = CostCalculatorEngine.parseDecimalInput(it.unitPriceInput)?.coerceAtLeast(0.0) ?: 0.0,
                totalCost = it.computedTotal
            )
        }

        val calc = if (laborErr == null && otherErr == null && unitsErr == null &&
            retailErr == null && wholesaleErr == null && unitsVal != null
        ) {
            CostCalculatorEngine.calculateProductSummary(
                materials = materialItemsForCalc,
                laborCost = laborVal ?: 0.0,
                otherExpenses = otherVal ?: 0.0,
                unitsProduced = unitsVal,
                retailMarkupPercent = retailVal ?: 0.0,
                wholesaleMarkupPercent = wholesaleVal ?: 0.0
            )
        } else {
            ProductCalculationResult(
                materialsTotal = CostCalculatorEngine.round2(materialItemsForCalc.sumOf { it.totalCost }),
                isValid = false
            )
        }

        return state.copy(
            materials = validatedMaterials,
            laborError = laborErr,
            otherExpensesError = otherErr,
            unitsError = unitsErr,
            retailMarkupError = retailErr,
            wholesaleMarkupError = wholesaleErr,
            calculation = calc
        )
    }

    // endregion

    // region Saved Products Actions

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateCategoryFilter(category: String) {
        _selectedCategoryFilter.value = category
    }

    fun duplicateSavedProduct(product: ProductRecord) {
        viewModelScope.launch {
            repository.duplicateProduct(product)
            _events.emit(UiEvent.ShowMessage("Se duplicó \"${product.name}\"."))
        }
    }

    fun deleteSavedProduct(product: ProductRecord) {
        viewModelScope.launch {
            repository.deleteProduct(product.id)
            if (_productForm.value.editingProductId == product.id) {
                _productForm.update { it.copy(editingProductId = 0L, createdAt = 0L) }
            }
            _events.emit(UiEvent.ShowMessage("Se eliminó \"${product.name}\"."))
        }
    }

    // endregion

    // region Settings & Backup Actions

    fun saveSettings(updated: AppSettings) {
        viewModelScope.launch {
            repository.updateSettings(updated)
            _events.emit(UiEvent.ShowMessage("Configuración guardada para ${updated.businessName}."))
        }
    }

    suspend fun generateJsonBackup(): String {
        return repository.exportBackupJson()
    }

    fun restoreJsonBackup(jsonString: String, replaceExisting: Boolean) {
        viewModelScope.launch {
            when (val result = repository.importBackupJson(jsonString, replaceExisting)) {
                is BackupImportResult.Success -> {
                    val count = result.products.size
                    val modeText = if (replaceExisting) "reemplazando el catálogo" else "agregados al catálogo"
                    _events.emit(
                        UiEvent.ShowMessage("Respaldo importado: $count productos $modeText.")
                    )
                }
                is BackupImportResult.Error -> {
                    _events.emit(UiEvent.ShowMessage(result.message, isError = true))
                }
            }
        }
    }

    fun showMessage(message: String, isError: Boolean = false) {
        viewModelScope.launch {
            _events.emit(UiEvent.ShowMessage(message, isError))
        }
    }

    // endregion
}
