package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.domain.AppDefaults
import com.example.domain.AppSettings
import com.example.domain.CostCalculatorEngine
import com.example.domain.ThemeMode
import com.example.ui.components.DecimalInputField
import com.example.ui.components.SectionCard
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settings: AppSettings,
    savedProductsCount: Int,
    onSaveSettings: (AppSettings) -> Unit,
    onExportJsonBackup: suspend () -> String,
    onImportJsonBackup: (json: String, replaceExisting: Boolean) -> Unit,
    onShowMessage: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var businessName by remember(settings.businessName) { mutableStateOf(settings.businessName) }
    var currencyCode by remember(settings.currencyCode) { mutableStateOf(settings.currencyCode) }
    var currencySymbol by remember(settings.currencySymbol) { mutableStateOf(settings.currencySymbol) }
    var retailMarkupText by remember(settings.defaultRetailMarkup) {
        mutableStateOf(CostCalculatorEngine.formatInputNumber(settings.defaultRetailMarkup))
    }
    var wholesaleMarkupText by remember(settings.defaultWholesaleMarkup) {
        mutableStateOf(CostCalculatorEngine.formatInputNumber(settings.defaultWholesaleMarkup))
    }
    var contactInfo by remember(settings.contactInfo) { mutableStateOf(settings.contactInfo) }
    var themeMode by remember(settings.themeMode) { mutableStateOf(settings.themeMode) }

    var pendingImportJson by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(settings) {
        businessName = settings.businessName
        currencyCode = settings.currencyCode
        currencySymbol = settings.currencySymbol
        retailMarkupText = CostCalculatorEngine.formatInputNumber(settings.defaultRetailMarkup)
        wholesaleMarkupText = CostCalculatorEngine.formatInputNumber(settings.defaultWholesaleMarkup)
        contactInfo = settings.contactInfo
        themeMode = settings.themeMode
    }

    val retailParsed = CostCalculatorEngine.parseDecimalInput(retailMarkupText)
    val wholesaleParsed = CostCalculatorEngine.parseDecimalInput(wholesaleMarkupText)
    val retailError = when {
        retailParsed == null -> "Porcentaje inválido"
        retailParsed < 0.0 -> "No puede ser negativo"
        else -> null
    }
    val wholesaleError = when {
        wholesaleParsed == null -> "Porcentaje inválido"
        wholesaleParsed < 0.0 -> "No puede ser negativo"
        else -> null
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = onExportJsonBackup()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    onShowMessage("Copia de seguridad JSON exportada correctamente.", false)
                } catch (e: Exception) {
                    onShowMessage("No se pudo exportar el archivo: ${e.localizedMessage}", true)
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val content = context.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    }
                    if (content.isNullOrBlank()) {
                        onShowMessage("El archivo seleccionado está vacío.", true)
                    } else {
                        pendingImportJson = content
                    }
                } catch (e: Exception) {
                    onShowMessage("Error al leer el archivo: ${e.localizedMessage}", true)
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "CONFIGURACIÓN",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Personalizá los datos de tu emprendimiento, moneda, márgenes iniciales y copias de seguridad.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SectionCard(
                title = "Emprendimiento y contacto",
                subtitle = "Estos datos aparecen en la app y en el encabezado de cada PDF A4",
                icon = Icons.Rounded.Business,
                accentColor = MaterialTheme.colorScheme.primary
            ) {
                OutlinedTextField(
                    value = businessName,
                    onValueChange = { businessName = it },
                    label = { Text("Nombre del emprendimiento") },
                    placeholder = { Text("MR Confecciones") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_business_name_input"),
                    shape = MaterialTheme.shapes.small
                )

                OutlinedTextField(
                    value = contactInfo,
                    onValueChange = { contactInfo = it },
                    label = { Text("Datos de contacto (WhatsApp, Instagram, Dirección)") },
                    placeholder = { Text("Ej: WhatsApp +54 9 11 ... · @mrconfecciones") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_contact_input"),
                    shape = MaterialTheme.shapes.small
                )
            }
        }

        item {
            SectionCard(
                title = "Moneda",
                subtitle = "Formato argentino por defecto, símbolo configurable",
                icon = Icons.Rounded.CurrencyExchange,
                accentColor = MaterialTheme.colorScheme.secondary
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppDefaults.currencyPresets.forEach { preset ->
                        val selected = currencyCode == preset.code && currencySymbol == preset.symbol
                        FilterChip(
                            selected = selected,
                            onClick = {
                                currencyCode = preset.code
                                currencySymbol = preset.symbol
                            },
                            label = { Text("${preset.code} (${preset.symbol})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .testTag("currency_preset_${preset.code}")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = currencyCode,
                        onValueChange = { currencyCode = it },
                        label = { Text("Código") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small
                    )
                    OutlinedTextField(
                        value = currencySymbol,
                        onValueChange = { currencySymbol = it },
                        label = { Text("Símbolo visible") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_currency_symbol_input"),
                        shape = MaterialTheme.shapes.small
                    )
                }
            }
        }

        item {
            SectionCard(
                title = "Recargos predeterminados",
                subtitle = "Porcentajes iniciales al crear un producto nuevo",
                icon = Icons.Rounded.Percent,
                accentColor = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DecimalInputField(
                        value = wholesaleMarkupText,
                        onValueChange = { wholesaleMarkupText = it },
                        label = "Mayorista (%)",
                        suffixText = "%",
                        errorMessage = wholesaleError,
                        testTag = "settings_default_wholesale_input",
                        modifier = Modifier.weight(1f)
                    )
                    DecimalInputField(
                        value = retailMarkupText,
                        onValueChange = { retailMarkupText = it },
                        label = "Minorista (%)",
                        suffixText = "%",
                        errorMessage = retailError,
                        testTag = "settings_default_retail_input",
                        modifier = Modifier.weight(1f),
                        imeAction = ImeAction.Done
                    )
                }
            }
        }

        item {
            SectionCard(
                title = "Apariencia visual",
                subtitle = "Elegí el modo que te resulte más cómodo",
                icon = Icons.Rounded.Palette,
                accentColor = MaterialTheme.colorScheme.secondary
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = { themeMode = mode },
                            label = { Text(mode.label) },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .testTag("theme_mode_${mode.name}")
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    if (retailError == null && wholesaleError == null && retailParsed != null && wholesaleParsed != null) {
                        onSaveSettings(
                            AppSettings(
                                businessName = businessName.trim().ifBlank { AppDefaults.DEFAULT_BUSINESS_NAME },
                                currencyCode = currencyCode.trim().ifBlank { AppDefaults.DEFAULT_CURRENCY_CODE },
                                currencySymbol = currencySymbol.trim().ifBlank { AppDefaults.DEFAULT_CURRENCY_SYMBOL },
                                defaultRetailMarkup = retailParsed,
                                defaultWholesaleMarkup = wholesaleParsed,
                                contactInfo = contactInfo.trim(),
                                themeMode = themeMode
                            )
                        )
                    } else {
                        onShowMessage("Revisá los porcentajes predeterminados antes de guardar.", true)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 54.dp)
                    .testTag("save_settings_button"),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Guardar Configuración", style = MaterialTheme.typography.titleSmall)
            }
        }

        // JSON Backup & Restore section
        item {
            SectionCard(
                title = "Copia de seguridad (JSON)",
                subtitle = "Exportá o restaurá todos tus productos ($savedProductsCount guardados) sin depender de internet",
                icon = Icons.Rounded.Download,
                accentColor = MaterialTheme.colorScheme.secondary
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Guardá un archivo .json en tu dispositivo o Drive para resguardar tu catálogo y configuraciones ante cambios de equipo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val fileName = "mr_confecciones_respaldo.json"
                            exportLauncher.launch(fileName)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 50.dp)
                            .testTag("export_json_button"),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Exportar JSON")
                    }

                    OutlinedButton(
                        onClick = {
                            importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 50.dp)
                            .testTag("import_json_button"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Importar JSON")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    pendingImportJson?.let { jsonPayload ->
        AlertDialog(
            onDismissRequest = { pendingImportJson = null },
            title = { Text("Importar copia de seguridad") },
            text = {
                Text("¿Cómo querés restaurar los productos del archivo JSON?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportJsonBackup(jsonPayload, false)
                        pendingImportJson = null
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Sumar a los actuales")
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            onImportJsonBackup(jsonPayload, true)
                            pendingImportJson = null
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Reemplazar todo", color = MaterialTheme.colorScheme.error)
                    }
                    TextButton(
                        onClick = { pendingImportJson = null },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Cancelar")
                    }
                }
            }
        )
    }
}
