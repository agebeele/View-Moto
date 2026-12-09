package com.example

import com.example.data.MotoRepository
import com.example.model.BikeGraphicStyle
import com.example.model.EmergencyContact
import com.example.model.FuelEntry
import com.example.model.MotoProfile
import com.example.model.RoutePoint
import com.example.model.ServiceCategory
import com.example.model.ServiceRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun freshRepository_startsEmptyAndUnconfigured() {
        val repo = MotoRepository()
        val profile = repo.profile.value

        assertFalse(profile.isConfigured)
        assertTrue(repo.garage.value.isEmpty())
        assertTrue(repo.tripHistory.value.isEmpty())
        assertTrue(repo.serviceHistory.value.isEmpty())
        assertTrue(repo.fuelHistory.value.isEmpty())
        assertTrue(repo.emergencyContacts.value.isEmpty())
        assertEquals(0.0, profile.currentOdometerKm, 0.01)
        assertEquals(0.0, repo.fuelStats.value.estimatedEfficiencyKmPerL, 0.01)
        assertTrue(repo.componentIntervals.value.none { it.isConfigured })
    }

    @Test
    fun profileTheme_defaultsToDarkAndSupportsLightToggle() {
        val repo = MotoRepository()
        assertTrue(repo.profile.value.isDarkMode)
        repo.updateProfile { it.copy(isDarkMode = !it.isDarkMode) }
        assertFalse(repo.profile.value.isDarkMode)
    }

    @Test
    fun addServiceRecord_updatesComponentInterval() {
        val repo = MotoRepository()
        val initialRecordCount = repo.serviceHistory.value.size

        val newRecord = ServiceRecord(
            id = "test_srv_1",
            dateDisplay = "10 nov 2026",
            odometerKm = 3955.0,
            category = ServiceCategory.ACEITE,
            title = "Cambio de Aceite Sintético",
            costMxn = 750.0
        )
        repo.addServiceRecord(newRecord)

        assertEquals(initialRecordCount + 1, repo.serviceHistory.value.size)
        val oilInterval = repo.componentIntervals.value.first { it.category == ServiceCategory.ACEITE }
        assertEquals(3955.0, oilInterval.lastServiceKm, 0.1)
        assertTrue(oilInterval.isConfigured)
    }

    @Test
    fun rideToggle_tracksTelemetryAndAddsTrip() {
        val repo = MotoRepository()
        assertFalse(repo.activeTrip.value.isRiding)

        repo.toggleRide(true)
        assertTrue(repo.activeTrip.value.isRiding)

        repo.updateActiveTelemetry(speed = 65, deltaDistance = 1.5)
        assertEquals(65, repo.activeTrip.value.currentSpeedKmh)
        assertEquals(65, repo.activeTrip.value.peakSpeedKmh)
        assertEquals(1.5, repo.activeTrip.value.distanceKm, 0.01)

        val beforeCount = repo.tripHistory.value.size
        repo.toggleRide(false)
        assertFalse(repo.activeTrip.value.isRiding)
        assertEquals(beforeCount + 1, repo.tripHistory.value.size)
    }

    @Test
    fun emergencyContacts_supportsAddUpdateAndDelete() {
        val repo = MotoRepository()
        val initialCount = repo.emergencyContacts.value.size

        val added = EmergencyContact(
            id = "em_test_1",
            name = "Luis Mecánico",
            phone = "5544332211",
            relationship = "Auxilio Vial",
            isPrimary = false
        )
        repo.addEmergencyContact(added)
        assertEquals(initialCount + 1, repo.emergencyContacts.value.size)

        repo.updateEmergencyContact(added.copy(name = "Luis Taller", phone = "5599887766", isPrimary = true))
        val updated = repo.emergencyContacts.value.first { it.id == "em_test_1" }
        assertEquals("Luis Taller", updated.name)
        assertEquals("5599887766", updated.phone)
        assertTrue(updated.isPrimary)

        repo.deleteEmergencyContact("em_test_1")
        assertEquals(initialCount, repo.emergencyContacts.value.size)
    }

    @Test
    fun componentServiceDate_andOdometerAutoAdjustsRemainingKm() {
        val repo = MotoRepository()
        repo.updateOdometer(3500.0)

        repo.updateComponentService(
            intervalId = "interval_oil",
            serviceDate = "01 dic 2026",
            serviceKm = 2000.0,
            intervalKm = 3000.0
        )

        val updatedOil = repo.componentIntervals.value.first { it.id == "interval_oil" }
        assertEquals("01 dic 2026", updatedOil.lastServiceDate)
        assertEquals(2000.0, updatedOil.lastServiceKm, 0.01)
        assertEquals(5000.0, updatedOil.nextServiceKm, 0.01)
        assertEquals(1500.0, updatedOil.remainingKm, 0.01)
        assertFalse(updatedOil.isUrgent)
        assertTrue(updatedOil.isConfigured)

        repo.updateOdometer(4800.0)
        val urgentOil = repo.componentIntervals.value.first { it.id == "interval_oil" }
        assertEquals(200.0, urgentOil.remainingKm, 0.01)
        assertTrue(urgentOil.isUrgent)
    }

    @Test
    fun gpsTelemetry_accumulatesRoutePointsAndSavesTrip() {
        val repo = MotoRepository()
        val initialOdo = repo.profile.value.currentOdometerKm
        val initialTripCount = repo.tripHistory.value.size

        repo.toggleRide(true)
        assertTrue(repo.activeTrip.value.isRiding)
        assertTrue(repo.activeTrip.value.gpsCoordinates.isEmpty())

        repo.updateActiveGpsTelemetry(
            speedKmh = 35,
            deltaDistanceKm = 0.015,
            routePoint = RoutePoint(19.4326, -99.1332, 35f),
            headingDegrees = 45f,
            streetName = "Av. Paseo de la Reforma"
        )
        repo.incrementRideClock()
        repo.updateActiveGpsTelemetry(
            speedKmh = 52,
            deltaDistanceKm = 0.025,
            routePoint = RoutePoint(19.4331, -99.1325, 52f),
            headingDegrees = 48f,
            streetName = "Av. Paseo de la Reforma"
        )

        val active = repo.activeTrip.value
        assertEquals(2, active.gpsCoordinates.size)
        assertEquals(52, active.peakSpeedKmh)
        assertEquals("Av. Paseo de la Reforma", active.currentStreet)
        assertTrue(active.hasGpsSignal)

        repo.toggleRide(false)
        assertFalse(repo.activeTrip.value.isRiding)
        assertEquals(initialTripCount + 1, repo.tripHistory.value.size)

        val savedTrip = repo.tripHistory.value.first()
        assertEquals(2, savedTrip.routePoints.size)
        assertEquals(19.4326, savedTrip.startLat, 0.0001)
        assertEquals(-99.1325, savedTrip.endLon, 0.0001)
        assertEquals(initialOdo + 0.04, repo.profile.value.currentOdometerKm, 0.001)
    }

    @Test
    fun resetAllAppData_clearsUserDataAndRestoresCleanState() {
        val repo = MotoRepository()
        repo.addMotorcycle(
            MotoProfile(
                id = "m_1",
                nickname = "TORMENTA",
                brandModel = "MT-07",
                plateNumber = "XYZ123",
                currentOdometerKm = 4200.0,
                graphicStyle = BikeGraphicStyle.TRANSPARENT_STUDIO_PNG,
                isConfigured = true
            )
        )
        repo.addFuelEntry(FuelEntry("f1", "Hoy", 8.0, 200.0, 4200.0))
        repo.addEmergencyContact(EmergencyContact("e1", "Familiar", "5511223344", "Hermano", true))

        assertTrue(repo.profile.value.isConfigured)
        assertEquals(1, repo.garage.value.size)

        repo.resetAllAppData()

        assertFalse(repo.profile.value.isConfigured)
        assertTrue(repo.garage.value.isEmpty())
        assertTrue(repo.fuelHistory.value.isEmpty())
        assertTrue(repo.emergencyContacts.value.isEmpty())
        assertTrue(repo.componentIntervals.value.none { it.isConfigured })
    }
}
