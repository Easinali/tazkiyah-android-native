package app.tazkiyah.prayer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            .padding(top = 3.dp, bottom = 3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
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

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) colors.primary else colors.textSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = label,
                        color = if (isSelected) colors.primary else colors.textSecondary,
                        fontFamily = font,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 10.sp
                    )
                    if (isSelected) {
                        Spacer(modifier = Modifier.height(1.dp))
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(colors.primary)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(5.dp))
                    }
                }
            }
        }
    }
}
