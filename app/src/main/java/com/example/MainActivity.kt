package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppStrings
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.ThemeMode
import com.example.ui.CalendarViewModel
import com.example.ui.components.AllNotesSheet
import com.example.ui.components.AlmanacCalendarIcon
import com.example.ui.components.AlmanacSettingsIcon
import com.example.ui.components.CityPickerDialog
import com.example.ui.components.FestivalDetailSheet
import com.example.ui.components.HoraAndGowriSheet
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.MonthPickerDialog
import com.example.ui.components.NoteEditorDialog
import com.example.ui.components.RasiDetailSheet
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.components.TeluguMonthsOverviewSheet
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.FestivalsScreen
import com.example.ui.screens.MuhurthamsScreen
import com.example.ui.screens.RasiphalaluAndMoreScreen
import com.example.ui.theme.LocalAlmanacColors
import com.example.ui.theme.TeluguCalendarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TeluguCalendarApp()
        }
    }
}

private data class FlatNavItem(
    val tab: AppTab,
    val label: String,
    val tag: String
)

@Composable
fun TeluguCalendarApp(viewModel: CalendarViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val prefs = state.preferences
    val lang = prefs.language
    val systemDark = isSystemInDarkTheme()
    val isDark = when (prefs.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    TeluguCalendarTheme(
        darkTheme = isDark,
        isTelugu = lang == AppLanguage.TELUGU,
        textScaleMultiplier = prefs.textSize.multiplier
    ) {
        val ext = LocalAlmanacColors.current

        if (state.activeTab != AppTab.CALENDAR) {
            BackHandler { viewModel.selectTab(AppTab.CALENDAR) }
        }

        val navItems = listOf(
            FlatNavItem(AppTab.CALENDAR, AppStrings.tabCalendar(lang), "nav_calendar"),
            FlatNavItem(AppTab.FESTIVALS, AppStrings.tabFestivals(lang), "nav_festivals"),
            FlatNavItem(AppTab.MUHURTHAMS, AppStrings.tabMuhurthams(lang), "nav_muhurthams"),
            FlatNavItem(AppTab.MORE, AppStrings.tabMore(lang), "nav_more")
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val useRail = maxWidth >= 720.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background)
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .padding(start = 16.dp, end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = AppStrings.appTitle(lang),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                LanguageTogglePill(
                                    language = lang,
                                    onToggle = { viewModel.toggleLanguage() }
                                )
                                IconButton(
                                    onClick = { viewModel.jumpToToday() },
                                    modifier = Modifier.testTag("today_button")
                                ) {
                                    AlmanacCalendarIcon(
                                        color = ext.iconStroke,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.setShowSettingsSheet(true) },
                                    modifier = Modifier.testTag("settings_button")
                                ) {
                                    AlmanacSettingsIcon(
                                        color = ext.iconStroke,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        FlatBottomNavBar(
                            items = navItems,
                            activeTab = state.activeTab,
                            onSelect = viewModel::selectTab
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        FlatNavRail(
                            items = navItems,
                            activeTab = state.activeTab,
                            onSelect = viewModel::selectTab
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        when (state.activeTab) {
                            AppTab.CALENDAR -> CalendarScreen(
                                state = state,
                                isDarkTheme = isDark,
                                onPreviousMonth = viewModel::previousMonth,
                                onNextMonth = viewModel::nextMonth,
                                onOpenMonthPicker = { viewModel.setShowMonthPicker(true) },
                                onSelectDate = viewModel::selectDate,
                                onOpenNoteEditor = viewModel::openNoteEditor,
                                onOpenHoraSheet = { viewModel.setShowHoraSheet(true) },
                                onOpenCityPicker = { viewModel.setShowCityPicker(true) }
                            )
                            AppTab.FESTIVALS -> FestivalsScreen(
                                lang = lang,
                                query = state.festivalQuery,
                                activeFilter = state.festivalFilter,
                                onQueryChange = viewModel::updateFestivalQuery,
                                onFilterChange = viewModel::setFestivalFilter,
                                onFestivalClick = viewModel::openFestivalDetail
                            )
                            AppTab.MUHURTHAMS -> MuhurthamsScreen(
                                lang = lang,
                                selectedType = state.muhurthamFilter,
                                onSelectType = viewModel::setMuhurthamFilter,
                                onOpenDateInCalendar = { y, m, d -> viewModel.jumpToMonth(y, m, d) }
                            )
                            AppTab.MORE -> RasiphalaluAndMoreScreen(
                                lang = lang,
                                activeCity = state.activeCity,
                                notesCount = state.allNotes.size,
                                onRasiClick = viewModel::openRasiDetail,
                                onOpenCityPicker = { viewModel.setShowCityPicker(true) },
                                onOpenAllNotes = { viewModel.setShowAllNotesSheet(true) },
                                onOpenMonthsOverview = { viewModel.setShowMonthsOverviewSheet(true) },
                                onOpenHoraSheet = { viewModel.setShowHoraSheet(true) },
                                onOpenSettings = { viewModel.setShowSettingsSheet(true) }
                            )
                        }
                    }
                }
            }
        }

        // Modals & Dialogs
        if (state.showSettingsSheet) {
            SettingsBottomSheet(
                preferences = prefs,
                onDismiss = { viewModel.setShowSettingsSheet(false) },
                onSetLanguage = viewModel::setLanguage,
                onSetTextSize = viewModel::setTextSize,
                onSetThemeMode = viewModel::setThemeMode,
                onSetTimeFormat = viewModel::setTimeFormat,
                onOpenCityPicker = { viewModel.setShowCityPicker(true) }
            )
        }

        if (state.showMonthPicker) {
            MonthPickerDialog(
                lang = lang,
                currentYear = state.viewYear,
                currentMonth = state.viewMonth,
                onDismiss = { viewModel.setShowMonthPicker(false) },
                onSelect = { y, m -> viewModel.jumpToMonth(y, m, 1) }
            )
        }

        if (state.showCityPicker) {
            CityPickerDialog(
                lang = lang,
                activeCity = state.activeCity,
                useCustomLocation = prefs.useCustomLocation,
                customIsGps = prefs.customIsGps,
                selectedCityId = prefs.cityId,
                locationActionState = state.locationActionState,
                searchQuery = state.citySearchQuery,
                geocodedResults = state.geocodedResults,
                onSearchQueryChange = viewModel::updateCitySearchQuery,
                onSearchTownOnline = viewModel::searchTownOnline,
                onRequestGps = viewModel::requestGpsLocation,
                onPermissionDenied = viewModel::onLocationPermissionDenied,
                onSelectCity = viewModel::setCity,
                onSelectCustomCity = viewModel::selectCustomCity,
                onDismiss = { viewModel.setShowCityPicker(false) }
            )
        }

        val editingKey = state.editingNoteDateKey
        if (editingKey != null) {
            NoteEditorDialog(
                lang = lang,
                dateKey = editingKey,
                existing = state.notesMap[editingKey],
                onDismiss = viewModel::closeNoteEditor,
                onSave = { title, content -> viewModel.saveNote(editingKey, title, content) },
                onDelete = { viewModel.deleteNote(editingKey) }
            )
        }

        val panchangam = state.selectedPanchangam
        if (state.showHoraSheet && panchangam != null) {
            HoraAndGowriSheet(
                panchangam = panchangam,
                lang = lang,
                timeFormat = prefs.timeFormat,
                onDismiss = { viewModel.setShowHoraSheet(false) }
            )
        }

        val festDetail = state.selectedFestivalDetail
        if (festDetail != null) {
            FestivalDetailSheet(
                event = festDetail,
                lang = lang,
                onDismiss = { viewModel.openFestivalDetail(null) },
                onOpenInCalendar = { y, m, d -> viewModel.jumpToMonth(y, m, d) },
                onAddNote = viewModel::openNoteEditor
            )
        }

        val rasiDetail = state.selectedRasiDetail
        if (rasiDetail != null) {
            RasiDetailSheet(
                rasi = rasiDetail,
                lang = lang,
                onDismiss = { viewModel.openRasiDetail(null) }
            )
        }

        if (state.showAllNotesSheet) {
            AllNotesSheet(
                lang = lang,
                notes = state.allNotes,
                onDismiss = { viewModel.setShowAllNotesSheet(false) },
                onJumpToDate = { y, m, d -> viewModel.jumpToMonth(y, m, d) },
                onEditNote = viewModel::openNoteEditor
            )
        }

        if (state.showMonthsOverviewSheet) {
            TeluguMonthsOverviewSheet(
                lang = lang,
                onDismiss = { viewModel.setShowMonthsOverviewSheet(false) },
                onJumpToMonth = { y, m -> viewModel.jumpToMonth(y, m, 1) }
            )
        }
    }
}

/**
 * Flat #FFFDF9 bottom navigation bar with a 1px top divider #E8DFD1 and custom 1.75px stroke icons:
 * Calendar page, Diya lamp (deepam), Kalash, and Crescent moon with star.
 */
@Composable
private fun FlatBottomNavBar(
    items: List<FlatNavItem>,
    activeTab: AppTab,
    onSelect: (AppTab) -> Unit
) {
    val ext = LocalAlmanacColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = activeTab == item.tab
                val tint = if (selected) ext.shubhaAccent else MaterialTheme.colorScheme.onSurfaceVariant
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSelect(item.tab) }
                        .testTag(item.tag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    NavGlyph(tab = item.tab, color = tint)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun FlatNavRail(
    items: List<FlatNavItem>,
    activeTab: AppTab,
    onSelect: (AppTab) -> Unit
) {
    val ext = LocalAlmanacColors.current
    Row(modifier = Modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(88.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surface)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { item ->
                val selected = activeTab == item.tab
                val tint = if (selected) ext.shubhaAccent else MaterialTheme.colorScheme.onSurfaceVariant
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .background(if (selected) ext.highlightStrip else Color.Transparent)
                        .clickable { onSelect(item.tab) }
                        .testTag(item.tag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    NavGlyph(tab = item.tab, color = tint)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        VerticalDivider(color = ext.cardBorder, thickness = 1.dp)
    }
}

@Composable
private fun NavGlyph(tab: AppTab, color: Color) {
    val resId = when (tab) {
        AppTab.CALENDAR -> R.drawable.ic_nav_calendar
        AppTab.FESTIVALS -> R.drawable.ic_nav_festivals
        AppTab.MUHURTHAMS -> R.drawable.ic_nav_muhurthams
        AppTab.MORE -> R.drawable.ic_nav_rasiphalalu
    }
    Icon(
        painter = painterResource(id = resId),
        contentDescription = null,
        tint = color,
        modifier = Modifier.size(22.dp)
    )
}
