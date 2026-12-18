package com.example.seriestrack.data.model

/**
 * Enveloppe de la réponse `show-details`.
 *
 * Quand le permalink est inconnu, l'API renvoie `"tvShow": []` (un tableau vide)
 * au lieu d'un objet. Le désérialiseur [com.example.seriestrack.data.remote.ShowDetailsResponseDeserializer]
 * transforme ce cas en `tvShow = null`.
 */
data class ShowDetailsResponse(
    val tvShow: ShowDetails?,
)
