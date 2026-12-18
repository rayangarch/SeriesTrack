package com.example.seriestrack.ui.list

import androidx.annotation.StringRes
import com.example.seriestrack.data.model.TvShow

/** État de l'écran liste. */
sealed interface ShowListUiState {

    /** Premier chargement (aucune série encore affichée). */
    data object Loading : ShowListUiState

    /**
     * Au moins une page a été chargée.
     *
     * @param shows liste cumulée de toutes les pages chargées, sans doublon
     * @param query recherche affichée ("" = séries populaires)
     * @param totalResults total annoncé par l'API (`total`)
     * @param isLoadingMore page suivante en cours de chargement (indicateur en bas de liste)
     * @param loadMoreFailed la page suivante a échoué (bouton « Réessayer » en bas de liste)
     * @param endReached la dernière page (`pages`) a été chargée
     */
    data class Success(
        val shows: List<TvShow>,
        val query: String,
        val totalResults: Int?,
        val isLoadingMore: Boolean = false,
        val loadMoreFailed: Boolean = false,
        val endReached: Boolean = false,
    ) : ShowListUiState {
        val isSearch: Boolean get() = query.isNotEmpty()
    }

    /** Échec du premier chargement : message + bouton « Réessayer ». */
    data class Error(@StringRes val messageRes: Int) : ShowListUiState
}
