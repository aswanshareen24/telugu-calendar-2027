package com.example

import com.example.data.Festivals2027
import com.example.data.PanchangamCalculator
import com.example.data.TeluguCities
import com.example.model.AppLanguage
import com.example.model.TimeFormatMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun ugadi2027_hyderabad_accuracy() {
        val hyderabad = TeluguCities.byId("hyderabad")
        val ugadi = PanchangamCalculator.calculateDay(
            year = 2027,
            month = 4,
            day = 7,
            city = hyderabad,
            timeFormat = TimeFormatMode.AM_PM,
            lang = AppLanguage.ENGLISH
        )
        // Sunrise in Hyderabad on April 7, 2027 is ~06:07 AM (367 min) ± 5 min
        assertTrue("Sunrise expected ~6:07 AM, got ${ugadi.sunriseMinutes}", ugadi.sunriseMinutes in 360..375)
        // Sunset in Hyderabad on April 7, 2027 is ~06:29 PM (1109 min) ± 5 min
        assertTrue("Sunset expected ~6:29 PM, got ${ugadi.sunsetMinutes}", ugadi.sunsetMinutes in 1102..1116)
        // Samvatsaram transitions to Sri Plavanga on Ugadi (April 7, 2027)
        assertTrue(ugadi.samvatsaram.en.contains("Plavanga"))
        assertTrue(ugadi.isShuklaPaksha)
        assertEquals(0, ugadi.masamIndex) // Chaitra
        assertTrue(ugadi.festivals.any { it.id == "apr_7_ugadi" })
    }

    @Test
    fun dayBeforeUgadi_isParabhava() {
        val dayBefore = PanchangamCalculator.calculateDay(2027, 4, 6)
        assertTrue(dayBefore.samvatsaram.en.contains("Parabhava"))
        assertTrue(dayBefore.isAmavasya)
    }

    @Test
    fun makarSankranti2027_uttarayanaAndSunSign() {
        val sankranti = PanchangamCalculator.calculateDay(2027, 1, 15)
        assertTrue(sankranti.ayanam.en.contains("Uttarayana"))
        assertTrue(sankranti.festivals.any { it.id == "jan_15_sankranti" })
        // In winter Hyderabad sunrise is ~6:49 AM (409 min), so Friday's 4th eighth starts ~11:01 AM (661 min)
        assertTrue("Rahu Kalam Friday start=${sankranti.rahuKalam.startMinutes}", sankranti.rahuKalam.startMinutes in 650..675)
    }

    @Test
    fun festivalDatabase_hasComplete2027MajorDates() {
        val ids = Festivals2027.all.map { it.id }.toSet()
        assertTrue(ids.contains("jan_15_sankranti"))
        assertTrue(ids.contains("mar_6_shivaratri"))
        assertTrue(ids.contains("apr_7_ugadi"))
        assertTrue(ids.contains("apr_15_ramanavami"))
        assertTrue(ids.contains("sep_4_vinayaka"))
        assertTrue(ids.contains("oct_9_dasara"))
        assertTrue(ids.contains("oct_29_deepavali"))
        assertTrue(ids.contains("dec_9_vaikuntha"))
        assertFalse(Festivals2027.all.isEmpty())
    }
}
