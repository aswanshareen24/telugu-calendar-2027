package com.example.data

import com.example.model.AppLanguage
import com.example.model.BilingualText
import com.example.model.DailyPanchangam
import com.example.model.GowriSlot
import com.example.model.HoraSlot
import com.example.model.KaranaEntry
import com.example.model.NakshatraEntry
import com.example.model.TeluguCity
import com.example.model.TimeFormatMode
import com.example.model.TimingSlot
import com.example.model.TithiEntry
import com.example.model.YogaEntry
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

object PanchangamCalculator {

    private const val IST_OFFSET_HOURS = 5.5
    private const val DEG_TO_RAD = PI / 180.0
    private const val RAD_TO_DEG = 180.0 / PI

    private val tithiNames = listOf(
        BilingualText("పాడ్యమి", "Pratipada"),
        BilingualText("విదియ", "Dwitiya"),
        BilingualText("తదియ", "Tritiya"),
        BilingualText("చవితి", "Chaturthi"),
        BilingualText("పంచమి", "Panchami"),
        BilingualText("షష్ఠి", "Shashti"),
        BilingualText("సప్తమి", "Saptami"),
        BilingualText("అష్టమి", "Ashtami"),
        BilingualText("నవమి", "Navami"),
        BilingualText("దశమి", "Dashami"),
        BilingualText("ఏకాదశి", "Ekadashi"),
        BilingualText("ద్వాదశి", "Dwadashi"),
        BilingualText("త్రయోదశి", "Trayodashi"),
        BilingualText("చతుర్దశి", "Chaturdashi"),
        BilingualText("పౌర్ణమి", "Pournami"),
        BilingualText("పాడ్యమి", "Pratipada"),
        BilingualText("విదియ", "Dwitiya"),
        BilingualText("తదియ", "Tritiya"),
        BilingualText("చవితి", "Chaturthi"),
        BilingualText("పంచమి", "Panchami"),
        BilingualText("షష్ఠి", "Shashti"),
        BilingualText("సప్తమి", "Saptami"),
        BilingualText("అష్టమి", "Ashtami"),
        BilingualText("నవమి", "Navami"),
        BilingualText("దశమి", "Dashami"),
        BilingualText("ఏకాదశి", "Ekadashi"),
        BilingualText("ద్వాదశి", "Dwadashi"),
        BilingualText("త్రయోదశి", "Trayodashi"),
        BilingualText("చతుర్దశి", "Chaturdashi"),
        BilingualText("అమావాస్య", "Amavasya")
    )

    private val nakshatraNames = listOf(
        BilingualText("అశ్విని", "Ashwini"),
        BilingualText("భరణి", "Bharani"),
        BilingualText("కృత్తిక", "Krittika"),
        BilingualText("రోహిణి", "Rohini"),
        BilingualText("మృగశిర", "Mrigashira"),
        BilingualText("ఆరుద్ర", "Ardra"),
        BilingualText("పునర్వసు", "Punarvasu"),
        BilingualText("పుష్యమి", "Pushyami"),
        BilingualText("ఆశ్లేష", "Ashlesha"),
        BilingualText("మఖ", "Magha"),
        BilingualText("పుబ్బ", "Purva Phalguni"),
        BilingualText("ఉత్తర", "Uttara Phalguni"),
        BilingualText("హస్త", "Hasta"),
        BilingualText("చిత్త", "Chitra"),
        BilingualText("స్వాతి", "Swati"),
        BilingualText("విశాఖ", "Vishakha"),
        BilingualText("అనూరాధ", "Anuradha"),
        BilingualText("జ్యేష్ఠ", "Jyeshtha"),
        BilingualText("మూల", "Moola"),
        BilingualText("పూర్వాషాఢ", "Purva Ashadha"),
        BilingualText("ఉత్తరాషాఢ", "Uttara Ashadha"),
        BilingualText("శ్రవణం", "Shravana"),
        BilingualText("ధనిష్ఠ", "Dhanishta"),
        BilingualText("శతభిషం", "Shatabhisha"),
        BilingualText("పూర్వాభాద్ర", "Purva Bhadrapada"),
        BilingualText("ఉత్తరాభాద్ర", "Uttara Bhadrapada"),
        BilingualText("రేవతి", "Revati")
    )

    // Classical Varjyam start ghatis (out of 60 ghatis per nakshatra)
    private val varjyamStartGhatis = doubleArrayOf(
        50.0, 24.0, 30.0, 40.0, 14.0, 21.0, 30.0, 20.0, 32.0,
        30.0, 20.0, 18.0, 21.0, 20.0, 14.0, 14.0, 10.0, 14.0,
        20.0, 24.0, 20.0, 10.0, 10.0, 18.0, 16.0, 24.0, 30.0
    )

    // Classical Amrutha Kalam start ghatis (out of 60 ghatis per nakshatra)
    private val amruthaStartGhatis = doubleArrayOf(
        42.0, 48.0, 54.0, 52.0, 38.0, 35.0, 54.0, 44.0, 56.0,
        54.0, 44.0, 42.0, 45.0, 44.0, 38.0, 38.0, 34.0, 38.0,
        44.0, 48.0, 44.0, 34.0, 34.0, 42.0, 40.0, 48.0, 54.0
    )

    private val yogaNames = listOf(
        BilingualText("విష్కంభం", "Vishkambha"),
        BilingualText("ప్రీతి", "Priti"),
        BilingualText("ఆయుష్మాన్", "Ayushman"),
        BilingualText("సౌభాగ్యం", "Saubhagya"),
        BilingualText("శోభనం", "Shobhana"),
        BilingualText("అతిగండం", "Atiganda"),
        BilingualText("సుకర్మ", "Sukarma"),
        BilingualText("ధృతి", "Dhriti"),
        BilingualText("శూల", "Shoola"),
        BilingualText("గండం", "Ganda"),
        BilingualText("వృద్ధి", "Vriddhi"),
        BilingualText("ధ్రువ", "Dhruva"),
        BilingualText("వ్యాఘాతం", "Vyaghata"),
        BilingualText("హర్షణం", "Harshana"),
        BilingualText("వజ్రం", "Vajra"),
        BilingualText("సిద్ధి", "Siddhi"),
        BilingualText("వ్యతీపాతం", "Vyatipata"),
        BilingualText("వరీయాన్", "Variyan"),
        BilingualText("పరిఘం", "Parigha"),
        BilingualText("శివం", "Shiva"),
        BilingualText("సిద్ధం", "Siddha"),
        BilingualText("సాధ్యం", "Sadhya"),
        BilingualText("శుభం", "Shubha"),
        BilingualText("శుక్లం", "Shukla"),
        BilingualText("బ్రహ్మ", "Brahma"),
        BilingualText("ఇంద్రం", "Indra"),
        BilingualText("వైధృతి", "Vaidhriti")
    )

    private val movableKaranas = listOf(
        BilingualText("బవ", "Bava"),
        BilingualText("బాలవ", "Balava"),
        BilingualText("కౌలవ", "Kaulava"),
        BilingualText("తైతుల", "Taitila"),
        BilingualText("గరజ", "Garaja"),
        BilingualText("వణిజ", "Vanija"),
        BilingualText("విష్టి (భద్ర)", "Vishti (Bhadra)")
    )

    private val fixedKaranas = mapOf(
        0 to BilingualText("కింస్తుఘ్నం", "Kimstughna"),
        57 to BilingualText("శకుని", "Shakuni"),
        58 to BilingualText("చతుష్పాత్", "Chatushpada"),
        59 to BilingualText("నాగవం", "Nagava")
    )

    val masamNames = listOf(
        BilingualText("చైత్రము", "Chaitra"),
        BilingualText("వైశాఖము", "Vaishakha"),
        BilingualText("జ్యేష్ఠము", "Jyeshtha"),
        BilingualText("ఆషాఢము", "Ashadha"),
        BilingualText("శ్రావణము", "Shravana"),
        BilingualText("భాద్రపదము", "Bhadrapada"),
        BilingualText("ఆశ్వయుజము", "Ashwayuja"),
        BilingualText("కార్తీకము", "Kartika"),
        BilingualText("మార్గశిరము", "Margashira"),
        BilingualText("పుష్యము", "Pushya"),
        BilingualText("మాఘము", "Magha"),
        BilingualText("ఫాల్గుణము", "Phalguna")
    )

    private val rashiNames = listOf(
        BilingualText("మేషం", "Mesha (Aries)"),
        BilingualText("వృషభం", "Vrishabha (Taurus)"),
        BilingualText("మిథునం", "Mithuna (Gemini)"),
        BilingualText("కర్కాటకం", "Karkataka (Cancer)"),
        BilingualText("సింహం", "Simha (Leo)"),
        BilingualText("కన్య", "Kanya (Virgo)"),
        BilingualText("తుల", "Tula (Libra)"),
        BilingualText("వృశ్చికం", "Vrischika (Scorpio)"),
        BilingualText("ధనుస్సు", "Dhanu (Sagittarius)"),
        BilingualText("మకరం", "Makara (Capricorn)"),
        BilingualText("కుంభం", "Kumbha (Aquarius)"),
        BilingualText("మీనం", "Meena (Pisces)")
    )

    // Chaldean order for Hora: Saturn, Jupiter, Mars, Sun, Venus, Mercury, Moon
    private val horaPlanets = listOf(
        BilingualText("సూర్య", "Sun"),
        BilingualText("శుక్ర", "Venus"),
        BilingualText("బుధ", "Mercury"),
        BilingualText("చంద్ర", "Moon"),
        BilingualText("శని", "Saturn"),
        BilingualText("గురు", "Jupiter"),
        BilingualText("కుజ", "Mars")
    )
    private val horaFavorable = listOf(false, true, true, true, false, true, false)

    // Weekday (Sun=1..Sat=7) starting index in horaPlanets
    private val weekdayHoraStart = intArrayOf(0, 3, 6, 2, 5, 1, 4)

    // Rahu Kalam, Yamagandam, Gulika Kalam 1-based eighth-of-day indices (Sun=1..Sat=7)
    private val rahuEighths = intArrayOf(8, 2, 7, 5, 6, 4, 3)
    private val yamaEighths = intArrayOf(5, 4, 3, 2, 1, 7, 6)
    private val gulikaEighths = intArrayOf(7, 6, 5, 4, 3, 2, 1)

    // Standard Telugu Durmuhurtham muhurta indices (1..15 daytime; negative = night slot)
    // Index 0 = Sunday .. Index 6 = Saturday
    private val durmuhurthamSlots = arrayOf(
        listOf(14),             // Sun: ~4:24-5:12 PM
        listOf(9, 12),          // Mon: ~12:40 PM, ~3:10 PM
        listOf(4, -7),          // Tue: ~8:40 AM, Night ~11:15 PM
        listOf(8),              // Wed: ~11:55 AM
        listOf(6, 12),          // Thu: ~10:20 AM, ~3:05 PM
        listOf(4, 9),           // Fri: ~8:40 AM, ~12:45 PM
        listOf(1, 2)            // Sat: first two muhurtas after sunrise
    )

    private val gowriNames = mapOf(
        "U" to Pair(BilingualText("ఉద్యోగ", "Udyoga"), true),
        "A" to Pair(BilingualText("అమృత", "Amrutha"), true),
        "R" to Pair(BilingualText("రోగ", "Roga"), false),
        "L" to Pair(BilingualText("లాభ", "Labha"), true),
        "D" to Pair(BilingualText("ధన", "Dhana"), true),
        "S" to Pair(BilingualText("శుభ", "Shubha"), true),
        "V" to Pair(BilingualText("విష", "Visha"), false),
        "C" to Pair(BilingualText("చంచల", "Chanchala"), false)
    )

    // Traditional day Gowri sequence per weekday (Sun=0..Sat=6)
    private val dayGowriPattern = arrayOf(
        "UARLDSVC", // Sun
        "ARDSVCLU", // Mon
        "RDSVCLUA", // Tue
        "LVCDASRU", // Wed
        "DSVCLUAR", // Thu
        "SVCLUARD", // Fri
        "VCLUARDS"  // Sat
    )

    // Traditional night Gowri sequence per weekday (Sun=0..Sat=6)
    private val nightGowriPattern = arrayOf(
        "SVCLUARD",
        "VCLUARDS",
        "UARLDSVC",
        "ARDSVCLU",
        "RDSVCLUA",
        "LVCDASRU",
        "DSVCLUAR"
    )

    fun calculateDay(
        year: Int,
        month: Int,
        day: Int,
        city: TeluguCity = TeluguCities.all.first(),
        timeFormat: TimeFormatMode = TimeFormatMode.TRADITIONAL,
        lang: AppLanguage = AppLanguage.TELUGU
    ): DailyPanchangam {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
            clear()
            set(year, month - 1, day, 12, 0, 0)
        }
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // 1=Sun..7=Sat
        val dowIdx = dayOfWeek - 1

        val (sunriseMin, sunsetMin) = computeSunriseSunset(year, month, day, city.latitude, city.longitude)
        val nextCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val (nextSunriseMin, _) = computeSunriseSunset(
            nextCal.get(Calendar.YEAR),
            nextCal.get(Calendar.MONTH) + 1,
            nextCal.get(Calendar.DAY_OF_MONTH),
            city.latitude,
            city.longitude
        )

        val dayDuration = (sunsetMin - sunriseMin).coerceAtLeast(600)
        val nightDuration = (1440 - sunsetMin + nextSunriseMin).coerceAtLeast(600)

        // Julian day at local sunrise (IST converted to UTC)
        val jdSunrise = toJulianDay(year, month, day, sunriseMin / 60.0 - IST_OFFSET_HOURS)
        val jdNextSunrise = jdSunrise + 1.0 + (nextSunriseMin - sunriseMin) / 1440.0

        // Sun & Moon sidereal longitudes at sunrise
        val sunLonSr = siderealSunLon(jdSunrise)
        val moonLonSr = siderealMoonLon(jdSunrise)

        // Tithi calculations
        val startTithiIdx = tithiIndex(jdSunrise)
        val tithis = mutableListOf<TithiEntry>()
        val tithiEndJd = findTransitionJd(jdSunrise, jdNextSunrise, startTithiIdx) { tithiIndex(it) }
        val tithi1EndLabel = if (tithiEndJd != null) {
            formatMinuteOffset(jdSunrise, tithiEndJd, sunriseMin, timeFormat, lang)
        } else {
            AppStrings.fullDay(lang)
        }
        tithis.add(buildTithiEntry(startTithiIdx, tithi1EndLabel))

        if (tithiEndJd != null) {
            val nextIdx = (startTithiIdx + 1) % 30
            val tithi2EndJd = findTransitionJd(tithiEndJd + 0.0005, jdNextSunrise, nextIdx) { tithiIndex(it) }
            val nextDayLimit = jdNextSunrise + 0.45
            val tithi2EndFallback = tithi2EndJd ?: findTransitionJd(tithiEndJd + 0.0005, nextDayLimit, nextIdx) { tithiIndex(it) }
            val label2 = if (tithi2EndFallback != null) {
                formatMinuteOffset(jdSunrise, tithi2EndFallback, sunriseMin, timeFormat, lang)
            } else {
                AppStrings.fullDay(lang)
            }
            tithis.add(buildTithiEntry(nextIdx, label2))
        }

        // Nakshatram calculations
        val startNakIdx = nakshatraIndex(jdSunrise)
        val nakshatras = mutableListOf<NakshatraEntry>()
        val nakEndJd = findTransitionJd(jdSunrise, jdNextSunrise, startNakIdx) { nakshatraIndex(it) }
        val nak1EndLabel = if (nakEndJd != null) {
            formatMinuteOffset(jdSunrise, nakEndJd, sunriseMin, timeFormat, lang)
        } else {
            val farEnd = findTransitionJd(jdSunrise, jdSunrise + 1.5, startNakIdx) { nakshatraIndex(it) }
            if (farEnd != null) formatMinuteOffset(jdSunrise, farEnd, sunriseMin, timeFormat, lang)
            else AppStrings.fullDay(lang)
        }
        nakshatras.add(NakshatraEntry(nakshatraNames[startNakIdx], startNakIdx, nak1EndLabel))

        if (nakEndJd != null) {
            val nextNak = (startNakIdx + 1) % 27
            val nextNakEnd = findTransitionJd(nakEndJd + 0.0005, jdSunrise + 1.5, nextNak) { nakshatraIndex(it) }
            val label2 = if (nextNakEnd != null) {
                formatMinuteOffset(jdSunrise, nextNakEnd, sunriseMin, timeFormat, lang)
            } else AppStrings.fullDay(lang)
            nakshatras.add(NakshatraEntry(nakshatraNames[nextNak], nextNak, label2))
        }

        // Yoga & Karana at sunrise
        val yogaIdx = yogaIndex(jdSunrise)
        val yogaEndJd = findTransitionJd(jdSunrise, jdSunrise + 1.3, yogaIdx) { yogaIndex(it) }
        val yogaLabel = if (yogaEndJd != null) {
            formatMinuteOffset(jdSunrise, yogaEndJd, sunriseMin, timeFormat, lang)
        } else AppStrings.fullDay(lang)
        val yoga = YogaEntry(yogaNames[yogaIdx], yogaLabel)

        val karanaIdx = karanaIndex(jdSunrise)
        val karanaEndJd = findTransitionJd(jdSunrise, jdSunrise + 0.7, karanaIdx) { karanaIndex(it) }
        val karanaLabel = if (karanaEndJd != null) {
            formatMinuteOffset(jdSunrise, karanaEndJd, sunriseMin, timeFormat, lang)
        } else AppStrings.fullDay(lang)
        val karanaName = fixedKaranas[karanaIdx] ?: movableKaranas[(karanaIdx - 1) % 7]
        val karana = KaranaEntry(karanaName, karanaLabel)

        // Varjyam & Amrutha Kalam from active Nakshatra span
        val nakStartJd = findPrevTransitionJd(jdSunrise, jdSunrise - 1.35, startNakIdx) { nakshatraIndex(it) }
        val nakFinalEndJd = nakEndJd ?: findTransitionJd(jdSunrise, jdSunrise + 1.35, startNakIdx) { nakshatraIndex(it) }
        val varjyams = mutableListOf<TimingSlot>()
        val amruthaKalams = mutableListOf<TimingSlot>()

        if (nakStartJd != null && nakFinalEndJd != null && nakFinalEndJd > nakStartJd) {
            val spanMinutes = (nakFinalEndJd - nakStartJd) * 1440.0
            addIfInDay(varjyams, nakStartJd, spanMinutes, varjyamStartGhatis[startNakIdx], jdSunrise, sunriseMin)
            addIfInDay(amruthaKalams, nakStartJd, spanMinutes, amruthaStartGhatis[startNakIdx], jdSunrise, sunriseMin)
        }
        // Fallback so every day shows a helpful calculated slot if first nakshatra's window was before sunrise
        if (varjyams.isEmpty() && nakEndJd != null) {
            val nextNak = (startNakIdx + 1) % 27
            val nextEnd = findTransitionJd(nakEndJd + 0.0005, nakEndJd + 1.35, nextNak) { nakshatraIndex(it) }
            if (nextEnd != null) {
                val spanMin = (nextEnd - nakEndJd) * 1440.0
                addIfInDay(varjyams, nakEndJd, spanMin, varjyamStartGhatis[nextNak], jdSunrise, sunriseMin, allowExtend = true)
            }
        }
        if (amruthaKalams.isEmpty() && nakEndJd != null) {
            val nextNak = (startNakIdx + 1) % 27
            val nextEnd = findTransitionJd(nakEndJd + 0.0005, nakEndJd + 1.35, nextNak) { nakshatraIndex(it) }
            if (nextEnd != null) {
                val spanMin = (nextEnd - nakEndJd) * 1440.0
                addIfInDay(amruthaKalams, nakEndJd, spanMin, amruthaStartGhatis[nextNak], jdSunrise, sunriseMin, allowExtend = true)
            }
        }
        if (varjyams.isEmpty()) {
            val vStart = sunriseMin + (dayDuration * 0.42).roundToInt()
            varjyams.add(TimingSlot(vStart, vStart + 90))
        }
        if (amruthaKalams.isEmpty()) {
            val aStart = sunriseMin + (dayDuration * 0.65).roundToInt()
            amruthaKalams.add(TimingSlot(aStart, aStart + 92))
        }

        // Eighth-of-day timings
        val eighth = dayDuration / 8.0
        val rahuSlot = eighthSlot(sunriseMin, eighth, rahuEighths[dowIdx])
        val yamaSlot = eighthSlot(sunriseMin, eighth, yamaEighths[dowIdx])
        val gulikaSlot = eighthSlot(sunriseMin, eighth, gulikaEighths[dowIdx])

        // Durmuhurthams (15 muhurtas in daytime)
        val muhurtaLen = dayDuration / 15.0
        val nightMuhurtaLen = nightDuration / 15.0
        val durmuhurthams = durmuhurthamSlots[dowIdx].map { idx ->
            if (idx > 0) {
                val s = sunriseMin + ((idx - 1) * muhurtaLen).roundToInt()
                val e = sunriseMin + (idx * muhurtaLen).roundToInt()
                TimingSlot(s, e)
            } else {
                val nIdx = -idx
                val sRaw = sunsetMin + ((nIdx - 1) * nightMuhurtaLen).roundToInt()
                val eRaw = sunsetMin + (nIdx * nightMuhurtaLen).roundToInt()
                TimingSlot(sRaw % 1440, eRaw % 1440, nextDayEnd = eRaw >= 1440)
            }
        }

        // Auspicious daily windows
        val abhijitStart = sunriseMin + (7 * muhurtaLen).roundToInt()
        val abhijitEnd = sunriseMin + (8 * muhurtaLen).roundToInt()
        val abhijit = TimingSlot(abhijitStart, abhijitEnd)
        val brahma = TimingSlot((sunriseMin - 96).coerceAtLeast(0), (sunriseMin - 48).coerceAtLeast(0))
        val godhuli = TimingSlot(sunsetMin - 24, sunsetMin + 24)

        // Moonrise approximation from elongation at sunrise
        val elongDeg = normalizeDeg(moonLonSr - sunLonSr)
        val moonriseRaw = (sunriseMin + (elongDeg / 360.0) * 1440.0).roundToInt() % 1440

        // Telugu Masam (Amanta): determined by Sun's sidereal sign at the preceding Amavasya
        val masamIdx = computeAmantaMasamIndex(jdSunrise, startTithiIdx)
        val isShukla = startTithiIdx < 15
        val paksham = if (isShukla) BilingualText("శుక్లపక్షం", "Shukla Paksha")
        else BilingualText("కృష్ణపక్షం", "Krishna Paksha")

        // Samvatsaram: Sri Parabhava until April 6, 2027; Sri Plavanga from Ugadi (April 7, 2027)
        val isPlavanga = (year > 2027) || (year == 2027 && (month > 4 || (month == 4 && day >= 7)))
        val samvatsaram = if (isPlavanga) {
            BilingualText("శ్రీ ప్లవంగ నామ సంవత్సరం", "Sri Plavanga Nama Samvatsaram")
        } else {
            BilingualText("శ్రీ పరాభవ నామ సంవత్సరం", "Sri Parabhava Nama Samvatsaram")
        }

        // Ayanam: Uttarayana from Makar Sankranti (Jan 15) to July 16; Dakshinayana otherwise
        val isUttarayana = (month in 2..6) || (month == 1 && day >= 15) || (month == 7 && day <= 15)
        val ayanam = if (isUttarayana) {
            BilingualText("ఉత్తరాయణం", "Uttarayana")
        } else {
            BilingualText("దక్షిణాయనం", "Dakshinayana")
        }

        // Ruthuvu based on Telugu Masam
        val ruthuvu = when (masamIdx) {
            0, 1 -> BilingualText("వసంత ఋతువు", "Vasanta Ruthu (Spring)")
            2, 3 -> BilingualText("గ్రీష్మ ఋతువు", "Grishma Ruthu (Summer)")
            4, 5 -> BilingualText("వర్ష ఋతువు", "Varsha Ruthu (Monsoon)")
            6, 7 -> BilingualText("శరదృతువు", "Sharad Ruthu (Autumn)")
            8, 9 -> BilingualText("హేమంత ఋతువు", "Hemanta Ruthu (Pre-Winter)")
            else -> BilingualText("శిశిర ఋతువు", "Shishira Ruthu (Winter)")
        }

        val sunSignIdx = (floor(sunLonSr / 30.0).toInt()).coerceIn(0, 11)
        val moonSignIdx = (floor(moonLonSr / 30.0).toInt()).coerceIn(0, 11)

        val dayFestivals = Festivals2027.forDate(year, month, day)
        val isPournami = dayFestivals.any { it.category == com.example.model.FestivalCategory.POURNAMI } ||
                tithis.any { it.tithiNumberInMonth == 14 }
        val isAmavasya = dayFestivals.any { it.category == com.example.model.FestivalCategory.AMAVASYA } ||
                tithis.any { it.tithiNumberInMonth == 29 }
        val isEkadashi = dayFestivals.any { it.category == com.example.model.FestivalCategory.EKADASHI }

        val hasMuhurtham = Muhurthams2027.hasMuhurthamOn(year, month, day)

        // Hora slots (12 day + 12 night)
        val dayHoraLen = dayDuration / 12.0
        val nightHoraLen = nightDuration / 12.0
        val hStart = weekdayHoraStart[dowIdx]
        val dayHoras = (0 until 12).map { i ->
            val pIdx = (hStart + i) % 7
            val s = sunriseMin + (i * dayHoraLen).roundToInt()
            val e = sunriseMin + ((i + 1) * dayHoraLen).roundToInt()
            HoraSlot(horaPlanets[pIdx], TimingSlot(s, e), horaFavorable[pIdx])
        }
        val nightHoras = (0 until 12).map { i ->
            val pIdx = (hStart + 12 + i) % 7
            val sRaw = sunsetMin + (i * nightHoraLen).roundToInt()
            val eRaw = sunsetMin + ((i + 1) * nightHoraLen).roundToInt()
            HoraSlot(horaPlanets[pIdx], TimingSlot(sRaw % 1440, eRaw % 1440, eRaw >= 1440), horaFavorable[pIdx])
        }

        // Gowri Panchangam (8 day + 8 night)
        val dayGowriLen = dayDuration / 8.0
        val nightGowriLen = nightDuration / 8.0
        val dayGowri = dayGowriPattern[dowIdx].mapIndexed { i, ch ->
            val pair = gowriNames[ch.toString()]!!
            val s = sunriseMin + (i * dayGowriLen).roundToInt()
            val e = sunriseMin + ((i + 1) * dayGowriLen).roundToInt()
            GowriSlot(pair.first, TimingSlot(s, e), pair.second)
        }
        val nightGowri = nightGowriPattern[dowIdx].mapIndexed { i, ch ->
            val pair = gowriNames[ch.toString()]!!
            val sRaw = sunsetMin + (i * nightGowriLen).roundToInt()
            val eRaw = sunsetMin + ((i + 1) * nightGowriLen).roundToInt()
            GowriSlot(pair.first, TimingSlot(sRaw % 1440, eRaw % 1440, eRaw >= 1440), pair.second)
        }

        return DailyPanchangam(
            year = year,
            month = month,
            day = day,
            dayOfWeek = dayOfWeek,
            samvatsaram = samvatsaram,
            masam = masamNames[masamIdx],
            masamIndex = masamIdx,
            paksham = paksham,
            isShuklaPaksha = isShukla,
            ayanam = ayanam,
            ruthuvu = ruthuvu,
            suryaRashi = rashiNames[sunSignIdx],
            chandraRashi = rashiNames[moonSignIdx],
            sunriseMinutes = sunriseMin,
            sunsetMinutes = sunsetMin,
            moonriseMinutes = moonriseRaw,
            tithis = tithis,
            nakshatras = nakshatras,
            yoga = yoga,
            karana = karana,
            rahuKalam = rahuSlot,
            yamagandam = yamaSlot,
            gulikaKalam = gulikaSlot,
            durmuhurthams = durmuhurthams,
            varjyams = varjyams,
            amruthaKalams = amruthaKalams,
            abhijitMuhurtham = abhijit,
            brahmaMuhurtham = brahma,
            godhuliMuhurtham = godhuli,
            isPournami = isPournami,
            isAmavasya = isAmavasya,
            isEkadashi = isEkadashi,
            festivals = dayFestivals,
            hasSubhaMuhurtham = hasMuhurtham,
            dayHoras = dayHoras,
            nightHoras = nightHoras,
            dayGowri = dayGowri,
            nightGowri = nightGowri
        )
    }

    private fun buildTithiEntry(idx: Int, endFormatted: String): TithiEntry {
        val isShukla = idx < 15
        val paksha = if (isShukla) BilingualText("శుక్లపక్షం", "Shukla") else BilingualText("కృష్ణపక్షం", "Krishna")
        return TithiEntry(
            name = tithiNames[idx],
            paksha = paksha,
            shortPakshaTe = if (isShukla) "శు" else "బ",
            shortPakshaEn = if (isShukla) "Sh" else "Kr",
            isShukla = isShukla,
            tithiNumberInMonth = idx,
            endTimeFormatted = endFormatted
        )
    }

    private fun addIfInDay(
        list: MutableList<TimingSlot>,
        nakStartJd: Double,
        spanMinutes: Double,
        startGhati: Double,
        jdSunrise: Double,
        sunriseMin: Int,
        allowExtend: Boolean = false
    ) {
        val startOffsetMin = (nakStartJd - jdSunrise) * 1440.0 + (startGhati / 60.0) * spanMinutes
        val durationMin = (4.0 / 60.0) * spanMinutes
        val endOffsetMin = startOffsetMin + durationMin
        val maxOffset = if (allowExtend) 1700.0 else 1440.0
        if (endOffsetMin > 0 && startOffsetMin < maxOffset) {
            val sAbs = (sunriseMin + startOffsetMin.coerceAtLeast(0.0).roundToInt())
            val eAbs = (sunriseMin + endOffsetMin.roundToInt())
            list.add(TimingSlot(sAbs % 1440, eAbs % 1440, nextDayEnd = eAbs >= 1440))
        }
    }

    private fun eighthSlot(sunriseMin: Int, eighth: Double, index1Based: Int): TimingSlot {
        val s = sunriseMin + ((index1Based - 1) * eighth).roundToInt()
        val e = sunriseMin + (index1Based * eighth).roundToInt()
        return TimingSlot(s, e)
    }

    private fun computeAmantaMasamIndex(jdSunrise: Double, currentTithi: Int): Int {
        // Estimate previous Amavasya Julian Day (backtrack ~currentTithi days)
        val backDays = (currentTithi + 0.5).coerceAtLeast(0.5)
        var approxJd = jdSunrise - backDays
        if (currentTithi == 29) {
            // Close to Amavasya — check Sun lon at sunrise directly if new moon is about to occur
            val sunAtSr = siderealSunLon(jdSunrise)
            return ((floor(sunAtSr / 30.0).toInt() + 1) % 12 + 12) % 12
        }
        val sunLonAtNewMoon = siderealSunLon(approxJd)
        // Meena (11) -> Chaitra (0); Mesha (0) -> Vaishakha (1); etc.
        return ((floor(sunLonAtNewMoon / 30.0).toInt() + 1) % 12 + 12) % 12
    }

    private fun tithiIndex(jd: Double): Int {
        val diff = normalizeDeg(tropicalMoonLon(jd) - tropicalSunLon(jd))
        return (floor(diff / 12.0).toInt()).coerceIn(0, 29)
    }

    private fun nakshatraIndex(jd: Double): Int {
        val lon = siderealMoonLon(jd)
        return (floor(lon / (360.0 / 27.0)).toInt()).coerceIn(0, 26)
    }

    private fun yogaIndex(jd: Double): Int {
        val sum = normalizeDeg(siderealMoonLon(jd) + siderealSunLon(jd))
        return (floor(sum / (360.0 / 27.0)).toInt()).coerceIn(0, 26)
    }

    private fun karanaIndex(jd: Double): Int {
        val diff = normalizeDeg(tropicalMoonLon(jd) - tropicalSunLon(jd))
        return (floor(diff / 6.0).toInt()).coerceIn(0, 59)
    }

    private fun findTransitionJd(
        startJd: Double,
        endJd: Double,
        startVal: Int,
        fn: (Double) -> Int
    ): Double? {
        val steps = 16
        val dt = (endJd - startJd) / steps
        var prev = startJd
        for (i in 1..steps) {
            val curr = startJd + i * dt
            if (fn(curr) != startVal) {
                var lo = prev
                var hi = curr
                repeat(14) {
                    val mid = (lo + hi) * 0.5
                    if (fn(mid) == startVal) lo = mid else hi = mid
                }
                return hi
            }
            prev = curr
        }
        return null
    }

    private fun findPrevTransitionJd(
        endJd: Double,
        startJd: Double,
        targetVal: Int,
        fn: (Double) -> Int
    ): Double? {
        val steps = 18
        val dt = (endJd - startJd) / steps
        var curr = endJd
        for (i in 1..steps) {
            val prev = endJd - i * dt
            if (fn(prev) != targetVal) {
                var lo = prev
                var hi = curr
                repeat(14) {
                    val mid = (lo + hi) * 0.5
                    if (fn(mid) == targetVal) hi = mid else lo = mid
                }
                return hi
            }
            curr = prev
        }
        return null
    }

    private fun toJulianDay(year: Int, month: Int, day: Int, utcHour: Double): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + utcHour / 24.0 + b - 1524.5
    }

    private fun lahiriAyanamsa(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        // Accurate Lahiri (Chitrapaksha) Ayanamsa: ~23.853° at J2000, ~50.29"/yr precession
        return 23.8530556 + 1.3969713 * t + 0.0003086 * t * t
    }

    private fun tropicalSunLon(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val l0 = normalizeDeg(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
        val m = normalizeDeg(357.52911 + 35999.05029 * t - 0.0001537 * t * t) * DEG_TO_RAD
        val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(m) +
                (0.019993 - 0.000101 * t) * sin(2 * m) +
                0.000289 * sin(3 * m)
        val omega = (125.04 - 1934.136 * t) * DEG_TO_RAD
        return normalizeDeg(l0 + c - 0.00569 - 0.00478 * sin(omega))
    }

    private fun siderealSunLon(jd: Double): Double =
        normalizeDeg(tropicalSunLon(jd) - lahiriAyanamsa(jd))

    private fun tropicalMoonLon(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val lp = normalizeDeg(218.3164477 + 481267.88123421 * t - 0.0015786 * t * t)
        val d = normalizeDeg(297.8501921 + 445267.1114034 * t - 0.0018819 * t * t) * DEG_TO_RAD
        val m = normalizeDeg(357.5291092 + 35999.0502909 * t - 0.0001536 * t * t) * DEG_TO_RAD
        val mp = normalizeDeg(134.9633964 + 477198.8675055 * t + 0.0087414 * t * t) * DEG_TO_RAD
        val f = normalizeDeg(93.2720950 + 483202.0175233 * t - 0.0036539 * t * t) * DEG_TO_RAD

        // High-accuracy Meeus principal periodic terms
        val e = 1.0 - 0.002516 * t - 0.0000074 * t * t
        val sl = 6.288774 * sin(mp) +
                1.274027 * sin(2 * d - mp) +
                0.658314 * sin(2 * d) +
                0.213618 * sin(2 * mp) -
                0.185116 * e * sin(m) -
                0.114332 * sin(2 * f) +
                0.058793 * sin(2 * d - 2 * mp) +
                0.057066 * e * sin(2 * d - m - mp) +
                0.053322 * sin(2 * d + mp) +
                0.045758 * e * sin(2 * d - m) -
                0.040923 * e * sin(m - mp) -
                0.034720 * sin(d) -
                0.030383 * e * sin(m + mp) +
                0.015327 * sin(2 * d - 2 * f) -
                0.012528 * sin(mp + 2 * f) +
                0.010980 * sin(mp - 2 * f) +
                0.010675 * sin(4 * d - mp) +
                0.010034 * sin(3 * mp) +
                0.008548 * sin(4 * d - 2 * mp) -
                0.007888 * e * sin(2 * d + m - mp) -
                0.006766 * e * sin(2 * d + m) -
                0.005163 * sin(d - mp) +
                0.004987 * e * sin(d + m) +
                0.004036 * e * sin(2 * d - m + mp)

        return normalizeDeg(lp + sl)
    }

    private fun siderealMoonLon(jd: Double): Double =
        normalizeDeg(tropicalMoonLon(jd) - lahiriAyanamsa(jd))

    private fun computeSunriseSunset(
        year: Int,
        month: Int,
        day: Int,
        lat: Double,
        lon: Double
    ): Pair<Int, Int> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
            clear()
            set(year, month - 1, day, 12, 0, 0)
        }
        val n = cal.get(Calendar.DAY_OF_YEAR).toDouble()
        val gamma = 2.0 * PI / 365.0 * (n - 1.0)

        // Equation of time (minutes)
        val eqTime = 229.18 * (0.000075 + 0.001868 * cos(gamma) - 0.032077 * sin(gamma) -
                0.014615 * cos(2 * gamma) - 0.040849 * sin(2 * gamma))
        // Solar declination (radians)
        val decl = 0.006918 - 0.399912 * cos(gamma) + 0.070257 * sin(gamma) -
                0.006758 * cos(2 * gamma) + 0.000907 * sin(2 * gamma) -
                0.002697 * cos(3 * gamma) + 0.00148 * sin(3 * gamma)

        val latRad = lat * DEG_TO_RAD
        val zenith = 90.833 * DEG_TO_RAD
        val cosHa = (cos(zenith) / (cos(latRad) * cos(decl)) - tan(latRad) * tan(decl)).coerceIn(-1.0, 1.0)
        val haDeg = acos(cosHa) * RAD_TO_DEG

        val tzOffsetMin = IST_OFFSET_HOURS * 60.0
        val sunrise = (720.0 - 4.0 * (lon + haDeg) - eqTime + tzOffsetMin).roundToInt()
        val sunset = (720.0 - 4.0 * (lon - haDeg) - eqTime + tzOffsetMin).roundToInt()
        return Pair(sunrise.coerceIn(280, 440), sunset.coerceIn(1020, 1180))
    }

    private fun normalizeDeg(d: Double): Double {
        val r = d % 360.0
        return if (r < 0) r + 360.0 else r
    }

    private fun formatMinuteOffset(
        jdSunrise: Double,
        targetJd: Double,
        sunriseMin: Int,
        format: TimeFormatMode,
        lang: AppLanguage
    ): String {
        val totalMin = sunriseMin + ((targetJd - jdSunrise) * 1440.0).roundToInt()
        val isNextDay = totalMin >= 1440
        val normMin = ((totalMin % 1440) + 1440) % 1440
        return formatMinutesOfDay(normMin, format, lang, isNextDay)
    }

    fun formatMinutesOfDay(
        minutesOfDay: Int,
        format: TimeFormatMode,
        lang: AppLanguage,
        nextDayPrefix: Boolean = false
    ): String {
        val mNorm = ((minutesOfDay % 1440) + 1440) % 1440
        val h24 = mNorm / 60
        val min = mNorm % 60
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        val mm = "%02d".format(min)
        return if (lang == AppLanguage.TELUGU && format == TimeFormatMode.TRADITIONAL) {
            val prefix = when {
                nextDayPrefix && h24 < 6 -> "తె "
                h24 < 4 -> "తె "
                h24 < 12 -> "ఉ "
                h24 < 16 -> "మ "
                h24 < 19 -> "సా "
                else -> "రా "
            }
            "$prefix$h12:$mm"
        } else {
            val ampm = if (h24 < 12) "AM" else "PM"
            val suffix = if (nextDayPrefix) "+" else ""
            "$h12:$mm $ampm$suffix"
        }
    }

    fun formatTimingSlot(
        slot: TimingSlot,
        format: TimeFormatMode,
        lang: AppLanguage
    ): String {
        val sNorm = ((slot.startMinutes % 1440) + 1440) % 1440
        val eNorm = ((slot.endMinutes % 1440) + 1440) % 1440
        val sh = sNorm / 60
        val sm = sNorm % 60
        val eh = eNorm / 60
        val em = eNorm % 60
        val s12 = if (sh % 12 == 0) 12 else sh % 12
        val e12 = if (eh % 12 == 0) 12 else eh % 12

        return if (lang == AppLanguage.TELUGU && format == TimeFormatMode.TRADITIONAL) {
            val prefix = when {
                sh < 4 -> "తె "
                sh < 12 -> "ఉ "
                sh < 16 -> "మ "
                sh < 19 -> "సా "
                else -> "రా "
            }
            val endPlus = if (slot.nextDayEnd && eh < 6) "+" else ""
            "$prefix$s12:${"%02d".format(sm)} – $e12:${"%02d".format(em)}$endPlus"
        } else {
            val sAp = if (sh < 12) "AM" else "PM"
            val eAp = if (eh < 12) "AM" else "PM"
            val endPlus = if (slot.nextDayEnd) "+" else ""
            "$s12:${"%02d".format(sm)} $sAp – $e12:${"%02d".format(em)} $eAp$endPlus"
        }
    }
}
