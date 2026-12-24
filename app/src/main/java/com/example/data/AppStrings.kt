package com.example.data

import com.example.model.AppLanguage

object AppStrings {
    private fun pick(lang: AppLanguage, te: String, en: String) =
        if (lang == AppLanguage.TELUGU) te else en

    fun appTitle(lang: AppLanguage) = pick(lang, "శుభ పంచాంగం", "Telugu 2027")
    fun tabCalendar(lang: AppLanguage) = pick(lang, "క్యాలెండర్", "Calendar")
    fun tabFestivals(lang: AppLanguage) = pick(lang, "పండుగలు", "Festivals")
    fun tabMuhurthams(lang: AppLanguage) = pick(lang, "ముహూర్తాలు", "Muhurthams")
    fun tabMore(lang: AppLanguage) = pick(lang, "రాశిఫలాలు", "Rasi & More")

    fun today(lang: AppLanguage) = pick(lang, "నేడు", "Today")
    fun jumpTo2027(lang: AppLanguage) = pick(lang, "2027", "2027")
    fun settings(lang: AppLanguage) = pick(lang, "సెట్టింగులు", "Settings")
    fun share(lang: AppLanguage) = pick(lang, "షేర్", "Share")
    fun close(lang: AppLanguage) = pick(lang, "మూసివేయి", "Close")
    fun save(lang: AppLanguage) = pick(lang, "సేవ్ చేయి", "Save")
    fun delete(lang: AppLanguage) = pick(lang, "తొలగించు", "Delete")
    fun cancel(lang: AppLanguage) = pick(lang, "రద్దు", "Cancel")
    fun viewDetails(lang: AppLanguage) = pick(lang, "పూర్తి వివరాలు", "Full Details")
    fun openInCalendar(lang: AppLanguage) = pick(lang, "క్యాలెండర్‌లో చూడండి", "View in Calendar")

    // Panchangam section labels
    fun panchangamTitle(lang: AppLanguage) = pick(lang, "దైనందిన పంచాంగం", "Daily Panchangam")
    fun tithi(lang: AppLanguage) = pick(lang, "తిథి", "Tithi")
    fun nakshatram(lang: AppLanguage) = pick(lang, "నక్షత్రం", "Nakshatram")
    fun yogam(lang: AppLanguage) = pick(lang, "యోగం", "Yogam")
    fun karanam(lang: AppLanguage) = pick(lang, "కరణం", "Karanam")
    fun masam(lang: AppLanguage) = pick(lang, "మాసం", "Masam")
    fun paksham(lang: AppLanguage) = pick(lang, "పక్షం", "Paksham")
    fun ayanam(lang: AppLanguage) = pick(lang, "ఆయనం", "Ayanam")
    fun ruthuvu(lang: AppLanguage) = pick(lang, "ఋతువు", "Ruthuvu")
    fun sunrise(lang: AppLanguage) = pick(lang, "సూర్యోదయం", "Sunrise")
    fun sunset(lang: AppLanguage) = pick(lang, "సూర్యాస్తమయం", "Sunset")
    fun moonrise(lang: AppLanguage) = pick(lang, "చంద్రోదయం", "Moonrise")
    fun suryaRashi(lang: AppLanguage) = pick(lang, "సూర్య రాశి", "Sun Sign")
    fun chandraRashi(lang: AppLanguage) = pick(lang, "చంద్ర రాశి", "Moon Sign")

    fun auspiciousSection(lang: AppLanguage) = pick(lang, "శుభ సమయాలు", "Auspicious Timings")
    fun inauspiciousSection(lang: AppLanguage) = pick(lang, "అశుభ సమయాలు", "Caution Timings")
    fun amruthaKalam(lang: AppLanguage) = pick(lang, "అమృతకాలము", "Amrutha Kalam")
    fun abhijit(lang: AppLanguage) = pick(lang, "అభిజిత్ ముహూర్తం", "Abhijit Muhurtham")
    fun brahmaMuhurtham(lang: AppLanguage) = pick(lang, "బ్రహ్మ ముహూర్తం", "Brahma Muhurtham")
    fun godhuli(lang: AppLanguage) = pick(lang, "గోధూళి ముహూర్తం", "Godhuli Muhurtham")
    fun rahuKalam(lang: AppLanguage) = pick(lang, "రాహుకాలం", "Rahu Kalam")
    fun yamagandam(lang: AppLanguage) = pick(lang, "యమగండం", "Yamagandam")
    fun gulikaKalam(lang: AppLanguage) = pick(lang, "గుళిక కాలం", "Gulika Kalam")
    fun durmuhurtham(lang: AppLanguage) = pick(lang, "దుర్ముహూర్తం", "Durmuhurtham")
    fun varjyam(lang: AppLanguage) = pick(lang, "వర్జ్యం", "Varjyam")

    fun horaAndGowri(lang: AppLanguage) = pick(lang, "హోరా & గౌరీ పంచాంగం", "Hora & Gowri Panchangam")
    fun dayHora(lang: AppLanguage) = pick(lang, "పగటి హోరా", "Day Hora")
    fun nightHora(lang: AppLanguage) = pick(lang, "రాత్రి హోరా", "Night Hora")
    fun dayGowri(lang: AppLanguage) = pick(lang, "పగటి గౌరీ", "Day Gowri")
    fun nightGowri(lang: AppLanguage) = pick(lang, "రాత్రి గౌరీ", "Night Gowri")
    fun favorable(lang: AppLanguage) = pick(lang, "శుభం", "Good")
    fun avoid(lang: AppLanguage) = pick(lang, "జాగ్రత్త", "Avoid")

    // Legend
    fun pournami(lang: AppLanguage) = pick(lang, "పౌర్ణమి", "Pournami")
    fun amavasya(lang: AppLanguage) = pick(lang, "అమావాస్య", "Amavasya")
    fun ekadashi(lang: AppLanguage) = pick(lang, "ఏకాదశి", "Ekadashi")
    fun festival(lang: AppLanguage) = pick(lang, "పండుగ", "Festival")
    fun muhurtham(lang: AppLanguage) = pick(lang, "ముహూర్తం", "Muhurtham")
    fun noteIndicator(lang: AppLanguage) = pick(lang, "నోట్", "Note")

    // Notes
    fun personalNotes(lang: AppLanguage) = pick(lang, "నా నోట్స్ & రిమైండర్లు", "My Notes & Reminders")
    fun addNoteForDay(lang: AppLanguage) = pick(lang, "ఈ రోజుకు నోట్ జోడించండి", "Add note for this day")
    fun editNote(lang: AppLanguage) = pick(lang, "నోట్ మార్చండి", "Edit Note")
    fun notePlaceholder(lang: AppLanguage) = pick(
        lang,
        "ఉదా: పూజ, పుట్టినరోజు, ముఖ్యమైన పని...",
        "e.g., Pooja, birthday, family event..."
    )
    fun noteTitlePlaceholder(lang: AppLanguage) = pick(lang, "శీర్షిక", "Title")
    fun noNotesYet(lang: AppLanguage) = pick(
        lang,
        "ఇంకా ఎలాంటి వ్యక్తిగత నోట్స్ లేవు. ఏదైనా తేదీని ఎంచుకుని జోడించండి.",
        "No personal notes saved yet. Pick any date on the calendar to add one."
    )

    // Festivals filters
    fun searchFestivals(lang: AppLanguage) = pick(lang, "పండుగలను వెతకండి...", "Search festivals...")
    fun filterAll(lang: AppLanguage) = pick(lang, "అన్నీ", "All")
    fun filterMajor(lang: AppLanguage) = pick(lang, "ముఖ్య పండుగలు", "Major")
    fun filterHolidays(lang: AppLanguage) = pick(lang, "సెలవులు", "Holidays")
    fun filterEclipses(lang: AppLanguage) = pick(lang, "గ్రహణాలు", "Eclipses")
    fun publicHolidayBadge(lang: AppLanguage) = pick(lang, "ప్రభుత్వ సెలవు", "Public Holiday")
    fun festivalsSubtitle(lang: AppLanguage) = pick(
        lang,
        "2027 తెలుగు పండుగలు, ఏకాదశి, గ్రహణాలు",
        "2027 Telugu Festivals, Ekadashi & Eclipses"
    )

    // Muhurthams
    fun muhurthamMarriage(lang: AppLanguage) = pick(lang, "వివాహం", "Marriage")
    fun muhurthamGriha(lang: AppLanguage) = pick(lang, "గృహప్రవేశం", "Housewarming")
    fun muhurthamNaming(lang: AppLanguage) = pick(lang, "నామకరణం", "Naming")
    fun muhurthamVehicle(lang: AppLanguage) = pick(lang, "వాహనం", "Vehicle")
    fun muhurthamAkshara(lang: AppLanguage) = pick(lang, "అక్షరాభ్యాసం", "Aksharabhyasam")
    fun muhurthamDisclaimer(lang: AppLanguage) = pick(
        lang,
        "సూచన: వివాహం మరియు శుభకార్యాల తుది లగ్న సమయాలను మీ కుటుంబ సిద్ధాంతి గారితో లేదా పురోహితులతో ధృవీకరించుకోండి. 2027 ఆగస్టు–అక్టోబర్ చాతుర్మాసం కారణంగా వివాహ ముహూర్తాలు లేవు.",
        "Note: Please confirm final Lagnam timings with your family priest (Siddhanthi) for Janma Nakshatra compatibility. No marriage muhurthams fall during Aug–Oct 2027 (Chaturmasam)."
    )

    // Rasiphalalu
    fun rasiphalaluTitle(lang: AppLanguage) = pick(lang, "శ్రీ ప్లవంగ 2027 రాశిఫలాలు", "2027 Annual Rasiphalalu")
    fun rasiphalaluSubtitle(lang: AppLanguage) = pick(
        lang,
        "ఆదాయం, వ్యయం, రాజపూజ్యం & అవమానం",
        "Adayam, Vyayam, Rajapujyam & Avamanam"
    )
    fun adayam(lang: AppLanguage) = pick(lang, "ఆదాయం", "Income")
    fun vyayam(lang: AppLanguage) = pick(lang, "వ్యయం", "Expense")
    fun rajapujyam(lang: AppLanguage) = pick(lang, "రాజపూజ్యం", "Honor")
    fun avamanam(lang: AppLanguage) = pick(lang, "అవమానం", "Challenge")
    fun careerLabel(lang: AppLanguage) = pick(lang, "ఉద్యోగం & ఆర్థికం", "Career & Finance")
    fun healthLabel(lang: AppLanguage) = pick(lang, "కుటుంబం & ఆరోగ్యం", "Family & Health")
    fun remedyLabel(lang: AppLanguage) = pick(lang, "పరిహారం", "Remedy")
    fun teluguMonthsOverview(lang: AppLanguage) = pick(lang, "2027 తెలుగు మాసములు", "2027 Telugu Months")
    fun selectCity(lang: AppLanguage) = pick(lang, "నగరం (సూర్యోదయ సమయం)", "City (Sunrise Timings)")

    // Settings
    fun languageLabel(lang: AppLanguage) = pick(lang, "భాష (Language)", "Language")
    fun textSizeLabel(lang: AppLanguage) = pick(lang, "అక్షరాల పరిమాణం", "Text Size")
    fun sizeNormal(lang: AppLanguage) = pick(lang, "సాధారణం", "Normal")
    fun sizeLarge(lang: AppLanguage) = pick(lang, "పెద్దది", "Large")
    fun sizeExtraLarge(lang: AppLanguage) = pick(lang, "అతి పెద్దది", "Extra Large")
    fun appearanceLabel(lang: AppLanguage) = pick(lang, "రూపం / Theme", "Theme")
    fun themeLight(lang: AppLanguage) = pick(lang, "పగలు (లైట్)", "Light")
    fun themeDark(lang: AppLanguage) = pick(lang, "రాత్రి (డార్క్)", "Dark")
    fun themeSystem(lang: AppLanguage) = pick(lang, "సిస్టమ్", "System")
    fun timeFormatLabel(lang: AppLanguage) = pick(lang, "సమయ విధానం", "Time Format")
    fun timeTraditional(lang: AppLanguage) = pick(lang, "ఉ / మ / సా / రా", "Traditional (ఉ/మ)")
    fun timeAmPm(lang: AppLanguage) = pick(lang, "AM / PM", "AM / PM")
    fun aboutCalculation(lang: AppLanguage) = pick(
        lang,
        "దృక్ సిద్ధాంతం (లాహిరి అయనాంశం, IST) ఆధారంగా మీ ఎంచుకున్న నగరానికి సూర్యోదయం, తిథి, నక్షత్రం, రాహుకాలం, దుర్ముహూర్తం లెక్కించబడతాయి. 2027 పండుగలు, ఏకాదశి, గ్రహణ తేదీలు అధికారిక భారతీయ క్యాలెండర్ ప్రకారం పొందుపరచబడ్డాయి.",
        "Sunrise, Tithi, Nakshatram, Rahu Kalam, and Durmuhurtham are computed dynamically using Drik Siddhanta (Lahiri Ayanamsa, IST) for your chosen city. 2027 festival, Ekadashi, and eclipse dates follow standard Indian Panchangam calculations."
    )

    // Pick month dialog
    fun selectMonth(lang: AppLanguage) = pick(lang, "నెల ఎంచుకోండి", "Select Month")
    fun fullDay(lang: AppLanguage) = pick(lang, "పూర్తి రోజు", "Full day")
    fun upto(lang: AppLanguage, t: String) = pick(lang, "$t వరకు", "upto $t")
    fun noFestivalsMatch(lang: AppLanguage) = pick(lang, "సరిపోయే పండుగలు లేవు", "No matching festivals found")

    fun dayHeaders(lang: AppLanguage): List<String> = if (lang == AppLanguage.TELUGU) {
        listOf("ఆది", "సోమ", "మంగళ", "బుధ", "గురు", "శుక్ర", "శని")
    } else {
        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    }

    fun weekdayName(lang: AppLanguage, dayOfWeekSun1: Int): String {
        val te = listOf("ఆదివారము", "సోమవారము", "మంగళవారము", "బుధవారము", "గురువారము", "శుక్రవారము", "శనివారము")
        val en = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
        val idx = (dayOfWeekSun1 - 1).coerceIn(0, 6)
        return if (lang == AppLanguage.TELUGU) te[idx] else en[idx]
    }

    fun gregorianMonthName(lang: AppLanguage, month1to12: Int): String {
        val te = listOf(
            "జనవరి", "ఫిబ్రవరి", "మార్చి", "ఏప్రిల్", "మే", "జూన్",
            "జూలై", "ఆగస్టు", "సెప్టెంబర్", "అక్టోబర్", "నవంబర్", "డిసెంబర్"
        )
        val en = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
        val idx = (month1to12 - 1).coerceIn(0, 11)
        return if (lang == AppLanguage.TELUGU) te[idx] else en[idx]
    }

    fun gregorianMonthShort(lang: AppLanguage, month1to12: Int): String {
        val te = listOf(
            "జన", "ఫిబ్ర", "మార్చి", "ఏప్రి", "మే", "జూన్",
            "జూలై", "ఆగ", "సెప్టెం", "అక్టో", "నవం", "డిసెం"
        )
        val en = listOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
        val idx = (month1to12 - 1).coerceIn(0, 11)
        return if (lang == AppLanguage.TELUGU) te[idx] else en[idx]
    }

    fun nightBadge(lang: AppLanguage) = pick(lang, "రాత్రి", "Night")
    fun disclaimerTitle(lang: AppLanguage) = pick(lang, "సూచన", "Note")
    fun nextUpcoming(lang: AppLanguage) = pick(lang, "తదుపరి", "Next")

    // Scalable Location & GPS
    fun useCurrentLocation(lang: AppLanguage) = pick(
        lang,
        "నా ప్రస్తుత స్థానం (GPS)",
        "Use Current Location (GPS)"
    )
    fun gpsPermissionHint(lang: AppLanguage) = pick(
        lang,
        "మీ ఊరి ఖచ్చితమైన సూర్యోదయ సమయం కోసం",
        "For exact local sunrise & panchangam timings"
    )
    fun locatingGps(lang: AppLanguage) = pick(lang, "మీ స్థానం కనుగొంటోంది...", "Detecting your location...")
    fun searchCityPlaceholder(lang: AppLanguage) = pick(
        lang,
        "పట్టణం లేదా గ్రామం వెతకండి...",
        "Search any town or village..."
    )
    fun searchAnywhereAction(lang: AppLanguage, query: String) = pick(
        lang,
        "\"$query\" ను ఆన్‌లైన్‌లో వెతకండి",
        "Search \"$query\" across India"
    )
    fun searchingPlaces(lang: AppLanguage) = pick(lang, "వెతుకుతోంది...", "Searching places...")
    fun popularCities(lang: AppLanguage, count: Int) = pick(lang, "ఆఫ్‌లైన్ పట్టణాలు ($count)", "Saved Towns & Villages ($count)")
    fun searchResultsLabel(lang: AppLanguage) = pick(lang, "శోధన ఫలితాలు", "Search Results")
    fun noSearchResults(lang: AppLanguage) = pick(
        lang,
        "ఆఫ్‌లైన్ జాబితాలో లేదు — పైన \"ఆన్‌లైన్‌లో వెతకండి\" నొక్కండి.",
        "Not in the saved list — tap \"Search across India\" above."
    )
    fun gpsActiveBadge(lang: AppLanguage) = pick(lang, "GPS స్థానం", "GPS Location")
    fun customLocationBadge(lang: AppLanguage) = pick(lang, "ఎంచుకున్న స్థానం", "Custom Location")
    fun permissionDeniedTe() = "లొకేషన్ అనుమతి నిరాకరించబడింది. దయచేసి క్రింద మీ పట్టణం లేదా గ్రామాన్ని వెతికి ఎంచుకోండి."
    fun permissionDeniedEn() = "Location permission was denied. You can search and select any town or village below."
    fun gpsDisabledTe() = "ఫోన్‌లో GPS / లొకేషన్ ఆఫ్‌లో ఉంది. దయచేసి ఆన్ చేసి మళ్ళీ ప్రయత్నించండి."
    fun gpsDisabledEn() = "Location services (GPS) are turned off. Please enable Location and try again."
    fun fixFailedTe() = "ప్రస్తుత GPS స్థానం అందలేదు (ఇండోర్ లేదా ఎమ్యులేటర్‌లో ఇది సాధారణం). దయచేసి మీ గ్రామం పేరును వెతికి ఎంచుకోండి."
    fun fixFailedEn() = "Could not get a GPS fix right now (common indoors or on an emulator). Search for your village below instead."
    fun geocodeEmptyTe() = "ఈ పేరుతో ఫలితాలు రాలేదు. స్పెల్లింగ్ తనిఖీ చేసి లేదా దగ్గరలోని పట్టణం పేరుతో ప్రయత్నించండి."
    fun geocodeEmptyEn() = "No places found. Check spelling or try searching a nearby town name."
}
