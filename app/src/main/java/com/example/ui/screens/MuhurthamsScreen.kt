package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppStrings
import com.example.data.Muhurthams2027
import com.example.model.AppLanguage
import com.example.model.MuhurthamDate
import com.example.model.MuhurthamType
import com.example.ui.components.AlmanacChevronRightIcon
import com.example.ui.components.MuhurthamBookIcon
import com.example.ui.components.MuhurthamHomeIcon
import com.example.ui.components.MuhurthamMarriageIcon
import com.example.ui.components.MuhurthamNamingIcon
import com.example.ui.components.MuhurthamVehicleIcon
import com.example.ui.components.SectionBadge
import com.example.ui.theme.LocalAlmanacColors

@Composable
fun MuhurthamsScreen(
    lang: AppLanguage,
    selectedType: MuhurthamType,
    onSelectType: (MuhurthamType) -> Unit,
    onOpenDateInCalendar: (Int, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalAlmanacColors.current
    val bgColor = MaterialTheme.colorScheme.background
    val list = remember(selectedType) { Muhurthams2027.forType(selectedType) }
    val grouped = remember(list) { list.groupBy { it.month }.toSortedMap() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${AppStrings.tabMuhurthams(lang)} 2027",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (lang == AppLanguage.TELUGU) "శుభకార్యాలకు అనుకూలమైన తేదీలు & సమయాలు"
                    else "Auspicious Telugu dates & timings for life milestones",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Flat category pills with custom 1.75px monochrome icons + right-edge scroll fade
        item(key = "chips") {
            val tabs = listOf(
                MuhurthamType.MARRIAGE to AppStrings.muhurthamMarriage(lang),
                MuhurthamType.GRIHAPRAVESAM to AppStrings.muhurthamGriha(lang),
                MuhurthamType.NAMING to AppStrings.muhurthamNaming(lang),
                MuhurthamType.VEHICLE to AppStrings.muhurthamVehicle(lang),
                MuhurthamType.AKSHARABHYASAM to AppStrings.muhurthamAkshara(lang)
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(end = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEach { (type, label) ->
                        val selected = selectedType == type
                        val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        val iconColor = if (selected) MaterialTheme.colorScheme.onPrimary else ext.iconStroke
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("muhurtham_tab_${type.name}")
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) ext.shubhaAccent else MaterialTheme.colorScheme.surface
                                )
                                .border(
                                    1.dp,
                                    if (selected) ext.shubhaAccent else ext.cardBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectType(type) }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                when (type) {
                                    MuhurthamType.MARRIAGE -> MuhurthamMarriageIcon(color = iconColor)
                                    MuhurthamType.GRIHAPRAVESAM -> MuhurthamHomeIcon(color = iconColor)
                                    MuhurthamType.NAMING -> MuhurthamNamingIcon(color = iconColor)
                                    MuhurthamType.VEHICLE -> MuhurthamVehicleIcon(color = iconColor)
                                    MuhurthamType.AKSHARABHYASAM -> MuhurthamBookIcon(color = iconColor)
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                                    color = fg,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(28.dp)
                        .height(48.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, bgColor)
                            )
                        )
                )
            }
        }

        // Disclaimer callout ("సూచన"): #F3ECE0 (light) / #231D18 (dark) with 3dp left accent border
        item(key = "disclaimer") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = ext.disclaimerBg,
                border = BorderStroke(1.dp, ext.cardBorder),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .fillMaxHeight()
                            .background(ext.ashubhaAccent)
                    )
                    Text(
                        text = AppStrings.muhurthamDisclaimer(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }
        }

        grouped.forEach { (month, itemsForMonth) ->
            item(key = "m_hdr_$month") {
                Text(
                    text = "${AppStrings.gregorianMonthName(lang, month)} 2027",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 6.dp, start = 2.dp)
                )
            }
            items(itemsForMonth, key = { it.id }) { m ->
                MuhurthamRowCard(
                    item = m,
                    lang = lang,
                    onClick = { onOpenDateInCalendar(m.year, m.month, m.day) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun MuhurthamRowCard(
    item: MuhurthamDate,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val ext = LocalAlmanacColors.current
    val shortMonth = AppStrings.gregorianMonthShort(lang, item.month)
    val isNight = item.windowLabel.te.trimStart().startsWith("రా") ||
            (item.windowLabel.en.contains("PM") &&
                    (item.windowLabel.en.startsWith("7:") || item.windowLabel.en.startsWith("8:") ||
                            item.windowLabel.en.startsWith("9:") || item.windowLabel.en.startsWith("10:")))

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("muhurtham_card_${item.id}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ext.ekadashiTint)
                    .padding(vertical = 8.dp, horizontal = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = item.day.toString(),
                        style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = if (ext.isDark) FontWeight.Medium else FontWeight.SemiBold,
                        color = ext.ekadashiText
                    )
                    Text(
                        text = shortMonth,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.ekadashiText,
                        maxLines = 1
                    )
                }
            }

            // Left-aligned time, nakshatra/tithi, description — no repeated clock icon!
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.windowLabel.get(lang),
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Medium,
                        color = ext.shubhaAccent
                    )
                    if (isNight) {
                        SectionBadge(
                            text = AppStrings.nightBadge(lang),
                            containerColor = ext.nightPillBg,
                            contentColor = ext.nightPillText,
                            borderColor = if (ext.isDark) Color.Transparent else ext.cardBorder
                        )
                    }
                }
                Text(
                    text = "${item.nakshatra.get(lang)} • ${item.tithi.get(lang)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = item.note.get(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AlmanacChevronRightIcon(
                color = ext.iconStroke,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
