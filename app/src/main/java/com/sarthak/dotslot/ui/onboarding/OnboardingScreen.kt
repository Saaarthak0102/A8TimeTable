package com.sarthak.dotslot.ui.onboarding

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarthak.dotslot.data.ProfilePrefs
import com.sarthak.dotslot.ui.theme.DotSlotColors
import com.sarthak.dotslot.ui.theme.DotoFont
import com.sarthak.dotslot.ui.theme.InstrumentSerifFont
import com.sarthak.dotslot.ui.theme.SpaceGroteskFont

@Composable
fun OnboardingScreen(
    onSelectProfile: (String) -> Unit,
    onAddWidget: () -> Unit,
    onBatterySettings: () -> Unit,
    onFinish: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DotSlotColors.Background)
            .padding(horizontal = 24.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "DOTSLOT",
                fontFamily = DotoFont,
                fontSize = 14.sp,
                letterSpacing = 2.sp,
                color = DotSlotColors.TextSecondary
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = if (step == 0) "Who are you?" else "Add widget",
                fontFamily = DotoFont,
                fontSize = 32.sp,
                color = DotSlotColors.TextPrimary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (step == 0) {
                    "Pick your timetable profile. You can switch anytime in Settings."
                } else {
                    "Pin the 4×2 widget to your home screen for live class updates."
                },
                fontFamily = SpaceGroteskFont,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = DotSlotColors.TextSecondary
            )
        }

        if (step == 0) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ProfilePickCard(
                    name = "Sarthak",
                    subtitle = "SCE · Photovoltaic · GenAI",
                    onClick = {
                        onSelectProfile(ProfilePrefs.PROFILE_SARTHAK)
                        step = 1
                    }
                )
                ProfilePickCard(
                    name = "Pratyaksh",
                    subtitle = "Network Sec · Cyber Sec · Agentic AI",
                    onClick = {
                        onSelectProfile(ProfilePrefs.PROFILE_PRATYAKSH)
                        step = 1
                    }
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryPillButton(text = "Add widget", onClick = onAddWidget)
                SecondaryPillButton(text = "Battery settings", onClick = onBatterySettings)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Set Battery usage to Unrestricted on Nothing OS so class-boundary alarms fire on time.",
                    fontFamily = SpaceGroteskFont,
                    fontSize = 13.sp,
                    color = DotSlotColors.TextSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .clickable { onFinish() }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Skip to Home",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        color = DotSlotColors.TextSecondary
                    )
                }
            }
        }

        // Dotted page indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(2) { idx ->
                Box(
                    modifier = Modifier
                        .size(if (idx == step) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (idx == step) DotSlotColors.TextPrimary else DotSlotColors.Divider)
                )
                if (idx == 0) Spacer(Modifier.width(8.dp))
            }
        }
    }
}

@Composable
private fun ProfilePickCard(
    name: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(DotSlotColors.Card)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 26.dp)
    ) {
        Text(
            text = name,
            fontFamily = InstrumentSerifFont,
            fontSize = 36.sp,
            color = DotSlotColors.TextPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            fontFamily = SpaceGroteskFont,
            fontSize = 13.5.sp,
            color = DotSlotColors.TextSecondary
        )
    }
}

@Composable
fun PrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(CircleShape)
            .background(DotSlotColors.TextPrimary)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = SpaceGroteskFont,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = DotSlotColors.Background
        )
    }
}

@Composable
fun SecondaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(CircleShape)
            .background(DotSlotColors.Card)
            .border(1.dp, DotSlotColors.Divider, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = SpaceGroteskFont,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = DotSlotColors.TextPrimary
        )
    }
}
