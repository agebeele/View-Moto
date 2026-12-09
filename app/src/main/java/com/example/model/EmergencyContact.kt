package com.example.model

data class EmergencyContact(
    val id: String,
    val name: String,
    val phone: String,
    val relationship: String,
    val isPrimary: Boolean = false,
    val voiceCommandAlias: String = ""
)

data class MediaPlaybackState(
    val title: String = "Conecta tu Spotify",
    val artist: String = "Presiona para iniciar sesión",
    val album: String = "Spotify",
    val isPlaying: Boolean = false,
    val progressFraction: Float = 0f,
    val currentPositionSeconds: Int = 0,
    val durationSeconds: Int = 0,
    val activeApp: String = "Spotify"
)
