package com.example.model

data class MotoProfile(
    val id: String = "",
    val nickname: String = "",
    val brandModel: String = "",
    val plateNumber: String = "",
    val currentOdometerKm: Double = 0.0,
    val themeMode: VisualThemeMode = VisualThemeMode.CYBER_CYAN,
    val isDarkMode: Boolean = true,
    val graphicStyle: BikeGraphicStyle = BikeGraphicStyle.TRANSPARENT_STUDIO_PNG,
    val customImageUri: String? = null,
    val glowColorHex: String = "#00F0FF",
    val isConfigured: Boolean = false
) {
    val badgeLabel: String
        get() = when {
            !isConfigured -> "Sin moto"
            nickname.isNotBlank() -> nickname.take(8)
            brandModel.isNotBlank() -> brandModel.substringAfterLast(" ", brandModel).take(8)
            else -> "Mi Moto"
        }

    companion object {
        fun unconfigured(
            isDarkMode: Boolean = true,
            themeMode: VisualThemeMode = VisualThemeMode.CYBER_CYAN
        ) = MotoProfile(
            id = "",
            nickname = "",
            brandModel = "",
            plateNumber = "",
            currentOdometerKm = 0.0,
            themeMode = themeMode,
            isDarkMode = isDarkMode,
            isConfigured = false
        )
    }
}
