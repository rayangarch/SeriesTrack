package com.example.seriestrack.ui.util

import org.junit.Assert.assertEquals
import org.junit.Test

class HtmlCleanerTest {

    @Test
    fun `supprime les balises`() {
        assertEquals("Arrow is a TV series", HtmlCleaner.clean("<b>Arrow</b> is a <i>TV series</i>"))
    }

    @Test
    fun `transforme br et fin de paragraphe en sauts de ligne`() {
        assertEquals(
            "Ligne 1\nLigne 2\n\nParagraphe 2",
            HtmlCleaner.clean("<p>Ligne 1<br>Ligne 2</p><p>Paragraphe 2</p>"),
        )
    }

    @Test
    fun `décode les entités HTML`() {
        assertEquals("Tom & Jerry's \"show\"", HtmlCleaner.clean("Tom &amp; Jerry&#39;s &quot;show&quot;"))
        assertEquals("a < b", HtmlCleaner.clean("a &lt; b"))
        assertEquals("&lt;", HtmlCleaner.clean("&amp;lt;"))
    }

    @Test
    fun `gère null et chaîne vide`() {
        assertEquals("", HtmlCleaner.clean(null))
        assertEquals("", HtmlCleaner.clean("   "))
    }
}
