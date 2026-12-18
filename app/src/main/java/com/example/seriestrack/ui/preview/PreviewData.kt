package com.example.seriestrack.ui.preview

import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.ui.detail.EpisodeUi
import com.example.seriestrack.ui.detail.NextEpisodeUi
import com.example.seriestrack.ui.detail.SeasonUi
import com.example.seriestrack.ui.detail.ShowDetailUi

/** Données fictives utilisées uniquement par les @Preview (aucun appel réseau). */
object PreviewData {

    val tvShows: List<TvShow> = listOf(
        TvShow(1, "Arrow", "arrow", "2012-10-10", "2020-01-28", "US", "The CW", "Ended", null),
        TvShow(2, "The Flash", "the-flash", "2014-10-07", null, "US", "The CW", "Running", null),
        TvShow(3, "Doctor Who", "doctor-who", "2005-03-26", null, "UK", "BBC One", "Running", null),
        TvShow(4, "Attack on Titan", "attack-on-titan", "2013-04-06", "2023-11-04", "JP", "NHK", "Ended", null),
        TvShow(5, "Sherlock", "sherlock", "2010-07-25", null, "UK", "BBC One", "To Be Determined", null),
        TvShow(6, "Firefly", "firefly", "2002-09-20", "2002-12-20", "US", "FOX", "Canceled/Ended", null),
    )

    val tvShow: TvShow = tvShows.first()

    val showDetail = ShowDetailUi(
        name = "Arrow",
        network = "The CW",
        country = "US",
        status = "Ended",
        startDate = "10 oct. 2012",
        endDate = "28 janv. 2020",
        runtimeMinutes = 60,
        ratingText = "9,2",
        ratingCount = 1236,
        ratingCountText = "1 236",
        imageUrl = null,
        thumbnailUrl = null,
        trailerUrl = "https://www.youtube.com/watch?v=hTv13EjlLNg",
        description = "Après un naufrage qui l’a laissé cinq ans sur une île déserte, le milliardaire " +
            "Oliver Queen revient à Starling City avec une mission : sauver sa ville du crime, " +
            "un nom après l’autre, sous l’identité d’un justicier armé d’un arc.",
        genres = listOf("Drama", "Action", "Crime", "Adventure"),
        pictures = listOf("preview-1", "preview-2", "preview-3"),
        nextEpisode = NextEpisodeUi(
            season = 9,
            episode = 1,
            name = "Le retour",
            airDate = "12 janv. 2027",
            daysUntil = 3,
        ),
        seasons = listOf(
            SeasonUi(
                number = 1,
                episodes = listOf(
                    EpisodeUi(1, 1, "Pilot", "11 oct. 2012"),
                    EpisodeUi(1, 2, "Honor Thy Father", "18 oct. 2012"),
                    EpisodeUi(1, 3, "Lone Gunmen", "25 oct. 2012"),
                ),
            ),
            SeasonUi(
                number = 2,
                episodes = listOf(
                    EpisodeUi(2, 1, "City of Heroes", "10 oct. 2013"),
                    EpisodeUi(2, 2, null, "17 oct. 2013"),
                ),
            ),
        ),
        episodeCount = 5,
    )
}
