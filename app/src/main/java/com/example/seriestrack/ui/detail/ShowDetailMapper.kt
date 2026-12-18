package com.example.seriestrack.ui.detail

import com.example.seriestrack.data.model.Episode
import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.ui.util.DateFormatter
import com.example.seriestrack.ui.util.HtmlCleaner
import java.text.NumberFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Convertit la réponse brute de l'API en modèle d'affichage.
 * Paramètres [now], [locale] et [timeZone] injectables pour les tests.
 */
fun ShowDetails.toUiModel(
    now: Date = Date(),
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
): ShowDetailUi {
    val rating = rating?.trim()?.toDoubleOrNull()?.takeIf { it > 0.0 }
    val votes = ratingCount?.trim()?.toIntOrNull()?.takeIf { it > 0 }

    val seasons = episodes.orEmpty()
        .sortedWith(compareBy<Episode>({ it.season }, { it.episode }))
        .groupBy { it.season }
        .map { (season, list) ->
            SeasonUi(
                number = season,
                episodes = list.map { episode ->
                    EpisodeUi(
                        season = episode.season,
                        episode = episode.episode,
                        name = episode.name?.trim()?.takeIf { it.isNotEmpty() },
                        airDate = DateFormatter.formatDisplay(episode.airDate, locale, timeZone),
                    )
                },
            )
        }

    return ShowDetailUi(
        name = name?.takeIf { it.isNotBlank() } ?: permalink.orEmpty(),
        network = network?.takeIf { it.isNotBlank() },
        country = country?.takeIf { it.isNotBlank() },
        status = status?.takeIf { it.isNotBlank() },
        startDate = DateFormatter.formatDisplay(startDate, locale, timeZone),
        endDate = DateFormatter.formatDisplay(endDate, locale, timeZone),
        runtimeMinutes = runtime?.trim()?.toIntOrNull()?.takeIf { it > 0 },
        ratingText = rating?.let { String.format(locale, "%.1f", it) },
        ratingCount = votes,
        ratingCountText = votes?.let { NumberFormat.getIntegerInstance(locale).format(it) },
        imageUrl = imagePath?.takeIf { it.isNotBlank() },
        thumbnailUrl = imageThumbnailPath?.takeIf { it.isNotBlank() },
        trailerUrl = youtubeLink.toYoutubeUrl(),
        description = HtmlCleaner.clean(description),
        genres = genres.orEmpty().map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
        pictures = pictures.orEmpty().filter { it.isNotBlank() }.distinct(),
        nextEpisode = countdown?.let { next ->
            NextEpisodeUi(
                season = next.season,
                episode = next.episode,
                name = next.name?.trim()?.takeIf { it.isNotEmpty() },
                airDate = DateFormatter.formatDisplay(next.airDate, locale, timeZone),
                daysUntil = DateFormatter.daysUntil(next.airDate, now, timeZone),
            )
        },
        seasons = seasons,
        episodeCount = episodes.orEmpty().size,
    )
}

/** `youtube_link` contient l'identifiant de la vidéo (ex. "hTv13EjlLNg"), parfois une URL. */
private fun String?.toYoutubeUrl(): String? {
    val value = this?.trim().orEmpty()
    return when {
        value.isEmpty() -> null
        value.startsWith("http://") || value.startsWith("https://") -> value
        else -> "https://www.youtube.com/watch?v=$value"
    }
}
