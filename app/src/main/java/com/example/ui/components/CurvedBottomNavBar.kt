package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CairoFontFamily

enum class AppNavDestination {
    HOME,
    MUSHAF,
    COACH,
    PROFILE,
    TAJWEED_GUIDE
}

/**
 * Curved floating-center bottom navigation bar matching the user's emerald-and-gold reference UI:
 * RTL order: الرئيسية | المصحف | [Center Gold Quran Orb] | التلاوة | حسابي
 */
@Composable
fun CurvedBottomNavBar(
    activeDestination: AppNavDestination,
    isDarkTheme: Boolean,
    onNavigate: (AppNavDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val barBg = if (isDarkTheme) Color(0xFF061510) else Color(0xFFFDF9F1)
    val barBorder = if (isDarkTheme) Color(0xFF26493C) else Color(0xFFE0D0AD)
    val activeColor = if (isDarkTheme) Color(0xFFE7C878) else Color(0xFF0B5138)
    val activePillBg = if (isDarkTheme) Color(0x28E7C878) else Color(0xFFE4EEE7)
    val inactiveColor = if (isDarkTheme) Color(0x99F4EFE2) else Color(0xFF6A6F68)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = barBg,
                shadowElevation = 10.dp,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .border(1.dp, barBorder, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                ) {
                    NavBarTabItem(
                        label = "الرئيسية",
                        icon = Icons.Rounded.Home,
                        selected = activeDestination == AppNavDestination.HOME,
                        activeColor = activeColor,
                        inactiveColor = inactiveColor,
                        pillBg = activePillBg,
                        onClick = { onNavigate(AppNavDestination.HOME) },
                        testTag = "nav_home"
                    )
                    NavBarTabItem(
                        label = "المصحف",
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        selected = activeDestination == AppNavDestination.MUSHAF,
                        activeColor = activeColor,
                        inactiveColor = inactiveColor,
                        pillBg = activePillBg,
                        onClick = { onNavigate(AppNavDestination.MUSHAF) },
                        testTag = "nav_mushaf"
                    )

                    // Spacer for elevated center Quran emblem
                    Spacer(modifier = Modifier.size(64.dp))

                    NavBarTabItem(
                        label = "التلاوة",
                        icon = Icons.Rounded.HeadsetMic,
                        selected = activeDestination == AppNavDestination.COACH,
                        activeColor = activeColor,
                        inactiveColor = inactiveColor,
                        pillBg = activePillBg,
                        onClick = { onNavigate(AppNavDestination.COACH) },
                        testTag = "nav_live_coach"
                    )
                    NavBarTabItem(
                        label = "حسابي",
                        icon = Icons.Rounded.Person,
                        selected = activeDestination == AppNavDestination.PROFILE,
                        activeColor = activeColor,
                        inactiveColor = inactiveColor,
                        pillBg = activePillBg,
                        onClick = { onNavigate(AppNavDestination.PROFILE) },
                        testTag = "nav_profile"
                    )
                }
            }

            // Elevated Center Gold-Ringed Emerald Quran Emblem Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = (-24).dp)
                    .size(64.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color(0xFFE9C975))
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF106A4A), Color(0xFF073A28))
                        )
                    )
                    .clickable { onNavigate(AppNavDestination.MUSHAF) }
                    .testTag("nav_center_mushaf_orb")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = "فتح المصحف",
                    tint = Color(0xFFFFF4D2),
                    modifier = Modifier.size(29.dp)
                )
            }
        }
    }
}

@Composable
private fun NavBarTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    pillBg: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) pillBg else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) activeColor else inactiveColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = CairoFontFamily,
                fontSize = 10.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) activeColor else inactiveColor,
            maxLines = 1
        )
    }
}
