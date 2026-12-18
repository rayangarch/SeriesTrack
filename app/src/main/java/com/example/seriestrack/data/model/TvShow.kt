package com.example.seriestrack.data.model

import com.google.gson.annotations.SerializedName

/**
 * Une série telle qu'elle apparaît dans les listes (`most-popular` et `search`).
 *
 * Gson ignore la nullabilité Kotlin : un champ absent ou `null` dans le JSON
 * donne `null` même sur un type non nullable. Tous les champs pouvant manquer
 * sont donc déclarés nullables (voir les notes de l'étape 0 dans le README).
 */
data class TvShow(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String?,
    @SerializedName("permalink") val permalink: String?,
    @SerializedName("start_date") val startDate: String?,
    @SerializedName("end_date") val endDate: String?,
    @SerializedName("country") val country: String?,
    @SerializedName("network") val network: String?,
    @SerializedName("status") val status: String?,
    @SerializedName("image_thumbnail_path") val imageThumbnailPath: String?,
)
