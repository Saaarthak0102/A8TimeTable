package com.sarthak.dotslot.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarthak.dotslot.data.ProfilePrefs
import com.sarthak.dotslot.ui.onboarding.PrimaryPillButton
import com.sarthak.dotslot.ui.onboarding.SecondaryPillButton
import com.sarthak.dotslot.ui.theme.DotSlotColors
import com.sarthak.dotslot.ui.theme.DotoFont
import com.sarthak.dotslot.ui.theme.SpaceGroteskFont

@Composable
fun SettingsTab(
    profileId: String,
    onSelectProfile: (String) -> Unit,
    onAddWidget: () -> Unit,
    onBatterySettings: () -> Unit,
    onRefreshWidget: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "SETTINGS",
            fontFamily = DotoFont,
            fontSize = 28.sp,
            color = DotSlotColors.TextPrimary
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(DotSlotColors.Card)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "PROFILE",
                fontFamily = DotoFont,
                fontSize = 11.5.sp,
                letterSpacing = 1.4.sp,
                color = DotSlotColors.TextSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    ProfilePrefs.PROFILE_SARTHAK to "Sarthak",
                    ProfilePrefs.PROFILE_PRATYAKSH to "Pratyaksh"
                ).forEach { (id, label) ->
                    val selected = id == profileId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(if (selected) DotSlotColors.TextPrimary else DotSlotColors.CardSubtle)
                            .border(
                                width = if (selected) 0.dp else 1.dp,
                                color = DotSlotColors.Divider,
                                shape = CircleShape
                            )
                            .clickable { onSelectProfile(id) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (selected) DotSlotColors.Background else DotSlotColors.TextPrimary
                        )
                    }
                }
            }
        }

        PrimaryPillButton(text = "Add widget", onClick = onAddWidget)
        SecondaryPillButton(text = "Battery settings", onClick = onBatterySettings)
        SecondaryPillButton(text = "Refresh widget", onClick = onRefreshWidget)

        Spacer(Modifier.height(6.dp))
        Text(
            text = "Switching profile updates the app, home-screen widget, and exact alarms immediately.",
            fontFamily = SpaceGroteskFont,
            fontSize = 12.5.sp,
            color = DotSlotColors.TextSecondary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}
