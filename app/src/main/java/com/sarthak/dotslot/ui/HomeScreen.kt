package com.sarthak.dotslot.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarthak.dotslot.data.ScheduleData
import com.sarthak.dotslot.ui.settings.SettingsTab
import com.sarthak.dotslot.ui.theme.DotSlotColors
import com.sarthak.dotslot.ui.theme.SpaceGroteskFont
import com.sarthak.dotslot.ui.today.TodayTab
import com.sarthak.dotslot.ui.week.WeekTab
import kotlinx.coroutines.delay
import java.time.LocalDateTime

private enum class HomeTab(val label: String) {
    TODAY("Today"),
    WEEK("Week"),
    SETTINGS("Settings")
}

@Composable
fun HomeScreen(
    profileId: String,
    profileLabel: String,
    data: ScheduleData,
    onSelectProfile: (String) -> Unit,
    onAddWidget: () -> Unit,
    onBatterySettings: () -> Unit,
    onRefreshWidget: () -> Unit,
    onSaveGridImage: () -> Unit
) {
    var tab by remember { mutableStateOf(HomeTab.TODAY) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            now = LocalDateTime.now()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DotSlotColors.Background)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            when (tab) {
                HomeTab.TODAY -> TodayTab(profileLabel = profileLabel, data = data, now = now)
                HomeTab.WEEK -> WeekTab(
                    data = data,
                    now = now,
                    onSaveGridImage = onSaveGridImage
                )
                HomeTab.SETTINGS -> SettingsTab(
                    profileId = profileId,
                    onSelectProfile = onSelectProfile,
                    onAddWidget = onAddWidget,
                    onBatterySettings = onBatterySettings,
                    onRefreshWidget = onRefreshWidget
                )
            }
        }

        // Minimal dark bottom navigation bar
        HorizontalDivider(thickness = 1.dp, color = DotSlotColors.Divider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DotSlotColors.Background)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeTab.entries.forEach { item ->
                val selected = item == tab
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) DotSlotColors.TextPrimary else Color.Transparent)
                        .clickable { tab = item }
                        .padding(horizontal = 22.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.label,
                        fontFamily = SpaceGroteskFont,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.5.sp,
                        color = if (selected) DotSlotColors.Background else DotSlotColors.TextSecondary
                    )
                }
            }
        }
    }
}
