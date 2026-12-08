package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TripRecord
import com.example.ui.components.LiveRouteMap
import com.example.ui.theme.SafeGreen
import java.util.Locale

@Composable
fun TripsScreen(
    tripHistory: List<TripRecord>,
    modifier: Modifier = Modifier
) {
    var selectedTrip by remember { mutableStateOf<TripRecord?>(null) }
    val accentColor = MaterialTheme.colorScheme.primary

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isLandscape = maxWidth > maxHeight && maxWidth >= 560.dp

        if (isLandscape) {
            // Canonical List-Detail Landscape Layout
            val activeDetailTrip = selectedTrip ?: tripHistory.firstOrNull()
            BackHandler(enabled = selectedTrip != null) {
                selectedTrip = null
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TripListView(
                    trips = tripHistory,
                    selectedTripId = activeDetailTrip?.id,
                    onSelectTrip = { selectedTrip = it },
                    accentColor = accentColor,
                    isLandscapePane = true,
                    modifier = Modifier
                        .weight(0.40f)
                        .fillMaxHeight()
                )

                if (activeDetailTrip != null) {
                    TripDetailView(
                        trip = activeDetailTrip,
                        onBack = { selectedTrip = null },
                        accentColor = accentColor,
                        showBackArrow = false,
                        modifier = Modifier
                            .weight(0.60f)
                            .fillMaxHeight()
                    )
                }
            }
        } else {
            // Portrait: Animated List <-> Detail Transition
            BackHandler(enabled = selectedTrip != null) {
                selectedTrip = null
            }

            AnimatedContent(
                targetState = selectedTrip,
                transitionSpec = {
                    if (targetState != null) {
                        (slideInHorizontally { it / 3 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 4 } + fadeOut())
                    } else {
                        (slideInHorizontally { -it / 3 } + fadeIn()) togetherWith (slideOutHorizontally { it / 4 } + fadeOut())
                    }
                },
                label = "trips_navigation_transition"
            ) { currentTrip ->
                if (currentTrip != null) {
                    TripDetailView(
                        trip = currentTrip,
                        onBack = { selectedTrip = null },
                        accentColor = accentColor,
                        showBackArrow = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                } else {
                    TripListView(
                        trips = tripHistory,
                        selectedTripId = null,
                        onSelectTrip = { selectedTrip = it },
                        accentColor = accentColor,
                        isLandscapePane = false,
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TripListView(
    trips: List<TripRecord>,
    selectedTripId: String? = null,
    onSelectTrip: (TripRecord) -> Unit,
    accentColor: Color,
    isLandscapePane: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.testTag("trips_list_screen")
    ) {
        Text(
            text = "Mis recorridos",
            fontSize = if (isLandscapePane) 22.sp else 28.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground,
            letterSpacing = (-0.5).sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(trips) { trip ->
                TripCardItem(
                    trip = trip,
                    isSelected = selectedTripId == trip.id,
                    accentColor = accentColor,
                    onClick = { onSelectTrip(trip) }
                )
            }
        }
    }
}

@Composable
fun TripCardItem(
    trip: TripRecord,
    isSelected: Boolean = false,
    accentColor: Color,
    onClick: () -> Unit
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier
            .fillMaxWidth()
            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .testTag("trip_card_${trip.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = trip.dateDisplay,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = textPrimary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onClick() }
                ) {
                    Text(
                        text = "Ver mapa",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = "Ver mapa",
                        tint = accentColor,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Distancia: ${String.format("%.2f", trip.distanceKm)} km",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = "Pico: ${trip.peakSpeedKmh} km/h  ·  Promedio: ${trip.avgSpeedKmh} km/h",
                fontSize = 12.sp,
                color = textSecondary
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "En movimiento: ${trip.movingTimeText}  ·  Puntos GPS: ${trip.gpsPointsCount}",
                fontSize = 11.sp,
                color = textSecondary
            )
        }
    }
}

@Composable
fun TripDetailView(
    trip: TripRecord,
    onBack: () -> Unit,
    accentColor: Color,
    showBackArrow: Boolean = true,
    modifier: Modifier = Modifier
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val surfaceBg = MaterialTheme.colorScheme.surface
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    var isMapFullscreen by remember { mutableStateOf(false) }

    BackHandler(enabled = isMapFullscreen) {
        isMapFullscreen = false
    }

    val routePoints = trip.routePoints
    val centerLat = if (routePoints.isNotEmpty()) routePoints[routePoints.size / 2].latitude else (trip.startLat + trip.endLat) / 2.0
    val centerLon = if (routePoints.isNotEmpty()) routePoints[routePoints.size / 2].longitude else (trip.startLon + trip.endLon) / 2.0

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .testTag("trip_detail_view"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (showBackArrow) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Regresar",
                        tint = textPrimary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
            }
            Column {
                Text(
                    text = "Detalle del Viaje",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = textPrimary
                )
                Text(
                    text = "${trip.dateDisplay} · ${trip.startLocationName} → ${trip.endLocationName}",
                    fontSize = 12.sp,
                    color = textSecondary
                )
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(18.dp))
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "MAPA REAL DE LA RUTA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            letterSpacing = 1.sp
                        )
                    }

                    TextButton(onClick = { isMapFullscreen = !isMapFullscreen }) {
                        Icon(
                            imageVector = if (isMapFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                            contentDescription = null,
                            tint = textPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isMapFullscreen) "Reducir" else "Pantalla Completa",
                            fontSize = 11.sp,
                            color = textPrimary
                        )
                    }
                }

                LiveRouteMap(
                    currentLat = centerLat,
                    currentLon = centerLon,
                    heading = 0f,
                    currentSpeedKmh = 0f,
                    routePoints = routePoints,
                    isRecording = false,
                    showHeatmap = true,
                    isInteractive = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isMapFullscreen) 360.dp else 220.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(surfaceBg)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Inicio: ${trip.startLocationName}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SafeGreen
                        )
                        Text(
                            text = "(${String.format(Locale.US, "%.4f, %.4f", trip.startLat, trip.startLon)})",
                            fontSize = 9.sp,
                            color = textSecondary
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Fin: ${trip.endLocationName}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Text(
                            text = "(${String.format(Locale.US, "%.4f, %.4f", trip.endLat, trip.endLon)})",
                            fontSize = 9.sp,
                            color = textSecondary
                        )
                    }
                }
            }
        }

        // Speed Telemetry Chart
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "VELOCIDAD · km/h",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = "Pico: ${trip.peakSpeedKmh} km/h",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                ) {
                    val w = size.width
                    val h = size.height

                    drawLine(borderColor, Offset(0f, 0f), Offset(w, 0f), 1f)
                    drawLine(borderColor, Offset(0f, h * 0.5f), Offset(w, h * 0.5f), 1f)
                    drawLine(borderColor, Offset(0f, h), Offset(w, h), 1f)

                    val samples = if (trip.speedHistorySamples.isNotEmpty()) {
                        trip.speedHistorySamples
                    } else {
                        listOf(0f, 20f, 45f, 60f, 35f, 80f, 104f, 75f, 50f, 15f, 0f)
                    }

                    val path = Path()
                    samples.forEachIndexed { i, speed ->
                        val x = (w / (samples.size - 1)) * i
                        val y = h - (speed / 120f) * h
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }

                    drawPath(
                        path = path,
                        color = accentColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("00:00:00", fontSize = 10.sp, color = textSecondary)
                    Text("00:21:37", fontSize = 10.sp, color = textSecondary)
                    Text(trip.totalTimeText, fontSize = 10.sp, color = textSecondary)
                }
            }
        }

        // Trip Summary Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "RESUMEN DEL VIAJE",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = accentColor,
                    letterSpacing = 1.2.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("DISTANCIA", fontSize = 10.sp, color = textSecondary, fontWeight = FontWeight.Bold)
                        Text("${String.format("%.2f", trip.distanceKm)} km", fontSize = 19.sp, fontWeight = FontWeight.Black, color = textPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("PICO GPS", fontSize = 10.sp, color = textSecondary, fontWeight = FontWeight.Bold)
                        Text("${trip.peakSpeedKmh} km/h", fontSize = 19.sp, fontWeight = FontWeight.Black, color = textPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("VELOCIDAD MEDIA", fontSize = 10.sp, color = textSecondary, fontWeight = FontWeight.Bold)
                        Text("${trip.avgSpeedKmh} km/h", fontSize = 19.sp, fontWeight = FontWeight.Black, color = textPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("EN MOVIMIENTO", fontSize = 10.sp, color = textSecondary, fontWeight = FontWeight.Bold)
                        Text(trip.movingTimeText, fontSize = 19.sp, fontWeight = FontWeight.Black, color = textPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "${trip.gpsPointsCount} puntos GPS registrados · Tiempo total: ${trip.totalTimeText}",
                    fontSize = 11.sp,
                    color = textSecondary
                )
            }
        }
    }
}
