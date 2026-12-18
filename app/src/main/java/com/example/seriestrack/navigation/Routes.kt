package com.example.seriestrack.navigation

import kotlinx.serialization.Serializable

/** Écran de départ : liste des séries (populaires ou résultats de recherche). */
@Serializable
object ShowList

/** Fiche détaillée d'une série, identifiée par son permalink (ex. "arrow"). */
@Serializable
data class ShowDetail(val permalink: String)
