package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.ComponentInterval
import com.example.model.MotoProfile
import com.example.model.ServiceCategory
import com.example.model.ServiceRecord
import com.example.service.PdfReportExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("MotoDash", appName)
    }

    @Test
    fun `pdf generation creates valid file`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val exporter = PdfReportExporter(context)

        val profile = MotoProfile()
        val intervals = listOf(
            ComponentInterval(
                id = "i1",
                name = "Aceite",
                category = ServiceCategory.ACEITE,
                remainingKm = 2773.1,
                intervalKm = 3000.0,
                lastServiceKm = 3000.0,
                nextServiceKm = 6000.0
            )
        )
        val records = listOf(
            ServiceRecord(
                id = "r1",
                dateDisplay = "01 nov 2026",
                odometerKm = 3000.0,
                category = ServiceCategory.ACEITE,
                title = "Cambio de Aceite",
                costMxn = 650.0
            )
        )

        val pdfFile = exporter.generateMaintenancePdf(profile, intervals, records)
        assertNotNull(pdfFile)
        assertTrue(pdfFile!!.exists())
        assertTrue(pdfFile.length() > 0)
    }

    @Test
    fun `viewModel navigation back stack returns step by step to previous tabs`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.ui.viewmodel.MotoDashboardViewModel(app)

        assertEquals(0, vm.selectedTab.value)
        assertEquals(false, vm.canNavigateBackTab.value)

        vm.selectTab(1) // Viajes
        vm.selectTab(3) // Gasolina
        vm.selectTab(4) // Datos

        assertEquals(4, vm.selectedTab.value)
        assertTrue(vm.canNavigateBackTab.value)

        assertTrue(vm.navigateBackTab())
        assertEquals(3, vm.selectedTab.value)

        assertTrue(vm.navigateBackTab())
        assertEquals(1, vm.selectedTab.value)

        assertTrue(vm.navigateBackTab())
        assertEquals(0, vm.selectedTab.value)
        assertEquals(false, vm.canNavigateBackTab.value)
    }

    @Test
    fun `spotify oauth builds valid pkce authorize url and reports errors`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val spotify = com.example.service.SpotifyMusicService(context)
        spotify.spotifyClientId = "test_client_id_12345"

        val url = spotify.buildOAuthLoginUrl()
        val parsed = android.net.Uri.parse(url)

        assertEquals("https", parsed.scheme)
        assertEquals("accounts.spotify.com", parsed.host)
        assertEquals("/authorize", parsed.path)
        assertEquals("test_client_id_12345", parsed.getQueryParameter("client_id"))
        assertEquals("code", parsed.getQueryParameter("response_type"))
        assertEquals("motodash://callback", parsed.getQueryParameter("redirect_uri"))
        assertEquals("S256", parsed.getQueryParameter("code_challenge_method"))
        assertTrue(!parsed.getQueryParameter("code_challenge").isNullOrBlank())
        assertTrue(!parsed.getQueryParameter("state").isNullOrBlank())

        spotify.handleOAuthRedirectUri(android.net.Uri.parse("motodash://callback?error=access_denied"))
        assertEquals("Cancelaste la autorización en Spotify.", spotify.lastAuthError.value)
    }

    @Test
    fun `viewModel toggles voice mute state`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.ui.viewmodel.MotoDashboardViewModel(app)

        assertEquals(false, vm.isVoiceMuted.value)
        vm.toggleVoiceMute()
        assertEquals(true, vm.isVoiceMuted.value)
        vm.toggleVoiceMute()
        assertEquals(false, vm.isVoiceMuted.value)
    }

    @Test
    fun `repository persists user entered data locally and clears on reset`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo1 = com.example.data.MotoRepository(context)
        repo1.resetAllAppData()

        repo1.addMotorcycle(
            MotoProfile(
                id = "user_bike_1",
                nickname = "MI MOTO",
                brandModel = "DUKE 390",
                plateNumber = "99AA1",
                currentOdometerKm = 1800.0,
                isConfigured = true
            )
        )

        val repo2 = com.example.data.MotoRepository(context)
        assertTrue(repo2.profile.value.isConfigured)
        assertEquals("MI MOTO", repo2.profile.value.nickname)
        assertEquals(1800.0, repo2.profile.value.currentOdometerKm, 0.01)

        repo2.resetAllAppData()

        val repo3 = com.example.data.MotoRepository(context)
        assertEquals(false, repo3.profile.value.isConfigured)
        assertTrue(repo3.garage.value.isEmpty())
    }
}
