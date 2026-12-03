package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.AppSettings
import com.example.domain.CostCalculatorEngine
import com.example.domain.ProductRecord
import com.example.ui.components.EmptyCatalogCard
import com.example.ui.components.SectionCard
import com.example.ui.state.ProductFormUiState

@Composable
fun ReportsScreen(
    products: List<ProductRecord>,
    activeFormState: ProductFormUiState,
    settings: AppSettings,
    onExportCurrentCalculationPdf: () -> Unit,
    onPreviewProductPdf: (ProductRecord) -> Unit,
    onDirectPrintProduct: (ProductRecord) -> Unit,
    onShareProductPdf: (ProductRecord) -> Unit,
    onGoToCalculator: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "INFORMES Y PDF A4",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Generá fichas de costos y precios listas para imprimir en tamaño A4 o compartir con clientes y socios.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Current active calculator draft card
        item {
            SectionCard(
                title = "Cálculo activo en Mi Producto",
                subtitle = if (activeFormState.name.isBlank()) {
                    "Todavía no ingresaste un nombre en la calculadora"
                } else {
                    "${activeFormState.name} · Costo u.: ${CostCalculatorEngine.formatCurrency(activeFormState.calculation.unitCost, settings.currencySymbol)}"
                },
                icon = Icons.Rounded.Calculate,
                accentColor = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onExportCurrentCalculationPdf,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 50.dp)
                            .testTag("reports_export_current_pdf_button"),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("IMPRIMIR / PDF")
                    }
                    OutlinedButton(
                        onClick = onGoToCalculator,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 50.dp)
                            .testTag("reports_go_to_calc_button"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("Editar")
                    }
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Assessment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Fichas de productos guardados (${products.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        if (products.isEmpty()) {
            item {
                EmptyCatalogCard(
                    title = "No hay fichas guardadas",
                    description = "Guardá al menos un producto desde Mi Producto para tener su ficha A4 disponible aquí en cualquier momento.",
                    buttonLabel = "Ir a Mi Producto",
                    onActionClick = onGoToCalculator
                )
            }
        } else {
            items(products, key = { it.id }) { product ->
                ReportProductItemCard(
                    product = product,
                    settings = settings,
                    onPreview = { onPreviewProductPdf(product) },
                    onDirectPrint = { onDirectPrintProduct(product) },
                    onShare = { onShareProductPdf(product) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ReportProductItemCard(
    product: ProductRecord,
    settings: AppSettings,
    onPreview: () -> Unit,
    onDirectPrint: () -> Unit,
    onShare: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("report_card_${product.id}")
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${product.category} · ${CostCalculatorEngine.formatShortDate(product.updatedAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = CostCalculatorEngine.formatCurrency(product.retailPrice, settings.currencySymbol),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "Costo total: ${CostCalculatorEngine.formatCurrency(product.totalProductionCost, settings.currencySymbol)} · Unitario: ${CostCalculatorEngine.formatCurrency(product.unitCost, settings.currencySymbol)} · Mayorista: ${CostCalculatorEngine.formatCurrency(product.wholesalePrice, settings.currencySymbol)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onPreview,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("report_preview_${product.id}"),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text("Vista previa")
                }
                OutlinedButton(
                    onClick = onShare,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("report_share_${product.id}"),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Compartir PDF de ${product.name}")
                }
                Button(
                    onClick = onDirectPrint,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("report_print_${product.id}"),
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF A4")
                }
            }
        }
    }
}
