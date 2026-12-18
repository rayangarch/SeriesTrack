package com.example.seriestrack.data.model

import com.google.gson.annotations.SerializedName

/**
 * Réponse paginée de `most-popular` et de `search`.
 *
 * `total` arrive sous forme de chaîne dans le JSON (ex. `"6460"`) alors que
 * `page` et `pages` sont des nombres : on garde `total` en String et on le
 * convertit au besoin avec `toIntOrNull()`.
 */
data class ShowListResponse(
    @SerializedName("total") val total: String?,
    @SerializedName("page") val page: Int,
    @SerializedName("pages") val pages: Int,
    @SerializedName("tv_shows") val tvShows: List<TvShow>?,
)
