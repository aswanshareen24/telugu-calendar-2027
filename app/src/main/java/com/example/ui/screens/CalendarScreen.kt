package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppStrings
import com.example.data.PanchangamCalculator
import com.example.data.local.CalendarNoteEntity
import com.example.model.AppLanguage
import com.example.model.DailyPanchangam
import com.example.model.TeluguCity
import com.example.model.TimeFormatMode
import com.example.model.TimingSlot
import com.example.ui.CalendarDayCell
import com.example.ui.CalendarUiState
import com.example.ui.components.AlmanacChevronLeftIcon
import com.example.ui.components.AlmanacChevronRightIcon
import com.example.ui.components.AlmanacClockIcon
import com.example.ui.components.AlmanacLocationIcon
import com.example.ui.components.AlmanacNoteIcon
import com.example.ui.components.AlmanacShareIcon
import com.example.ui.components.LegendDot
import com.example.ui.components.SectionBadge
import com.example.ui.components.SoftInfoCard
import com.example.ui.components.sharePanchangam
import com.example.ui.theme.LocalAlmanacColors
import java.util.Calendar
import java.util.TimeZone

private data class ChronologicalTimingItem(
    val id: String,
    val label: String,
    val slots: List<TimingSlot>,
    val earliestMinute: Int
)

@Composable
fun CalendarScreen(
    state: CalendarUiState,
    isDarkTheme: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenMonthPicker: () -> Unit,
    onSelectDate: (Int, Int, Int) -> Unit,
    onOpenNoteEditor: (String) -> Unit,
    onOpenHoraSheet: () -> Unit,
    onOpenCityPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.lang
    val panchangam = state.selectedPanchangam
    val selectedNote = state.notesMap[state.selectedDateKey]

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .weight(0.47f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        CalendarMonthCard(
                            state = state,
                            onPreviousMonth = onPreviousMonth,
                            onNextMonth = onNextMonth,
                            onOpenMonthPicker = onOpenMonthPicker,
                            onSelectDate = onSelectDate
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier
                        .weight(0.53f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (panchangam != null) {
                        item {
                            DailyPanchangamContent(
                                panchangam = panchangam,
                                lang = lang,
                                city = state.activeCity,
                                timeFormat = state.preferences.timeFormat,
                                note = selectedNote,
                                onOpenNoteEditor = { onOpenNoteEditor(panchangam.dateKey) },
                                onOpenHoraSheet = onOpenHoraSheet,
                                onOpenCityPicker = onOpenCityPicker
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "calendar_grid") {
                    CalendarMonthCard(
                        state = state,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth,
                        onOpenMonthPicker = onOpenMonthPicker,
                        onSelectDate = onSelectDate
                    )
                }
                if (panchangam != null) {
                    item(key = "daily_panchangam_${panchangam.dateKey}") {
                        AnimatedVisibility(visible = true, enter = fadeIn()) {
                            DailyPanchangamContent(
                                panchangam = panchangam,
                                lang = lang,
                                city = state.activeCity,
                                timeFormat = state.preferences.timeFormat,
                                note = selectedNote,
                                onOpenNoteEditor = { onOpenNoteEditor(panchangam.dateKey) },
                                onOpenHoraSheet = onOpenHoraSheet,
                                onOpenCityPicker = onOpenCityPicker
                            )
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(10.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalendarMonthCard(
    state: CalendarUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenMonthPicker: () -> Unit,
    onSelectDate: (Int, Int, Int) -> Unit
) {
    val lang = state.lang
    val ext = LocalAlmanacColors.current
    val meta = state.monthMeta
    val monthTitle = "${AppStrings.gregorianMonthName(lang, state.viewMonth)} ${state.viewYear}"

    SoftInfoCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Flat Warm Paper Month Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 10.dp, start = 6.dp, end = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (meta != null) {
                    SectionBadge(
                        text = meta.samvatsaram.get(lang),
                        containerColor = ext.highlightStrip,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        borderColor = ext.cardBorder
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onPreviousMonth,
                        modifier = Modifier.testTag("prev_month_button")
                    ) {
                        AlmanacChevronLeftIcon(
                            color = ext.iconStroke,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenMonthPicker)
                            .testTag("month_picker_button")
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = monthTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (meta != null) {
                            Text(
                                text = meta.masamsSummary.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onNextMonth,
                        modifier = Modifier.testTag("next_month_button")
                    ) {
                        AlmanacChevronRightIcon(
                            color = ext.iconStroke,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Flat Weekday Header Strip
            val dayHeaders = AppStrings.dayHeaders(lang)
            HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ext.highlightStrip)
                    .padding(vertical = 8.dp, horizontal = 2.dp)
            ) {
                dayHeaders.forEachIndexed { idx, label ->
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (idx == 0) ext.sundayText else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)

            // Calendar Grid Rows
            val rows = state.monthCells.chunked(7)
            Column(modifier = Modifier.fillMaxWidth()) {
                rows.forEachIndexed { rowIdx, week ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp)
                    ) {
                        week.forEach { cell ->
                            val isSelected = cell.year == state.selectedYear &&
                                    cell.month == state.selectedMonth &&
                                    cell.day == state.selectedDay
                            CalendarDayItem(
                                cell = cell,
                                isSelected = isSelected,
                                onClick = { onSelectDate(cell.year, cell.month, cell.day) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (rowIdx < rows.lastIndex) {
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.65f), thickness = 1.dp)
                    }
                }
            }

            // Flat Legend Strip
            HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LegendDot(color = ext.pournamiDot, label = AppStrings.pournami(lang))
                LegendDot(color = ext.amavasyaDot, label = AppStrings.amavasya(lang))
                LegendDot(color = ext.ekadashiDot, label = AppStrings.ekadashi(lang))
                LegendDot(color = ext.zodiacGlyph, label = AppStrings.festival(lang))
                LegendDot(color = ext.muhurthamDot, label = AppStrings.muhurtham(lang), isOutlined = true)
                LegendDot(color = ext.ashubhaAccent, label = AppStrings.noteIndicator(lang), isOutlined = true)
            }
        }
    }
}

@Composable
private fun CalendarDayItem(
    cell: CalendarDayCell,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalAlmanacColors.current
    val bgColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        cell.isCurrentMonth && cell.isMajorFestival -> ext.highlightStrip
        else -> Color.Transparent
    }
    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
        cell.isSunday -> ext.sundayText
        cell.isMajorFestival -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .height(50.dp)
            .padding(3.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .then(
                if (cell.isToday && !isSelected) {
                    Modifier.border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .testTag("day_cell_${cell.dateKey}"),
        contentAlignment = Alignment.Center
    ) {
        if (cell.hasNote && cell.isCurrentMonth) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else ext.ashubhaAccent)
            )
        }

        if ((cell.isPournami || cell.isAmavasya) && cell.isCurrentMonth) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            cell.isPournami -> if (isSelected) MaterialTheme.colorScheme.onPrimary else ext.pournamiDot
                            else -> if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f) else ext.amavasyaDot
                        }
                    )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = cell.day.toString(),
                fontSize = 15.sp,
                fontWeight = when {
                    isSelected || cell.isToday || cell.isMajorFestival -> FontWeight.Medium
                    else -> FontWeight.Normal
                },
                color = textColor,
                style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum")
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(5.dp)
            ) {
                if (cell.isEkadashi && cell.isCurrentMonth) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else ext.ekadashiDot)
                    )
                }
                if (cell.isFestival && !cell.isPournami && !cell.isAmavasya && !cell.isEkadashi && cell.isCurrentMonth) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else ext.zodiacGlyph)
                    )
                }
                if (cell.hasMuhurtham && cell.isCurrentMonth) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .border(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f) else ext.muhurthamDot,
                                CircleShape
                            )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyPanchangamContent(
    panchangam: DailyPanchangam,
    lang: AppLanguage,
    city: TeluguCity,
    timeFormat: TimeFormatMode,
    note: CalendarNoteEntity?,
    onOpenNoteEditor: () -> Unit,
    onOpenHoraSheet: () -> Unit,
    onOpenCityPicker: () -> Unit
) {
    val context = LocalContext.current
    val ext = LocalAlmanacColors.current
    val monthName = AppStrings.gregorianMonthName(lang, panchangam.month)
    val weekdayName = AppStrings.weekdayName(lang, panchangam.dayOfWeek)
    val cityName = if (lang == AppLanguage.TELUGU) city.nameTe else city.nameEn

    // Current IST time of day for highlighting the next upcoming timing window
    val nowIstMinutes = remember {
        val c = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
        c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
    }

    // Sort Auspicious & Inauspicious timings chronologically from dawn to night
    val auspiciousItems = remember(panchangam, lang) {
        listOf(
            ChronologicalTimingItem("brahma", AppStrings.brahmaMuhurtham(lang), listOf(panchangam.brahmaMuhurtham), panchangam.brahmaMuhurtham.startMinutes),
            ChronologicalTimingItem("abhijit", AppStrings.abhijit(lang), listOf(panchangam.abhijitMuhurtham), panchangam.abhijitMuhurtham.startMinutes),
            ChronologicalTimingItem("godhuli", AppStrings.godhuli(lang), listOf(panchangam.godhuliMuhurtham), panchangam.godhuliMuhurtham.startMinutes),
            ChronologicalTimingItem(
                "amrutha",
                AppStrings.amruthaKalam(lang),
                panchangam.amruthaKalams.sortedBy { it.startMinutes },
                panchangam.amruthaKalams.minOfOrNull { it.startMinutes } ?: 9999
            )
        ).sortedBy { it.earliestMinute }
    }

    val inauspiciousItems = remember(panchangam, lang) {
        listOf(
            ChronologicalTimingItem("rahu", AppStrings.rahuKalam(lang), listOf(panchangam.rahuKalam), panchangam.rahuKalam.startMinutes),
            ChronologicalTimingItem("yama", AppStrings.yamagandam(lang), listOf(panchangam.yamagandam), panchangam.yamagandam.startMinutes),
            ChronologicalTimingItem("gulika", AppStrings.gulikaKalam(lang), listOf(panchangam.gulikaKalam), panchangam.gulikaKalam.startMinutes),
            ChronologicalTimingItem(
                "durmuhurtham",
                AppStrings.durmuhurtham(lang),
                panchangam.durmuhurthams.sortedBy { if (it.startMinutes < 240) it.startMinutes + 1440 else it.startMinutes },
                panchangam.durmuhurthams.minOfOrNull { if (it.startMinutes < 240) it.startMinutes + 1440 else it.startMinutes } ?: 9999
            ),
            ChronologicalTimingItem(
                "varjyam",
                AppStrings.varjyam(lang),
                panchangam.varjyams.sortedBy { if (it.startMinutes < 240) it.startMinutes + 1440 else it.startMinutes },
                panchangam.varjyams.minOfOrNull { if (it.startMinutes < 240) it.startMinutes + 1440 else it.startMinutes } ?: 9999
            )
        ).sortedBy { it.earliestMinute }
    }

    // Identify the single next upcoming (or active) window across all timing windows
    val upcomingId = remember(auspiciousItems, inauspiciousItems, nowIstMinutes) {
        val allCandidates = (auspiciousItems + inauspiciousItems).flatMap { item ->
            item.slots.map { slot -> Triple(item.id, slot.startMinutes, slot.endMinutes) }
        }
        val activeOrNext = allCandidates
            .filter { (_, start, end) ->
                val effEnd = if (end < start) end + 1440 else end
                effEnd >= nowIstMinutes
            }
            .minByOrNull { (_, start, _) -> start }
        activeOrNext?.first ?: (auspiciousItems + inauspiciousItems).firstOrNull()?.id
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Selected Day Summary Card (flat warm paper)
        SoftInfoCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${panchangam.day} $monthName ${panchangam.year}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = weekdayName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (panchangam.dayOfWeek == 1) ext.sundayText else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = panchangam.masam.get(lang),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = panchangam.paksham.get(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = panchangam.ayanam.get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.shubhaAccent
                        )
                    }
                }

                // Festival strip (flat #F3ECE0 with crisp 1px border)
                if (panchangam.festivals.isNotEmpty()) {
                    HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ext.highlightStrip)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        panchangam.festivals.forEach { fest ->
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = fest.title.get(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = fest.description.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Sunrise / Sunset / Moonrise flat 3-column row
                HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FlatCelestialStat(
                        label = AppStrings.sunrise(lang),
                        value = PanchangamCalculator.formatMinutesOfDay(panchangam.sunriseMinutes, timeFormat, lang),
                        modifier = Modifier.weight(1f)
                    )
                    Box(modifier = Modifier.width(1.dp).height(34.dp).background(ext.cardBorder).align(Alignment.CenterVertically))
                    FlatCelestialStat(
                        label = AppStrings.sunset(lang),
                        value = PanchangamCalculator.formatMinutesOfDay(panchangam.sunsetMinutes, timeFormat, lang),
                        modifier = Modifier.weight(1f)
                    )
                    Box(modifier = Modifier.width(1.dp).height(34.dp).background(ext.cardBorder).align(Alignment.CenterVertically))
                    FlatCelestialStat(
                        label = AppStrings.moonrise(lang),
                        value = PanchangamCalculator.formatMinutesOfDay(panchangam.moonriseMinutes, timeFormat, lang),
                        modifier = Modifier.weight(1f)
                    )
                }

                // City & Share Footer
                HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenCityPicker)
                            .testTag("city_chip_button")
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                    ) {
                        AlmanacLocationIcon(color = ext.iconStroke, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$cityName • ${panchangam.ruthuvu.get(lang)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    TextButton(
                        onClick = { sharePanchangam(context, panchangam, city, lang, timeFormat) },
                        modifier = Modifier.testTag("share_panchangam_button")
                    ) {
                        AlmanacShareIcon(color = ext.iconStroke, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = AppStrings.share(lang),
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // 2. Daily Panchangam Angas (2-column space-between, 14dp vertical padding, Noto Serif title)
        SoftInfoCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = AppStrings.panchangamTitle(lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )
                HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)

                val tithiLines = panchangam.tithis.map { t ->
                    val pfx = if (lang == AppLanguage.TELUGU) t.shortPakshaTe else t.shortPakshaEn
                    val timeText = if (t.endTimeFormatted == AppStrings.fullDay(lang)) {
                        t.endTimeFormatted
                    } else {
                        AppStrings.upto(lang, t.endTimeFormatted)
                    }
                    "$pfx ${t.name.get(lang)}  $timeText"
                }
                TwoColumnAlmanacRow(label = AppStrings.tithi(lang), values = tithiLines)
                HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)

                val nakLines = panchangam.nakshatras.map { n ->
                    val timeText = if (n.endTimeFormatted == AppStrings.fullDay(lang)) {
                        n.endTimeFormatted
                    } else {
                        AppStrings.upto(lang, n.endTimeFormatted)
                    }
                    "${n.name.get(lang)}  $timeText"
                }
                TwoColumnAlmanacRow(label = AppStrings.nakshatram(lang), values = nakLines)
                HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)

                TwoColumnAlmanacRow(
                    label = AppStrings.yogam(lang),
                    values = listOf("${panchangam.yoga.name.get(lang)}  ${panchangam.yoga.endTimeFormatted}")
                )
                HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)

                TwoColumnAlmanacRow(
                    label = AppStrings.karanam(lang),
                    values = listOf("${panchangam.karana.name.get(lang)}  ${panchangam.karana.endTimeFormatted}")
                )
                HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)

                TwoColumnAlmanacRow(
                    label = AppStrings.suryaRashi(lang),
                    values = listOf(panchangam.suryaRashi.get(lang))
                )
                HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)

                TwoColumnAlmanacRow(
                    label = AppStrings.chandraRashi(lang),
                    values = listOf(panchangam.chandraRashi.get(lang))
                )
            }
        }

        // 3. Auspicious Timings Card (#1E5631 heading, flat #FFFDF9 surface, chronological dawn->night)
        SoftInfoCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = AppStrings.auspiciousSection(lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.shubhaAccent,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )
                HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)

                auspiciousItems.forEachIndexed { idx, item ->
                    val isNext = item.id == upcomingId
                    TwoColumnAlmanacRow(
                        label = item.label,
                        values = item.slots.map { PanchangamCalculator.formatTimingSlot(it, timeFormat, lang) },
                        isHighlighted = isNext,
                        nextTag = if (isNext) AppStrings.nextUpcoming(lang) else null,
                        valueColor = ext.shubhaAccent
                    )
                    if (idx < auspiciousItems.lastIndex) {
                        HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)
                    }
                }
            }
        }

        // 4. Inauspicious Timings Card (#A63A2B heading, flat #FFFDF9 surface, chronological dawn->night)
        SoftInfoCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = AppStrings.inauspiciousSection(lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.ashubhaAccent,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )
                HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)

                inauspiciousItems.forEachIndexed { idx, item ->
                    val isNext = item.id == upcomingId
                    TwoColumnAlmanacRow(
                        label = item.label,
                        values = item.slots.map { PanchangamCalculator.formatTimingSlot(it, timeFormat, lang) },
                        isHighlighted = isNext,
                        nextTag = if (isNext) AppStrings.nextUpcoming(lang) else null,
                        valueColor = ext.ashubhaAccent
                    )
                    if (idx < inauspiciousItems.lastIndex) {
                        HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)
                    }
                }
            }
        }

        // 5. Lower Action Cards — Flat #FFFDF9, 1px #E8DFD1, monochrome icons (no neon fills), crisp right chevrons
        FlatActionRowCard(
            title = AppStrings.horaAndGowri(lang),
            subtitle = "${AppStrings.dayHora(lang)} • ${AppStrings.dayGowri(lang)}",
            icon = { AlmanacClockIcon(color = ext.iconStroke, modifier = Modifier.size(20.dp)) },
            testTag = "hora_gowri_card",
            onClick = onOpenHoraSheet
        )

        FlatActionRowCard(
            title = if (note != null) note.title.ifBlank { AppStrings.editNote(lang) } else AppStrings.addNoteForDay(lang),
            subtitle = if (note != null && note.content.isNotBlank()) note.content else AppStrings.notePlaceholder(lang),
            icon = { AlmanacNoteIcon(color = ext.iconStroke, modifier = Modifier.size(20.dp)) },
            testTag = "day_note_card",
            onClick = onOpenNoteEditor
        )
    }
}

@Composable
private fun FlatCelestialStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

/**
 * 2-column flex row (space-between): label left-aligned, time(s) right-aligned.
 * Multi-slot values stack cleanly in a right-aligned vertical column with 4dp gap.
 * Vertical padding is 14dp so Telugu subscripts never feel cramped.
 */
@Composable
private fun TwoColumnAlmanacRow(
    label: String,
    values: List<String>,
    isHighlighted: Boolean = false,
    nextTag: String? = null,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val ext = LocalAlmanacColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isHighlighted) ext.highlightStrip else Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier.weight(0.45f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (nextTag != null) {
                Text(
                    text = nextTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = valueColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Column(
            modifier = Modifier.weight(0.55f),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            values.forEach { v ->
                Text(
                    text = v,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Medium,
                    color = valueColor,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
private fun FlatActionRowCard(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    testTag: String,
    onClick: () -> Unit
) {
    val ext = LocalAlmanacColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            icon()
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            AlmanacChevronRightIcon(
                color = ext.iconStroke,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
