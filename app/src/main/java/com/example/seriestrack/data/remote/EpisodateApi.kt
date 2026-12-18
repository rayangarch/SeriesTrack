package com.example.seriestrack.data.remote

import com.example.seriestrack.data.model.ShowDetailsResponse
import com.example.seriestrack.data.model.ShowListResponse
import retrofit2.http.GET
import retrofit2.http.Query

/** Les trois endpoints en lecture de l'API EpisoDate (https://www.episodate.com/api/). */
interface EpisodateApi {

    @GET("most-popular")
    suspend fun getPopular(@Query("page") page: Int): ShowListResponse

    @GET("search")
    suspend fun search(
        @Query("q") query: String,
        @Query("page") page: Int,
    ): ShowListResponse

    @GET("show-details")
    suspend fun getDetails(@Query("q") permalink: String): ShowDetailsResponse
}
