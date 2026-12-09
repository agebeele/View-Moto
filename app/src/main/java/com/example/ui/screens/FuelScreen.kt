package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FuelEntry
import com.example.model.FuelStats
import com.example.model.MotoProfile
import com.example.ui.theme.SafeGreen
import java.util.Locale

@Composable
fun FuelScreen(
    profile: MotoProfile = MotoProfile(),
    fuelStats: FuelStats,
    fuelHistory: List<FuelEntry>,
    onAddFuelEntry: (Double, Double) -> Unit,
    onUpdateEstimatedEfficiency: (Double) -> Unit = {},
    onUpdateFuelEntry: (FuelEntry) -> Unit = {},
    onDeleteFuelEntry: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val accentColor = MaterialTheme.colorScheme.primary
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    var litersInput by remember { mutableStateOf("") }
    var costInput by remember { mutableStateOf("") }

    var showEditEfficiencyDialog by remember { mutableStateOf(false) }
    var customEfficiencyInput by remember { mutableStateOf(String.format(Locale.US, "%.1f", fuelStats.estimatedEfficiencyKmPerL)) }

    var editingFuelEntry by remember { mutableStateOf<FuelEntry?>(null) }
    var editLitersInput by remember { mutableStateOf("") }
    var editCostInput by remember { mutableStateOf("") }
    var editOdometerInput by remember { mutableStateOf("") }

    val totalSpent = fuelHistory.sumOf { it.costMxn }
    val totalLiters = fuelHistory.sumOf { it.liters }
    val avgCostPerLiter = if (totalLiters > 0) totalSpent / totalLiters else fuelStats.averageFuelPricePerLiter

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("fuel_screen")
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
                // LEFT PANE: Efficiency, Summary Stats & New Fuel Entry Form
                Column(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EfficiencyAndStatsSection(
                        fuelStats = fuelStats,
                        totalSpent = totalSpent,
                        totalLiters = totalLiters,
                        avgCostPerLiter = avgCostPerLiter,
                        accentColor = accentColor,
                        onEditEfficiency = {
                            customEfficiencyInput = String.format(Locale.US, "%.1f", fuelStats.estimatedEfficiencyKmPerL)
                            showEditEfficiencyDialog = true
                        }
                    )

                    RegisterFuelFormCard(
                        litersInput = litersInput,
                        costInput = costInput,
                        accentColor = accentColor,
                        onLitersChange = { litersInput = it },
                        onCostChange = { costInput = it },
                        onSave = {
                            val liters = litersInput.toDoubleOrNull() ?: 0.0
                            val cost = costInput.toDoubleOrNull() ?: 0.0
                            if (liters > 0.0 && cost > 0.0) {
                                onAddFuelEntry(liters, cost)
                                litersInput = ""
                                costInput = ""
                            }
                        }
                    )
                }

                // RIGHT PANE: Fuel History List
                LazyColumn(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "Historial de cargas (${fuelHistory.size})",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = textPrimary
                        )
                    }

                    if (fuelHistory.isEmpty()) {
                        item {
                            EmptyFuelHistoryCard(accentColor = accentColor)
                        }
                    } else {
                        items(fuelHistory) { entry ->
                            FuelHistoryEntryCard(
                                entry = entry,
                                accentColor = accentColor,
                                onEdit = {
                                    editingFuelEntry = entry
                                    editLitersInput = entry.liters.toString()
                                    editCostInput = entry.costMxn.toString()
                                    editOdometerInput = entry.odometerKm.toString()
                                },
                                onDelete = { onDeleteFuelEntry(entry.id) }
                            )
                        }
                    }

                    item {
                        Text(
                            text = if (profile.isConfigured) {
                                "${profile.nickname} · ${profile.brandModel} · MotoDash"
                            } else {
                                "MotoDash · Registra tu moto para personalizar"
                            },
                            fontSize = 11.sp,
                            color = textSecondary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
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
                    EfficiencyAndStatsSection(
                        fuelStats = fuelStats,
                        totalSpent = totalSpent,
                        totalLiters = totalLiters,
                        avgCostPerLiter = avgCostPerLiter,
                        accentColor = accentColor,
                        onEditEfficiency = {
                            customEfficiencyInput = String.format(Locale.US, "%.1f", fuelStats.estimatedEfficiencyKmPerL)
                            showEditEfficiencyDialog = true
                        }
                    )
                }

                item {
                    RegisterFuelFormCard(
                        litersInput = litersInput,
                        costInput = costInput,
                        accentColor = accentColor,
                        onLitersChange = { litersInput = it },
                        onCostChange = { costInput = it },
                        onSave = {
                            val liters = litersInput.toDoubleOrNull() ?: 0.0
                            val cost = costInput.toDoubleOrNull() ?: 0.0
                            if (liters > 0.0 && cost > 0.0) {
                                onAddFuelEntry(liters, cost)
                                litersInput = ""
                                costInput = ""
                            }
                        }
                    )
                }

                item {
                    Text(
                        text = "Historial de cargas (${fuelHistory.size})",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = textPrimary
                    )
                }

                if (fuelHistory.isEmpty()) {
                    item {
                        EmptyFuelHistoryCard(accentColor = accentColor)
                    }
                } else {
                    items(fuelHistory) { entry ->
                        FuelHistoryEntryCard(
                            entry = entry,
                            accentColor = accentColor,
                            onEdit = {
                                editingFuelEntry = entry
                                editLitersInput = entry.liters.toString()
                                editCostInput = entry.costMxn.toString()
                                editOdometerInput = entry.odometerKm.toString()
                            },
                            onDelete = { onDeleteFuelEntry(entry.id) }
                        )
                    }
                }

                item {
                    Text(
                        text = if (profile.isConfigured) {
                            "${profile.nickname} · ${profile.brandModel} · MotoDash"
                        } else {
                            "MotoDash · Registra tu moto para personalizar"
                        },
                        fontSize = 11.sp,
                        color = textSecondary,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
        }
    }

    // Modal: Configurar / Editar Rendimiento Estimado
    if (showEditEfficiencyDialog) {
        AlertDialog(
            onDismissRequest = { showEditEfficiencyDialog = false },
            title = {
                Text(
                    text = "Configurar Rendimiento Estimado",
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Introduce el rendimiento promedio en km por cada litro de gasolina:",
                        fontSize = 12.sp,
                        color = textSecondary
                    )

                    OutlinedTextField(
                        value = customEfficiencyInput,
                        onValueChange = { customEfficiencyInput = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Kilómetros por Litro (km/l)") },
                        placeholder = { Text("Ej. 26.5") },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = borderColor,
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = customEfficiencyInput.toDoubleOrNull()
                        if (parsed != null && parsed > 0.0) {
                            onUpdateEstimatedEfficiency(parsed)
                        }
                        showEditEfficiencyDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                ) {
                    Text("Guardar Rendimiento", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditEfficiencyDialog = false }) {
                    Text("Cancelar", color = textSecondary)
                }
            },
            containerColor = cardBg
        )
    }

    // Modal: Editar Registro de Combustible
    if (editingFuelEntry != null) {
        val entry = editingFuelEntry!!
        AlertDialog(
            onDismissRequest = { editingFuelEntry = null },
            title = {
                Text(
                    text = "Editar Carga de Gasolina",
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = editLitersInput,
                        onValueChange = { editLitersInput = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Litros") },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = borderColor,
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editCostInput,
                        onValueChange = { editCostInput = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Costo (MXN)") },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = borderColor,
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editOdometerInput,
                        onValueChange = { editOdometerInput = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Odómetro (km)") },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = borderColor,
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val liters = editLitersInput.toDoubleOrNull() ?: entry.liters
                        val cost = editCostInput.toDoubleOrNull() ?: entry.costMxn
                        val odo = editOdometerInput.toDoubleOrNull() ?: entry.odometerKm
                        onUpdateFuelEntry(
                            entry.copy(
                                liters = liters,
                                costMxn = cost,
                                odometerKm = odo
                            )
                        )
                        editingFuelEntry = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                ) {
                    Text("Actualizar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingFuelEntry = null }) {
                    Text("Cancelar", color = textSecondary)
                }
            },
            containerColor = cardBg
        )
    }
}

@Composable
private fun EfficiencyAndStatsSection(
    fuelStats: FuelStats,
    totalSpent: Double,
    totalLiters: Double,
    avgCostPerLiter: Double,
    accentColor: Color,
    onEditEfficiency: () -> Unit
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                .testTag("fuel_efficiency_card")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RENDIMIENTO ESTIMADO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = textSecondary,
                        letterSpacing = 1.2.sp
                    )

                    IconButton(
                        onClick = onEditEfficiency,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar rendimiento",
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (fuelStats.estimatedEfficiencyKmPerL > 0.0) {
                            String.format(Locale.US, "%.1f", fuelStats.estimatedEfficiencyKmPerL)
                        } else {
                            "--.-"
                        },
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Black,
                        color = textPrimary
                    )
                    Text(
                        text = "km/l",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (fuelStats.estimatedEfficiencyKmPerL > 0.0) {
                        "Toca para editar rendimiento >"
                    } else {
                        "Toca para configurar rendimiento estimado >"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    modifier = Modifier
                        .clickable { onEditEfficiency() }
                        .testTag("edit_efficiency_button")
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (fuelStats.estimatedEfficiencyKmPerL > 0.0) {
                        "Estimación para calcular autonomía y consumo por kilómetro recorrido."
                    } else {
                        "Aún no tienes rendimiento configurado. Ingrésalo manualmente o registra 2 cargas de gasolina."
                    },
                    fontSize = 12.sp,
                    color = textSecondary
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = cardBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("Total Cargado", fontSize = 10.sp, color = textSecondary)
                    Text(
                        text = "$${String.format(Locale.US, "%.0f", totalSpent)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = textPrimary
                    )
                }
            }
            Surface(
                color = cardBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("Litros Totales", fontSize = 10.sp, color = textSecondary)
                    Text(
                        text = "${String.format(Locale.US, "%.1f", totalLiters)} L",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = SafeGreen
                    )
                }
            }
            Surface(
                color = cardBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("Precio / Litro", fontSize = 10.sp, color = textSecondary)
                    Text(
                        text = if (avgCostPerLiter > 0.0) {
                            "$${String.format(Locale.US, "%.2f", avgCostPerLiter)}"
                        } else {
                            "$--"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = accentColor
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyFuelHistoryCard(accentColor: Color) {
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
            .testTag("empty_fuel_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Aún no registras cargas de gasolina",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
            Text(
                text = "Usa el formulario de arriba para guardar los litros y el monto que cargas. Con 2 registros calcularemos tu rendimiento real en km/l.",
                fontSize = 12.sp,
                color = textSecondary
            )
        }
    }
}

@Composable
private fun RegisterFuelFormCard(
    litersInput: String,
    costInput: String,
    accentColor: Color,
    onLitersChange: (String) -> Unit,
    onCostChange: (String) -> Unit,
    onSave: () -> Unit
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val inputBg = MaterialTheme.colorScheme.surfaceContainerHighest
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .testTag("register_fuel_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocalGasStation,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Registrar carga de gasolina",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = textPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = litersInput,
                onValueChange = { onLitersChange(it.filter { c -> c.isDigit() || c == '.' }) },
                label = { Text("Litros cargados") },
                placeholder = { Text("Ej. 9.50", color = textSecondary) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = borderColor,
                    focusedContainerColor = inputBg,
                    unfocusedContainerColor = inputBg,
                    focusedTextColor = textPrimary,
                    unfocusedTextColor = textPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fuel_liters_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = costInput,
                onValueChange = { onCostChange(it.filter { c -> c.isDigit() || c == '.' }) },
                label = { Text("Costo total (MXN)") },
                placeholder = { Text("Ej. 240.00", color = textSecondary) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = borderColor,
                    focusedContainerColor = inputBg,
                    unfocusedContainerColor = inputBg,
                    focusedTextColor = textPrimary,
                    unfocusedTextColor = textPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fuel_cost_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onSave,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_fuel_button")
            ) {
                Text(
                    text = "Guardar carga",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun FuelHistoryEntryCard(
    entry: FuelEntry,
    accentColor: Color,
    onEdit: () -> Unit,
    onDelete: () -> Unit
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
            .testTag("fuel_entry_${entry.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.dateDisplay,
                    fontSize = 12.sp,
                    color = textSecondary
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "${String.format(Locale.US, "%.2f", entry.liters)} L  ·  $${String.format(Locale.US, "%.2f", entry.costMxn)} MXN",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = textPrimary
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "Odómetro: ${String.format(Locale.US, "%.1f", entry.odometerKm)} km",
                    fontSize = 12.sp,
                    color = textSecondary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar carga",
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar carga",
                        tint = textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
