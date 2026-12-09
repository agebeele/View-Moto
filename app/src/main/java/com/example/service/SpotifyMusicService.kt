package com.example.service

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.Uri
import android.util.Base64
import com.example.BuildConfig
import com.example.model.SpotifyPlaybackState
import com.example.model.SpotifyTrack
import com.example.model.SpotifyUser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.TimeUnit
import kotlin.math.sin

class SpotifyMusicService(private val context: Context) {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playbackTickerJob: Job? = null
    private var audioToneJob: Job? = null

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    // Configurable Spotify Client ID via Secrets (.env -> BuildConfig.SPOTIFY_CLIENT_ID)
    var spotifyClientId: String = BuildConfig.SPOTIFY_CLIENT_ID.trim()
    var redirectUri: String = DEFAULT_REDIRECT_URI

    private val _isAuthenticating = MutableStateFlow(false)
    val isAuthenticating: StateFlow<Boolean> = _isAuthenticating.asStateFlow()

    private val _lastAuthError = MutableStateFlow<String?>(null)
    val lastAuthError: StateFlow<String?> = _lastAuthError.asStateFlow()

    private val _accessToken = MutableStateFlow<String?>(null)
    val accessToken: StateFlow<String?> = _accessToken.asStateFlow()

    private val unlinkedUser = SpotifyUser(
        id = "unlinked",
        username = "",
        displayName = "Sin cuenta vinculada",
        email = "Inicia sesión con Spotify",
        plan = "No conectado",
        isConnected = false
    )

    private val _accounts = MutableStateFlow<List<SpotifyUser>>(emptyList())
    val accounts: StateFlow<List<SpotifyUser>> = _accounts.asStateFlow()

    private val _currentUser = MutableStateFlow(unlinkedUser)
    val currentUser: StateFlow<SpotifyUser> = _currentUser.asStateFlow()

    private val placeholderTrack = SpotifyTrack(
        id = "sp_welcome",
        title = "Conecta tu Spotify",
        artist = "Presiona 'Iniciar sesión en Spotify'",
        album = "Spotify Web API",
        durationSeconds = 180,
        isLiked = false,
        albumCoverColorHex = "#1DB954",
        genre = "Spotify Web"
    )

    private val _likedTracks = MutableStateFlow<List<SpotifyTrack>>(emptyList())
    val likedTracks: StateFlow<List<SpotifyTrack>> = _likedTracks.asStateFlow()

    private val _playbackState = MutableStateFlow(
        SpotifyPlaybackState(
            currentTrack = placeholderTrack,
            isPlaying = false,
            positionSeconds = 0,
            isShuffle = false,
            isRepeat = false
        )
    )
    val playbackState: StateFlow<SpotifyPlaybackState> = _playbackState.asStateFlow()

    init {
        val savedToken = prefs.getString(KEY_ACCESS_TOKEN, null)
        if (!savedToken.isNullOrBlank()) {
            _accessToken.value = savedToken
            fetchProfileAndLikedSongs(savedToken)
        }
    }

    fun isClientConfigured(): Boolean {
        return spotifyClientId.isNotBlank() && spotifyClientId != PLACEHOLDER_CLIENT_ID
    }

    fun clearAuthError() {
        _lastAuthError.value = null
    }

    /**
     * Builds the official Spotify OAuth 2.0 Authorization Code + PKCE URL (required by Spotify API).
     */
    fun buildOAuthLoginUrl(): String {
        val codeVerifier = generateCodeVerifier()
        val codeChallenge = generateCodeChallenge(codeVerifier)
        val state = generateOAuthState()

        prefs.edit()
            .putString(KEY_PENDING_CODE_VERIFIER, codeVerifier)
            .putString(KEY_PENDING_STATE, state)
            .apply()

        return Uri.parse(SPOTIFY_AUTHORIZE_URL)
            .buildUpon()
            .appendQueryParameter("client_id", spotifyClientId)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("redirect_uri", redirectUri)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("code_challenge", codeChallenge)
            .appendQueryParameter("state", state)
            .appendQueryParameter("scope", SPOTIFY_SCOPES)
            .appendQueryParameter("show_dialog", "true")
            .build()
            .toString()
    }

    /**
     * Redirects user to Spotify's official OAuth PKCE login page via system web browser.
     */
    fun openSpotifyLoginInBrowser() {
        if (!isClientConfigured()) {
            _lastAuthError.value =
                "Falta configurar SPOTIFY_CLIENT_ID en el panel Secrets de AI Studio. " +
                    "Crea tu app en developer.spotify.com/dashboard y registra el Redirect URI: $redirectUri"
            return
        }

        _lastAuthError.value = null
        val url = buildOAuthLoginUrl()
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
            } else {
                // Fallback direct start in case package visibility restricts resolveActivity
                context.startActivity(intent)
            }
        } catch (_: ActivityNotFoundException) {
            _lastAuthError.value =
                "No se encontró un navegador web instalado para abrir Spotify."
        } catch (e: Exception) {
            _lastAuthError.value =
                "No se pudo abrir el enlace de Spotify: ${e.localizedMessage ?: "error desconocido"}"
        }
    }

    /**
     * Handles redirect from Spotify OAuth deep link callback:
     * motodash://callback?code=...&state=... (PKCE) or ?error=...
     */
    fun handleOAuthRedirectUri(uri: Uri) {
        val fragmentParams = parseParams(uri.fragment)
        val error = uri.getQueryParameter("error") ?: fragmentParams["error"]
        if (!error.isNullOrBlank()) {
            _lastAuthError.value = mapSpotifyOAuthError(error)
            _isAuthenticating.value = false
            return
        }

        val code = uri.getQueryParameter("code")
        val returnedState = uri.getQueryParameter("state")
        val savedState = prefs.getString(KEY_PENDING_STATE, null)
        val savedVerifier = prefs.getString(KEY_PENDING_CODE_VERIFIER, null)

        // Clear one-time PKCE state
        prefs.edit()
            .remove(KEY_PENDING_STATE)
            .remove(KEY_PENDING_CODE_VERIFIER)
            .apply()

        if (!code.isNullOrBlank()) {
            if (!savedState.isNullOrBlank() && returnedState != savedState) {
                _lastAuthError.value =
                    "Error de verificación de sesión (state inválido). Intenta iniciar sesión de nuevo."
                return
            }
            if (savedVerifier.isNullOrBlank()) {
                _lastAuthError.value =
                    "No se encontró el verificador PKCE de la sesión. Presiona 'Iniciar sesión' nuevamente."
                return
            }
            exchangeCodeForToken(code = code, codeVerifier = savedVerifier)
            return
        }

        // Legacy fallback if fragment carries access_token directly
        val legacyToken = fragmentParams["access_token"] ?: uri.getQueryParameter("access_token")
        if (!legacyToken.isNullOrBlank()) {
            _accessToken.value = legacyToken
            prefs.edit().putString(KEY_ACCESS_TOKEN, legacyToken).apply()
            fetchProfileAndLikedSongs(legacyToken)
        } else {
            _lastAuthError.value =
                "Spotify no devolvió el código de autorización. Verifica que $redirectUri esté registrado en tu Dashboard."
        }
    }

    private fun exchangeCodeForToken(code: String, codeVerifier: String) {
        serviceScope.launch {
            _isAuthenticating.value = true
            _lastAuthError.value = null

            try {
                val formBody = FormBody.Builder()
                    .add("client_id", spotifyClientId)
                    .add("grant_type", "authorization_code")
                    .add("code", code)
                    .add("redirect_uri", redirectUri)
                    .add("code_verifier", codeVerifier)
                    .build()

                val request = Request.Builder()
                    .url(SPOTIFY_TOKEN_URL)
                    .post(formBody)
                    .header("Accept", "application/json")
                    .build()

                val response = withContext(Dispatchers.IO) {
                    httpClient.newCall(request).execute()
                }
                val bodyStr = response.body?.string() ?: "{}"

                if (response.isSuccessful) {
                    val json = JSONObject(bodyStr)
                    val accessToken = json.optString("access_token")
                    val refreshToken = json.optString("refresh_token")

                    if (accessToken.isNotBlank()) {
                        _accessToken.value = accessToken
                        prefs.edit()
                            .putString(KEY_ACCESS_TOKEN, accessToken)
                            .apply {
                                if (refreshToken.isNotBlank()) {
                                    putString(KEY_REFRESH_TOKEN, refreshToken)
                                }
                            }
                            .apply()
                        fetchProfileAndLikedSongsInternal(accessToken, allowRefresh = false)
                    } else {
                        _lastAuthError.value = "Spotify no devolvió un token de acceso válido."
                        _isAuthenticating.value = false
                    }
                } else {
                    val errJson = runCatching { JSONObject(bodyStr) }.getOrNull()
                    val errDesc = errJson?.optString("error_description")
                        ?.takeIf { it.isNotBlank() }
                        ?: errJson?.optString("error")
                        ?: "HTTP ${response.code}"
                    _lastAuthError.value = "Error al intercambiar código con Spotify: $errDesc"
                    _isAuthenticating.value = false
                }
            } catch (e: Exception) {
                _lastAuthError.value = "Error de conexión al autenticar con Spotify: ${e.localizedMessage ?: "red"}"
                _isAuthenticating.value = false
            }
        }
    }

    /**
     * Calls Spotify RESTful API with OAuth Access Token to fetch Profile and Real Liked Songs.
     */
    fun fetchProfileAndLikedSongs(token: String) {
        serviceScope.launch {
            fetchProfileAndLikedSongsInternal(token, allowRefresh = true)
        }
    }

    private suspend fun fetchProfileAndLikedSongsInternal(token: String, allowRefresh: Boolean) {
        _isAuthenticating.value = true
        _lastAuthError.value = null

        try {
            val profileRequest = Request.Builder()
                .url("https://api.spotify.com/v1/me")
                .header("Authorization", "Bearer $token")
                .header("Accept", "application/json")
                .build()

            val profileResponse = withContext(Dispatchers.IO) {
                httpClient.newCall(profileRequest).execute()
            }

            if (profileResponse.code == 401 && allowRefresh) {
                profileResponse.close()
                val refreshed = tryRefreshAccessToken()
                if (refreshed != null) {
                    fetchProfileAndLikedSongsInternal(refreshed, allowRefresh = false)
                    return
                }
            }

            if (profileResponse.isSuccessful) {
                val bodyStr = profileResponse.body?.string() ?: "{}"
                val json = JSONObject(bodyStr)
                val id = json.optString("id", "spotify_${System.currentTimeMillis()}")
                val displayName = json.optString("display_name")
                    .takeIf { it.isNotBlank() && it != "null" }
                    ?: id
                val email = json.optString("email")
                    .takeIf { it.isNotBlank() && it != "null" }
                    ?: "conectado@spotify.com"
                val product = json.optString("product", "free")
                    .takeIf { it.isNotBlank() && it != "null" }
                    ?.replaceFirstChar { it.uppercase() }
                    ?: "Free"

                val authenticatedUser = SpotifyUser(
                    id = id,
                    username = id,
                    displayName = displayName,
                    email = email,
                    plan = "Spotify $product",
                    isConnected = true
                )

                _currentUser.value = authenticatedUser
                _accounts.update { list ->
                    listOf(authenticatedUser) + list.filter { it.id != id }.map { it.copy(isConnected = false) }
                }

                // Fetch User's Liked Songs
                val tracksRequest = Request.Builder()
                    .url("https://api.spotify.com/v1/me/tracks?limit=30")
                    .header("Authorization", "Bearer $token")
                    .header("Accept", "application/json")
                    .build()

                val tracksResponse = withContext(Dispatchers.IO) {
                    httpClient.newCall(tracksRequest).execute()
                }

                if (tracksResponse.isSuccessful) {
                    val tracksBody = tracksResponse.body?.string() ?: "{}"
                    val tracksJson = JSONObject(tracksBody)
                    val items = tracksJson.optJSONArray("items")

                    if (items != null && items.length() > 0) {
                        val parsedTracks = mutableListOf<SpotifyTrack>()
                        for (i in 0 until items.length()) {
                            val item = items.getJSONObject(i)
                            val trackObj = item.optJSONObject("track") ?: continue
                            val trackId = trackObj.optString("id", "track_$i")
                            val title = trackObj.optString("name", "Pista $i")
                            val durationMs = trackObj.optLong("duration_ms", 180000L)
                            val albumObj = trackObj.optJSONObject("album")
                            val albumName = albumObj?.optString("name") ?: "Álbum"

                            val artistsArr = trackObj.optJSONArray("artists")
                            val artistName = if (artistsArr != null && artistsArr.length() > 0) {
                                artistsArr.getJSONObject(0).optString("name", "Artista")
                            } else "Artista"

                            val colors = listOf("#1DB954", "#E11D48", "#2563EB", "#7928CA", "#EA580C", "#16A34A")
                            val color = colors[i % colors.size]

                            parsedTracks.add(
                                SpotifyTrack(
                                    id = trackId,
                                    title = title,
                                    artist = artistName,
                                    album = albumName,
                                    durationSeconds = (durationMs / 1000).toInt().coerceAtLeast(1),
                                    isLiked = true,
                                    albumCoverColorHex = color,
                                    genre = "Spotify Liked"
                                )
                            )
                        }
                        if (parsedTracks.isNotEmpty()) {
                            _likedTracks.value = parsedTracks
                            _playbackState.update { it.copy(currentTrack = parsedTracks[0]) }
                        }
                    }
                }
            } else {
                _lastAuthError.value = "Error al autenticar perfil de Spotify (${profileResponse.code}). Vuelve a iniciar sesión."
                if (profileResponse.code == 401) {
                    prefs.edit().remove(KEY_ACCESS_TOKEN).apply()
                    _accessToken.value = null
                }
            }
        } catch (e: Exception) {
            _lastAuthError.value = "Error de red con Spotify: ${e.localizedMessage ?: "sin conexión"}"
        } finally {
            _isAuthenticating.value = false
        }
    }

    private suspend fun tryRefreshAccessToken(): String? {
        val refreshToken = prefs.getString(KEY_REFRESH_TOKEN, null) ?: return null
        if (!isClientConfigured()) return null

        return try {
            val formBody = FormBody.Builder()
                .add("grant_type", "refresh_token")
                .add("refresh_token", refreshToken)
                .add("client_id", spotifyClientId)
                .build()

            val request = Request.Builder()
                .url(SPOTIFY_TOKEN_URL)
                .post(formBody)
                .header("Accept", "application/json")
                .build()

            val response = withContext(Dispatchers.IO) {
                httpClient.newCall(request).execute()
            }
            if (response.isSuccessful) {
                val json = JSONObject(response.body?.string() ?: "{}")
                val newAccess = json.optString("access_token")
                val newRefresh = json.optString("refresh_token")
                if (newAccess.isNotBlank()) {
                    _accessToken.value = newAccess
                    prefs.edit()
                        .putString(KEY_ACCESS_TOKEN, newAccess)
                        .apply {
                            if (newRefresh.isNotBlank()) putString(KEY_REFRESH_TOKEN, newRefresh)
                        }
                        .apply()
                    newAccess
                } else null
            } else null
        } catch (_: Exception) {
            null
        }
    }

    fun playTrack(track: SpotifyTrack) {
        _playbackState.update {
            it.copy(
                currentTrack = track,
                isPlaying = true,
                positionSeconds = 0
            )
        }
        startPlaybackTicker()
        playAudioChime()
    }

    fun togglePlayPause() {
        val nextPlaying = !_playbackState.value.isPlaying
        _playbackState.update { it.copy(isPlaying = nextPlaying) }
        if (nextPlaying) {
            startPlaybackTicker()
            playAudioChime()
        } else {
            playbackTickerJob?.cancel()
            playbackTickerJob = null
        }
    }

    fun nextTrack() {
        val tracks = _likedTracks.value
        if (tracks.isEmpty()) return
        val currentIndex = tracks.indexOfFirst { it.id == _playbackState.value.currentTrack.id }
        val nextIndex = if (_playbackState.value.isShuffle) {
            (0 until tracks.size).filter { it != currentIndex }.randomOrNull() ?: 0
        } else {
            (currentIndex + 1) % tracks.size
        }
        playTrack(tracks[nextIndex])
    }

    fun previousTrack() {
        val tracks = _likedTracks.value
        if (tracks.isEmpty()) return
        val currentIndex = tracks.indexOfFirst { it.id == _playbackState.value.currentTrack.id }
        val prevIndex = if (currentIndex <= 0) tracks.size - 1 else currentIndex - 1
        playTrack(tracks[prevIndex])
    }

    fun seekToFraction(fraction: Float) {
        val track = _playbackState.value.currentTrack
        val targetSeconds = (track.durationSeconds * fraction).toInt().coerceIn(0, track.durationSeconds)
        _playbackState.update { it.copy(positionSeconds = targetSeconds) }
    }

    fun toggleLike(trackId: String) {
        _likedTracks.update { list ->
            list.map { track ->
                if (track.id == trackId) {
                    track.copy(isLiked = !track.isLiked)
                } else track
            }
        }
        if (_playbackState.value.currentTrack.id == trackId) {
            _playbackState.update {
                it.copy(currentTrack = it.currentTrack.copy(isLiked = !it.currentTrack.isLiked))
            }
        }
    }

    fun toggleShuffle() {
        _playbackState.update { it.copy(isShuffle = !it.isShuffle) }
    }

    fun toggleRepeat() {
        _playbackState.update { it.copy(isRepeat = !it.isRepeat) }
    }

    fun switchAccount(userId: String) {
        val found = _accounts.value.find { it.id == userId } ?: return
        _accounts.update { list ->
            list.map { it.copy(isConnected = it.id == userId) }
        }
        _currentUser.value = found.copy(isConnected = true)
    }

    fun login(usernameOrEmail: String = "", plan: String = "Spotify Premium"): SpotifyUser {
        openSpotifyLoginInBrowser()
        return _currentUser.value
    }

    fun logout() {
        _currentUser.value = unlinkedUser
        _accounts.update { list ->
            list.map { it.copy(isConnected = false) }
        }
        _likedTracks.value = emptyList()
        _accessToken.value = null
        _lastAuthError.value = null
        _playbackState.value = SpotifyPlaybackState(
            currentTrack = placeholderTrack,
            isPlaying = false,
            positionSeconds = 0,
            isShuffle = false,
            isRepeat = false
        )
        playbackTickerJob?.cancel()
        prefs.edit().clear().apply()
    }

    private fun startPlaybackTicker() {
        playbackTickerJob?.cancel()
        playbackTickerJob = serviceScope.launch {
            while (isActive && _playbackState.value.isPlaying) {
                delay(1000L)
                val currentSec = _playbackState.value.positionSeconds + 1
                val trackLen = _playbackState.value.currentTrack.durationSeconds
                if (currentSec >= trackLen) {
                    if (_playbackState.value.isRepeat) {
                        _playbackState.update { it.copy(positionSeconds = 0) }
                    } else {
                        nextTrack()
                    }
                } else {
                    _playbackState.update { it.copy(positionSeconds = currentSec) }
                }
            }
        }
    }

    private fun playAudioChime() {
        audioToneJob?.cancel()
        audioToneJob = serviceScope.launch(Dispatchers.IO) {
            try {
                val sampleRate = 22050
                val numSamples = (sampleRate * 0.15).toInt()
                val buffer = ShortArray(numSamples)
                val freq = 440.0

                for (i in 0 until numSamples) {
                    val angle = 2.0 * Math.PI * i / (sampleRate / freq)
                    val sample = (sin(angle) * 0.3 * Short.MAX_VALUE).toInt()
                    buffer[i] = sample.toShort()
                }

                val audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                audioTrack.write(buffer, 0, buffer.size)
                audioTrack.play()
                delay(200L)
                audioTrack.stop()
                audioTrack.release()
            } catch (_: Exception) {}
        }
    }

    private fun generateCodeVerifier(): String {
        val bytes = ByteArray(64)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
    }

    private fun generateCodeChallenge(codeVerifier: String): String {
        val bytes = codeVerifier.toByteArray(Charsets.US_ASCII)
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
    }

    private fun generateOAuthState(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
    }

    private fun parseParams(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split("&")
            .mapNotNull { pair ->
                val idx = pair.indexOf('=')
                if (idx > 0) {
                    Uri.decode(pair.substring(0, idx)) to Uri.decode(pair.substring(idx + 1))
                } else null
            }
            .toMap()
    }

    private fun mapSpotifyOAuthError(error: String): String {
        return when (error.lowercase()) {
            "access_denied" -> "Cancelaste la autorización en Spotify."
            "invalid_client" -> "Client ID o Redirect URI ($redirectUri) inválido en Spotify Developer Dashboard."
            "unsupported_response_type" -> "Spotify rechazó el tipo de respuesta OAuth."
            else -> "Spotify devolvió un error de acceso: $error"
        }
    }

    companion object {
        private const val PREFS_NAME = "motodash_spotify_prefs"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_PENDING_CODE_VERIFIER = "pending_code_verifier"
        private const val KEY_PENDING_STATE = "pending_oauth_state"

        const val DEFAULT_REDIRECT_URI = "motodash://callback"
        private const val PLACEHOLDER_CLIENT_ID = "MY_SPOTIFY_CLIENT_ID"
        private const val SPOTIFY_AUTHORIZE_URL = "https://accounts.spotify.com/authorize"
        private const val SPOTIFY_TOKEN_URL = "https://accounts.spotify.com/api/token"
        private const val SPOTIFY_SCOPES =
            "user-read-private user-read-email user-library-read user-read-playback-state user-modify-playback-state playlist-read-private"
    }
}
