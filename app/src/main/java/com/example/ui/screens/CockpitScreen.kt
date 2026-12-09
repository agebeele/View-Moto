package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ActiveTripState
import com.example.model.MediaPlaybackState
import com.example.model.MotoProfile
import com.example.model.TripRecord
import com.example.ui.components.LiveRouteMap
import com.example.ui.components.SpeedometerGauge
import com.example.ui.theme.AlertRed
import com.example.ui.theme.SafeGreen
import java.util.Locale

@Composable
fun CockpitScreen(
    profile: MotoProfile,
    activeTrip: ActiveTripState,
    latestTrip: TripRecord? = null,
    mediaState: MediaPlaybackState,
    customBikeBitmap: android.graphics.Bitmap?,
    isVoiceMuted: Boolean = false,
    hasEmergencyContacts: Boolean = false,
    configuredIntervalsCount: Int = 0,
    isSpotifyConnected: Boolean = false,
    onToggleRide: () -> Unit,
    onVoiceClick: () -> Unit,
    onEmergencyClick: () -> Unit,
    onToggleMedia: () -> Unit,
    onNextTrack: () -> Unit,
    onOpenSpotify: () -> Unit = {},
    onOpenBikeSelector: () -> Unit = {},
    onGoToMaintenance: () -> Unit = {},
    onToggleThemeMode: () -> Unit = {},
    onToggleVoiceMute: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val accentColor = MaterialTheme.colorScheme.primary
    var isCockpitMapFullscreen by remember { mutableStateOf(false) }

    BackHandler(enabled = isCockpitMapFullscreen) {
        isCockpitMapFullscreen = false
    }

    val activePoints = if (activeTrip.isRiding) {
        activeTrip.gpsCoordinates
    } else if (latestTrip != null && latestTrip.routePoints.isNotEmpty()) {
        latestTrip.routePoints
    } else {
        emptyList()
    }
    val centerLat = when {
        activeTrip.isRiding && activeTrip.gpsCoordinates.isNotEmpty() -> {
            activeTrip.gpsCoordinates.last().latitude
        }
        activeTrip.isRiding -> 0.0
        activePoints.isNotEmpty() -> activePoints[activePoints.size / 2].latitude
        else -> 0.0
    }
    val centerLon = when {
        activeTrip.isRiding && activeTrip.gpsCoordinates.isNotEmpty() -> {
            activeTrip.gpsCoordinates.last().longitude
        }
        activeTrip.isRiding -> 0.0
        activePoints.isNotEmpty() -> activePoints[activePoints.size / 2].longitude
        else -> 0.0
    }
    val startName = when {
        activeTrip.isRiding && activeTrip.gpsCoordinates.isNotEmpty() -> "Inicio GPS"
        activeTrip.isRiding -> "Esperando GPS"
        latestTrip != null -> latestTrip.startLocationName
        else -> "Sin recorridos aún"
    }
    val endName = when {
        activeTrip.isRiding -> activeTrip.currentStreet
        latestTrip != null -> latestTrip.endLocationName
        else -> "Presiona READY TO RIDE"
    }

    val needsSetup = !profile.isConfigured || !hasEmergencyContacts || configuredIntervalsCount == 0

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("cockpit_screen")
    ) {
        val isLandscape = maxWidth > maxHeight && maxWidth >= 520.dp

        if (isCockpitMapFullscreen) {
            CockpitMapCard(
                centerLat = centerLat,
                centerLon = centerLon,
                heading = activeTrip.headingDegrees,
                currentSpeedKmh = activeTrip.currentSpeedKmh.toFloat(),
                routePoints = activePoints,
                isRiding = activeTrip.isRiding,
                startName = startName,
                endName = endName,
                isFullscreen = true,
                onToggleFullscreen = { isCockpitMapFullscreen = false },
                accentColor = accentColor,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(12.dp)
            )
        } else if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.47f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CockpitHeaderRow(
                        profile = profile,
                        accentColor = accentColor,
                        isVoiceMuted = isVoiceMuted,
                        onOpenBikeSelector = onOpenBikeSelector,
                        onToggleThemeMode = onToggleThemeMode,
                        onToggleVoiceMute = onToggleVoiceMute,
                        compact = true
                    )

                    MotorcyclePreviewCard(
                        profile = profile,
                        customBikeBitmap = customBikeBitmap,
                        accentColor = accentColor,
                        cardHeight = 136.dp,
                        onConfigureBike = onOpenBikeSelector
                    )

                    if (needsSetup && !activeTrip.isRiding) {
                        SetupOnboardingChecklistCard(
                            hasBike = profile.isConfigured,
                            hasMaintenance = configuredIntervalsCount > 0,
                            hasEmergency = hasEmergencyContacts,
                            hasSpotify = isSpotifyConnected,
                            accentColor = accentColor,
                            onSetupBike = onOpenBikeSelector,
                            onSetupMaintenance = onGoToMaintenance,
                            onSetupEmergency = onEmergencyClick,
                            onSetupSpotify = onOpenSpotify
                        )
                    }

                    ReadyToRideControl(
                        activeTrip = activeTrip,
                        accentColor = accentColor,
                        buttonHeight = 50.dp,
                        onToggleRide = onToggleRide
                    )

                    SpeedometerGauge(
                        currentSpeedKmh = activeTrip.currentSpeedKmh,
                        accentColor = accentColor,
                        compact = true
                    )

                    QuickTelemetryGrid(activeTrip = activeTrip)
                }

                Column(
                    modifier = Modifier
                        .weight(0.53f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CockpitMapCard(
                        centerLat = centerLat,
                        centerLon = centerLon,
                        heading = activeTrip.headingDegrees,
                        currentSpeedKmh = activeTrip.currentSpeedKmh.toFloat(),
                        routePoints = activePoints,
                        isRiding = activeTrip.isRiding,
                        startName = startName,
                        endName = endName,
                        isFullscreen = false,
                        onToggleFullscreen = { isCockpitMapFullscreen = true },
                        accentColor = accentColor,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )

                    CarPlayMediaBar(
                        mediaState = mediaState,
                        accentColor = accentColor,
                        onToggleMedia = onToggleMedia,
                        onNextTrack = onNextTrack,
                        onOpenSpotify = onOpenSpotify
                    )

                    VoiceAndSosRow(
                        accentColor = accentColor,
                        buttonHeight = 50.dp,
                        onVoiceClick = onVoiceClick,
                        onEmergencyClick = onEmergencyClick
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CockpitHeaderRow(
                    profile = profile,
                    accentColor = accentColor,
                    isVoiceMuted = isVoiceMuted,
                    onOpenBikeSelector = onOpenBikeSelector,
                    onToggleThemeMode = onToggleThemeMode,
                    onToggleVoiceMute = onToggleVoiceMute,
                    compact = false
                )

                MotorcyclePreviewCard(
                    profile = profile,
                    customBikeBitmap = customBikeBitmap,
                    accentColor = accentColor,
                    cardHeight = 190.dp,
                    onConfigureBike = onOpenBikeSelector
                )

                if (needsSetup && !activeTrip.isRiding) {
                    SetupOnboardingChecklistCard(
                        hasBike = profile.isConfigured,
                        hasMaintenance = configuredIntervalsCount > 0,
                        hasEmergency = hasEmergencyContacts,
                        hasSpotify = isSpotifyConnected,
                        accentColor = accentColor,
                        onSetupBike = onOpenBikeSelector,
                        onSetupMaintenance = onGoToMaintenance,
                        onSetupEmergency = onEmergencyClick,
                        onSetupSpotify = onOpenSpotify
                    )
                }

                ReadyToRideControl(
                    activeTrip = activeTrip,
                    accentColor = accentColor,
                    buttonHeight = 60.dp,
                    onToggleRide = onToggleRide
                )

                SpeedometerGauge(
                    currentSpeedKmh = activeTrip.currentSpeedKmh,
                    accentColor = accentColor,
                    compact = false
                )

                QuickTelemetryGrid(activeTrip = activeTrip)

                CockpitMapCard(
                    centerLat = centerLat,
                    centerLon = centerLon,
                    heading = activeTrip.headingDegrees,
                    currentSpeedKmh = activeTrip.currentSpeedKmh.toFloat(),
                    routePoints = activePoints,
                    isRiding = activeTrip.isRiding,
                    startName = startName,
                    endName = endName,
                    isFullscreen = false,
                    onToggleFullscreen = { isCockpitMapFullscreen = true },
                    accentColor = accentColor,
                    mapHeight = 210.dp,
                    modifier = Modifier.fillMaxWidth()
                )

                CarPlayMediaBar(
                    mediaState = mediaState,
                    accentColor = accentColor,
                    onToggleMedia = onToggleMedia,
                    onNextTrack = onNextTrack,
                    onOpenSpotify = onOpenSpotify
                )

                VoiceAndSosRow(
                    accentColor = accentColor,
                    buttonHeight = 56.dp,
                    onVoiceClick = onVoiceClick,
                    onEmergencyClick = onEmergencyClick
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun CockpitHeaderRow(
    profile: MotoProfile,
    accentColor: Color,
    isVoiceMuted: Boolean,
    onOpenBikeSelector: () -> Unit,
    onToggleThemeMode: () -> Unit,
    onToggleVoiceMute: () -> Unit,
    compact: Boolean
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = if (profile.isConfigured) {
                    "Mi ${profile.nickname.ifBlank { profile.brandModel }}"
                } else {
                    "Tu MotoDash"
                },
                fontSize = if (compact) 21.sp else 25.sp,
                fontWeight = FontWeight.Black,
                color = textPrimary,
                letterSpacing = (-0.5).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (profile.isConfigured) {
                    "${profile.brandModel.ifBlank { "MOTOCICLETA" }} · ${String.format(Locale.US, "%,.0f", profile.currentOdometerKm)} KM"
                } else {
                    "REGISTRA TU MOTO PARA COMENZAR"
                },
                fontSize = if (compact) 10.sp else 11.sp,
                fontWeight = FontWeight.Bold,
                color = textSecondary,
                letterSpacing = 1.1.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = cardBg,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenBikeSelector() }
                    .testTag("bike_selector_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = profile.badgeLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = accentColor
                    )
                    Icon(
                        imageVector = if (profile.isConfigured) Icons.Default.ArrowDropDown else Icons.Default.Add,
                        contentDescription = "Escoger o agregar moto",
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                color = cardBg,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onToggleThemeMode() }
                    .testTag("theme_mode_toggle_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (profile.isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = if (profile.isDarkMode) "Cambiar a tema claro" else "Cambiar a tema oscuro",
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Surface(
                color = if (isVoiceMuted) AlertRed.copy(alpha = 0.16f) else cardBg,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    if (isVoiceMuted) AlertRed.copy(alpha = 0.75f) else accentColor.copy(alpha = 0.55f)
                ),
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onToggleVoiceMute() }
                    .testTag("voice_mute_toggle_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isVoiceMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (isVoiceMuted) "Activar voz del asistente" else "Silenciar voz del asistente",
                        tint = if (isVoiceMuted) AlertRed else accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MotorcyclePreviewCard(
    profile: MotoProfile,
    customBikeBitmap: android.graphics.Bitmap?,
    accentColor: Color,
    cardHeight: Dp,
    onConfigureBike: () -> Unit
) {
    val stageBg = if (profile.isDarkMode) Color(0xFF0F1017) else MaterialTheme.colorScheme.surfaceContainerHighest
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight)
            .clip(RoundedCornerShape(20.dp))
            .background(stageBg)
            .border(1.dp, if (profile.isConfigured) borderColor else accentColor.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            .clickable(enabled = !profile.isConfigured) { onConfigureBike() }
            .padding(12.dp)
            .testTag("cockpit_bike_preview_card")
    ) {
        if (customBikeBitmap != null) {
            Image(
                bitmap = customBikeBitmap.asImageBitmap(),
                contentDescription = "Moto Customizada",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else if (!profile.isConfigured) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f))
                        .border(1.dp, accentColor.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.TwoWheeler,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Aún no registras tu moto",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = textPrimary
                )
                Text(
                    text = "Toca aquí para ingresar marca, modelo, placa y kilometraje",
                    fontSize = 11.sp,
                    color = textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            val bikeDrawable = when {
                profile.brandModel.contains("RT", ignoreCase = true) -> R.drawable.moto_rt250_sport
                profile.brandModel.contains("300", ignoreCase = true) || profile.brandModel.contains("ITALIKA", ignoreCase = true) -> R.drawable.moto_300z_transparent
                else -> null
            }
            if (bikeDrawable != null) {
                Image(
                    painter = painterResource(id = bikeDrawable),
                    contentDescription = "${profile.nickname} ${profile.brandModel}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.TwoWheeler,
                        contentDescription = "${profile.nickname} ${profile.brandModel}",
                        tint = accentColor,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "Sube la foto de tu moto en Datos",
                        fontSize = 11.sp,
                        color = textSecondary
                    )
                }
            }
        }

        if (profile.isConfigured) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 6.dp, bottom = 4.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = profile.nickname.ifBlank { profile.brandModel },
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = textPrimary,
                    letterSpacing = 1.sp
                )
                Box(
                    modifier = Modifier
                        .height(3.dp)
                        .width(46.dp)
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${profile.brandModel} · ${profile.plateNumber.ifBlank { "SIN PLACA" }}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = textSecondary,
                    letterSpacing = 1.2.sp
                )
            }
        }
    }
}

@Composable
private fun SetupOnboardingChecklistCard(
    hasBike: Boolean,
    hasMaintenance: Boolean,
    hasEmergency: Boolean,
    hasSpotify: Boolean,
    accentColor: Color,
    onSetupBike: () -> Unit,
    onSetupMaintenance: () -> Unit,
    onSetupEmergency: () -> Unit,
    onSetupSpotify: () -> Unit
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            .testTag("setup_checklist_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CONFIGURA TU MOTODASH",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = accentColor,
                    letterSpacing = 1.1.sp
                )
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = "Llena tus datos personales para adaptar velocidad, taller y alertas SOS:",
                fontSize = 12.sp,
                color = textSecondary
            )

            SetupStepRow(
                done = hasBike,
                title = if (hasBike) "Moto registrada" else "1. Registra tu motocicleta y odómetro",
                accentColor = accentColor,
                textPrimary = textPrimary,
                borderColor = borderColor,
                onClick = onSetupBike,
                tag = "setup_step_bike"
            )
            SetupStepRow(
                done = hasMaintenance,
                title = if (hasMaintenance) "Fechas de servicio configuradas" else "2. Registra fechas de servicio en Taller",
                accentColor = accentColor,
                textPrimary = textPrimary,
                borderColor = borderColor,
                onClick = onSetupMaintenance,
                tag = "setup_step_maintenance"
            )
            SetupStepRow(
                done = hasEmergency,
                title = if (hasEmergency) "Contactos SOS registrados" else "3. Agrega un contacto de emergencia SOS",
                accentColor = accentColor,
                textPrimary = textPrimary,
                borderColor = borderColor,
                onClick = onSetupEmergency,
                tag = "setup_step_emergency"
            )
            SetupStepRow(
                done = hasSpotify,
                title = if (hasSpotify) "Spotify vinculado" else "4. Inicia sesión en Spotify (opcional)",
                accentColor = Color(0xFF1DB954),
                textPrimary = textPrimary,
                borderColor = borderColor,
                onClick = onSetupSpotify,
                tag = "setup_step_spotify"
            )
        }
    }
}

@Composable
private fun SetupStepRow(
    done: Boolean,
    title: String,
    accentColor: Color,
    textPrimary: Color,
    borderColor: Color,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (done) SafeGreen.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface)
            .border(1.dp, if (done) SafeGreen.copy(alpha = 0.45f) else borderColor, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) SafeGreen else accentColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = if (done) FontWeight.SemiBold else FontWeight.Bold,
            color = textPrimary,
            modifier = Modifier.weight(1f)
        )
        if (!done) {
            Text(
                text = "Llenar >",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        }
    }
}

@Composable
private fun ReadyToRideControl(
    activeTrip: ActiveTripState,
    accentColor: Color,
    buttonHeight: Dp,
    onToggleRide: () -> Unit
) {
    val isRiding = activeTrip.isRiding
    val statusDotColor = when {
        !isRiding -> Color.Gray
        !activeTrip.gpsErrorMessage.isNullOrBlank() -> AlertRed
        activeTrip.hasGpsSignal -> SafeGreen
        else -> MaterialTheme.colorScheme.tertiary
    }
    val statusText = when {
        !isRiding -> "EN ESPERA · Activa READY para capturar GPS real"
        !activeTrip.gpsErrorMessage.isNullOrBlank() -> activeTrip.gpsErrorMessage
        activeTrip.hasGpsSignal -> "GPS ACTIVO · ${activeTrip.gpsCoordinates.size} pts · ${activeTrip.currentStreet}"
        else -> "BUSCANDO SEÑAL GPS DEL TELÉFONO..."
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Button(
            onClick = onToggleRide,
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRiding) AlertRed else accentColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(buttonHeight)
                .testTag("ready_to_ride_button")
        ) {
            Icon(
                imageVector = if (isRiding) Icons.Default.PowerSettingsNew else Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isRiding) "FINALIZAR VIAJE" else "READY TO RIDE",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = Color.White
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(statusDotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall,
                color = if (!activeTrip.gpsErrorMessage.isNullOrBlank()) AlertRed else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickTelemetryGrid(activeTrip: ActiveTripState) {
    val movingMinutes = (activeTrip.movingSeconds % 3600) / 60
    val movingSecs = activeTrip.movingSeconds % 60

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(
                label = "DISTANCIA",
                value = String.format("%.2f km", activeTrip.distanceKm),
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = "VELOCIDAD PICO",
                value = "${activeTrip.peakSpeedKmh} km/h",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(
                label = "TIEMPO EN RUTA",
                value = String.format("%02d:%02d", movingMinutes, movingSecs),
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = "VELOCIDAD MEDIA",
                value = "${activeTrip.avgSpeedKmh} km/h",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CockpitMapCard(
    centerLat: Double,
    centerLon: Double,
    heading: Float,
    currentSpeedKmh: Float,
    routePoints: List<com.example.model.RoutePoint>,
    isRiding: Boolean,
    startName: String,
    endName: String,
    isFullscreen: Boolean,
    onToggleFullscreen: () -> Unit,
    accentColor: Color,
    mapHeight: Dp? = null,
    modifier: Modifier = Modifier
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val surfaceBg = MaterialTheme.colorScheme.surface
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = modifier
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .testTag("cockpit_map_card")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "MAPA REAL DE LA RUTA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = accentColor,
                        letterSpacing = 1.sp
                    )
                }

                TextButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier.testTag("cockpit_map_fullscreen_button")
                ) {
                    Icon(
                        imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                        contentDescription = if (isFullscreen) "Reducir mapa" else "Pantalla Completa",
                        tint = textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isFullscreen) "Reducir" else "Pantalla Completa",
                        fontSize = 11.sp,
                        color = textPrimary
                    )
                }
            }

            val mapModifier = if (mapHeight != null) {
                Modifier
                    .fillMaxWidth()
                    .height(mapHeight)
            } else {
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
            }

            LiveRouteMap(
                currentLat = centerLat,
                currentLon = centerLon,
                heading = heading,
                currentSpeedKmh = currentSpeedKmh,
                routePoints = routePoints,
                isRecording = isRiding,
                showHeatmap = true,
                isInteractive = true,
                modifier = mapModifier
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(surfaceBg)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Inicio: $startName",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SafeGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Fin: $endName",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun VoiceAndSosRow(
    accentColor: Color,
    buttonHeight: Dp,
    onVoiceClick: () -> Unit,
    onEmergencyClick: () -> Unit
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = onVoiceClick,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = cardBg),
            modifier = Modifier
                .weight(1f)
                .height(buttonHeight)
                .border(1.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .testTag("voice_command_button")
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Comando de Voz",
                tint = accentColor
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Asistente Voz",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary,
                maxLines = 1
            )
        }

        Button(
            onClick = onEmergencyClick,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AlertRed.copy(alpha = 0.2f)),
            modifier = Modifier
                .weight(1f)
                .height(buttonHeight)
                .border(1.5.dp, AlertRed, RoundedCornerShape(16.dp))
                .testTag("emergency_sos_button")
        ) {
            Icon(
                imageVector = Icons.Default.Emergency,
                contentDescription = "SOS",
                tint = AlertRed
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "SOS Emergencia",
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = AlertRed,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = modifier
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.1.sp,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = textPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CarPlayMediaBar(
    mediaState: MediaPlaybackState,
    accentColor: Color,
    onToggleMedia: () -> Unit,
    onNextTrack: () -> Unit,
    onOpenSpotify: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val secondaryBtnBg = MaterialTheme.colorScheme.surfaceContainerHighest

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable { onOpenSpotify() }
            .testTag("carplay_media_bar")
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1DB954).copy(alpha = 0.2f))
                        .border(1.dp, Color(0xFF1DB954), RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Headphones,
                        contentDescription = "Abrir Spotify",
                        tint = Color(0xFF1DB954),
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = mediaState.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${mediaState.artist} • Spotify",
                        fontSize = 11.sp,
                        color = Color(0xFF1DB954),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                        .clickable { onToggleMedia() }
                ) {
                    Icon(
                        imageVector = if (mediaState.isPlaying) Icons.Default.PowerSettingsNew else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(secondaryBtnBg)
                        .border(1.dp, borderColor, CircleShape)
                        .clickable { onNextTrack() }
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Siguiente",
                        tint = textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
