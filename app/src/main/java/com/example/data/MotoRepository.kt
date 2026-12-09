package com.example.data

import android.content.Context
import com.example.model.ActiveTripState
import com.example.model.ComponentInterval
import com.example.model.EmergencyContact
import com.example.model.FuelEntry
import com.example.model.FuelStats
import com.example.model.MediaPlaybackState
import com.example.model.MotoProfile
import com.example.model.RoutePoint
import com.example.model.ServiceCategory
import com.example.model.ServiceRecord
import com.example.model.TripRecord
import com.example.model.VisualThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

class MotoRepository(context: Context? = null) {

    private val storage: LocalMotoStorage? = context?.let { LocalMotoStorage(it) }

    private fun defaultComponentIntervals(): List<ComponentInterval> = listOf(
        ComponentInterval(
            id = "interval_oil",
            name = "Aceite de Motor",
            category = ServiceCategory.ACEITE,
            remainingKm = 3000.0,
            intervalKm = 3000.0,
            lastServiceKm = 0.0,
            nextServiceKm = 3000.0,
            lastServiceDate = "Sin registrar",
            isUrgent = false,
            recommendation = "Sin registrar · Toca 'Fecha' para ingresar cuándo hiciste este servicio",
            isConfigured = false
        ),
        ComponentInterval(
            id = "interval_chain",
            name = "Cadena y Transmisión",
            category = ServiceCategory.CADENA,
            remainingKm = 500.0,
            intervalKm = 500.0,
            lastServiceKm = 0.0,
            nextServiceKm = 500.0,
            lastServiceDate = "Sin registrar",
            isUrgent = false,
            recommendation = "Sin registrar · Toca 'Fecha' para ingresar cuándo lubricaste la cadena",
            isConfigured = false
        ),
        ComponentInterval(
            id = "interval_brakes",
            name = "Pastillas de Freno",
            category = ServiceCategory.FRENOS,
            remainingKm = 5000.0,
            intervalKm = 5000.0,
            lastServiceKm = 0.0,
            nextServiceKm = 5000.0,
            lastServiceDate = "Sin registrar",
            isUrgent = false,
            recommendation = "Sin registrar · Toca 'Fecha' para registrar revisión de frenos",
            isConfigured = false
        ),
        ComponentInterval(
            id = "interval_spark",
            name = "Filtro de Aire y Bujía",
            category = ServiceCategory.FILTROS,
            remainingKm = 8000.0,
            intervalKm = 8000.0,
            lastServiceKm = 0.0,
            nextServiceKm = 8000.0,
            lastServiceDate = "Sin registrar",
            isUrgent = false,
            recommendation = "Sin registrar · Toca 'Fecha' para ingresar tu último cambio",
            isConfigured = false
        ),
        ComponentInterval(
            id = "interval_tires",
            name = "Neumáticos",
            category = ServiceCategory.LLANTAS,
            remainingKm = 12000.0,
            intervalKm = 12000.0,
            lastServiceKm = 0.0,
            nextServiceKm = 12000.0,
            lastServiceDate = "Sin registrar",
            isUrgent = false,
            recommendation = "Sin registrar · Toca 'Fecha' para llevar control de desgaste",
            isConfigured = false
        )
    )

    private val _garage = MutableStateFlow<List<MotoProfile>>(emptyList())
    val garage: StateFlow<List<MotoProfile>> = _garage.asStateFlow()

    private val _profile = MutableStateFlow(MotoProfile.unconfigured())
    val profile: StateFlow<MotoProfile> = _profile.asStateFlow()

    private val _activeTrip = MutableStateFlow(ActiveTripState())
    val activeTrip: StateFlow<ActiveTripState> = _activeTrip.asStateFlow()

    private val _tripHistory = MutableStateFlow<List<TripRecord>>(emptyList())
    val tripHistory: StateFlow<List<TripRecord>> = _tripHistory.asStateFlow()

    private val _componentIntervals = MutableStateFlow(defaultComponentIntervals())
    val componentIntervals: StateFlow<List<ComponentInterval>> = _componentIntervals.asStateFlow()

    private val _serviceHistory = MutableStateFlow<List<ServiceRecord>>(emptyList())
    val serviceHistory: StateFlow<List<ServiceRecord>> = _serviceHistory.asStateFlow()

    private val _fuelStats = MutableStateFlow(FuelStats())
    val fuelStats: StateFlow<FuelStats> = _fuelStats.asStateFlow()

    private val _fuelHistory = MutableStateFlow<List<FuelEntry>>(emptyList())
    val fuelHistory: StateFlow<List<FuelEntry>> = _fuelHistory.asStateFlow()

    private val _emergencyContacts = MutableStateFlow<List<EmergencyContact>>(emptyList())
    val emergencyContacts: StateFlow<List<EmergencyContact>> = _emergencyContacts.asStateFlow()

    private val _mediaState = MutableStateFlow(MediaPlaybackState())
    val mediaState: StateFlow<MediaPlaybackState> = _mediaState.asStateFlow()

    init {
        storage?.loadSnapshot()?.let { snap ->
            _garage.value = snap.garage
            val activeBike = snap.garage.find { it.id == snap.activeProfileId }
                ?: snap.garage.firstOrNull()
                ?: MotoProfile.unconfigured(
                    isDarkMode = snap.isDarkMode,
                    themeMode = snap.themeMode
                )
            _profile.value = activeBike
            _tripHistory.value = snap.tripHistory
            if (!snap.componentIntervals.isNullOrEmpty()) {
                _componentIntervals.value = snap.componentIntervals
            }
            _serviceHistory.value = snap.serviceHistory
            _fuelStats.value = snap.fuelStats
            _fuelHistory.value = snap.fuelHistory
            _emergencyContacts.value = snap.emergencyContacts
        }
        recalculateIntervals(_profile.value.currentOdometerKm)
    }

    private fun persistCurrentState() {
        val store = storage ?: return
        val active = _profile.value
        store.saveSnapshot(
            PersistedMotoSnapshot(
                garage = _garage.value,
                activeProfileId = if (active.isConfigured) active.id else null,
                isDarkMode = active.isDarkMode,
                themeMode = active.themeMode,
                tripHistory = _tripHistory.value,
                componentIntervals = _componentIntervals.value,
                serviceHistory = _serviceHistory.value,
                fuelStats = _fuelStats.value,
                fuelHistory = _fuelHistory.value,
                emergencyContacts = _emergencyContacts.value
            )
        )
    }

    fun resetAllAppData() {
        val currentTheme = _profile.value.themeMode
        val currentDark = _profile.value.isDarkMode
        _garage.value = emptyList()
        _profile.value = MotoProfile.unconfigured(
            isDarkMode = currentDark,
            themeMode = currentTheme
        )
        _activeTrip.value = ActiveTripState()
        _tripHistory.value = emptyList()
        _componentIntervals.value = defaultComponentIntervals()
        _serviceHistory.value = emptyList()
        _fuelStats.value = FuelStats()
        _fuelHistory.value = emptyList()
        _emergencyContacts.value = emptyList()
        storage?.clearAll()
    }

    fun updateProfile(transform: (MotoProfile) -> MotoProfile) {
        _profile.update { current ->
            val updated = transform(current)
            if (updated.isConfigured && updated.id.isNotBlank()) {
                _garage.update { list ->
                    if (list.any { it.id == updated.id }) {
                        list.map { if (it.id == updated.id) updated else it }
                    } else {
                        list + updated
                    }
                }
            }
            updated
        }
        persistCurrentState()
    }

    fun switchActiveMotorcycle(motoId: String) {
        val target = _garage.value.find { it.id == motoId } ?: return
        _profile.value = target
        recalculateIntervals(target.currentOdometerKm)
        persistCurrentState()
    }

    fun addMotorcycle(moto: MotoProfile, makeActive: Boolean = true) {
        val configuredMoto = moto.copy(isConfigured = true)
        _garage.update { list ->
            list + configuredMoto
        }
        if (makeActive) {
            _profile.value = configuredMoto
            recalculateIntervals(configuredMoto.currentOdometerKm)
        }
        persistCurrentState()
    }

    fun updateMotorcycle(moto: MotoProfile) {
        val configuredMoto = moto.copy(isConfigured = true)
        _garage.update { list ->
            list.map { if (it.id == configuredMoto.id) configuredMoto else it }
        }
        if (_profile.value.id == configuredMoto.id) {
            _profile.value = configuredMoto
            recalculateIntervals(configuredMoto.currentOdometerKm)
        }
        persistCurrentState()
    }

    fun deleteMotorcycle(motoId: String) {
        _garage.update { list ->
            list.filter { it.id != motoId }
        }
        if (_profile.value.id == motoId) {
            val fallback = _garage.value.firstOrNull()
            if (fallback != null) {
                _profile.value = fallback
                recalculateIntervals(fallback.currentOdometerKm)
            } else {
                _profile.value = MotoProfile.unconfigured(
                    isDarkMode = _profile.value.isDarkMode,
                    themeMode = _profile.value.themeMode
                )
                recalculateIntervals(0.0)
            }
        }
        persistCurrentState()
    }

    fun updateOdometer(newKm: Double) {
        _profile.update { current ->
            val updated = current.copy(currentOdometerKm = newKm)
            if (updated.isConfigured && updated.id.isNotBlank()) {
                _garage.update { list ->
                    list.map { if (it.id == updated.id) updated else it }
                }
            }
            updated
        }
        recalculateIntervals(newKm)
        persistCurrentState()
    }

    private fun buildIntervalRecommendation(remaining: Double, nextServiceKm: Double): String {
        return when {
            remaining <= 0.0 -> "¡Servicio vencido! Cambio requerido inmediatamente"
            remaining <= 250.0 -> "¡Atención! Servicio requerido en ${remaining.toInt()} km"
            else -> "Dentro del intervalo (Próximo: ${nextServiceKm.toInt()} km)"
        }
    }

    private fun recalculateIntervals(currentKm: Double) {
        _componentIntervals.update { list ->
            list.map { interval ->
                if (!interval.isConfigured) {
                    interval.copy(
                        isUrgent = false,
                        nextServiceKm = interval.intervalKm,
                        remainingKm = interval.intervalKm
                    )
                } else {
                    val nextKm = interval.lastServiceKm + interval.intervalKm
                    val remaining = (nextKm - currentKm).coerceAtLeast(0.0)
                    val isUrgent = remaining <= 250.0
                    interval.copy(
                        nextServiceKm = nextKm,
                        remainingKm = remaining,
                        isUrgent = isUrgent,
                        recommendation = buildIntervalRecommendation(remaining, nextKm)
                    )
                }
            }
        }
    }

    fun updateComponentService(
        intervalId: String,
        serviceDate: String,
        serviceKm: Double,
        intervalKm: Double? = null
    ) {
        val currentKm = _profile.value.currentOdometerKm
        _componentIntervals.update { list ->
            list.map { interval ->
                if (interval.id == intervalId) {
                    val effectiveInterval = (intervalKm ?: interval.intervalKm).coerceAtLeast(100.0)
                    val nextKm = serviceKm + effectiveInterval
                    val remaining = (nextKm - currentKm).coerceAtLeast(0.0)
                    val isUrgent = remaining <= 250.0
                    interval.copy(
                        lastServiceDate = serviceDate.ifBlank { interval.lastServiceDate },
                        lastServiceKm = serviceKm,
                        intervalKm = effectiveInterval,
                        nextServiceKm = nextKm,
                        remainingKm = remaining,
                        isUrgent = isUrgent,
                        recommendation = buildIntervalRecommendation(remaining, nextKm),
                        isConfigured = true
                    )
                } else {
                    interval
                }
            }
        }
        persistCurrentState()
    }

    fun addServiceRecord(record: ServiceRecord) {
        _serviceHistory.update { listOf(record) + it }
        val currentKm = _profile.value.currentOdometerKm
        _componentIntervals.update { list ->
            list.map { interval ->
                if (interval.category == record.category || record.category == ServiceCategory.GENERAL) {
                    val nextKm = record.odometerKm + interval.intervalKm
                    val remaining = (nextKm - currentKm).coerceAtLeast(0.0)
                    val isUrgent = remaining <= 250.0
                    interval.copy(
                        lastServiceDate = record.dateDisplay,
                        lastServiceKm = record.odometerKm,
                        nextServiceKm = nextKm,
                        remainingKm = remaining,
                        isUrgent = isUrgent,
                        recommendation = buildIntervalRecommendation(remaining, nextKm),
                        isConfigured = true
                    )
                } else interval
            }
        }
        persistCurrentState()
    }

    fun addFuelEntry(entry: FuelEntry) {
        _fuelHistory.update { listOf(entry) + it }
        val history = _fuelHistory.value
        val totalLiters = history.sumOf { it.liters }
        val totalCost = history.sumOf { it.costMxn }
        val avgPrice = if (totalLiters > 0.0) totalCost / totalLiters else 0.0

        var updatedEfficiency = _fuelStats.value.estimatedEfficiencyKmPerL
        if (history.size >= 2) {
            val deltaKm = history[0].odometerKm - history[1].odometerKm
            val liters = history[0].liters
            if (deltaKm > 0 && liters > 0) {
                val rawEff = deltaKm / liters
                updatedEfficiency = String.format(Locale.US, "%.1f", rawEff).toDoubleOrNull() ?: updatedEfficiency
            }
        }

        _fuelStats.update {
            it.copy(
                estimatedEfficiencyKmPerL = updatedEfficiency,
                lastOdometer = entry.odometerKm,
                averageFuelPricePerLiter = String.format(Locale.US, "%.2f", avgPrice).toDoubleOrNull() ?: avgPrice
            )
        }
        persistCurrentState()
    }

    fun updateFuelStatsEstimatedEfficiency(newEfficiency: Double) {
        _fuelStats.update { it.copy(estimatedEfficiencyKmPerL = newEfficiency) }
        persistCurrentState()
    }

    fun updateFuelEntry(entry: FuelEntry) {
        _fuelHistory.update { list ->
            list.map { if (it.id == entry.id) entry else it }
        }
        persistCurrentState()
    }

    fun deleteFuelEntry(entryId: String) {
        _fuelHistory.update { list ->
            list.filter { it.id != entryId }
        }
        val history = _fuelHistory.value
        if (history.isEmpty()) {
            _fuelStats.update { it.copy(lastOdometer = 0.0, averageFuelPricePerLiter = 0.0) }
        }
        persistCurrentState()
    }

    fun addEmergencyContact(contact: EmergencyContact) {
        _emergencyContacts.update { list ->
            if (contact.isPrimary) {
                listOf(contact) + list.map { it.copy(isPrimary = false) }
            } else {
                list + contact
            }
        }
        persistCurrentState()
    }

    fun updateEmergencyContact(contact: EmergencyContact) {
        _emergencyContacts.update { list ->
            list.map {
                if (it.id == contact.id) {
                    contact
                } else if (contact.isPrimary && it.isPrimary) {
                    it.copy(isPrimary = false)
                } else {
                    it
                }
            }
        }
        persistCurrentState()
    }

    fun deleteEmergencyContact(contactId: String) {
        _emergencyContacts.update { list ->
            list.filter { it.id != contactId }
        }
        persistCurrentState()
    }

    fun toggleRide(active: Boolean) {
        if (!active) {
            val current = _activeTrip.value
            val points = current.gpsCoordinates
            if (points.size >= 2 || current.distanceKm > 0.02) {
                val firstPt = points.firstOrNull()
                val lastPt = points.lastOrNull()
                val newTrip = TripRecord(
                    id = "trip_${System.currentTimeMillis()}",
                    dateDisplay = java.text.SimpleDateFormat(
                        "dd MMM, HH:mm",
                        Locale.forLanguageTag("es-MX")
                    ).format(java.util.Date()),
                    distanceKm = current.distanceKm,
                    peakSpeedKmh = current.peakSpeedKmh,
                    avgSpeedKmh = current.avgSpeedKmh,
                    movingTimeText = String.format(
                        Locale.US,
                        "%02d:%02d:%02d",
                        current.movingSeconds / 3600,
                        (current.movingSeconds % 3600) / 60,
                        current.movingSeconds % 60
                    ),
                    totalTimeText = String.format(
                        Locale.US,
                        "%02d:%02d:%02d",
                        current.totalSeconds / 3600,
                        (current.totalSeconds % 3600) / 60,
                        current.totalSeconds % 60
                    ),
                    gpsPointsCount = points.size,
                    startLocationName = firstPt?.let {
                        String.format(Locale.US, "%.4f, %.4f", it.latitude, it.longitude)
                    } ?: "Inicio GPS",
                    endLocationName = current.currentStreet,
                    startLat = firstPt?.latitude ?: 0.0,
                    startLon = firstPt?.longitude ?: 0.0,
                    endLat = lastPt?.latitude ?: firstPt?.latitude ?: 0.0,
                    endLon = lastPt?.longitude ?: firstPt?.longitude ?: 0.0,
                    routePoints = points,
                    speedHistorySamples = points.map { it.speedKmh }
                )
                _tripHistory.update { listOf(newTrip) + it }
                if (current.distanceKm > 0.0) {
                    val updatedOdo = _profile.value.currentOdometerKm + current.distanceKm
                    updateOdometer(updatedOdo)
                } else {
                    persistCurrentState()
                }
            }
            _activeTrip.value = ActiveTripState(isRiding = false)
        } else {
            _activeTrip.value = ActiveTripState(
                isRiding = true,
                currentStreet = "Buscando señal GPS...",
                nextTurnInstruction = "Capturando ruta GPS del teléfono",
                gpsCoordinates = emptyList(),
                hasGpsSignal = false,
                gpsErrorMessage = null
            )
        }
    }

    fun setActiveGpsStatus(hasSignal: Boolean, errorMessage: String? = null) {
        _activeTrip.update { state ->
            if (!state.isRiding) state else state.copy(
                hasGpsSignal = hasSignal,
                gpsErrorMessage = errorMessage
            )
        }
    }

    fun incrementRideClock() {
        _activeTrip.update { state ->
            if (!state.isRiding) return@update state
            val newTotal = state.totalSeconds + 1
            val newMoving = if (state.currentSpeedKmh > 2) state.movingSeconds + 1 else state.movingSeconds
            val avg = if (newMoving > 0) ((state.distanceKm / (newMoving / 3600.0))).toInt() else 0
            state.copy(
                movingSeconds = newMoving,
                totalSeconds = newTotal,
                avgSpeedKmh = avg
            )
        }
    }

    fun updateActiveGpsTelemetry(
        speedKmh: Int,
        deltaDistanceKm: Double,
        routePoint: RoutePoint,
        headingDegrees: Float,
        streetName: String? = null
    ) {
        _activeTrip.update { state ->
            if (!state.isRiding) return@update state
            val newPeak = maxOf(state.peakSpeedKmh, speedKmh)
            val newDist = state.distanceKm + deltaDistanceKm
            val avg = if (state.movingSeconds > 0) ((newDist / (state.movingSeconds / 3600.0))).toInt() else speedKmh

            val lastPoint = state.gpsCoordinates.lastOrNull()
            val shouldAppendPoint = lastPoint == null || deltaDistanceKm >= 0.004 ||
                kotlin.math.abs(lastPoint.speedKmh - routePoint.speedKmh) >= 5f
            val updatedPoints = if (shouldAppendPoint) {
                state.gpsCoordinates + routePoint
            } else {
                state.gpsCoordinates
            }

            state.copy(
                currentSpeedKmh = speedKmh,
                peakSpeedKmh = newPeak,
                distanceKm = newDist,
                avgSpeedKmh = avg,
                headingDegrees = headingDegrees,
                currentStreet = streetName?.takeIf { it.isNotBlank() } ?: state.currentStreet,
                gpsCoordinates = updatedPoints,
                hasGpsSignal = true,
                gpsErrorMessage = null
            )
        }
    }

    fun updateActiveTelemetry(speed: Int, deltaDistance: Double) {
        _activeTrip.update { state ->
            if (!state.isRiding) return@update state
            val newPeak = maxOf(state.peakSpeedKmh, speed)
            val newDist = state.distanceKm + deltaDistance
            val newMoving = if (speed > 2) state.movingSeconds + 1 else state.movingSeconds
            val newTotal = state.totalSeconds + 1
            val avg = if (newMoving > 0) ((newDist / (newMoving / 3600.0))).toInt() else 0

            state.copy(
                currentSpeedKmh = speed,
                peakSpeedKmh = newPeak,
                distanceKm = newDist,
                movingSeconds = newMoving,
                totalSeconds = newTotal,
                avgSpeedKmh = avg
            )
        }
    }

    fun toggleMediaPlayPause() {
        _mediaState.update { it.copy(isPlaying = !it.isPlaying) }
    }

    fun updateMediaState(
        title: String,
        artist: String,
        album: String,
        isPlaying: Boolean,
        progressFraction: Float,
        currentPosition: Int,
        duration: Int
    ) {
        _mediaState.update {
            it.copy(
                title = title,
                artist = artist,
                album = album,
                isPlaying = isPlaying,
                progressFraction = progressFraction,
                currentPositionSeconds = currentPosition,
                durationSeconds = duration,
                activeApp = "Spotify"
            )
        }
    }

    fun nextMediaTrack() {
        _mediaState.update {
            it.copy(
                currentPositionSeconds = 0,
                progressFraction = 0f
            )
        }
    }
}
