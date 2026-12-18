package com.example.seriestrack.data.model

import com.google.gson.annotations.SerializedName

/**
 * Fiche complète d'une série (`show-details`).
 *
 * - `description` contient du HTML : il est nettoyé avant affichage.
 * - `runtime`, `rating` et `rating_count` sont lus en String : selon les séries,
 *   l'API les envoie en nombre ou en chaîne (`"9.2236"`), et Gson sait lire un
 *   nombre JSON dans un champ String, pas l'inverse quand la chaîne est vide.
 * - `countdown` vaut `null` quand aucun épisode n'est annoncé.
 * - Les dates des épisodes sont en GMT (`"2012-10-11 00:00:00"`).
 */
data class ShowDetails(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String?,
    @SerializedName("permalink") val permalink: String?,
    @SerializedName("url") val url: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("description_source") val descriptionSource: String?,
    @SerializedName("start_date") val startDate: String?,
    @SerializedName("end_date") val endDate: String?,
    @SerializedName("country") val country: String?,
    @SerializedName("status") val status: String?,
    @SerializedName("runtime") val runtime: String?,
    @SerializedName("network") val network: String?,
    @SerializedName("youtube_link") val youtubeLink: String?,
    @SerializedName("image_path") val imagePath: String?,
    @SerializedName("image_thumbnail_path") val imageThumbnailPath: String?,
    @SerializedName("rating") val rating: String?,
    @SerializedName("rating_count") val ratingCount: String?,
    @SerializedName("countdown") val countdown: Countdown?,
    @SerializedName("genres") val genres: List<String>?,
    @SerializedName("pictures") val pictures: List<String>?,
    @SerializedName("episodes") val episodes: List<Episode>?,
)

/** Un épisode de la série. `air_date` est exprimée en GMT. */
data class Episode(
    @SerializedName("season") val season: Int,
    @SerializedName("episode") val episode: Int,
    @SerializedName("name") val name: String?,
    @SerializedName("air_date") val airDate: String?,
)

/** Prochain épisode annoncé (même structure qu'un épisode). */
data class Countdown(
    @SerializedName("season") val season: Int,
    @SerializedName("episode") val episode: Int,
    @SerializedName("name") val name: String?,
    @SerializedName("air_date") val airDate: String?,
)
