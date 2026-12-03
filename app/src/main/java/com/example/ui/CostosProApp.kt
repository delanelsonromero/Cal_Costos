package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.AppDefaults
import com.example.domain.AppSettings
import com.example.domain.ProductRecord
import com.example.pdf.PdfPrintAndShareHelper
import com.example.ui.components.PdfPreviewDialog
import com.example.ui.navigation.AppRoute
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ProductCalculatorScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SavedProductsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.state.CostosViewModel
import com.example.ui.state.UiEvent
import com.example.ui.theme.CostosProTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CostosProApp(viewModel: CostosViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val savedProducts by viewModel.savedProducts.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val dashboardSummary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val productForm by viewModel.productForm.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val categoryFilter by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var pdfPreviewProduct by remember { mutableStateOf<ProductRecord?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                is UiEvent.OpenPdfPreview -> {
                    pdfPreviewProduct = event.product
                }
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRouteName = navBackStackEntry?.destination?.route ?: AppRoute.Dashboard.route

    fun navigateTo(route: AppRoute) {
        navController.navigate(route.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    CostosProTheme(themeMode = settings.themeMode) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val isWideScreen = maxWidth >= 760.dp

            if (isWideScreen) {
                // Tablet / Desktop-like Sidebar + Main Panel
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    SideNavigationMenu(
                        currentRoute = currentRouteName,
                        businessName = settings.businessName,
                        onSelectRoute = ::navigateTo
                    )

                    Scaffold(
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.background,
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    ) { innerPadding ->
                        AppNavHost(
                            navController = navController,
                            viewModel = viewModel,
                            settings = settings,
                            savedProducts = savedProducts,
                            filteredProducts = filteredProducts,
                            dashboardSummary = dashboardSummary,
                            productForm = productForm,
                            searchQuery = searchQuery,
                            categoryFilter = categoryFilter,
                            onNavigate = ::navigateTo,
                            onDirectPrint = { product ->
                                PdfPrintAndShareHelper.printProductPdf(context, product, settings)
                            },
                            onSharePdf = { product ->
                                PdfPrintAndShareHelper.shareProductPdf(context, product, settings)
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            } else {
                // Mobile: Modal Drawer + TopAppBar + Bottom NavigationBar
                val mobileBottomRoutes = listOf(
                    AppRoute.Dashboard,
                    AppRoute.ProductCalculator,
                    AppRoute.SavedProducts,
                    AppRoute.Reports,
                    AppRoute.Settings
                )

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet(
                            drawerContainerColor = MaterialTheme.colorScheme.surface
                        ) {
                            DrawerMenuContent(
                                currentRoute = currentRouteName,
                                businessName = settings.businessName,
                                onSelectRoute = { route ->
                                    scope.launch { drawerState.close() }
                                    navigateTo(route)
                                }
                            )
                        }
                    }
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        topBar = {
                            TopAppBar(
                                title = {
                                    Column {
                                        Text(
                                            text = AppDefaults.VISIBLE_APP_TITLE,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = settings.businessName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                },
                                navigationIcon = {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("open_drawer_menu_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Menu,
                                            contentDescription = "Abrir menú de módulos"
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    titleContentColor = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        },
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                mobileBottomRoutes.forEach { route ->
                                    val selected = currentRouteName == route.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTo(route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) route.selectedIcon else route.unselectedIcon,
                                                contentDescription = route.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = route.shortLabel,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag("bottom_nav_${route.route}")
                                    )
                                }
                            }
                        },
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    ) { innerPadding ->
                        AppNavHost(
                            navController = navController,
                            viewModel = viewModel,
                            settings = settings,
                            savedProducts = savedProducts,
                            filteredProducts = filteredProducts,
                            dashboardSummary = dashboardSummary,
                            productForm = productForm,
                            searchQuery = searchQuery,
                            categoryFilter = categoryFilter,
                            onNavigate = ::navigateTo,
                            onDirectPrint = { product ->
                                PdfPrintAndShareHelper.printProductPdf(context, product, settings)
                            },
                            onSharePdf = { product ->
                                PdfPrintAndShareHelper.shareProductPdf(context, product, settings)
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }

            pdfPreviewProduct?.let { product ->
                PdfPreviewDialog(
                    product = product,
                    settings = settings,
                    onDismiss = { pdfPreviewProduct = null },
                    onPrintOrSavePdf = {
                        PdfPrintAndShareHelper.printProductPdf(context, product, settings)
                    },
                    onSharePdf = {
                        PdfPrintAndShareHelper.shareProductPdf(context, product, settings)
                    }
                )
            }
        }
    }
}

@Composable
private fun SideNavigationMenu(
    currentRoute: String,
    businessName: String,
    onSelectRoute: (AppRoute) -> Unit
) {
    Surface(
        modifier = Modifier
            .width(248.dp)
            .fillMaxHeight(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        DrawerMenuContent(
            currentRoute = currentRoute,
            businessName = businessName,
            onSelectRoute = onSelectRoute
        )
    }
}

@Composable
private fun DrawerMenuContent(
    currentRoute: String,
    businessName: String,
    onSelectRoute: (AppRoute) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = AppDefaults.VISIBLE_APP_TITLE,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = businessName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.SemiBold
            )
        }

        HorizontalDivider(modifier = Modifier.padding(bottom = 6.dp))

        AppRoute.entries.forEach { route ->
            val selected = currentRoute == route.route
            NavigationDrawerItem(
                label = {
                    Text(
                        text = route.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                selected = selected,
                onClick = { onSelectRoute(route) },
                icon = {
                    Icon(
                        imageVector = if (selected) route.selectedIcon else route.unselectedIcon,
                        contentDescription = route.label
                    )
                },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.testTag("drawer_nav_${route.route}")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun AppNavHost(
    navController: NavHostController,
    viewModel: CostosViewModel,
    settings: AppSettings,
    savedProducts: List<ProductRecord>,
    filteredProducts: List<ProductRecord>,
    dashboardSummary: com.example.ui.state.DashboardSummary,
    productForm: com.example.ui.state.ProductFormUiState,
    searchQuery: String,
    categoryFilter: String,
    onNavigate: (AppRoute) -> Unit,
    onDirectPrint: (ProductRecord) -> Unit,
    onSharePdf: (ProductRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.Dashboard.route,
        modifier = modifier.fillMaxSize()
    ) {
        composable(AppRoute.Dashboard.route) {
            DashboardScreen(
                summary = dashboardSummary,
                settings = settings,
                onNavigate = onNavigate,
                onNewProduct = {
                    viewModel.resetProductForm()
                    onNavigate(AppRoute.ProductCalculator)
                },
                onEditProduct = { product ->
                    viewModel.loadProductIntoCalculator(product)
                    onNavigate(AppRoute.ProductCalculator)
                },
                onExportProductPdf = { product ->
                    viewModel.requestPdfForSavedProduct(product)
                }
            )
        }

        composable(AppRoute.ProductCalculator.route) {
            ProductCalculatorScreen(
                formState = productForm,
                settings = settings,
                onNameChange = viewModel::updateProductName,
                onDescriptionChange = viewModel::updateProductDescription,
                onCategoryChange = viewModel::updateProductCategory,
                onLaborChange = viewModel::updateLaborCost,
                onOtherExpensesChange = viewModel::updateOtherExpenses,
                onUnitsChange = viewModel::updateUnitsProduced,
                onRetailMarkupChange = viewModel::updateRetailMarkup,
                onWholesaleMarkupChange = viewModel::updateWholesaleMarkup,
                onAddMaterial = viewModel::addMaterial,
                onUpdateMaterial = viewModel::updateMaterial,
                onDuplicateMaterial = viewModel::duplicateMaterial,
                onRemoveMaterial = viewModel::removeMaterial,
                onSaveProduct = viewModel::saveCurrentProduct,
                onPrintPdf = viewModel::requestPdfForCurrentProduct,
                onResetForm = viewModel::resetProductForm
            )
        }

        composable(AppRoute.SavedProducts.route) {
            SavedProductsScreen(
                allProducts = savedProducts,
                filteredProducts = filteredProducts,
                searchQuery = searchQuery,
                selectedCategory = categoryFilter,
                settings = settings,
                onSearchChange = viewModel::updateSearchQuery,
                onCategoryChange = viewModel::updateCategoryFilter,
                onOpenCalculator = { onNavigate(AppRoute.ProductCalculator) },
                onNewProduct = {
                    viewModel.resetProductForm()
                    onNavigate(AppRoute.ProductCalculator)
                },
                onEditProduct = { product ->
                    viewModel.loadProductIntoCalculator(product)
                    onNavigate(AppRoute.ProductCalculator)
                },
                onDuplicateProduct = viewModel::duplicateSavedProduct,
                onDeleteProduct = viewModel::deleteSavedProduct,
                onPrintPdf = viewModel::requestPdfForSavedProduct
            )
        }

        composable(AppRoute.Reports.route) {
            ReportsScreen(
                products = savedProducts,
                activeFormState = productForm,
                settings = settings,
                onExportCurrentCalculationPdf = viewModel::requestPdfForCurrentProduct,
                onPreviewProductPdf = viewModel::requestPdfForSavedProduct,
                onDirectPrintProduct = onDirectPrint,
                onShareProductPdf = onSharePdf,
                onGoToCalculator = { onNavigate(AppRoute.ProductCalculator) }
            )
        }

        composable(AppRoute.Settings.route) {
            SettingsScreen(
                settings = settings,
                savedProductsCount = savedProducts.size,
                onSaveSettings = viewModel::saveSettings,
                onExportJsonBackup = viewModel::generateJsonBackup,
                onImportJsonBackup = viewModel::restoreJsonBackup,
                onShowMessage = viewModel::showMessage
            )
        }
    }
}
