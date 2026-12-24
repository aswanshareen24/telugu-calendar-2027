package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppStrings
import com.example.data.Rasiphalalu2027
import com.example.model.AppLanguage
import com.example.model.RasiForecast
import com.example.model.TeluguCity
import com.example.ui.components.AlmanacChevronRightIcon
import com.example.ui.components.AlmanacClockIcon
import com.example.ui.components.AlmanacLocationIcon
import com.example.ui.components.AlmanacMonthGridIcon
import com.example.ui.components.AlmanacNoteIcon
import com.example.ui.components.AlmanacSettingsIcon
import com.example.ui.components.ZodiacLineGlyph
import com.example.ui.theme.LocalAlmanacColors

@Composable
fun RasiphalaluAndMoreScreen(
    lang: AppLanguage,
    activeCity: TeluguCity,
    notesCount: Int,
    onRasiClick: (RasiForecast) -> Unit,
    onOpenCityPicker: () -> Unit,
    onOpenAllNotes: () -> Unit,
    onOpenMonthsOverview: () -> Unit,
    onOpenHoraSheet: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalAlmanacColors.current
    val rasiPairs = Rasiphalalu2027.all.chunked(2)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "title") {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = AppStrings.rasiphalaluTitle(lang),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = AppStrings.rasiphalaluSubtitle(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 12 Zodiac Signs Grid — 2 columns, uniform #F3ECE0 circles with custom 1.75px glyphs in #6B4F35, 2x2 stat grid
        rasiPairs.forEachIndexed { idx, rowItems ->
            item(key = "rasi_row_$idx") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { rasi ->
                        RasiCard(
                            rasi = rasi,
                            lang = lang,
                            onClick = { onRasiClick(rasi) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Almanac Tools Section
        item(key = "tools_header") {
            Text(
                text = if (lang == AppLanguage.TELUGU) "ఇతర సదుపాయాలు" else "Almanac Tools",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 8.dp, start = 2.dp)
            )
        }

        item(key = "tools_card") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.cardBorder),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ToolRow(
                        icon = { AlmanacLocationIcon(color = ext.iconStroke, modifier = Modifier.size(20.dp)) },
                        title = AppStrings.selectCity(lang),
                        subtitle = if (lang == AppLanguage.TELUGU) activeCity.nameTe else activeCity.nameEn,
                        testTag = "more_city_button",
                        onClick = onOpenCityPicker
                    )
                    HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)
                    ToolRow(
                        icon = { AlmanacClockIcon(color = ext.iconStroke, modifier = Modifier.size(20.dp)) },
                        title = AppStrings.horaAndGowri(lang),
                        subtitle = "${AppStrings.dayHora(lang)} • ${AppStrings.dayGowri(lang)}",
                        testTag = "more_hora_button",
                        onClick = onOpenHoraSheet
                    )
                    HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)
                    ToolRow(
                        icon = { AlmanacMonthGridIcon(color = ext.iconStroke, modifier = Modifier.size(20.dp)) },
                        title = AppStrings.teluguMonthsOverview(lang),
                        subtitle = if (lang == AppLanguage.TELUGU) "చైత్రం నుండి ఫాల్గుణం వరకు" else "Chaitra to Phalguna mapping",
                        testTag = "more_months_button",
                        onClick = onOpenMonthsOverview
                    )
                    HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)
                    ToolRow(
                        icon = { AlmanacNoteIcon(color = ext.iconStroke, modifier = Modifier.size(20.dp)) },
                        title = AppStrings.personalNotes(lang),
                        subtitle = if (lang == AppLanguage.TELUGU) "$notesCount సేవ్ చేయబడిన నోట్స్" else "$notesCount saved notes",
                        testTag = "more_notes_button",
                        onClick = onOpenAllNotes
                    )
                    HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)
                    ToolRow(
                        icon = { AlmanacSettingsIcon(color = ext.iconStroke, modifier = Modifier.size(20.dp)) },
                        title = AppStrings.settings(lang),
                        subtitle = if (lang == AppLanguage.TELUGU) "భాష, అక్షర పరిమాణం, థీమ్" else "Language, text size, appearance",
                        testTag = "more_settings_button",
                        onClick = onOpenSettings
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun RasiCard(
    rasi: RasiForecast,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalAlmanacColors.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("rasi_card_${rasi.id}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                // Uniform circular badge: #F3ECE0 (light) / #27211B + 1px #352D25 border (dark), bronze glyph #C9A679
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ext.majorBadgeBg)
                        .then(
                            if (ext.majorBadgeBorder != Color.Transparent) {
                                Modifier.border(1.dp, ext.majorBadgeBorder, CircleShape)
                            } else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    ZodiacLineGlyph(
                        rasiId = rasi.id,
                        color = ext.zodiacGlyph,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Text(
                    text = rasi.name.get(lang),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 2x2 tabular-nums stat layout showing all 4 metrics: ఆదాయం, వ్యయం, రాజపూజ్యం, అవమానం
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RasiStatCell(
                        label = AppStrings.adayam(lang),
                        value = rasi.adayam.toString(),
                        bg = ext.ekadashiTint,
                        fg = ext.shubhaAccent,
                        modifier = Modifier.weight(1f)
                    )
                    RasiStatCell(
                        label = AppStrings.vyayam(lang),
                        value = rasi.vyayam.toString(),
                        bg = ext.amavasyaTint,
                        fg = ext.ashubhaAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RasiStatCell(
                        label = AppStrings.rajapujyam(lang),
                        value = rasi.rajapujyam.toString(),
                        bg = ext.ekadashiTint,
                        fg = ext.shubhaAccent,
                        modifier = Modifier.weight(1f)
                    )
                    RasiStatCell(
                        label = AppStrings.avamanam(lang),
                        value = rasi.avamanam.toString(),
                        bg = ext.amavasyaTint,
                        fg = ext.ashubhaAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RasiStatCell(
    label: String,
    value: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 5.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Medium,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ToolRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    val ext = LocalAlmanacColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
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
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        AlmanacChevronRightIcon(
            color = ext.iconStroke,
            modifier = Modifier.size(18.dp)
        )
    }
}
