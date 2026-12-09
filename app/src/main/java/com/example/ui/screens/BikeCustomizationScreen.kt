package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BikeGraphicStyle
import com.example.model.EmergencyContact
import com.example.model.MotoProfile
import com.example.model.VisualThemeMode
import com.example.ui.theme.AlertRed

@Composable
fun BikeCustomizationScreen(
    profile: MotoProfile,
    emergencyContacts: List<EmergencyContact>,
    customBikeBitmap: android.graphics.Bitmap?,
    garageList: List<MotoProfile> = emptyList(),
    imageProcessor: com.example.service.ImageVectorizationProcessor? = null,
    onThemeSelect: (VisualThemeMode) -> Unit,
    onToggleDarkMode: () -> Unit = {},
    onUpdateBikeDetails: (String, String, BikeGraphicStyle) -> Unit,
    onProcessCustomImage: (Uri, BikeGraphicStyle) -> Unit,
    onSaveCutoutBitmap: (android.graphics.Bitmap) -> Unit = {},
    onOpenBikeSelector: () -> Unit = {},
    onExportPdf: () -> Unit,
    onOpenEmergencyDialog: () -> Unit,
    onOpenSpotify: () -> Unit = {},
    onResetAllData: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val accentColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val subtleBg = MaterialTheme.colorScheme.surfaceContainerHighest
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val primaryText = MaterialTheme.colorScheme.onSurface
    val secondaryText = MaterialTheme.colorScheme.onSurfaceVariant

    var nickname by remember(profile.id) { mutableStateOf(profile.nickname) }
    var modelName by remember(profile.id) { mutableStateOf(profile.brandModel) }
    var selectedGraphicStyle by remember(profile.id) { mutableStateOf(profile.graphicStyle) }
    var keepScreenOn by remember { mutableStateOf(true) }
    var floatingBubble by remember { mutableStateOf(true) }

    var pendingCutoutBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var showCutoutDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val bitmap = imageProcessor?.loadBitmapFromUri(uri)
            if (bitmap != null) {
                pendingCutoutBitmap = bitmap
                showCutoutDialog = true
            } else {
                onProcessCustomImage(uri, selectedGraphicStyle)
            }
        }
    }

    val spotifyCard: @Composable () -> Unit = {
        val spotifyCardBg = if (profile.isDarkMode) Color(0xFF141E18) else Color(0xFFE9F8EF)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = spotifyCardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF1DB954).copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                .clickable { onOpenSpotify() }
                .testTag("spotify_entry_card")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1DB954)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "SPOTIFY CARPLAY",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (profile.isDarkMode) Color(0xFF1DB954) else Color(0xFF127E38),
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Tus Me Gusta y Cuentas",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                color = primaryText
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = Color(0xFF1DB954),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Inicia sesión con tu cuenta, cambia de perfil y reproduce tus canciones favoritas de 'Tus me gusta' con controles grandes adaptados para rodar en moto.",
                    fontSize = 12.sp,
                    color = secondaryText,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onOpenSpotify,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.MusicNote, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Abrir Spotify y Reproductor",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }

    val vectorizerCard: @Composable () -> Unit = {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Motor IA",
                            tint = accentColor
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "MOTOR IA / VECTORIZADOR",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = accentColor,
                            letterSpacing = 1.2.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(accentColor.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "PNG TRANSPARENTE",
                            color = accentColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(subtleBg)
                        .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                        .padding(8.dp)
                ) {
                    if (customBikeBitmap != null) {
                        Image(
                            bitmap = customBikeBitmap.asImageBitmap(),
                            contentDescription = "Moto Vectorizada",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (profile.isConfigured && (profile.brandModel.contains("RT", ignoreCase = true) || profile.brandModel.contains("300", ignoreCase = true) || profile.brandModel.contains("ITALIKA", ignoreCase = true))) {
                        val bikeDrawable = if (profile.brandModel.contains("RT", ignoreCase = true)) {
                            R.drawable.moto_rt250_sport
                        } else {
                            R.drawable.moto_300z_transparent
                        }
                        Image(
                            painter = painterResource(id = bikeDrawable),
                            contentDescription = "${profile.nickname} ${profile.brandModel}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TwoWheeler,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Sube una foto de tu moto para mostrarla aquí",
                                fontSize = 12.sp,
                                color = secondaryText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Estilo de Gráfico para el Panel de Control:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryText
                )

                Spacer(modifier = Modifier.height(8.dp))

                BikeGraphicStyle.entries.forEach { style ->
                    val isSelected = selectedGraphicStyle == style
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) accentColor.copy(alpha = 0.15f) else Color.Transparent)
                            .border(1.dp, if (isSelected) accentColor else borderColor, RoundedCornerShape(12.dp))
                            .clickable {
                                selectedGraphicStyle = style
                                onUpdateBikeDetails(nickname, modelName, style)
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = null,
                            tint = if (isSelected) accentColor else secondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = style.displayName,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) primaryText else secondaryText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { photoPickerLauncher.launch("image/*") },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("upload_bike_photo_button")
                    ) {
                        Icon(imageVector = Icons.Default.AddPhotoAlternate, contentDescription = null, tint = onPrimaryColor)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Cargar Foto",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = onPrimaryColor
                        )
                    }

                    if (customBikeBitmap != null && imageProcessor != null) {
                        Button(
                            onClick = {
                                pendingCutoutBitmap = customBikeBitmap
                                showCutoutDialog = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = subtleBg),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                                .testTag("open_cutout_editor_button")
                        ) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = accentColor)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Editor PNG",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryText
                            )
                        }
                    }
                }
            }
        }
    }

    val garageCard: @Composable () -> Unit = {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                .testTag("garage_manager_card")
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "MI GARAJE DE MOTOS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = accentColor,
                            letterSpacing = 1.2.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(accentColor)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${garageList.size} REGISTRADAS",
                            color = onPrimaryColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                Text(
                    text = if (profile.isConfigured) {
                        "Moto actualmente seleccionada: ${profile.nickname} (${profile.brandModel}). Puedes cambiar a otra moto de tu garaje o registrar una nueva."
                    } else {
                        "Aún no registras ninguna motocicleta. Ingresa apodo, modelo, placa y kilometraje para comenzar."
                    },
                    fontSize = 12.sp,
                    color = secondaryText
                )

                Button(
                    onClick = onOpenBikeSelector,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor.copy(alpha = 0.16f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (garageList.isEmpty()) {
                            "Registrar mi primera moto"
                        } else {
                            "Cambiar Moto o Agregar Nueva (${profile.badgeLabel})"
                        },
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }

    val bikeIdentityCard: @Composable () -> Unit = {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "IDENTIDAD DE TU MOTO",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = accentColor,
                    letterSpacing = 1.2.sp
                )

                if (!profile.isConfigured) {
                    Text(
                        text = "Primero registra tu motocicleta en el garaje para editar su apodo o modelo aquí.",
                        fontSize = 12.sp,
                        color = secondaryText
                    )
                    Button(
                        onClick = onOpenBikeSelector,
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Registrar Moto", color = onPrimaryColor, fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedTextField(
                        value = nickname,
                        onValueChange = {
                            nickname = it
                            onUpdateBikeDetails(it, modelName, selectedGraphicStyle)
                        },
                        label = { Text("Apodo de la Moto (ej. RUTH)") },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = primaryText,
                            unfocusedTextColor = primaryText,
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = borderColor
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("bike_nickname_input")
                    )

                    OutlinedTextField(
                        value = modelName,
                        onValueChange = {
                            modelName = it
                            onUpdateBikeDetails(nickname, it, selectedGraphicStyle)
                        },
                        label = { Text("Marca y Modelo (ej. RT250 SPORT)") },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = primaryText,
                            unfocusedTextColor = primaryText,
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = borderColor
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("bike_model_input")
                    )
                }
            }
        }
    }

    val themeCard: @Composable () -> Unit = {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.ColorLens, contentDescription = null, tint = accentColor)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "TEMA VISUAL",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = accentColor,
                            letterSpacing = 1.2.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Oscuro / Claro Switch Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(subtleBg)
                        .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                        .clickable { onToggleDarkMode() }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("settings_dark_light_toggle"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (profile.isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (profile.isDarkMode) "Modo Oscuro Nocturno" else "Modo Claro Día",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryText
                            )
                            Text(
                                text = "Cambia al instante entre interfaz oscura o clara",
                                fontSize = 11.sp,
                                color = secondaryText
                            )
                        }
                    }

                    Switch(
                        checked = !profile.isDarkMode,
                        onCheckedChange = { onToggleDarkMode() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = onPrimaryColor,
                            checkedTrackColor = accentColor
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                VisualThemeMode.entries.forEach { theme ->
                    val isSelected = profile.themeMode == theme
                    val hexColor = Color(android.graphics.Color.parseColor(theme.hexAccent))
                    val displayColor = if (!profile.isDarkMode && theme == VisualThemeMode.SOLAR_DAY) {
                        Color(0xFFE07A00)
                    } else {
                        hexColor
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) displayColor.copy(alpha = 0.15f) else Color.Transparent)
                            .border(1.dp, if (isSelected) displayColor else borderColor, RoundedCornerShape(12.dp))
                            .clickable { onThemeSelect(theme) }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("theme_option_${theme.name}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(hexColor)
                                    .border(1.dp, borderColor, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = theme.displayName,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = primaryText
                            )
                        }

                        if (isSelected) {
                            Text("ACTIVO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accentColor)
                        }
                    }
                }
            }
        }
    }

    val emergencyCard: @Composable () -> Unit = {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, AlertRed.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Emergency, contentDescription = null, tint = AlertRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CONTACTOS DE EMERGENCIA SOS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = AlertRed,
                            letterSpacing = 1.2.sp
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenEmergencyDialog() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("edit_emergency_contacts_header_link")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar contactos",
                            tint = accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Editar",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (emergencyContacts.isEmpty()) {
                        "Aún no tienes contactos SOS configurados. Agrega al menos un familiar o número de emergencia."
                    } else {
                        "Toca para editar contactos de emergencia >"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onOpenEmergencyDialog() }
                        .padding(vertical = 4.dp)
                        .testTag("edit_emergency_contacts_text")
                )

                Spacer(modifier = Modifier.height(8.dp))

                emergencyContacts.forEach { contact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onOpenEmergencyDialog() }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(contact.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = primaryText)
                            Text(contact.relationship, fontSize = 11.sp, color = secondaryText)
                        }
                        Text(contact.phone, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = accentColor)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onOpenEmergencyDialog,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(
                        text = if (emergencyContacts.isEmpty()) "Agregar Contactos SOS" else "Editar / Llamar Contactos SOS",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }

    val preferencesCard: @Composable () -> Unit = {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Preferencias",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = primaryText
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mantener pantalla encendida\ndurante el viaje",
                        fontSize = 13.sp,
                        color = primaryText
                    )
                    Switch(
                        checked = keepScreenOn,
                        onCheckedChange = { keepScreenOn = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = onPrimaryColor, checkedTrackColor = accentColor)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Burbuja flotante durante el viaje",
                            fontSize = 13.sp,
                            color = primaryText
                        )
                        Text(
                            text = "Permiso de superposición concedido.",
                            fontSize = 11.sp,
                            color = secondaryText
                        )
                    }
                    Switch(
                        checked = floatingBubble,
                        onCheckedChange = { floatingBubble = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = onPrimaryColor, checkedTrackColor = accentColor)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onExportPdf,
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = onPrimaryColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Exportar mis datos (PDF)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = onPrimaryColor
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Guarda una copia de tus reportes de servicio y rutas GPS sin requerir internet.",
                    fontSize = 11.sp,
                    color = secondaryText
                )

                Spacer(modifier = Modifier.height(14.dp))

                androidx.compose.material3.OutlinedButton(
                    onClick = { showResetConfirmDialog = true },
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.dp, AlertRed.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                        .testTag("reset_all_data_button")
                ) {
                    Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, tint = AlertRed)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Borrar todos los datos guardados",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AlertRed
                    )
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .testTag("bike_customization_screen")
    ) {
        val isLandscape = maxWidth > maxHeight && maxWidth >= 560.dp

        if (isLandscape) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Datos y Personalización",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = primaryText
                        )
                        Text(
                            text = "Motor IA de Vectorización, Spotify y Temas CarPlay",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = secondaryText,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(0.48f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        item { spotifyCard() }
                        item { vectorizerCard() }
                        item { garageCard() }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .weight(0.52f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        item { bikeIdentityCard() }
                        item { themeCard() }
                        item { emergencyCard() }
                        item { preferencesCard() }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Datos y Personalización",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = primaryText,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Motor IA de Vectorización, Spotify y Temas CarPlay",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = secondaryText,
                        letterSpacing = 1.2.sp
                    )
                }

                item { spotifyCard() }
                item { vectorizerCard() }
                item { garageCard() }
                item { bikeIdentityCard() }
                item { themeCard() }
                item { emergencyCard() }
                item { preferencesCard() }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }

    if (showCutoutDialog && pendingCutoutBitmap != null && imageProcessor != null) {
        BikeImageCutoutDialog(
            sourceBitmap = pendingCutoutBitmap!!,
            imageProcessor = imageProcessor,
            onConfirmCutout = { isolatedPng ->
                onSaveCutoutBitmap(isolatedPng)
                showCutoutDialog = false
            },
            onDismiss = { showCutoutDialog = false }
        )
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = {
                Text(
                    text = "¿Borrar todos los datos?",
                    fontWeight = FontWeight.Black,
                    color = primaryText
                )
            },
            text = {
                Text(
                    text = "Se eliminarán tu garaje de motos, recorridos GPS, cargas de gasolina, historial de taller y contactos SOS para dejar la app en blanco.",
                    fontSize = 13.sp,
                    color = secondaryText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetAllData()
                        showResetConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                    modifier = Modifier.testTag("confirm_reset_all_data_button")
                ) {
                    Text("Sí, borrar todo", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text("Cancelar", color = secondaryText)
                }
            },
            containerColor = cardBg
        )
    }
}
