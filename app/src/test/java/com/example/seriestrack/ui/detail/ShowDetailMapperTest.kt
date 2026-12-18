package com.example.seriestrack.ui.detail

import com.example.seriestrack.data.model.Countdown
import com.example.seriestrack.data.model.Episode
import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.ui.util.DateFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale
import java.util.TimeZone

class ShowDetailMapperTest {

    private val gmt = TimeZone.getTimeZone("GMT")

    private fun details(
        episodes: List<Episode> = emptyList(),
        countdown: Countdown? = null,
        rating: String? = "9.2236",
        youtube: String? = "hTv13EjlLNg",
    ) = ShowDetails(
        id = 1, name = "Arrow", permalink = "arrow", url = null,
        description = "<p>Oliver &amp; Felicity</p>", descriptionSource = null,
        startDate = "2012-10-10", endDate = null, country = "US", status = "Ended",
        runtime = "60", network = "The CW", youtubeLink = youtube,
        imagePath = null, imageThumbnailPath = null,
        rating = rating, ratingCount = "1236", countdown = countdown,
        genres = listOf("Drama", " ", "Drama", "Action"),
        pictures = listOf("a.jpg", "", "a.jpg"),
        episodes = episodes,
    )

    @Test
    fun `regroupe les épisodes par saison dans l'ordre`() {
        val ui = details(
            episodes = listOf(
                Episode(2, 1, "S2E1", null),
                Episode(1, 2, "S1E2", null),
                Episode(1, 1, "S1E1", null),
            ),
        ).toUiModel(locale = Locale.US, timeZone = gmt)

        assertEquals(listOf(1, 2), ui.seasons.map { it.number })
        assertEquals(listOf("S1E1", "S1E2"), ui.seasons.first().episodes.map { it.name })
        assertEquals(3, ui.episodeCount)
    }

    @Test
    fun `nettoie et normalise les champs`() {
        val ui = details().toUiModel(locale = Locale.US, timeZone = gmt)

        assertEquals("Oliver & Felicity", ui.description)
        assertEquals("9.2", ui.ratingText)
        assertEquals(60, ui.runtimeMinutes)
        assertEquals(listOf("Drama", "Action"), ui.genres)
        assertEquals(listOf("a.jpg"), ui.pictures)
        assertEquals("https://www.youtube.com/watch?v=hTv13EjlLNg", ui.trailerUrl)
        assertNull(ui.endDate)
    }

    @Test
    fun `calcule le prochain épisode`() {
        val now = DateFormatter.parse("2024-01-10 12:00:00")!!.date
        val ui = details(countdown = Countdown(3, 5, "Finale", "2024-01-13 01:00:00"))
            .toUiModel(now = now, locale = Locale.US, timeZone = gmt)

        assertEquals(3L, ui.nextEpisode?.daysUntil)
        assertEquals("13 Jan 2024", ui.nextEpisode?.airDate)
    }

    @Test
    fun `pas de note ni de bande-annonce si absentes`() {
        val ui = details(rating = "0", youtube = null).toUiModel(locale = Locale.US, timeZone = gmt)
        assertNull(ui.ratingText)
        assertNull(ui.trailerUrl)
    }
}
