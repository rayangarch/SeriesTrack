package com.example.seriestrack.ui.detail

import androidx.annotation.StringRes

/** État de l'écran fiche détaillée. */
sealed interface ShowDetailUiState {
    data object Loading : ShowDetailUiState
    data class Success(val show: ShowDetailUi) : ShowDetailUiState
    data class Error(@StringRes val messageRes: Int) : ShowDetailUiState
}

/**
 * Fiche prête à afficher : HTML nettoyé, dates mises en forme,
 * épisodes regroupés par saison. Le composable n'a plus aucun calcul à faire.
 */
data class ShowDetailUi(
    val name: String,
    val network: String?,
    val country: String?,
    val status: String?,
    val startDate: String?,
    val endDate: String?,
    val runtimeMinutes: Int?,
    val ratingText: String?,
    val ratingCount: Int?,
    val ratingCountText: String?,
    val imageUrl: String?,
    val thumbnailUrl: String?,
    val trailerUrl: String?,
    val description: String,
    val genres: List<String>,
    val pictures: List<String>,
    val nextEpisode: NextEpisodeUi?,
    val seasons: List<SeasonUi>,
    val episodeCount: Int,
)

data class NextEpisodeUi(
    val season: Int,
    val episode: Int,
    val name: String?,
    val airDate: String?,
    val daysUntil: Long?,
)

data class SeasonUi(
    val number: Int,
    val episodes: List<EpisodeUi>,
)

data class EpisodeUi(
    val season: Int,
    val episode: Int,
    val name: String?,
    val airDate: String?,
)
