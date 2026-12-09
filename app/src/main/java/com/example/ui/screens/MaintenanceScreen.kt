package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ComponentInterval
import com.example.model.MotoProfile
import com.example.model.ServiceCategory
import com.example.model.ServiceRecord
import com.example.ui.theme.AlertRed
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.WarningAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private fun formatDateUtcMillis(millis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("es-MX")).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(millis))
}

private fun todayFormattedDate(): String {
    return SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("es-MX")).format(Date())
}

private fun parseDisplayDateToUtcMillis(dateText: String): Long? {
    val cleaned = dateText.replace(",", "").trim()
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("es-MX")).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return runCatching { formatter.parse(cleaned)?.time }.getOrNull()
}

@Composable
fun MaintenanceScreen(
    profile: MotoProfile,
    componentIntervals: List<ComponentInterval>,
    services: List<ServiceRecord>,
    searchQuery: String,
    selectedCategory: ServiceCategory,
    pdfSuccessToast: String?,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelect: (ServiceCategory) -> Unit,
    onUpdateOdometer: (Double) -> Unit,
    onAddService: (String, ServiceCategory, Double, String, String, Double) -> Unit,
    onUpdateComponentService: (
        intervalId: String,
        serviceDate: String,
        serviceKm: Double,
        intervalKm: Double?,
        alsoLogToHistory: Boolean,
        costMxn: Double
    ) -> Unit = { _, _, _, _, _, _ -> },
    onExportPdf: () -> Unit,
    onSendUrgentPushAlert: () -> Unit,
    onClearPdfToast: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val accentColor = MaterialTheme.colorScheme.primary
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    var showOdometerDialog by remember { mutableStateOf(false) }
    var showAddServiceDialog by remember { mutableStateOf(false) }
    var editingInterval by remember { mutableStateOf<ComponentInterval?>(null) }

    LaunchedEffect(pdfSuccessToast) {
        if (pdfSuccessToast != null) {
            Toast.makeText(context, pdfSuccessToast, Toast.LENGTH_LONG).show()
            onClearPdfToast()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("maintenance_screen")
    ) {
        val isLandscape = maxWidth > maxHeight && maxWidth >= 560.dp

        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // LEFT PANE: Header, Odometer, Actions & Component Intervals
                LazyColumn(
                    modifier = Modifier
                        .weight(0.45f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        MaintenanceTopSection(
                            profile = profile,
                            accentColor = accentColor,
                            onEditOdometer = { showOdometerDialog = true },
                            onExportPdf = onExportPdf,
                            onSendUrgentPushAlert = onSendUrgentPushAlert,
                            compact = true
                        )
                    }
                    if (profile.currentOdometerKm <= 0.0 || componentIntervals.none { it.isConfigured }) {
                        item {
                            MaintenanceSetupHintCard(
                                hasOdometer = profile.currentOdometerKm > 0.0,
                                accentColor = accentColor,
                                onEditOdometer = { showOdometerDialog = true }
                            )
                        }
                    }
                    item {
                        Text(
                            text = "ESTADO DE PRÓXIMOS CAMBIOS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = textSecondary,
                            letterSpacing = 1.2.sp
                        )
                    }
                    items(componentIntervals) { interval ->
                        ComponentIntervalCard(
                            interval = interval,
                            accentColor = accentColor,
                            onEditClick = { editingInterval = interval }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }

                // RIGHT PANE: Register Service + Search/Filter + Service History
                LazyColumn(
                    modifier = Modifier
                        .weight(0.55f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        ServiceHistoryControls(
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            accentColor = accentColor,
                            onAddServiceClick = { showAddServiceDialog = true },
                            onSearchQueryChange = onSearchQueryChange,
                            onCategorySelect = onCategorySelect
                        )
                    }

                    if (services.isEmpty()) {
                        item {
                            EmptyServiceHistoryCard(
                                hasActiveFilter = searchQuery.isNotBlank() || selectedCategory != ServiceCategory.TODOS,
                                accentColor = accentColor
                            )
                        }
                    } else {
                        items(services) { record ->
                            ServiceRecordCard(record = record, accentColor = accentColor)
                        }
                    }

                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    MaintenanceTopSection(
                        profile = profile,
                        accentColor = accentColor,
                        onEditOdometer = { showOdometerDialog = true },
                        onExportPdf = onExportPdf,
                        onSendUrgentPushAlert = onSendUrgentPushAlert,
                        compact = false
                    )
                }

                if (profile.currentOdometerKm <= 0.0 || componentIntervals.none { it.isConfigured }) {
                    item {
                        MaintenanceSetupHintCard(
                            hasOdometer = profile.currentOdometerKm > 0.0,
                            accentColor = accentColor,
                            onEditOdometer = { showOdometerDialog = true }
                        )
                    }
                }

                item {
                    Text(
                        text = "ESTADO DE PRÓXIMOS CAMBIOS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = textSecondary,
                        letterSpacing = 1.2.sp
                    )
                }

                items(componentIntervals) { interval ->
                    ComponentIntervalCard(
                        interval = interval,
                        accentColor = accentColor,
                        onEditClick = { editingInterval = interval }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    ServiceHistoryControls(
                        searchQuery = searchQuery,
                        selectedCategory = selectedCategory,
                        accentColor = accentColor,
                        onAddServiceClick = { showAddServiceDialog = true },
                        onSearchQueryChange = onSearchQueryChange,
                        onCategorySelect = onCategorySelect
                    )
                }

                if (services.isEmpty()) {
                    item {
                        EmptyServiceHistoryCard(
                            hasActiveFilter = searchQuery.isNotBlank() || selectedCategory != ServiceCategory.TODOS,
                            accentColor = accentColor
                        )
                    }
                } else {
                    items(services) { record ->
                        ServiceRecordCard(record = record, accentColor = accentColor)
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    // Dialog: Modificar Kilometraje
    if (showOdometerDialog) {
        var tempOdometer by remember { mutableStateOf(profile.currentOdometerKm.toInt().toString()) }
        AlertDialog(
            onDismissRequest = { showOdometerDialog = false },
            title = { Text("Modificar Kilometraje", fontWeight = FontWeight.Bold, color = textPrimary) },
            text = {
                Column {
                    Text("Ingresa la lectura actual del velocímetro físico de tu moto:", color = textSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = tempOdometer,
                        onValueChange = { tempOdometer = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Kilómetros totales") },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary,
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = borderColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val km = tempOdometer.toDoubleOrNull() ?: profile.currentOdometerKm
                        onUpdateOdometer(km)
                        showOdometerDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                ) {
                    Text("Guardar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOdometerDialog = false }) {
                    Text("Cancelar", color = textSecondary)
                }
            },
            containerColor = cardBg
        )
    }

    // Dialog: Registrar Servicio
    if (showAddServiceDialog) {
        AddServiceDialog(
            currentOdometerKm = profile.currentOdometerKm,
            accentColor = accentColor,
            onDismiss = { showAddServiceDialog = false },
            onConfirm = { title, cat, cost, notes, dateDisplay, odoKm ->
                onAddService(title, cat, cost, notes, dateDisplay, odoKm)
                showAddServiceDialog = false
            }
        )
    }

    // Dialog: Ajustar Fecha y Kilometraje de Servicio por Componente
    editingInterval?.let { selectedInterval ->
        EditComponentServiceDialog(
            interval = selectedInterval,
            currentOdometerKm = profile.currentOdometerKm,
            accentColor = accentColor,
            onDismiss = { editingInterval = null },
            onConfirm = { dateDisplay, serviceKm, intervalKm, alsoLogHistory, costMxn ->
                onUpdateComponentService(
                    selectedInterval.id,
                    dateDisplay,
                    serviceKm,
                    intervalKm,
                    alsoLogHistory,
                    costMxn
                )
                editingInterval = null
            }
        )
    }
}

@Composable
private fun MaintenanceTopSection(
    profile: MotoProfile,
    accentColor: Color,
    onEditOdometer: () -> Unit,
    onExportPdf: () -> Unit,
    onSendUrgentPushAlert: () -> Unit,
    compact: Boolean
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Centro de mantenimiento",
            fontSize = if (compact) 22.sp else 28.sp,
            fontWeight = FontWeight.Black,
            color = textPrimary,
            letterSpacing = (-0.5).sp
        )

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                .testTag("odometer_card")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "ODÓMETRO ESTIMADO",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = textSecondary,
                    letterSpacing = 1.2.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${String.format("%.1f", profile.currentOdometerKm)} km",
                    fontSize = if (compact) 28.sp else 34.sp,
                    fontWeight = FontWeight.Black,
                    color = textPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Modificar kilometraje >",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    modifier = Modifier
                        .clickable { onEditOdometer() }
                        .testTag("edit_odometer_button")
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onExportPdf,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("export_pdf_button")
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = "PDF",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Exportar PDF",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            OutlinedButton(
                onClick = onSendUrgentPushAlert,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = WarningAmber),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .border(1.dp, WarningAmber, RoundedCornerShape(16.dp))
                    .testTag("push_notification_alert_button")
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = "Push",
                    tint = WarningAmber,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Alerta Push",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = WarningAmber
                )
            }
        }
    }
}

@Composable
private fun ServiceHistoryControls(
    searchQuery: String,
    selectedCategory: ServiceCategory,
    accentColor: Color,
    onAddServiceClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelect: (ServiceCategory) -> Unit
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = onAddServiceClick,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("register_service_button")
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Registrar servicio",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Text(
            text = "Historial de servicios",
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = textPrimary
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Buscar por servicio, taller o notas...", color = textSecondary, fontSize = 13.sp) },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Search, contentDescription = "Buscar", tint = accentColor)
            },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentColor,
                unfocusedBorderColor = borderColor,
                focusedContainerColor = cardBg,
                unfocusedContainerColor = cardBg,
                focusedTextColor = textPrimary,
                unfocusedTextColor = textPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("service_search_input")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ServiceCategory.entries.forEach { category ->
                val isSelected = selectedCategory == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) accentColor else cardBg)
                        .border(1.dp, if (isSelected) accentColor else borderColor, RoundedCornerShape(12.dp))
                        .clickable { onCategorySelect(category) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("filter_chip_${category.name}")
                ) {
                    Text(
                        text = category.displayName,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color.White else textPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun MaintenanceSetupHintCard(
    hasOdometer: Boolean,
    accentColor: Color,
    onEditOdometer: () -> Unit
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .testTag("maintenance_setup_hint_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "CONFIGURA TU TALLER",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = accentColor,
                letterSpacing = 1.sp
            )
            Text(
                text = if (!hasOdometer) {
                    "1. Ingresa primero tu kilometraje actual arriba.\n2. Toca cada servicio de abajo para registrar cuándo lo hiciste y la app lo ajustará automáticamente."
                } else {
                    "Toca cualquier componente de abajo y presiona 'Configurar' para indicar la fecha y kilometraje de tu último servicio."
                },
                fontSize = 12.sp,
                color = textSecondary
            )
            if (!hasOdometer) {
                Text(
                    text = "Ingresar kilometraje actual >",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable { onEditOdometer() }
                        .padding(vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyServiceHistoryCard(
    hasActiveFilter: Boolean,
    accentColor: Color
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .testTag("empty_services_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (hasActiveFilter) {
                    "Sin coincidencias en tu búsqueda"
                } else {
                    "Aún no tienes servicios registrados"
                },
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
            Text(
                text = if (hasActiveFilter) {
                    "Prueba borrando el texto del buscador o cambiando el filtro de categoría."
                } else {
                    "Toca 'Registrar servicio' para guardar tus cambios de aceite, balatas, cadena y costos reales."
                },
                fontSize = 12.sp,
                color = textSecondary
            )
        }
    }
}

@Composable
fun ComponentIntervalCard(
    interval: ComponentInterval,
    accentColor: Color,
    onEditClick: () -> Unit = {}
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val progress = if (interval.isConfigured) {
        (1.0 - (interval.remainingKm / interval.intervalKm)).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (interval.isConfigured && interval.isUrgent) AlertRed.copy(alpha = 0.8f) else borderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable { onEditClick() }
            .testTag("interval_card_${interval.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = interval.name.uppercase(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = accentColor,
                    letterSpacing = 1.sp,
                    modifier = Modifier.weight(1f)
                )

                if (interval.isConfigured && interval.isUrgent) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Urgente",
                            tint = AlertRed,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("¡URGENTE!", fontSize = 11.sp, fontWeight = FontWeight.Black, color = AlertRed)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = when {
                    !interval.isConfigured -> "Sin registrar"
                    interval.remainingKm <= 0.0 -> "Servicio vencido (0 km)"
                    else -> "Faltan ${String.format("%.1f", interval.remainingKm)} km"
                },
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = when {
                    !interval.isConfigured -> textSecondary
                    interval.remainingKm <= 0.0 -> AlertRed
                    else -> textPrimary
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (interval.isConfigured && interval.isUrgent) AlertRed else accentColor,
                trackColor = borderColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = interval.recommendation,
                fontSize = 12.sp,
                color = when {
                    !interval.isConfigured -> textSecondary
                    interval.isUrgent -> AlertRed
                    else -> SafeGreen
                },
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (interval.isConfigured) {
                            "Último: ${interval.lastServiceDate} (${interval.lastServiceKm.toInt()} km)"
                        } else {
                            "Último: Sin registrar"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = textPrimary
                    )
                    Text(
                        text = if (interval.isConfigured) {
                            "Próx: ${interval.nextServiceKm.toInt()} km  ·  Cada ${interval.intervalKm.toInt()} km"
                        } else {
                            "Intervalo sugerido: cada ${interval.intervalKm.toInt()} km"
                        },
                        fontSize = 11.sp,
                        color = textSecondary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.14f))
                        .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .clickable { onEditClick() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("edit_interval_${interval.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Editar fecha de ${interval.name}",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (interval.isConfigured) "Fecha" else "Configurar",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }
        }
    }
}

@Composable
fun ServiceRecordCard(
    record: ServiceRecord,
    accentColor: Color
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .testTag("service_record_${record.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = record.dateDisplay,
                    fontSize = 12.sp,
                    color = textSecondary,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "$${String.format("%.2f", record.costMxn)} MXN",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = accentColor
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = record.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )

            if (record.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = record.notes,
                    fontSize = 12.sp,
                    color = textSecondary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Odómetro: ${record.odometerKm.toInt()} km  ·  ${record.workshopName}",
                fontSize = 11.sp,
                color = textSecondary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditComponentServiceDialog(
    interval: ComponentInterval,
    currentOdometerKm: Double,
    accentColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (
        serviceDate: String,
        serviceKm: Double,
        intervalKm: Double,
        alsoLogToHistory: Boolean,
        costMxn: Double
    ) -> Unit
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    var selectedDate by remember(interval.id) {
        mutableStateOf(if (interval.isConfigured) interval.lastServiceDate else todayFormattedDate())
    }
    var serviceKmText by remember(interval.id) {
        mutableStateOf(
            if (interval.isConfigured) {
                interval.lastServiceKm.toInt().toString()
            } else if (currentOdometerKm > 0.0) {
                currentOdometerKm.toInt().toString()
            } else {
                "0"
            }
        )
    }
    var intervalKmText by remember(interval.id) { mutableStateOf(interval.intervalKm.toInt().toString()) }
    var alsoLogToHistory by remember(interval.id) { mutableStateOf(false) }
    var costText by remember(interval.id) { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedServiceKm = serviceKmText.toDoubleOrNull() ?: interval.lastServiceKm
    val parsedIntervalKm = (intervalKmText.toDoubleOrNull() ?: interval.intervalKm).coerceAtLeast(100.0)
    val previewNextKm = parsedServiceKm + parsedIntervalKm
    val previewRemainingKm = (previewNextKm - currentOdometerKm).coerceAtLeast(0.0)
    val previewUrgent = previewRemainingKm <= 250.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "Ajustar Servicio",
                    fontWeight = FontWeight.Black,
                    color = textPrimary
                )
                Text(
                    text = interval.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Fecha en que realizaste este servicio",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .border(1.dp, accentColor, RoundedCornerShape(12.dp))
                            .clickable { showDatePicker = true }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("interval_date_picker_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "Seleccionar fecha",
                                tint = accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = selectedDate,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }
                        Text(
                            text = "Cambiar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }

                    OutlinedButton(
                        onClick = { selectedDate = todayFormattedDate() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("interval_date_today_chip")
                    ) {
                        Text("Hoy", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(
                    value = serviceKmText,
                    onValueChange = { serviceKmText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Kilometraje cuando se realizó (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = borderColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("interval_service_km_input")
                )

                Text(
                    text = "Usar odómetro actual (${currentOdometerKm.toInt()} km)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { serviceKmText = currentOdometerKm.toInt().toString() }
                        .padding(vertical = 12.dp, horizontal = 4.dp)
                        .testTag("interval_use_current_odo_chip")
                )

                OutlinedTextField(
                    value = intervalKmText,
                    onValueChange = { intervalKmText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Intervalo de cambio (cada X km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = borderColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("interval_cycle_km_input")
                )

                // Live auto-recalculation preview
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            (if (previewUrgent) AlertRed else SafeGreen).copy(alpha = 0.12f)
                        )
                        .border(
                            1.dp,
                            (if (previewUrgent) AlertRed else SafeGreen).copy(alpha = 0.4f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        text = "AJUSTE AUTOMÁTICO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = textSecondary,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Próximo cambio a los ${previewNextKm.toInt()} km",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Text(
                        text = if (previewRemainingKm <= 0.0) {
                            "Con tu odómetro (${currentOdometerKm.toInt()} km): ¡Servicio vencido!"
                        } else {
                            "Con tu odómetro (${currentOdometerKm.toInt()} km): Faltan ${String.format("%.1f", previewRemainingKm)} km"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (previewUrgent) AlertRed else SafeGreen
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Registrar en historial",
                        fontSize = 13.sp,
                        color = textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = alsoLogToHistory,
                        onCheckedChange = { alsoLogToHistory = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accentColor),
                        modifier = Modifier.testTag("interval_log_history_switch")
                    )
                }

                if (alsoLogToHistory) {
                    OutlinedTextField(
                        value = costText,
                        onValueChange = { costText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Costo del servicio (MXN)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary,
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = borderColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("interval_cost_input")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cost = costText.toDoubleOrNull() ?: 0.0
                    onConfirm(
                        selectedDate,
                        parsedServiceKm,
                        parsedIntervalKm,
                        alsoLogToHistory,
                        cost
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_interval_service_button")
            ) {
                Text("Guardar Ajuste", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancelar", color = textSecondary)
            }
        },
        containerColor = cardBg
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = parseDisplayDateToUtcMillis(selectedDate)
                ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = formatDateUtcMillis(millis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Aceptar", color = accentColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar", color = textSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddServiceDialog(
    currentOdometerKm: Double,
    accentColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (String, ServiceCategory, Double, String, String, Double) -> Unit
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ServiceCategory.ACEITE) }
    var serviceDate by remember { mutableStateOf(todayFormattedDate()) }
    var odometerText by remember { mutableStateOf(if (currentOdometerKm > 0.0) currentOdometerKm.toInt().toString() else "") }
    var costText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var expandedDropdown by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Nuevo Servicio", fontWeight = FontWeight.Black, color = textPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Descripción del servicio") },
                    placeholder = { Text("ej. Cambio de Aceite y Filtro") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = borderColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = expandedDropdown,
                    onExpandedChange = { expandedDropdown = !expandedDropdown }
                ) {
                    OutlinedTextField(
                        value = selectedCategory.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoría de Servicio") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary,
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = borderColor
                        ),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false }
                    ) {
                        ServiceCategory.entries.filter { it != ServiceCategory.TODOS }.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.displayName) },
                                onClick = {
                                    selectedCategory = cat
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }

                // Fecha del servicio
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .border(1.dp, accentColor, RoundedCornerShape(12.dp))
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("add_service_date_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Fecha del servicio",
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Fecha: $serviceDate",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                    }
                    Text(
                        text = "Cambiar",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }

                OutlinedTextField(
                    value = odometerText,
                    onValueChange = { odometerText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Kilometraje del servicio (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = borderColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_service_odometer_input")
                )

                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Costo Total (MXN)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = borderColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas técnicas o taller") },
                    placeholder = { Text("ej. Marca de repuesto, garantía...") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = borderColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val cost = costText.toDoubleOrNull() ?: 0.0
                        val odoKm = odometerText.toDoubleOrNull() ?: currentOdometerKm
                        onConfirm(title, selectedCategory, cost, notes, serviceDate, odoKm)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = accentColor)
            ) {
                Text("Guardar Registro", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = textSecondary)
            }
        },
        containerColor = cardBg
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = parseDisplayDateToUtcMillis(serviceDate)
                ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            serviceDate = formatDateUtcMillis(millis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Aceptar", color = accentColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar", color = textSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
