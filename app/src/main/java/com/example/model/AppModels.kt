package com.example.model

enum class AppLanguage(val code: String) {
    TELUGU("te"),
    ENGLISH("en")
}

enum class ThemeMode(val key: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system")
}

enum class TextSizePreset(val key: String, val multiplier: Float) {
    NORMAL("normal", 1.0f),
    LARGE("large", 1.14f),
    EXTRA_LARGE("xlarge", 1.26f)
}

enum class TimeFormatMode(val key: String) {
    TRADITIONAL("traditional"), // ఉ / మ / సా / రా / తె in Telugu, AM/PM in English
    AM_PM("ampm")
}

enum class AppTab {
    CALENDAR,
    FESTIVALS,
    MUHURTHAMS,
    MORE
}

data class TeluguCity(
    val id: String,
    val nameEn: String,
    val nameTe: String,
    val latitude: Double,
    val longitude: Double
)

data class BilingualText(
    val te: String,
    val en: String
) {
    fun get(lang: AppLanguage): String = if (lang == AppLanguage.TELUGU) te else en
}

data class TithiEntry(
    val name: BilingualText,
    val paksha: BilingualText,
    val shortPakshaTe: String,
    val shortPakshaEn: String,
    val isShukla: Boolean,
    val tithiNumberInMonth: Int, // 0..29
    val endTimeFormatted: String // e.g., "06:57 AM" or "Full day"
)

data class NakshatraEntry(
    val name: BilingualText,
    val index: Int, // 0..26
    val endTimeFormatted: String
)

data class YogaEntry(
    val name: BilingualText,
    val endTimeFormatted: String
)

data class KaranaEntry(
    val name: BilingualText,
    val endTimeFormatted: String
)

data class TimingSlot(
    val startMinutes: Int,
    val endMinutes: Int,
    val nextDayEnd: Boolean = false
)

data class HoraSlot(
    val planet: BilingualText,
    val slot: TimingSlot,
    val isFavorable: Boolean
)

data class GowriSlot(
    val name: BilingualText,
    val slot: TimingSlot,
    val isFavorable: Boolean
)

enum class FestivalCategory {
    MAJOR,
    EKADASHI,
    POURNAMI,
    AMAVASYA,
    HOLIDAY,
    ECLIPSE
}

data class FestivalEvent(
    val id: String,
    val month: Int, // 1..12
    val day: Int,   // 1..31
    val year: Int = 2027,
    val title: BilingualText,
    val description: BilingualText,
    val category: FestivalCategory,
    val isPublicHoliday: Boolean = false,
    val extraNote: BilingualText? = null
)

enum class MuhurthamType {
    MARRIAGE,
    GRIHAPRAVESAM,
    NAMING,
    VEHICLE,
    AKSHARABHYASAM
}

data class MuhurthamDate(
    val id: String,
    val year: Int = 2027,
    val month: Int,
    val day: Int,
    val type: MuhurthamType,
    val windowLabel: BilingualText,
    val nakshatra: BilingualText,
    val tithi: BilingualText,
    val note: BilingualText
)

data class RasiForecast(
    val id: String,
    val symbol: String,
    val name: BilingualText,
    val englishDates: String,
    val adayam: Int,
    val vyayam: Int,
    val rajapujyam: Int,
    val avamanam: Int,
    val summary: BilingualText,
    val careerFinance: BilingualText,
    val familyHealth: BilingualText,
    val remedy: BilingualText
)

data class DailyPanchangam(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,   // 1..31
    val dayOfWeek: Int, // 1 = Sunday .. 7 = Saturday
    val samvatsaram: BilingualText,
    val masam: BilingualText,
    val masamIndex: Int, // 0=Chaitra..11=Phalguna
    val paksham: BilingualText,
    val isShuklaPaksha: Boolean,
    val ayanam: BilingualText,
    val ruthuvu: BilingualText,
    val suryaRashi: BilingualText,
    val chandraRashi: BilingualText,
    val sunriseMinutes: Int,
    val sunsetMinutes: Int,
    val moonriseMinutes: Int,
    val tithis: List<TithiEntry>,
    val nakshatras: List<NakshatraEntry>,
    val yoga: YogaEntry,
    val karana: KaranaEntry,
    val rahuKalam: TimingSlot,
    val yamagandam: TimingSlot,
    val gulikaKalam: TimingSlot,
    val durmuhurthams: List<TimingSlot>,
    val varjyams: List<TimingSlot>,
    val amruthaKalams: List<TimingSlot>,
    val abhijitMuhurtham: TimingSlot,
    val brahmaMuhurtham: TimingSlot,
    val godhuliMuhurtham: TimingSlot,
    val isPournami: Boolean,
    val isAmavasya: Boolean,
    val isEkadashi: Boolean,
    val festivals: List<FestivalEvent>,
    val hasSubhaMuhurtham: Boolean,
    val dayHoras: List<HoraSlot>,
    val nightHoras: List<HoraSlot>,
    val dayGowri: List<GowriSlot>,
    val nightGowri: List<GowriSlot>
) {
    val dateKey: String get() = "%04d-%02d-%02d".format(year, month, day)
}

data class UserPreferences(
    val language: AppLanguage = AppLanguage.TELUGU,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val textSize: TextSizePreset = TextSizePreset.NORMAL,
    val timeFormat: TimeFormatMode = TimeFormatMode.TRADITIONAL,
    val cityId: String = "hyderabad",
    val useCustomLocation: Boolean = false,
    val customLocationName: String = "",
    val customLat: Double = 17.3850,
    val customLon: Double = 78.4867,
    val customIsGps: Boolean = false
)

sealed class LocationActionState {
    data object Idle : LocationActionState()
    data object Locating : LocationActionState()
    data object Searching : LocationActionState()
    data class Error(val messageTe: String, val messageEn: String) : LocationActionState()
}
