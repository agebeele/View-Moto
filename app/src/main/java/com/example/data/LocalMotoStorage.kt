package com.example.data

import android.content.Context
import com.example.model.BikeGraphicStyle
import com.example.model.ComponentInterval
import com.example.model.EmergencyContact
import com.example.model.FuelEntry
import com.example.model.FuelStats
import com.example.model.MotoProfile
import com.example.model.RoutePoint
import com.example.model.ServiceCategory
import com.example.model.ServiceRecord
import com.example.model.TripRecord
import com.example.model.VisualThemeMode
import org.json.JSONArray
import org.json.JSONObject

data class PersistedMotoSnapshot(
    val garage: List<MotoProfile>,
    val activeProfileId: String?,
    val isDarkMode: Boolean,
    val themeMode: VisualThemeMode,
    val tripHistory: List<TripRecord>,
    val componentIntervals: List<ComponentInterval>?,
    val serviceHistory: List<ServiceRecord>,
    val fuelStats: FuelStats,
    val fuelHistory: List<FuelEntry>,
    val emergencyContacts: List<EmergencyContact>
)

class LocalMotoStorage(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSnapshot(): PersistedMotoSnapshot? {
        val raw = prefs.getString(KEY_SNAPSHOT_JSON, null) ?: return null
        return runCatching {
            val root = JSONObject(raw)
            val garage = parseGarage(root.optJSONArray("garage"))
            val activeId = root.optString("activeProfileId").takeIf { it.isNotBlank() }
            val isDark = root.optBoolean("isDarkMode", true)
            val theme = parseEnum(root.optString("themeMode"), VisualThemeMode.CYBER_CYAN)
            val trips = parseTrips(root.optJSONArray("tripHistory"))
            val intervals = if (root.has("componentIntervals")) {
                parseIntervals(root.optJSONArray("componentIntervals"))
            } else {
                null
            }
            val services = parseServices(root.optJSONArray("serviceHistory"))
            val fuelStats = parseFuelStats(root.optJSONObject("fuelStats"))
            val fuelHistory = parseFuelEntries(root.optJSONArray("fuelHistory"))
            val contacts = parseContacts(root.optJSONArray("emergencyContacts"))

            PersistedMotoSnapshot(
                garage = garage,
                activeProfileId = activeId,
                isDarkMode = isDark,
                themeMode = theme,
                tripHistory = trips,
                componentIntervals = intervals,
                serviceHistory = services,
                fuelStats = fuelStats,
                fuelHistory = fuelHistory,
                emergencyContacts = contacts
            )
        }.getOrNull()
    }

    fun saveSnapshot(snapshot: PersistedMotoSnapshot) {
        val root = JSONObject().apply {
            put("garage", serializeGarage(snapshot.garage))
            put("activeProfileId", snapshot.activeProfileId ?: "")
            put("isDarkMode", snapshot.isDarkMode)
            put("themeMode", snapshot.themeMode.name)
            put("tripHistory", serializeTrips(snapshot.tripHistory))
            if (snapshot.componentIntervals != null) {
                put("componentIntervals", serializeIntervals(snapshot.componentIntervals))
            }
            put("serviceHistory", serializeServices(snapshot.serviceHistory))
            put("fuelStats", serializeFuelStats(snapshot.fuelStats))
            put("fuelHistory", serializeFuelEntries(snapshot.fuelHistory))
            put("emergencyContacts", serializeContacts(snapshot.emergencyContacts))
        }
        prefs.edit().putString(KEY_SNAPSHOT_JSON, root.toString()).apply()
    }

    fun clearAll() {
        prefs.edit().remove(KEY_SNAPSHOT_JSON).apply()
    }

    private fun serializeGarage(list: List<MotoProfile>): JSONArray = JSONArray().apply {
        list.forEach { moto ->
            put(
                JSONObject().apply {
                    put("id", moto.id)
                    put("nickname", moto.nickname)
                    put("brandModel", moto.brandModel)
                    put("plateNumber", moto.plateNumber)
                    put("currentOdometerKm", moto.currentOdometerKm)
                    put("themeMode", moto.themeMode.name)
                    put("isDarkMode", moto.isDarkMode)
                    put("graphicStyle", moto.graphicStyle.name)
                    put("customImageUri", moto.customImageUri ?: "")
                    put("glowColorHex", moto.glowColorHex)
                    put("isConfigured", moto.isConfigured)
                }
            )
        }
    }

    private fun parseGarage(array: JSONArray?): List<MotoProfile> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                add(
                    MotoProfile(
                        id = obj.optString("id"),
                        nickname = obj.optString("nickname"),
                        brandModel = obj.optString("brandModel"),
                        plateNumber = obj.optString("plateNumber"),
                        currentOdometerKm = obj.optDouble("currentOdometerKm", 0.0),
                        themeMode = parseEnum(obj.optString("themeMode"), VisualThemeMode.CYBER_CYAN),
                        isDarkMode = obj.optBoolean("isDarkMode", true),
                        graphicStyle = parseEnum(obj.optString("graphicStyle"), BikeGraphicStyle.TRANSPARENT_STUDIO_PNG),
                        customImageUri = obj.optString("customImageUri").takeIf { it.isNotBlank() },
                        glowColorHex = obj.optString("glowColorHex", "#00F0FF"),
                        isConfigured = obj.optBoolean("isConfigured", true)
                    )
                )
            }
        }
    }

    private fun serializeTrips(list: List<TripRecord>): JSONArray = JSONArray().apply {
        list.forEach { trip ->
            put(
                JSONObject().apply {
                    put("id", trip.id)
                    put("dateDisplay", trip.dateDisplay)
                    put("distanceKm", trip.distanceKm)
                    put("peakSpeedKmh", trip.peakSpeedKmh)
                    put("avgSpeedKmh", trip.avgSpeedKmh)
                    put("movingTimeText", trip.movingTimeText)
                    put("totalTimeText", trip.totalTimeText)
                    put("gpsPointsCount", trip.gpsPointsCount)
                    put("startLocationName", trip.startLocationName)
                    put("endLocationName", trip.endLocationName)
                    put("startLat", trip.startLat)
                    put("startLon", trip.startLon)
                    put("endLat", trip.endLat)
                    put("endLon", trip.endLon)
                    put("isHidden", trip.isHidden)
                    put(
                        "routePoints",
                        JSONArray().apply {
                            trip.routePoints.forEach { pt ->
                                put(
                                    JSONObject().apply {
                                        put("lat", pt.latitude)
                                        put("lon", pt.longitude)
                                        put("spd", pt.speedKmh.toDouble())
                                        put("ts", pt.timestamp)
                                        if (pt.altitude != null) put("alt", pt.altitude)
                                    }
                                )
                            }
                        }
                    )
                }
            )
        }
    }

    private fun parseTrips(array: JSONArray?): List<TripRecord> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val ptsArray = obj.optJSONArray("routePoints")
                val points = buildList {
                    if (ptsArray != null) {
                        for (j in 0 until ptsArray.length()) {
                            val pt = ptsArray.optJSONObject(j) ?: continue
                            add(
                                RoutePoint(
                                    latitude = pt.optDouble("lat", 0.0),
                                    longitude = pt.optDouble("lon", 0.0),
                                    speedKmh = pt.optDouble("spd", 0.0).toFloat(),
                                    timestamp = pt.optLong("ts", 0L),
                                    altitude = if (pt.has("alt")) pt.optDouble("alt") else null
                                )
                            )
                        }
                    }
                }
                add(
                    TripRecord(
                        id = obj.optString("id"),
                        dateDisplay = obj.optString("dateDisplay"),
                        distanceKm = obj.optDouble("distanceKm", 0.0),
                        peakSpeedKmh = obj.optInt("peakSpeedKmh", 0),
                        avgSpeedKmh = obj.optInt("avgSpeedKmh", 0),
                        movingTimeText = obj.optString("movingTimeText", "00:00:00"),
                        totalTimeText = obj.optString("totalTimeText", "00:00:00"),
                        gpsPointsCount = obj.optInt("gpsPointsCount", points.size),
                        startLocationName = obj.optString("startLocationName", "Inicio GPS"),
                        endLocationName = obj.optString("endLocationName", "Destino"),
                        startLat = obj.optDouble("startLat", 0.0),
                        startLon = obj.optDouble("startLon", 0.0),
                        endLat = obj.optDouble("endLat", 0.0),
                        endLon = obj.optDouble("endLon", 0.0),
                        routePoints = points,
                        speedHistorySamples = points.map { it.speedKmh },
                        isHidden = obj.optBoolean("isHidden", false)
                    )
                )
            }
        }
    }

    private fun serializeIntervals(list: List<ComponentInterval>): JSONArray = JSONArray().apply {
        list.forEach { item ->
            put(
                JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("category", item.category.name)
                    put("remainingKm", item.remainingKm)
                    put("intervalKm", item.intervalKm)
                    put("lastServiceKm", item.lastServiceKm)
                    put("nextServiceKm", item.nextServiceKm)
                    put("lastServiceDate", item.lastServiceDate)
                    put("isUrgent", item.isUrgent)
                    put("recommendation", item.recommendation)
                    put("isConfigured", item.isConfigured)
                }
            )
        }
    }

    private fun parseIntervals(array: JSONArray?): List<ComponentInterval> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                add(
                    ComponentInterval(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        category = parseEnum(obj.optString("category"), ServiceCategory.GENERAL),
                        remainingKm = obj.optDouble("remainingKm", 0.0),
                        intervalKm = obj.optDouble("intervalKm", 3000.0),
                        lastServiceKm = obj.optDouble("lastServiceKm", 0.0),
                        nextServiceKm = obj.optDouble("nextServiceKm", 3000.0),
                        lastServiceDate = obj.optString("lastServiceDate", "Sin registrar"),
                        isUrgent = obj.optBoolean("isUrgent", false),
                        recommendation = obj.optString("recommendation", ""),
                        isConfigured = obj.optBoolean("isConfigured", false)
                    )
                )
            }
        }
    }

    private fun serializeServices(list: List<ServiceRecord>): JSONArray = JSONArray().apply {
        list.forEach { srv ->
            put(
                JSONObject().apply {
                    put("id", srv.id)
                    put("dateDisplay", srv.dateDisplay)
                    put("odometerKm", srv.odometerKm)
                    put("category", srv.category.name)
                    put("title", srv.title)
                    put("costMxn", srv.costMxn)
                    put("notes", srv.notes)
                    put("workshopName", srv.workshopName)
                    put("isUrgent", srv.isUrgent)
                }
            )
        }
    }

    private fun parseServices(array: JSONArray?): List<ServiceRecord> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                add(
                    ServiceRecord(
                        id = obj.optString("id"),
                        dateDisplay = obj.optString("dateDisplay"),
                        odometerKm = obj.optDouble("odometerKm", 0.0),
                        category = parseEnum(obj.optString("category"), ServiceCategory.GENERAL),
                        title = obj.optString("title"),
                        costMxn = obj.optDouble("costMxn", 0.0),
                        notes = obj.optString("notes"),
                        workshopName = obj.optString("workshopName"),
                        isUrgent = obj.optBoolean("isUrgent", false)
                    )
                )
            }
        }
    }

    private fun serializeFuelStats(stats: FuelStats): JSONObject = JSONObject().apply {
        put("estimatedEfficiencyKmPerL", stats.estimatedEfficiencyKmPerL)
        put("lastOdometer", stats.lastOdometer)
        put("averageFuelPricePerLiter", stats.averageFuelPricePerLiter)
    }

    private fun parseFuelStats(obj: JSONObject?): FuelStats {
        if (obj == null) return FuelStats()
        return FuelStats(
            estimatedEfficiencyKmPerL = obj.optDouble("estimatedEfficiencyKmPerL", 0.0),
            lastOdometer = obj.optDouble("lastOdometer", 0.0),
            averageFuelPricePerLiter = obj.optDouble("averageFuelPricePerLiter", 0.0)
        )
    }

    private fun serializeFuelEntries(list: List<FuelEntry>): JSONArray = JSONArray().apply {
        list.forEach { entry ->
            put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("dateDisplay", entry.dateDisplay)
                    put("liters", entry.liters)
                    put("costMxn", entry.costMxn)
                    put("odometerKm", entry.odometerKm)
                    put("fullTank", entry.fullTank)
                }
            )
        }
    }

    private fun parseFuelEntries(array: JSONArray?): List<FuelEntry> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                add(
                    FuelEntry(
                        id = obj.optString("id"),
                        dateDisplay = obj.optString("dateDisplay"),
                        liters = obj.optDouble("liters", 0.0),
                        costMxn = obj.optDouble("costMxn", 0.0),
                        odometerKm = obj.optDouble("odometerKm", 0.0),
                        fullTank = obj.optBoolean("fullTank", true)
                    )
                )
            }
        }
    }

    private fun serializeContacts(list: List<EmergencyContact>): JSONArray = JSONArray().apply {
        list.forEach { c ->
            put(
                JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("phone", c.phone)
                    put("relationship", c.relationship)
                    put("isPrimary", c.isPrimary)
                    put("voiceCommandAlias", c.voiceCommandAlias)
                }
            )
        }
    }

    private fun parseContacts(array: JSONArray?): List<EmergencyContact> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                add(
                    EmergencyContact(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        phone = obj.optString("phone"),
                        relationship = obj.optString("relationship"),
                        isPrimary = obj.optBoolean("isPrimary", false),
                        voiceCommandAlias = obj.optString("voiceCommandAlias")
                    )
                )
            }
        }
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String, fallback: T): T {
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }

    companion object {
        private const val PREFS_NAME = "motodash_user_data"
        private const val KEY_SNAPSHOT_JSON = "user_snapshot_v1"
    }
}
