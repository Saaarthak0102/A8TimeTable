package com.sarthak.dotslot

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.sarthak.a8widget.A8WidgetProvider
import com.sarthak.dotslot.data.ProfilePrefs
import com.sarthak.dotslot.data.ScheduleRepository
import com.sarthak.dotslot.export.TimetableExporter
import com.sarthak.dotslot.ui.HomeScreen
import com.sarthak.dotslot.ui.onboarding.OnboardingScreen
import com.sarthak.dotslot.ui.theme.DotSlotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Opening the app refreshes any placed widget and reschedules alarms
        A8WidgetProvider.refreshAll(this)

        val rootData = ScheduleRepository.load(this)

        setContent {
            var savedProfile by remember { mutableStateOf(ProfilePrefs.getProfileId(this)) }
            var showOnboarding by remember { mutableStateOf(savedProfile == null) }

            val selectProfile: (String) -> Unit = { id ->
                ProfilePrefs.setProfileId(this, id)
                savedProfile = id
                A8WidgetProvider.refreshAll(this)
            }

            DotSlotTheme {
                if (showOnboarding || savedProfile == null) {
                    OnboardingScreen(
                        onSelectProfile = selectProfile,
                        onAddWidget = ::requestPinWidget,
                        onBatterySettings = ::openBatterySettings,
                        onFinish = { showOnboarding = false }
                    )
                } else {
                    val activeId = savedProfile!!
                    val profileData = remember(activeId) { rootData.resolveProfile(activeId) }
                    val profileLabel = rootData.profiles[activeId]?.label
                        ?: activeId.replaceFirstChar { it.uppercase() }

                    HomeScreen(
                        profileId = activeId,
                        profileLabel = profileLabel,
                        data = profileData,
                        onSelectProfile = selectProfile,
                        onAddWidget = ::requestPinWidget,
                        onBatterySettings = ::openBatterySettings,
                        onRefreshWidget = {
                            A8WidgetProvider.refreshAll(this)
                            Toast.makeText(this, "Widget refreshed", Toast.LENGTH_SHORT).show()
                        },
                        onSaveGridImage = {
                            TimetableExporter.saveToGallery(this, profileLabel, profileData)
                                .onSuccess { path ->
                                    Toast.makeText(this, "Saved to $path", Toast.LENGTH_LONG).show()
                                }
                                .onFailure { err ->
                                    Toast.makeText(
                                        this,
                                        "Save failed: ${err.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                        }
                    )
                }
            }
        }
    }

    private fun requestPinWidget() {
        val manager = AppWidgetManager.getInstance(this)
        val provider = ComponentName(this, A8WidgetProvider::class.java)
        if (manager.isRequestPinAppWidgetSupported) {
            manager.requestPinAppWidget(provider, null, null)
        } else {
            Toast.makeText(
                this,
                "Add the DotSlot widget from your home screen picker.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun openBatterySettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        startActivity(intent)
    }
}
