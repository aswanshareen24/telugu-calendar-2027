package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppStrings
import com.example.data.Festivals2027
import com.example.data.LocationHelper
import com.example.data.Muhurthams2027
import com.example.data.PanchangamCalculator
import com.example.data.TeluguCities
import com.example.data.local.AppDatabase
import com.example.data.local.CalendarNoteEntity
import com.example.data.local.CalendarNoteRepository
import com.example.data.local.UserPreferencesRepository
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.BilingualText
import com.example.model.DailyPanchangam
import com.example.model.FestivalCategory
import com.example.model.FestivalEvent
import com.example.model.LocationActionState
import com.example.model.MuhurthamType
import com.example.model.RasiForecast
import com.example.model.TeluguCity
import com.example.model.TextSizePreset
import com.example.model.ThemeMode
import com.example.model.TimeFormatMode
import com.example.model.UserPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone

data class CalendarDayCell(
    val year: Int,
    val month: Int,
    val day: Int,
    val isCurrentMonth: Boolean,
    val isSunday: Boolean,
    val isToday: Boolean,
    val isPournami: Boolean,
    val isAmavasya: Boolean,
    val isEkadashi: Boolean,
    val isFestival: Boolean,
    val isMajorFestival: Boolean,
    val hasMuhurtham: Boolean,
    val hasNote: Boolean,
    val dateKey: String
)

data class CalendarMonthMeta(
    val year: Int,
    val month: Int,
    val samvatsaram: BilingualText,
    val masamsSummary: BilingualText
)

data class CalendarUiState(
    val activeTab: AppTab = AppTab.CALENDAR,
    val viewYear: Int = 2027,
    val viewMonth: Int = 1,
    val selectedYear: Int = 2027,
    val selectedMonth: Int = 1,
    val selectedDay: Int = 1,
    val monthCells: List<CalendarDayCell> = emptyList(),
    val monthMeta: CalendarMonthMeta? = null,
    val selectedPanchangam: DailyPanchangam? = null,
    val preferences: UserPreferences = UserPreferences(),
    val notesMap: Map<String, CalendarNoteEntity> = emptyMap(),
    val allNotes: List<CalendarNoteEntity> = emptyList(),
    val festivalQuery: String = "",
    val festivalFilter: FestivalCategory? = null,
    val muhurthamFilter: MuhurthamType = MuhurthamType.MARRIAGE,
    val showSettingsSheet: Boolean = false,
    val showMonthPicker: Boolean = false,
    val showCityPicker: Boolean = false,
    val showHoraSheet: Boolean = false,
    val editingNoteDateKey: String? = null,
    val selectedFestivalDetail: FestivalEvent? = null,
    val selectedRasiDetail: RasiForecast? = null,
    val showAllNotesSheet: Boolean = false,
    val showMonthsOverviewSheet: Boolean = false,
    val locationActionState: LocationActionState = LocationActionState.Idle,
    val citySearchQuery: String = "",
    val geocodedResults: List<TeluguCity> = emptyList(),
    val geocodedSearched: Boolean = false
) {
    val activeCity: TeluguCity
        get() = if (preferences.useCustomLocation && preferences.customLocationName.isNotBlank()) {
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
    val lang: AppLanguage get() = preferences.language
    val selectedDateKey: String get() = "%04d-%02d-%02d".format(selectedYear, selectedMonth, selectedDay)
}

class CalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val noteRepo = CalendarNoteRepository(AppDatabase.getInstance(application).calendarNoteDao())
    private val prefsRepo = UserPreferencesRepository(application)

    private val _state = MutableStateFlow(CalendarUiState())
    val state: StateFlow<CalendarUiState> = _state.asStateFlow()

    val notesFlow: StateFlow<List<CalendarNoteEntity>> = noteRepo.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val todayCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
    private val todayY = todayCal.get(Calendar.YEAR)
    private val todayM = todayCal.get(Calendar.MONTH) + 1
    private val todayD = todayCal.get(Calendar.DAY_OF_MONTH)

    init {
        // Default directly to 2027 (if current date is inside 2027, jump right to today)
        val initY = 2027
        val initM = if (todayY == 2027) todayM else 1
        val initD = if (todayY == 2027) todayD else 1
        _state.update {
            it.copy(
                viewYear = initY,
                viewMonth = initM,
                selectedYear = initY,
                selectedMonth = initM,
                selectedDay = initD
            )
        }

        viewModelScope.launch {
            combine(prefsRepo.preferences, noteRepo.allNotes) { prefs, notes ->
                Pair(prefs, notes)
            }.collect { (prefs, notes) ->
                val map = notes.associateBy { it.dateKey }
                val prevPrefs = _state.value.preferences
                _state.update {
                    it.copy(
                        preferences = prefs,
                        notesMap = map,
                        allNotes = notes.sortedBy { n -> n.dateKey }
                    )
                }
                val needsRecalc = prevPrefs.cityId != prefs.cityId ||
                        prevPrefs.useCustomLocation != prefs.useCustomLocation ||
                        prevPrefs.customLat != prefs.customLat ||
                        prevPrefs.customLon != prefs.customLon ||
                        prevPrefs.timeFormat != prefs.timeFormat ||
                        prevPrefs.language != prefs.language ||
                        _state.value.selectedPanchangam == null
                if (needsRecalc) {
                    recomputeMonthAndDay()
                } else {
                    // Just refresh note dots without recalculating astronomy
                    _state.update { s ->
                        s.copy(
                            monthCells = s.monthCells.map { c ->
                                c.copy(hasNote = map.containsKey(c.dateKey))
                            }
                        )
                    }
                }
            }
        }
        recomputeMonthAndDay()
    }

    fun selectTab(tab: AppTab) {
        _state.update { it.copy(activeTab = tab) }
    }

    fun previousMonth() {
        val s = _state.value
        var y = s.viewYear
        var m = s.viewMonth - 1
        if (m < 1) {
            m = 12
            y -= 1
        }
        if (y < 2026 || (y == 2026 && m < 12)) return
        _state.update { it.copy(viewYear = y, viewMonth = m) }
        recomputeMonthAndDay(keepSelectedIfDifferentMonth = false, defaultDay = 1)
    }

    fun nextMonth() {
        val s = _state.value
        var y = s.viewYear
        var m = s.viewMonth + 1
        if (m > 12) {
            m = 1
            y += 1
        }
        if (y > 2028 || (y == 2028 && m > 1)) return
        _state.update { it.copy(viewYear = y, viewMonth = m) }
        recomputeMonthAndDay(keepSelectedIfDifferentMonth = false, defaultDay = 1)
    }

    fun jumpToMonth(year: Int, month: Int, day: Int = 1) {
        _state.update {
            it.copy(
                viewYear = year,
                viewMonth = month,
                selectedYear = year,
                selectedMonth = month,
                selectedDay = day,
                showMonthPicker = false,
                activeTab = AppTab.CALENDAR
            )
        }
        recomputeMonthAndDay()
    }

    fun jumpToToday() {
        _state.update {
            it.copy(
                viewYear = todayY,
                viewMonth = todayM,
                selectedYear = todayY,
                selectedMonth = todayM,
                selectedDay = todayD,
                activeTab = AppTab.CALENDAR
            )
        }
        recomputeMonthAndDay()
    }

    fun selectDate(year: Int, month: Int, day: Int) {
        val changedMonth = year != _state.value.viewYear || month != _state.value.viewMonth
        _state.update {
            it.copy(
                viewYear = year,
                viewMonth = month,
                selectedYear = year,
                selectedMonth = month,
                selectedDay = day
            )
        }
        if (changedMonth) {
            recomputeMonthAndDay()
        } else {
            recomputeSelectedDayOnly()
        }
    }

    fun toggleLanguage() {
        val next = if (_state.value.preferences.language == AppLanguage.TELUGU) {
            AppLanguage.ENGLISH
        } else {
            AppLanguage.TELUGU
        }
        viewModelScope.launch { prefsRepo.setLanguage(next) }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(lang) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setTextSize(preset: TextSizePreset) {
        viewModelScope.launch { prefsRepo.setTextSize(preset) }
    }

    fun setTimeFormat(format: TimeFormatMode) {
        viewModelScope.launch { prefsRepo.setTimeFormat(format) }
    }

    fun setCity(cityId: String) {
        viewModelScope.launch {
            prefsRepo.setCityId(cityId)
            _state.update {
                it.copy(
                    showCityPicker = false,
                    locationActionState = LocationActionState.Idle,
                    citySearchQuery = "",
                    geocodedResults = emptyList(),
                    geocodedSearched = false
                )
            }
        }
    }

    fun selectCustomCity(city: TeluguCity) {
        viewModelScope.launch {
            prefsRepo.setCustomLocation(
                name = city.nameEn,
                lat = city.latitude,
                lon = city.longitude,
                isGps = false
            )
            _state.update {
                it.copy(
                    showCityPicker = false,
                    locationActionState = LocationActionState.Idle,
                    citySearchQuery = "",
                    geocodedResults = emptyList(),
                    geocodedSearched = false
                )
            }
        }
    }

    fun requestGpsLocation() {
        _state.update { it.copy(locationActionState = LocationActionState.Locating) }
        viewModelScope.launch {
            val result = LocationHelper.fetchCurrentLocation(getApplication())
            result.onSuccess { resolved ->
                prefsRepo.setCustomLocation(
                    name = resolved.name,
                    lat = resolved.latitude,
                    lon = resolved.longitude,
                    isGps = true
                )
                _state.update {
                    it.copy(
                        showCityPicker = false,
                        locationActionState = LocationActionState.Idle,
                        citySearchQuery = "",
                        geocodedResults = emptyList(),
                        geocodedSearched = false
                    )
                }
            }.onFailure { err ->
                val errorState = when {
                    err is SecurityException -> LocationActionState.Error(
                        messageTe = AppStrings.permissionDeniedTe(),
                        messageEn = AppStrings.permissionDeniedEn()
                    )
                    err.message == "GPS_DISABLED" -> LocationActionState.Error(
                        messageTe = AppStrings.gpsDisabledTe(),
                        messageEn = AppStrings.gpsDisabledEn()
                    )
                    else -> LocationActionState.Error(
                        messageTe = AppStrings.fixFailedTe(),
                        messageEn = AppStrings.fixFailedEn()
                    )
                }
                _state.update { it.copy(locationActionState = errorState) }
            }
        }
    }

    fun onLocationPermissionDenied() {
        _state.update {
            it.copy(
                locationActionState = LocationActionState.Error(
                    messageTe = AppStrings.permissionDeniedTe(),
                    messageEn = AppStrings.permissionDeniedEn()
                )
            )
        }
    }

    fun updateCitySearchQuery(query: String) {
        _state.update {
            it.copy(
                citySearchQuery = query,
                geocodedResults = if (query.isBlank()) emptyList() else it.geocodedResults,
                geocodedSearched = if (query.isBlank()) false else it.geocodedSearched,
                locationActionState = if (it.locationActionState is LocationActionState.Error) {
                    LocationActionState.Idle
                } else it.locationActionState
            )
        }
    }

    fun searchTownOnline(query: String) {
        val clean = query.trim()
        if (clean.length < 2) return
        _state.update {
            it.copy(
                locationActionState = LocationActionState.Searching,
                geocodedSearched = false
            )
        }
        viewModelScope.launch {
            val results = LocationHelper.searchPlaces(getApplication(), clean)
            _state.update {
                it.copy(
                    geocodedResults = results,
                    geocodedSearched = true,
                    locationActionState = if (results.isEmpty()) {
                        LocationActionState.Error(
                            messageTe = AppStrings.geocodeEmptyTe(),
                            messageEn = AppStrings.geocodeEmptyEn()
                        )
                    } else {
                        LocationActionState.Idle
                    }
                )
            }
        }
    }

    fun resetLocationActionState() {
        _state.update { it.copy(locationActionState = LocationActionState.Idle) }
    }

    fun updateFestivalQuery(query: String) {
        _state.update { it.copy(festivalQuery = query) }
    }

    fun setFestivalFilter(category: FestivalCategory?) {
        _state.update { it.copy(festivalFilter = category) }
    }

    fun setMuhurthamFilter(type: MuhurthamType) {
        _state.update { it.copy(muhurthamFilter = type) }
    }

    fun setShowSettingsSheet(show: Boolean) = _state.update { it.copy(showSettingsSheet = show) }
    fun setShowMonthPicker(show: Boolean) = _state.update { it.copy(showMonthPicker = show) }
    fun setShowCityPicker(show: Boolean) = _state.update {
        if (!show) {
            it.copy(
                showCityPicker = false,
                locationActionState = LocationActionState.Idle,
                citySearchQuery = "",
                geocodedResults = emptyList(),
                geocodedSearched = false
            )
        } else {
            it.copy(showCityPicker = true, locationActionState = LocationActionState.Idle)
        }
    }
    fun setShowHoraSheet(show: Boolean) = _state.update { it.copy(showHoraSheet = show) }
    fun openNoteEditor(dateKey: String) = _state.update { it.copy(editingNoteDateKey = dateKey) }
    fun closeNoteEditor() = _state.update { it.copy(editingNoteDateKey = null) }
    fun openFestivalDetail(event: FestivalEvent?) = _state.update { it.copy(selectedFestivalDetail = event) }
    fun openRasiDetail(rasi: RasiForecast?) = _state.update { it.copy(selectedRasiDetail = rasi) }
    fun setShowAllNotesSheet(show: Boolean) = _state.update { it.copy(showAllNotesSheet = show) }
    fun setShowMonthsOverviewSheet(show: Boolean) = _state.update { it.copy(showMonthsOverviewSheet = show) }

    fun saveNote(dateKey: String, title: String, content: String) {
        viewModelScope.launch {
            noteRepo.saveNote(dateKey, title, content)
            _state.update { it.copy(editingNoteDateKey = null) }
        }
    }

    fun deleteNote(dateKey: String) {
        viewModelScope.launch {
            noteRepo.deleteNote(dateKey)
            _state.update { it.copy(editingNoteDateKey = null) }
        }
    }

    private fun recomputeSelectedDayOnly() {
        val snap = _state.value
        val city = snap.activeCity
        val tf = snap.preferences.timeFormat
        val lang = snap.preferences.language
        viewModelScope.launch {
            val panchangam = withContext(Dispatchers.Default) {
                PanchangamCalculator.calculateDay(
                    snap.selectedYear,
                    snap.selectedMonth,
                    snap.selectedDay,
                    city,
                    tf,
                    lang
                )
            }
            _state.update { it.copy(selectedPanchangam = panchangam) }
        }
    }

    private fun recomputeMonthAndDay(keepSelectedIfDifferentMonth: Boolean = true, defaultDay: Int = 1) {
        val snap = _state.value
        val y = snap.viewYear
        val m = snap.viewMonth
        val selY = if (!keepSelectedIfDifferentMonth) y else snap.selectedYear
        val selM = if (!keepSelectedIfDifferentMonth) m else snap.selectedMonth
        val selD = if (!keepSelectedIfDifferentMonth) defaultDay else snap.selectedDay
        val city = snap.activeCity
        val tf = snap.preferences.timeFormat
        val lang = snap.preferences.language
        val notes = snap.notesMap

        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
                    clear()
                    set(y, m - 1, 1, 12, 0, 0)
                }
                val firstDow = cal.get(Calendar.DAY_OF_WEEK) // 1=Sun..7=Sat
                val leading = firstDow - 1
                val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                val totalCells = if (leading + daysInMonth > 35) 42 else 35

                val startCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -leading) }
                val cells = ArrayList<CalendarDayCell>(totalCells)
                val masamsSeen = LinkedHashSet<Int>()
                var firstSamvatsaram = BilingualText("శ్రీ ప్లవంగ నామ సంవత్సరం", "Sri Plavanga Nama Samvatsaram")
                var lastSamvatsaram = firstSamvatsaram

                for (i in 0 until totalCells) {
                    val cy = startCal.get(Calendar.YEAR)
                    val cm = startCal.get(Calendar.MONTH) + 1
                    val cd = startCal.get(Calendar.DAY_OF_MONTH)
                    val dow = startCal.get(Calendar.DAY_OF_WEEK)
                    val isCurr = (cy == y && cm == m)
                    val key = "%04d-%02d-%02d".format(cy, cm, cd)

                    val dayData = PanchangamCalculator.calculateDay(cy, cm, cd, city, tf, lang)
                    if (isCurr) {
                        masamsSeen.add(dayData.masamIndex)
                        if (cd == 1) firstSamvatsaram = dayData.samvatsaram
                        if (cd == daysInMonth) lastSamvatsaram = dayData.samvatsaram
                    }
                    val fests = Festivals2027.forDate(cy, cm, cd)
                    cells.add(
                        CalendarDayCell(
                            year = cy,
                            month = cm,
                            day = cd,
                            isCurrentMonth = isCurr,
                            isSunday = dow == Calendar.SUNDAY,
                            isToday = (cy == todayY && cm == todayM && cd == todayD),
                            isPournami = dayData.isPournami,
                            isAmavasya = dayData.isAmavasya,
                            isEkadashi = dayData.isEkadashi,
                            isFestival = fests.isNotEmpty(),
                            isMajorFestival = fests.any { it.category == FestivalCategory.MAJOR },
                            hasMuhurtham = Muhurthams2027.hasMuhurthamOn(cy, cm, cd),
                            hasNote = notes.containsKey(key),
                            dateKey = key
                        )
                    )
                    startCal.add(Calendar.DAY_OF_MONTH, 1)
                }

                val masamsTe = masamsSeen.joinToString(" – ") { PanchangamCalculator.masamNames[it].te }
                val masamsEn = masamsSeen.joinToString(" – ") { PanchangamCalculator.masamNames[it].en }
                val samvatsaramDisplay = if (firstSamvatsaram.te != lastSamvatsaram.te) {
                    BilingualText(
                        "${firstSamvatsaram.te.removeSuffix(" నామ సంవత్సరం")} → ${lastSamvatsaram.te}",
                        "${firstSamvatsaram.en.removeSuffix(" Nama Samvatsaram")} → ${lastSamvatsaram.en}"
                    )
                } else {
                    firstSamvatsaram
                }
                val meta = CalendarMonthMeta(
                    year = y,
                    month = m,
                    samvatsaram = samvatsaramDisplay,
                    masamsSummary = BilingualText(masamsTe, masamsEn)
                )
                val selectedDayData = PanchangamCalculator.calculateDay(selY, selM, selD, city, tf, lang)
                Triple(cells, meta, selectedDayData)
            }

            _state.update {
                it.copy(
                    selectedYear = selY,
                    selectedMonth = selM,
                    selectedDay = selD,
                    monthCells = result.first,
                    monthMeta = result.second,
                    selectedPanchangam = result.third
                )
            }
        }
    }
}
