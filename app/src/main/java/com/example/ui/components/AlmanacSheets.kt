package com.example.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppStrings
import com.example.data.LocationHelper
import com.example.data.PanchangamCalculator
import com.example.data.TeluguCities
import com.example.data.local.CalendarNoteEntity
import com.example.model.AppLanguage
import com.example.model.DailyPanchangam
import com.example.model.FestivalEvent
import com.example.model.LocationActionState
import com.example.model.RasiForecast
import com.example.model.TeluguCity
import com.example.model.TextSizePreset
import com.example.model.ThemeMode
import com.example.model.TimeFormatMode
import com.example.model.UserPreferences
import com.example.ui.theme.LocalAlmanacColors
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsBottomSheet(
    preferences: UserPreferences,
    onDismiss: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetTextSize: (TextSizePreset) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetTimeFormat: (TimeFormatMode) -> Unit,
    onOpenCityPicker: () -> Unit
) {
    val lang = preferences.language
    val ext = LocalAlmanacColors.current
    val activeCity = if (preferences.useCustomLocation && preferences.customLocationName.isNotBlank()) {
        TeluguCity(
            id = "custom",
            nameEn = preferences.customLocationName,
            nameTe = preferences.customLocationName,
            latitude = preferences.customLat,
            longitude = preferences.customLon
        )
    } else {
        TeluguCities.byId(preferences.cityId)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = AppStrings.settings(lang),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Language
            SettingSection(label = AppStrings.languageLabel(lang)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChip(
                        selected = lang == AppLanguage.TELUGU,
                        label = "తెలుగు",
                        onClick = { onSetLanguage(AppLanguage.TELUGU) }
                    )
                    ChoiceChip(
                        selected = lang == AppLanguage.ENGLISH,
                        label = "English",
                        onClick = { onSetLanguage(AppLanguage.ENGLISH) }
                    )
                }
            }

            // Text Size (thoughtful for 45–55+ readability)
            SettingSection(label = AppStrings.textSizeLabel(lang)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChip(
                        selected = preferences.textSize == TextSizePreset.NORMAL,
                        label = AppStrings.sizeNormal(lang),
                        onClick = { onSetTextSize(TextSizePreset.NORMAL) }
                    )
                    ChoiceChip(
                        selected = preferences.textSize == TextSizePreset.LARGE,
                        label = AppStrings.sizeLarge(lang),
                        onClick = { onSetTextSize(TextSizePreset.LARGE) }
                    )
                    ChoiceChip(
                        selected = preferences.textSize == TextSizePreset.EXTRA_LARGE,
                        label = AppStrings.sizeExtraLarge(lang),
                        onClick = { onSetTextSize(TextSizePreset.EXTRA_LARGE) }
                    )
                }
            }

            // Theme
            SettingSection(label = AppStrings.appearanceLabel(lang)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChip(
                        selected = preferences.themeMode == ThemeMode.LIGHT,
                        label = AppStrings.themeLight(lang),
                        onClick = { onSetThemeMode(ThemeMode.LIGHT) }
                    )
                    ChoiceChip(
                        selected = preferences.themeMode == ThemeMode.DARK,
                        label = AppStrings.themeDark(lang),
                        onClick = { onSetThemeMode(ThemeMode.DARK) }
                    )
                    ChoiceChip(
                        selected = preferences.themeMode == ThemeMode.SYSTEM,
                        label = AppStrings.themeSystem(lang),
                        onClick = { onSetThemeMode(ThemeMode.SYSTEM) }
                    )
                }
            }

            // Time format
            SettingSection(label = AppStrings.timeFormatLabel(lang)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChip(
                        selected = preferences.timeFormat == TimeFormatMode.TRADITIONAL,
                        label = AppStrings.timeTraditional(lang),
                        onClick = { onSetTimeFormat(TimeFormatMode.TRADITIONAL) }
                    )
                    ChoiceChip(
                        selected = preferences.timeFormat == TimeFormatMode.AM_PM,
                        label = AppStrings.timeAmPm(lang),
                        onClick = { onSetTimeFormat(TimeFormatMode.AM_PM) }
                    )
                }
            }

            // City button
            OutlinedButton(
                onClick = {
                    onDismiss()
                    onOpenCityPicker()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "${AppStrings.selectCity(lang)}: ${if (lang == AppLanguage.TELUGU) activeCity.nameTe else activeCity.nameEn}",
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Transparent data note
            Surface(
                color = ext.shubhaContainer.copy(alpha = 0.6f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = AppStrings.aboutCalculation(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.shubhaContent,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingSection(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        content()
    }
}

@Composable
private fun ChoiceChip(selected: Boolean, label: String, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        ),
        shape = RoundedCornerShape(50)
    )
}

@Composable
fun MonthPickerDialog(
    lang: AppLanguage,
    currentYear: Int,
    currentMonth: Int,
    onDismiss: () -> Unit,
    onSelect: (Int, Int) -> Unit
) {
    val months2027 = (1..12).chunked(3)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "${AppStrings.selectMonth(lang)} — 2027",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                months2027.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { m ->
                            val isSelected = currentYear == 2027 && currentMonth == m
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelect(2027, m) }
                                    .testTag("pick_month_2027_$m"),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = AppStrings.gregorianMonthName(lang, m).take(if (lang == AppLanguage.TELUGU) 6 else 3),
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                    textAlign = TextAlign.Center,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSelect(2026, 12) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (lang == AppLanguage.TELUGU) "డిసె 2026" else "Dec 2026", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onSelect(2028, 1) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (lang == AppLanguage.TELUGU) "జన 2028" else "Jan 2028", maxLines = 1)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(AppStrings.close(lang)) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerDialog(
    lang: AppLanguage,
    activeCity: TeluguCity,
    useCustomLocation: Boolean,
    customIsGps: Boolean,
    selectedCityId: String,
    locationActionState: LocationActionState,
    searchQuery: String,
    geocodedResults: List<TeluguCity>,
    onSearchQueryChange: (String) -> Unit,
    onSearchTownOnline: (String) -> Unit,
    onRequestGps: () -> Unit,
    onPermissionDenied: () -> Unit,
    onSelectCity: (String) -> Unit,
    onSelectCustomCity: (TeluguCity) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val ext = LocalAlmanacColors.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            onRequestGps()
        } else {
            onPermissionDenied()
        }
    }

    val filteredOffline = remember(searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) TeluguCities.all
        else TeluguCities.all.filter {
            it.nameEn.lowercase(Locale.getDefault()).contains(q) ||
                    it.nameTe.contains(searchQuery.trim())
        }
    }

    val isBusy = locationActionState is LocationActionState.Locating ||
            locationActionState is LocationActionState.Searching

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = AppStrings.selectCity(lang),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("city_picker_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = AppStrings.close(lang),
                        tint = ext.iconStroke
                    )
                }
            }

            // Active custom/GPS banner when active
            if (useCustomLocation) {
                Surface(
                    color = ext.highlightStrip,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (customIsGps) AppStrings.gpsActiveBadge(lang) else AppStrings.customLocationBadge(lang),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = ext.shubhaAccent
                            )
                            Text(
                                text = activeCity.nameEn,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "%.2f°N, %.2f°E".format(Locale.US, activeCity.latitude, activeCity.longitude),
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AlmanacCheckIcon(color = ext.shubhaAccent, modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Primary GPS Button
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = !isBusy) {
                        if (LocationHelper.hasLocationPermission(context)) {
                            onRequestGps()
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                )
                            )
                        }
                    }
                    .testTag("use_gps_button"),
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (locationActionState is LocationActionState.Locating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        AlmanacGpsIcon(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (locationActionState is LocationActionState.Locating) {
                                AppStrings.locatingGps(lang)
                            } else {
                                AppStrings.useCurrentLocation(lang)
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = AppStrings.gpsPermissionHint(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Inline error callout
            if (locationActionState is LocationActionState.Error) {
                Surface(
                    color = ext.disclaimerBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .fillMaxHeight()
                                .background(ext.ashubhaAccent)
                        )
                        Text(
                            text = if (lang == AppLanguage.TELUGU) locationActionState.messageTe else locationActionState.messageEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Flat search input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = AppStrings.searchCityPlaceholder(lang),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    AlmanacSearchIcon(
                        color = ext.iconStroke,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = AppStrings.cancel(lang),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        if (searchQuery.trim().length >= 2) {
                            onSearchTownOnline(searchQuery)
                        }
                    }
                ),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ext.shubhaAccent,
                    unfocusedBorderColor = ext.cardBorder,
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("city_search_input")
            )

            // Live online town/village lookup button
            val trimmed = searchQuery.trim()
            if (trimmed.length >= 2) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !isBusy) { onSearchTownOnline(trimmed) }
                        .testTag("city_online_search_button"),
                    color = ext.highlightStrip,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (locationActionState is LocationActionState.Searching) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = ext.shubhaAccent
                            )
                        } else {
                            AlmanacSearchIcon(
                                color = ext.shubhaAccent,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Text(
                            text = if (locationActionState is LocationActionState.Searching) {
                                AppStrings.searchingPlaces(lang)
                            } else {
                                AppStrings.searchAnywhereAction(lang, trimmed)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = ext.shubhaAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        AlmanacChevronRightIcon(color = ext.shubhaAccent, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Scrollable results list (online geocoded + 51 offline towns)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (geocodedResults.isNotEmpty()) {
                    item {
                        Text(
                            text = AppStrings.searchResultsLabel(lang),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.shubhaAccent,
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        )
                    }
                    items(geocodedResults, key = { it.id }) { city ->
                        CityRowCard(
                            primary = city.nameEn,
                            secondary = "%.2f°N, %.2f°E".format(Locale.US, city.latitude, city.longitude),
                            isSelected = false,
                            isCoords = true,
                            onClick = { onSelectCustomCity(city) }
                        )
                    }
                }

                item {
                    Text(
                        text = AppStrings.popularCities(lang, TeluguCities.all.size),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = if (geocodedResults.isNotEmpty()) 8.dp else 2.dp, bottom = 2.dp)
                    )
                }

                if (filteredOffline.isEmpty()) {
                    item {
                        Text(
                            text = AppStrings.noSearchResults(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp)
                        )
                    }
                } else {
                    items(filteredOffline, key = { it.id }) { city ->
                        val isSelected = !useCustomLocation && city.id == selectedCityId
                        CityRowCard(
                            primary = if (lang == AppLanguage.TELUGU) city.nameTe else city.nameEn,
                            secondary = if (lang == AppLanguage.TELUGU) city.nameEn else city.nameTe,
                            isSelected = isSelected,
                            isCoords = false,
                            onClick = { onSelectCity(city.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CityRowCard(
    primary: String,
    secondary: String,
    isSelected: Boolean,
    isCoords: Boolean,
    onClick: () -> Unit
) {
    val ext = LocalAlmanacColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = if (isSelected) ext.highlightStrip else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isSelected) ext.shubhaAccent else ext.cardBorder),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = primary,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = secondary,
                    style = if (isCoords) {
                        MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum")
                    } else {
                        MaterialTheme.typography.bodySmall
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isSelected) {
                AlmanacCheckIcon(
                    color = ext.shubhaAccent,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                AlmanacChevronRightIcon(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun NoteEditorDialog(
    lang: AppLanguage,
    dateKey: String,
    existing: CalendarNoteEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
    onDelete: () -> Unit
) {
    var title by remember(existing, dateKey) { mutableStateOf(existing?.title ?: "") }
    var content by remember(existing, dateKey) { mutableStateOf(existing?.content ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing != null) AppStrings.editNote(lang) else AppStrings.addNoteForDay(lang),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = dateKey,
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(AppStrings.noteTitlePlaceholder(lang)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text(AppStrings.notePlaceholder(lang)) },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        dismissButton = {
            Row {
                if (existing != null) {
                    TextButton(onClick = onDelete) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(AppStrings.delete(lang), color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(AppStrings.cancel(lang))
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(title, content) }) {
                Text(AppStrings.save(lang))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HoraAndGowriSheet(
    panchangam: DailyPanchangam,
    lang: AppLanguage,
    timeFormat: TimeFormatMode,
    onDismiss: () -> Unit
) {
    val ext = LocalAlmanacColors.current
    var tabIdx by remember { mutableIntStateOf(0) }
    val tabs = listOf(AppStrings.dayHora(lang), AppStrings.nightHora(lang), AppStrings.dayGowri(lang), AppStrings.nightGowri(lang))

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = AppStrings.horaAndGowri(lang),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
            Text(
                text = "${panchangam.day} ${AppStrings.gregorianMonthName(lang, panchangam.month)} ${panchangam.year} • ${AppStrings.weekdayName(lang, panchangam.dayOfWeek)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            TabRow(selectedTabIndex = tabIdx) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = tabIdx == idx,
                        onClick = { tabIdx = idx },
                        text = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (tabIdx) {
                    0, 1 -> {
                        val list = if (tabIdx == 0) panchangam.dayHoras else panchangam.nightHoras
                        items(list) { slot ->
                            SlotRow(
                                label = slot.planet.get(lang),
                                time = PanchangamCalculator.formatTimingSlot(slot.slot, timeFormat, lang),
                                isGood = slot.isFavorable,
                                goodLabel = AppStrings.favorable(lang),
                                avoidLabel = AppStrings.avoid(lang),
                                ext = ext
                            )
                        }
                    }
                    else -> {
                        val list = if (tabIdx == 2) panchangam.dayGowri else panchangam.nightGowri
                        items(list) { slot ->
                            SlotRow(
                                label = slot.name.get(lang),
                                time = PanchangamCalculator.formatTimingSlot(slot.slot, timeFormat, lang),
                                isGood = slot.isFavorable,
                                goodLabel = AppStrings.favorable(lang),
                                avoidLabel = AppStrings.avoid(lang),
                                ext = ext
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlotRow(
    label: String,
    time: String,
    isGood: Boolean,
    goodLabel: String,
    avoidLabel: String,
    ext: com.example.ui.theme.AlmanacExtendedColors
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (isGood) ext.shubhaContainer.copy(alpha = 0.7f) else ext.ashubhaContainer.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (isGood) ext.shubhaContent else ext.ashubhaContent
            )
            Text(
                text = time,
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                color = if (isGood) ext.shubhaContent else ext.ashubhaContent
            )
            SectionBadge(
                text = if (isGood) goodLabel else avoidLabel,
                containerColor = if (isGood) ext.shubhaAccent.copy(alpha = 0.16f) else ext.ashubhaAccent.copy(alpha = 0.16f),
                contentColor = if (isGood) ext.shubhaAccent else ext.ashubhaAccent
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FestivalDetailSheet(
    event: FestivalEvent,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onOpenInCalendar: (Int, Int, Int) -> Unit,
    onAddNote: (String) -> Unit
) {
    val ext = LocalAlmanacColors.current
    val dateKey = "%04d-%02d-%02d".format(event.year, event.month, event.day)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionBadge(
                text = "${event.day} ${AppStrings.gregorianMonthName(lang, event.month)} ${event.year}",
                containerColor = ext.goldContainer,
                contentColor = ext.goldOnContainer
            )
            Text(
                text = event.title.get(lang),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = event.description.get(lang),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (event.isPublicHoliday) {
                SectionBadge(
                    text = AppStrings.publicHolidayBadge(lang),
                    containerColor = ext.shubhaContainer,
                    contentColor = ext.shubhaContent
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onAddNote(dateKey)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(AppStrings.noteIndicator(lang))
                }
                Button(
                    onClick = {
                        onDismiss()
                        onOpenInCalendar(event.year, event.month, event.day)
                    },
                    modifier = Modifier.weight(1.4f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(AppStrings.openInCalendar(lang), maxLines = 1)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RasiDetailSheet(
    rasi: RasiForecast,
    lang: AppLanguage,
    onDismiss: () -> Unit
) {
    val ext = LocalAlmanacColors.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ext.majorBadgeBg)
                        .then(
                            if (ext.majorBadgeBorder != androidx.compose.ui.graphics.Color.Transparent) {
                                Modifier.border(1.dp, ext.majorBadgeBorder, CircleShape)
                            } else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    ZodiacLineGlyph(
                        rasiId = rasi.id,
                        color = ext.zodiacGlyph,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column {
                    Text(
                        text = rasi.name.get(lang),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = rasi.englishDates,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RasiStatBox(AppStrings.adayam(lang), rasi.adayam.toString(), ext.ekadashiTint, ext.shubhaAccent, Modifier.weight(1f))
                RasiStatBox(AppStrings.vyayam(lang), rasi.vyayam.toString(), ext.amavasyaTint, ext.ashubhaAccent, Modifier.weight(1f))
                RasiStatBox(AppStrings.rajapujyam(lang), rasi.rajapujyam.toString(), ext.ekadashiTint, ext.shubhaAccent, Modifier.weight(1f))
                RasiStatBox(AppStrings.avamanam(lang), rasi.avamanam.toString(), ext.amavasyaTint, ext.ashubhaAccent, Modifier.weight(1f))
            }

            Text(
                text = rasi.summary.get(lang),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            DetailBlock(AppStrings.careerLabel(lang), rasi.careerFinance.get(lang))
            DetailBlock(AppStrings.healthLabel(lang), rasi.familyHealth.get(lang))
            Surface(
                color = ext.shubhaContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(AppStrings.remedyLabel(lang), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = ext.shubhaAccent)
                    Text(rasi.remedy.get(lang), style = MaterialTheme.typography.bodyMedium, color = ext.shubhaContent)
                }
            }
        }
    }
}

@Composable
private fun RasiStatBox(label: String, value: String, bg: androidx.compose.ui.graphics.Color, fg: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Surface(modifier = modifier, color = bg, shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.Bold, color = fg)
            Text(label, style = MaterialTheme.typography.labelSmall, color = fg, maxLines = 1)
        }
    }
}

@Composable
private fun DetailBlock(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllNotesSheet(
    lang: AppLanguage,
    notes: List<CalendarNoteEntity>,
    onDismiss: () -> Unit,
    onJumpToDate: (Int, Int, Int) -> Unit,
    onEditNote: (String) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = AppStrings.personalNotes(lang),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            if (notes.isEmpty()) {
                Text(
                    text = AppStrings.noNotesYet(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notes, key = { it.dateKey }) { note ->
                        val parts = note.dateKey.split("-")
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onDismiss()
                                    if (parts.size == 3) {
                                        onJumpToDate(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
                                    }
                                },
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = note.dateKey,
                                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = note.title.ifBlank { AppStrings.noteIndicator(lang) },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (note.content.isNotBlank()) {
                                        Text(
                                            text = note.content,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                TextButton(onClick = {
                                    onDismiss()
                                    onEditNote(note.dateKey)
                                }) {
                                    Text(if (lang == AppLanguage.TELUGU) "మార్చు" else "Edit")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeluguMonthsOverviewSheet(
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onJumpToMonth: (Int, Int) -> Unit
) {
    val ext = LocalAlmanacColors.current
    val mapping = listOf(
        Triple(1, "పుష్యము / మాఘము", "Pushya / Magha"),
        Triple(2, "మాఘము / ఫాల్గుణము", "Magha / Phalguna"),
        Triple(3, "ఫాల్గుణము / చైత్రము", "Phalguna / Chaitra"),
        Triple(4, "చైత్రము (ఉగాది — శ్రీ ప్లవంగ)", "Chaitra (Ugadi — Sri Plavanga)"),
        Triple(5, "వైశాఖము / జ్యేష్ఠము", "Vaishakha / Jyeshtha"),
        Triple(6, "జ్యేష్ఠము / ఆషాఢము", "Jyeshtha / Ashadha"),
        Triple(7, "ఆషాఢము / శ్రావణము", "Ashadha / Shravana"),
        Triple(8, "శ్రావణము / భాద్రపదము", "Shravana / Bhadrapada"),
        Triple(9, "భాద్రపదము / ఆశ్వయుజము", "Bhadrapada / Ashwayuja"),
        Triple(10, "ఆశ్వయుజము / కార్తీకము", "Ashwayuja / Kartika"),
        Triple(11, "కార్తీకము / మార్గశిరము", "Kartika / Margashira"),
        Triple(12, "మార్గశిరము / పుష్యము", "Margashira / Pushya")
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = AppStrings.teluguMonthsOverview(lang),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            LazyColumn(
                modifier = Modifier.heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(mapping) { (m, te, en) ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onDismiss()
                                onJumpToMonth(2027, m)
                            },
                        border = BorderStroke(1.dp, ext.cardBorder),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = AppStrings.gregorianMonthName(lang, m),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (lang == AppLanguage.TELUGU) te else en,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
