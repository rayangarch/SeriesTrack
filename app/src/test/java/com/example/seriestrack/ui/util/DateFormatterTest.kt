package com.example.seriestrack.ui.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale
import java.util.TimeZone

class DateFormatterTest {

    private val gmt = TimeZone.getTimeZone("GMT")
    private val paris = TimeZone.getTimeZone("Europe/Paris")

    @Test
    fun `formate une date complète`() {
        assertEquals("10 Oct 2012", DateFormatter.formatDisplay("2012-10-10", Locale.US, gmt))
    }

    @Test
    fun `formate un mois ou une année seule`() {
        assertEquals("Oct 2012", DateFormatter.formatDisplay("2012-10", Locale.US, gmt))
        assertEquals("2015", DateFormatter.formatDisplay("2015", Locale.US, gmt))
    }

    @Test
    fun `convertit une date GMT avec heure dans le fuseau local`() {
        // 23h30 GMT = 0h30 le lendemain à Paris (hiver, GMT+1)
        assertEquals("11 Jan 2024", DateFormatter.formatDisplay("2024-01-10 23:30:00", Locale.US, paris))
    }

    @Test
    fun `renvoie la valeur brute si illisible et null si vide`() {
        assertEquals("bientôt", DateFormatter.formatDisplay("bientôt", Locale.US, gmt))
        assertNull(DateFormatter.formatDisplay(null, Locale.US, gmt))
        assertNull(DateFormatter.formatDisplay("  ", Locale.US, gmt))
    }

    @Test
    fun `calcule le nombre de jours avant diffusion`() {
        val now = DateFormatter.parse("2024-01-10 12:00:00")!!.date
        assertEquals(0L, DateFormatter.daysUntil("2024-01-10 20:00:00", now, gmt))
        assertEquals(1L, DateFormatter.daysUntil("2024-01-11 00:00:00", now, gmt))
        assertEquals(5L, DateFormatter.daysUntil("2024-01-15", now, gmt))
    }
}
