package app.tazkiyah.prayer.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.uiFont

enum class AppTab(val id: String, val labelBn: String, val labelEn: String) {
    HOME("home", "হোম", "Home"),
    QURAN("quran", "কুরআন", "Quran"),
    HADITH("hadith", "হাদিস", "Hadith"),
    DUA("dua", "দুয়া", "Dua"),
    MOSQUE("mosque", "মসজিদ", "Mosque")
}

@Composable
fun BottomNavigationBar(
    currentTab: AppTab,
    language: Lang,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val font = uiFont(language)
    val navShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 10.dp, shape = navShape, clip = false)
            .clip(navShape)
            .background(colors.surface)
            .border(1.dp, colors.border.copy(alpha = 0.7f), navShape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                val isSelected = tab == currentTab
                val label = L10n.tr(language, tab.labelBn, tab.labelEn)
                val icon = when (tab) {
                    AppTab.HOME -> if (isSelected) Icons.Filled.Home else Icons.Outlined.Home
                    AppTab.QURAN -> if (isSelected) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
                    AppTab.HADITH -> if (isSelected) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder
                    AppTab.DUA -> if (isSelected) Icons.Filled.VolunteerActivism else Icons.Outlined.VolunteerActivism
                    AppTab.MOSQUE -> if (isSelected) Icons.Filled.Mosque else Icons.Outlined.Mosque
                }

                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) colors.primary.copy(alpha = 0.14f) else Color.Transparent,
                    animationSpec = tween(220),
                    label = "nav_pill_bg"
                )
                val tintColor by animateColorAsState(
                    targetValue = if (isSelected) colors.primary else colors.textSecondary,
                    animationSpec = tween(200),
                    label = "nav_tint"
                )
                val indicatorWidth by animateDpAsState(
                    targetValue = if (isSelected) 18.dp else 0.dp,
                    animationSpec = tween(220),
                    label = "nav_indicator"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onTabSelected(tab) }
                        .padding(vertical = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(pillBg)
                            .padding(horizontal = 12.dp, vertical = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = tintColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = label,
                        color = tintColor,
                        fontFamily = font,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 10.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Box(
                        modifier = Modifier
                            .width(indicatorWidth)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(colors.primary)
                    )
                }
            }
        }
    }
}
