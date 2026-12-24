package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppStrings
import com.example.data.PanchangamCalculator
import com.example.model.AppLanguage
import com.example.model.DailyPanchangam
import com.example.model.TeluguCity
import com.example.model.TimeFormatMode
import com.example.ui.theme.LocalAlmanacColors

/**
 * Bordered segmented pill switcher ("తెలుగు | EN"), flat warm-paper aesthetic.
 */
@Composable
fun LanguageTogglePill(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalAlmanacColors.current
    val teSelected = language == AppLanguage.TELUGU
    val teBg by animateColorAsState(
        if (teSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "teBg"
    )
    val enBg by animateColorAsState(
        if (!teSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "enBg"
    )
    val teFg by animateColorAsState(
        if (teSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "teFg"
    )
    val enFg by animateColorAsState(
        if (!teSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "enFg"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("language_toggle_button")
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, ext.cardBorder, RoundedCornerShape(50))
            .clickable(onClick = onToggle)
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(teBg)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "తెలుగు",
                    color = teFg,
                    fontSize = 12.sp,
                    fontWeight = if (teSelected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(14.dp)
                    .background(ext.cardBorder)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(enBg)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "EN",
                    color = enFg,
                    fontSize = 11.5.sp,
                    fontWeight = if (!teSelected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SectionBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color? = null
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(6.dp),
        border = borderColor?.let { BorderStroke(1.dp, it) },
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            maxLines = 1
        )
    }
}

@Composable
fun LegendDot(
    color: Color,
    label: String,
    isOutlined: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(RoundedCornerShape(50))
                .then(
                    if (isOutlined) {
                        Modifier
                            .background(Color.Transparent)
                            .border(1.25.dp, color, RoundedCornerShape(50))
                    } else {
                        Modifier.background(color)
                    }
                )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

/**
 * Flat warm-paper card: #FFFDF9 surface, 1px solid #E8DFD1 border, 14px radius, zero shadow.
 */
@Composable
fun SoftInfoCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalAlmanacColors.current.cardBorder,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        content()
    }
}

fun sharePanchangam(
    context: Context,
    p: DailyPanchangam,
    city: TeluguCity,
    lang: AppLanguage,
    format: TimeFormatMode
) {
    val monthName = AppStrings.gregorianMonthName(lang, p.month)
    val weekday = AppStrings.weekdayName(lang, p.dayOfWeek)
    val cityName = if (lang == AppLanguage.TELUGU) city.nameTe else city.nameEn
    val tithiLines = p.tithis.joinToString("\n") {
        val px = if (lang == AppLanguage.TELUGU) it.shortPakshaTe else it.shortPakshaEn
        "  • $px ${it.name.get(lang)} (${it.endTimeFormatted})"
    }
    val nakLines = p.nakshatras.joinToString(", ") { "${it.name.get(lang)} (${it.endTimeFormatted})" }
    val festText = if (p.festivals.isNotEmpty()) {
        "\n${AppStrings.festival(lang)}: " + p.festivals.joinToString(", ") { it.title.get(lang) }
    } else ""

    val text = buildString {
        appendLine("${p.day} $monthName ${p.year} — $weekday")
        appendLine("${p.samvatsaram.get(lang)} ($cityName)")
        appendLine("${p.masam.get(lang)} • ${p.paksham.get(lang)} • ${p.ayanam.get(lang)}")
        if (festText.isNotEmpty()) appendLine(festText)
        appendLine()
        appendLine("${AppStrings.sunrise(lang)}: ${PanchangamCalculator.formatMinutesOfDay(p.sunriseMinutes, format, lang)}")
        appendLine("${AppStrings.sunset(lang)}: ${PanchangamCalculator.formatMinutesOfDay(p.sunsetMinutes, format, lang)}")
        appendLine("${AppStrings.tithi(lang)}:\n$tithiLines")
        appendLine("${AppStrings.nakshatram(lang)}: $nakLines")
        appendLine("${AppStrings.yogam(lang)}: ${p.yoga.name.get(lang)}")
        appendLine("${AppStrings.rahuKalam(lang)}: ${PanchangamCalculator.formatTimingSlot(p.rahuKalam, format, lang)}")
        appendLine("${AppStrings.yamagandam(lang)}: ${PanchangamCalculator.formatTimingSlot(p.yamagandam, format, lang)}")
        appendLine("${AppStrings.durmuhurtham(lang)}: ${p.durmuhurthams.joinToString(", ") { PanchangamCalculator.formatTimingSlot(it, format, lang) }}")
        appendLine("${AppStrings.amruthaKalam(lang)}: ${p.amruthaKalams.joinToString(", ") { PanchangamCalculator.formatTimingSlot(it, format, lang) }}")
        appendLine("${AppStrings.varjyam(lang)}: ${p.varjyams.joinToString(", ") { PanchangamCalculator.formatTimingSlot(it, format, lang) }}")
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, AppStrings.share(lang)))
}
