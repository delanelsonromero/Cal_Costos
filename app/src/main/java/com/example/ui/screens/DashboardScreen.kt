package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.AppDefaults
import com.example.domain.AppSettings
import com.example.domain.CostCalculatorEngine
import com.example.domain.ProductRecord
import com.example.ui.components.BrandGradientHeaderBanner
import com.example.ui.components.EmptyCatalogCard
import com.example.ui.components.MetricHighlightCard
import com.example.ui.components.SectionCard
import com.example.ui.navigation.AppRoute
import com.example.ui.state.DashboardSummary

private data class QuickAccessModule(
    val route: AppRoute,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentIsTurquoise: Boolean,
    val testTag: String
)

@Composable
fun DashboardScreen(
    summary: DashboardSummary,
    settings: AppSettings,
    onNavigate: (AppRoute) -> Unit,
    onNewProduct: () -> Unit,
    onEditProduct: (ProductRecord) -> Unit,
    onExportProductPdf: (ProductRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val quickModules = listOf(
        QuickAccessModule(
            route = AppRoute.ProductCalculator,
            title = "Calculadora de costos",
            subtitle = "Materiales, producción y precios",
            icon = Icons.Rounded.Calculate,
            accentIsTurquoise = false,
            testTag = "quick_access_cost_calculator"
        ),
        QuickAccessModule(
            route = AppRoute.SavedProducts,
            title = "Mis productos",
            subtitle = "Catálogo guardado y búsqueda",
            icon = Icons.Rounded.Inventory2,
            accentIsTurquoise = true,
            testTag = "quick_access_saved_products"
        ),
        QuickAccessModule(
            route = AppRoute.Reports,
            title = "Informes y PDF",
            subtitle = "Fichas A4 para imprimir o enviar",
            icon = Icons.Rounded.Assessment,
            accentIsTurquoise = false,
            testTag = "quick_access_reports"
        ),
        QuickAccessModule(
            route = AppRoute.Settings,
            title = "Configuración",
            subtitle = "Emprendimiento, moneda y JSON",
            icon = Icons.Rounded.Settings,
            accentIsTurquoise = true,
            testTag = "quick_access_settings"
        )
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            BrandGradientHeaderBanner(
                visibleTitle = AppDefaults.VISIBLE_APP_TITLE,
                businessName = settings.businessName,
                subtitle = "Controlá costos reales, precios mayoristas y minoristas, tu catálogo y fichas A4."
            )
        }

        item {
            Button(
                onClick = onNewProduct,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 54.dp)
                    .testTag("dashboard_new_product_button"),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Calcular Nuevo Producto",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // KPI Indicators
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 600.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricHighlightCard(
                            title = "Productos guardados",
                            value = summary.savedCount.toString(),
                            subtitle = "Catálogo activo",
                            accentColor = MaterialTheme.colorScheme.primary,
                            icon = Icons.Rounded.Inventory2,
                            modifier = Modifier.weight(1f)
                        )
                        MetricHighlightCard(
                            title = "Costos registrados",
                            value = CostCalculatorEngine.formatCurrency(
                                summary.totalRegisteredCosts,
                                settings.currencySymbol
                            ),
                            subtitle = "Suma de lotes guardados",
                            accentColor = MaterialTheme.colorScheme.primary,
                            icon = Icons.Rounded.Payments,
                            modifier = Modifier.weight(1f)
                        )
                        MetricHighlightCard(
                            title = "Ganancia potencial",
                            value = CostCalculatorEngine.formatCurrency(
                                summary.totalEstimatedRetailProfit,
                                settings.currencySymbol
                            ),
                            subtitle = "Estimada venta minorista",
                            accentColor = MaterialTheme.colorScheme.secondary,
                            icon = Icons.Rounded.TrendingUp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricHighlightCard(
                                title = "Productos",
                                value = summary.savedCount.toString(),
                                subtitle = "Guardados",
                                accentColor = MaterialTheme.colorScheme.primary,
                                icon = Icons.Rounded.Inventory2,
                                modifier = Modifier.weight(1f)
                            )
                            MetricHighlightCard(
                                title = "Ganancia pot.",
                                value = CostCalculatorEngine.formatCurrency(
                                    summary.totalEstimatedRetailProfit,
                                    settings.currencySymbol
                                ),
                                subtitle = "Minorista est.",
                                accentColor = MaterialTheme.colorScheme.secondary,
                                icon = Icons.Rounded.TrendingUp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        MetricHighlightCard(
                            title = "Total de costos registrados",
                            value = CostCalculatorEngine.formatCurrency(
                                summary.totalRegisteredCosts,
                                settings.currencySymbol
                            ),
                            subtitle = "Inversión total acumulada en catálogo",
                            accentColor = MaterialTheme.colorScheme.primary,
                            icon = Icons.Rounded.Payments,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Quick Access Grid (4 modules)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Accesos Rápidos",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = if (maxWidth >= 900.dp) 4 else 2
                    val rows = quickModules.chunked(columns)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { mod ->
                                    QuickModuleCard(
                                        module = mod,
                                        onClick = { onNavigate(mod.route) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(columns - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent products
        item {
            if (summary.recentProducts.isEmpty()) {
                EmptyCatalogCard(
                    title = "Todavía no guardaste productos",
                    description = "Cargá tu primer producto en Mi Producto con telas, cierres y mano de obra para ver tus costos y precios al instante.",
                    buttonLabel = "Ir a Calculadora de Costos",
                    onActionClick = onNewProduct
                )
            } else {
                SectionCard(
                    title = "Últimos productos calculados",
                    subtitle = "Tocá cualquiera para editar o generar su ficha PDF",
                    icon = Icons.Rounded.Inventory2,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    headerAction = {
                        Surface(
                            onClick = { onNavigate(AppRoute.SavedProducts) },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .testTag("view_all_products_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Ver todos",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Ver todos los productos",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        summary.recentProducts.forEach { product ->
                            RecentProductRow(
                                product = product,
                                currencySymbol = settings.currencySymbol,
                                onEdit = { onEditProduct(product) },
                                onPdf = { onExportProductPdf(product) }
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun QuickModuleCard(
    module: QuickAccessModule,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (module.accentIsTurquoise) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = modifier
            .defaultMinSize(minHeight = 112.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag(module.testTag),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = module.icon,
                    contentDescription = module.title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = module.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RecentProductRow(
    product: ProductRecord,
    currencySymbol: String,
    onEdit: () -> Unit,
    onPdf: () -> Unit
) {
    Surface(
        onClick = onEdit,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .testTag("recent_product_row_${product.id}")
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
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Costo u.: ${CostCalculatorEngine.formatCurrency(product.unitCost, currencySymbol)} · Min: ${CostCalculatorEngine.formatCurrency(product.retailPrice, currencySymbol)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onPdf,
                modifier = Modifier.testTag("recent_product_pdf_${product.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PictureAsPdf,
                    contentDescription = "Generar PDF de ${product.name}",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
