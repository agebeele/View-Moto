package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SpeakerGroup
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SpotifyPlaybackState
import com.example.model.SpotifyTrack
import com.example.model.SpotifyUser
import com.example.ui.theme.AlertRed

private val SpotifyGreen = Color(0xFF1DB954)

@Composable
fun SpotifyScreen(
    playbackState: SpotifyPlaybackState,
    likedTracks: List<SpotifyTrack>,
    currentUser: SpotifyUser,
    accounts: List<SpotifyUser>,
    onPlayTrack: (SpotifyTrack) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onSeek: (Float) -> Unit,
    onToggleLike: (String) -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onSwitchAccount: (String) -> Unit,
    onLogin: (String, String) -> Unit,
    onLoginWithWeb: () -> Unit = {},
    onLogout: () -> Unit,
    isAuthenticating: Boolean = false,
    authError: String? = null,
    onDismissAuthError: () -> Unit = {},
    playbackStatusMessage: String? = null,
    onDismissPlaybackStatus: () -> Unit = {},
    onOpenSpotifyApp: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAccountDialog by remember { mutableStateOf(false) }

    val screenBg = MaterialTheme.colorScheme.background
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    val subtleSurface = MaterialTheme.colorScheme.surfaceContainerHighest
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val primaryText = MaterialTheme.colorScheme.onSurface
    val secondaryText = MaterialTheme.colorScheme.onSurfaceVariant

    BackHandler(enabled = !showAccountDialog) {
        onBack()
    }

    val heroCard: @Composable () -> Unit = {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(22.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                SpotifyGreen.copy(alpha = 0.25f),
                                cardBg
                            )
                        )
                    )
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF450AF5),
                                            Color(0xFF8E8EE5),
                                            SpotifyGreen
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "PLAYLIST DE CARPLAY",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SpotifyGreen,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = if (currentUser.isConnected) "Tus me gusta" else "Conectar con Spotify",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = primaryText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (currentUser.isConnected) {
                                    "${likedTracks.size} canciones · Modo MotoDash"
                                } else {
                                    "Inicia sesión para sincronizar tus listas"
                                },
                                fontSize = 12.sp,
                                color = secondaryText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (!currentUser.isConnected) {
                        Button(
                            onClick = onLoginWithWeb,
                            colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("spotify_login_hero_button")
                        ) {
                            Icon(imageVector = Icons.Default.Login, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Iniciar Sesión en Spotify",
                                color = Color.Black,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (likedTracks.isNotEmpty()) {
                                        if (playbackState.isPlaying) {
                                            onTogglePlayPause()
                                        } else {
                                            onPlayTrack(likedTracks.first())
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("spotify_play_all_button")
                            ) {
                                Icon(
                                    imageVector = if (playbackState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.Black
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (playbackState.isPlaying) "Pausar" else "Reproducir Todo",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black,
                                    fontSize = 13.sp
                                )
                            }

                            IconButton(
                                onClick = onToggleShuffle,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (playbackState.isShuffle) SpotifyGreen.copy(alpha = 0.2f) else subtleSurface)
                                    .border(1.dp, if (playbackState.isShuffle) SpotifyGreen else borderColor, CircleShape)
                                    .testTag("spotify_shuffle_toggle")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shuffle,
                                    contentDescription = "Aleatorio",
                                    tint = if (playbackState.isShuffle) SpotifyGreen else primaryText
                                )
                            }

                            IconButton(
                                onClick = onToggleRepeat,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (playbackState.isRepeat) SpotifyGreen.copy(alpha = 0.2f) else subtleSurface)
                                    .border(1.dp, if (playbackState.isRepeat) SpotifyGreen else borderColor, CircleShape)
                                    .testTag("spotify_repeat_toggle")
                            ) {
                                Icon(
                                    imageVector = if (playbackState.isRepeat) Icons.Default.RepeatOne else Icons.Default.Repeat,
                                    contentDescription = "Repetir",
                                    tint = if (playbackState.isRepeat) SpotifyGreen else primaryText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SpeakerGroup,
                                    contentDescription = null,
                                    tint = if (playbackState.activeDeviceName != null) SpotifyGreen else secondaryText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = playbackState.activeDeviceName?.let { "Reproductor: $it" }
                                        ?: "Sin reproductor activo · Abre Spotify primero",
                                    fontSize = 11.sp,
                                    color = if (playbackState.activeDeviceName != null) SpotifyGreen else secondaryText,
                                    maxLines = 1
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                color = subtleSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SpotifyGreen.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenSpotifyApp() }
                                    .testTag("open_spotify_app_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = "Abrir Spotify",
                                        tint = SpotifyGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Abrir Spotify",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SpotifyGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val trackItemCard: @Composable (SpotifyTrack) -> Unit = { track ->
        val isCurrentTrack = playbackState.currentTrack.id == track.id
        val itemBg = if (isCurrentTrack) SpotifyGreen.copy(alpha = 0.14f) else cardBg

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = itemBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    if (isCurrentTrack) SpotifyGreen.copy(alpha = 0.7f) else borderColor,
                    RoundedCornerShape(14.dp)
                )
                .clickable { onPlayTrack(track) }
                .testTag("spotify_track_${track.id}")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    val coverColor = try {
                        Color(android.graphics.Color.parseColor(track.albumCoverColorHex))
                    } catch (_: Exception) {
                        SpotifyGreen
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(coverColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isCurrentTrack && playbackState.isPlaying) Icons.Default.GraphicEq else Icons.Default.MusicNote,
                            contentDescription = if (isCurrentTrack && playbackState.isPlaying) "Sonando" else null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = track.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCurrentTrack) SpotifyGreen else primaryText,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${track.artist} · ${track.album}",
                            fontSize = 11.sp,
                            color = secondaryText,
                            maxLines = 1
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = track.durationFormatted,
                        fontSize = 11.sp,
                        color = secondaryText
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(onClick = { onToggleLike(track.id) }) {
                        Icon(
                            imageVector = if (track.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Me gusta",
                            tint = if (track.isLiked) SpotifyGreen else secondaryText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    val persistentPlayerBar: @Composable (Modifier) -> Unit = { barModifier ->
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = subtleSurface),
            modifier = barModifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                LinearProgressIndicator(
                    progress = { playbackState.progressFraction },
                    color = SpotifyGreen,
                    trackColor = borderColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = playbackState.positionFormatted, fontSize = 10.sp, color = secondaryText)
                    Text(text = playbackState.currentTrack.durationFormatted, fontSize = 10.sp, color = secondaryText)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = playbackState.currentTrack.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = primaryText,
                            maxLines = 1
                        )
                        Text(
                            text = "${playbackState.currentTrack.artist} · Spotify",
                            fontSize = 12.sp,
                            color = SpotifyGreen,
                            maxLines = 1
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(onClick = onPreviousTrack) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = "Anterior",
                                tint = primaryText,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(SpotifyGreen)
                                .clickable { onTogglePlayPause() }
                                .testTag("spotify_main_play_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (playbackState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (playbackState.isPlaying) "Pausar" else "Reproducir",
                                tint = Color.Black,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        IconButton(onClick = onNextTrack) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "Siguiente",
                                tint = primaryText,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg)
            .statusBarsPadding()
            .testTag("spotify_screen")
    ) {
        val isLandscape = maxWidth > maxHeight && maxWidth >= 560.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar al Cockpit",
                            tint = primaryText
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Headphones,
                        contentDescription = null,
                        tint = SpotifyGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Spotify",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = primaryText,
                        letterSpacing = 0.5.sp
                    )
                }

                Surface(
                    color = cardBg,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { showAccountDialog = true }
                        .testTag("spotify_account_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(SpotifyGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentUser.displayName.take(1).uppercase(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.Black
                            )
                        }
                        Column {
                            Text(
                                text = currentUser.displayName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryText,
                                maxLines = 1
                            )
                            Text(
                                text = currentUser.plan,
                                fontSize = 9.sp,
                                color = SpotifyGreen
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Cambiar cuenta",
                            tint = secondaryText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (isAuthenticating) {
                Surface(
                    color = SpotifyGreen.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SpotifyGreen.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            color = SpotifyGreen,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Conectando con Spotify y cargando tus canciones...",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryText
                        )
                    }
                }
            }

            if (!authError.isNullOrBlank()) {
                Surface(
                    color = AlertRed.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("spotify_auth_error_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = AlertRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = authError,
                                fontSize = 12.sp,
                                color = primaryText,
                                lineHeight = 16.sp
                            )
                        }
                        IconButton(
                            onClick = onDismissAuthError,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar aviso",
                                tint = secondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (!playbackStatusMessage.isNullOrBlank()) {
                Surface(
                    color = SpotifyGreen.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SpotifyGreen.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("spotify_playback_status_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SpeakerGroup,
                                contentDescription = null,
                                tint = SpotifyGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = playbackStatusMessage,
                                fontSize = 12.sp,
                                color = primaryText,
                                lineHeight = 16.sp
                            )
                        }
                        IconButton(
                            onClick = onDismissPlaybackStatus,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar mensaje",
                                tint = secondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            val emptyLibraryHint = if (currentUser.isConnected) {
                "No se encontraron canciones en 'Tus me gusta' de esta cuenta."
            } else {
                "Inicia sesión con tu cuenta de Spotify para ver y reproducir tus canciones de 'Tus me gusta'."
            }

            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.45f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                        ) {
                            heroCard()
                        }
                        persistentPlayerBar(Modifier)
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.55f)
                            .fillMaxHeight()
                    ) {
                        Text(
                            text = "Canciones en tu biblioteca",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryText
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 12.dp)
                        ) {
                            if (likedTracks.isEmpty()) {
                                item {
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = cardBg),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                                    ) {
                                        Text(
                                            text = emptyLibraryHint,
                                            fontSize = 12.sp,
                                            color = secondaryText,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            } else {
                                itemsIndexed(likedTracks) { _, track ->
                                    trackItemCard(track)
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item { heroCard() }
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Canciones en tu biblioteca",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryText
                        )
                    }
                    if (likedTracks.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = cardBg),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                            ) {
                                Text(
                                    text = emptyLibraryHint,
                                    fontSize = 12.sp,
                                    color = secondaryText,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    } else {
                        itemsIndexed(likedTracks) { _, track ->
                            trackItemCard(track)
                        }
                    }
                    item { Spacer(modifier = Modifier.height(8.dp)) }
                }

                persistentPlayerBar(Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
            }
        }
    }

    if (showAccountDialog) {
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = null,
                        tint = SpotifyGreen
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Cuentas de Spotify",
                        fontWeight = FontWeight.Bold,
                        color = primaryText,
                        fontSize = 18.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (currentUser.isConnected) {
                        Text(
                            text = "Cuenta de Spotify vinculada:",
                            fontSize = 12.sp,
                            color = secondaryText
                        )

                        Surface(
                            color = SpotifyGreen.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, SpotifyGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(SpotifyGreen),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = currentUser.displayName.take(1).uppercase(),
                                            fontWeight = FontWeight.Black,
                                            color = Color.Black
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = currentUser.displayName,
                                            fontWeight = FontWeight.Black,
                                            color = primaryText,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "${currentUser.email} · ${currentUser.plan}",
                                            color = secondaryText,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Activa",
                                    tint = SpotifyGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onLoginWithWeb()
                                showAccountDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = subtleSurface),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                        ) {
                            Icon(imageVector = Icons.Default.SwapHoriz, contentDescription = null, tint = primaryText)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cambiar de Cuenta (Web Oficial)", color = primaryText, fontWeight = FontWeight.Bold)
                        }

                        TextButton(
                            onClick = {
                                onLogout()
                                showAccountDialog = false
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Icon(imageVector = Icons.Default.Logout, contentDescription = null, tint = AlertRed, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cerrar Sesión de Spotify", color = AlertRed, fontSize = 12.sp)
                        }
                    } else {
                        Text(
                            text = "No has iniciado sesión en Spotify. Conéctate para escuchar tus canciones de 'Tus Me Gusta' con los controles del tablero:",
                            fontSize = 12.sp,
                            color = secondaryText,
                            lineHeight = 16.sp
                        )

                        Button(
                            onClick = {
                                onLoginWithWeb()
                                showAccountDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("spotify_dialog_login_button")
                        ) {
                            Icon(imageVector = Icons.Default.Login, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Iniciar Sesión Oficial (Web Spotify)",
                                color = Color.Black,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }

                        Text(
                            text = "Te redireccionará a accounts.spotify.com para autorizar y obtener tu token de acceso seguro.",
                            fontSize = 11.sp,
                            color = secondaryText,
                            lineHeight = 14.sp
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAccountDialog = false }) {
                    Text("Cerrar", color = secondaryText)
                }
            },
            containerColor = cardBg
        )
    }
}
