package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppStrings
import com.example.data.Festivals2027
import com.example.model.AppLanguage
import com.example.model.FestivalCategory
import com.example.model.FestivalEvent
import com.example.ui.components.DeepamHeaderLineArt
import com.example.ui.components.SectionBadge
import com.example.ui.theme.LocalAlmanacColors

@Composable
fun FestivalsScreen(
    lang: AppLanguage,
    query: String,
    activeFilter: FestivalCategory?,
    onQueryChange: (String) -> Unit,
    onFilterChange: (FestivalCategory?) -> Unit,
    onFestivalClick: (FestivalEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalAlmanacColors.current
    val bgColor = MaterialTheme.colorScheme.background

    val filtered = remember(query, activeFilter, lang) {
        Festivals2027.all.filter { ev ->
            val catMatch = when (activeFilter) {
                null -> true
                FestivalCategory.HOLIDAY -> ev.isPublicHoliday || ev.category == FestivalCategory.HOLIDAY
                else -> ev.category == activeFilter
            }
            val q = query.trim().lowercase()
            val textMatch = q.isEmpty() ||
                    ev.title.te.lowercase().contains(q) ||
                    ev.title.en.lowercase().contains(q) ||
                    ev.description.te.lowercase().contains(q) ||
                    ev.description.en.lowercase().contains(q)
            catMatch && textMatch
        }
    }

    val grouped = remember(filtered) {
        filtered.groupBy { it.month }.toSortedMap()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Compact Flat #F3ECE0 Header Card with Minimal Monochrome Deepam Line Drawing on the Right
        item(key = "banner") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = ext.highlightStrip,
                border = BorderStroke(1.dp, ext.cardBorder),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = AppStrings.tabFestivals(lang),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = AppStrings.festivalsSubtitle(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    DeepamHeaderLineArt(
                        color = ext.iconStroke,
                        accentColor = ext.ashubhaAccent,
                        modifier = Modifier.size(58.dp)
                    )
                }
            }
        }

        // Flat Bordered Search Field
        item(key = "search") {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("festival_search_input"),
                placeholder = {
                    Text(
                        text = AppStrings.searchFestivals(lang),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = ext.iconStroke,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = ext.iconStroke
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = ext.shubhaAccent,
                    unfocusedBorderColor = ext.cardBorder
                )
            )
        }

        // Flat Filter Chips with 1px solid #E8DFD1 (#1E5631 fill when active) & Right-Edge Scroll Fade
        item(key = "filters") {
            val options = listOf(
                null to AppStrings.filterAll(lang),
                FestivalCategory.MAJOR to AppStrings.filterMajor(lang),
                FestivalCategory.EKADASHI to AppStrings.ekadashi(lang),
                FestivalCategory.POURNAMI to AppStrings.pournami(lang),
                FestivalCategory.AMAVASYA to AppStrings.amavasya(lang),
                FestivalCategory.HOLIDAY to AppStrings.filterHolidays(lang),
                FestivalCategory.ECLIPSE to AppStrings.filterEclipses(lang)
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(end = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    options.forEach { (cat, label) ->
                        val selected = activeFilter == cat
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("festival_filter_${cat?.name ?: "ALL"}")
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) ext.shubhaAccent else MaterialTheme.colorScheme.surface
                                )
                                .border(
                                    1.dp,
                                    if (selected) ext.shubhaAccent else ext.cardBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onFilterChange(cat) }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
                // Subtle right-edge scroll fade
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

        if (grouped.isEmpty()) {
            item(key = "empty") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = AppStrings.noFestivalsMatch(lang),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            grouped.forEach { (month, events) ->
                item(key = "hdr_$month") {
                    // Plain Noto Serif Telugu heading — no sparkles emoji!
                    Text(
                        text = "${AppStrings.gregorianMonthName(lang, month)} 2027",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 6.dp, start = 2.dp)
                    )
                }
                items(events, key = { it.id }) { event ->
                    FestivalRowCard(
                        event = event,
                        lang = lang,
                        onClick = { onFestivalClick(event) }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun FestivalRowCard(
    event: FestivalEvent,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val ext = LocalAlmanacColors.current
    // Semantic tints: major #27211B w/ #352D25 border (dark), Ekadashi #19261E/#7CC492, Amavasya #2B1D1A/#E58C7C
    val badgeBg = when (event.category) {
        FestivalCategory.MAJOR -> ext.majorBadgeBg
        FestivalCategory.EKADASHI -> ext.ekadashiTint
        FestivalCategory.POURNAMI -> ext.majorBadgeBg
        FestivalCategory.AMAVASYA -> ext.amavasyaTint
        FestivalCategory.HOLIDAY -> ext.ekadashiTint
        FestivalCategory.ECLIPSE -> ext.amavasyaTint
    }
    val badgeFg = when (event.category) {
        FestivalCategory.MAJOR -> MaterialTheme.colorScheme.onSurface
        FestivalCategory.EKADASHI -> ext.ekadashiText
        FestivalCategory.POURNAMI -> ext.zodiacGlyph
        FestivalCategory.AMAVASYA -> ext.amavasyaText
        FestivalCategory.HOLIDAY -> ext.ekadashiText
        FestivalCategory.ECLIPSE -> ext.amavasyaText
    }
    val badgeBorder = if (event.category == FestivalCategory.MAJOR || event.category == FestivalCategory.POURNAMI) {
        ext.majorBadgeBorder
    } else {
        Color.Transparent
    }
    val shortMonth = AppStrings.gregorianMonthShort(lang, event.month)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("festival_card_${event.id}"),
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
            // 56dp left date column with semantic flat tint + optional dark-mode hairline border
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeBg)
                    .then(
                        if (badgeBorder != Color.Transparent) {
                            Modifier.border(1.dp, badgeBorder, RoundedCornerShape(10.dp))
                        } else Modifier
                    )
                    .padding(vertical = 8.dp, horizontal = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = event.day.toString(),
                        style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.SemiBold,
                        color = badgeFg
                    )
                    Text(
                        text = shortMonth,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeFg,
                        maxLines = 1
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = event.title.get(lang),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = event.description.get(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (event.isPublicHoliday) {
                    SectionBadge(
                        text = AppStrings.publicHolidayBadge(lang),
                        containerColor = ext.ekadashiTint,
                        contentColor = ext.shubhaAccent
                    )
                }
            }
        }
    }
}
