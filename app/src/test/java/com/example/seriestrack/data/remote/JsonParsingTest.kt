package com.example.seriestrack.data.remote

import com.example.seriestrack.data.model.ShowDetailsResponse
import com.example.seriestrack.data.model.ShowListResponse
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Vérifie que les modèles acceptent les particularités du JSON relevées à l'étape 0. */
class JsonParsingTest {

    private val gson: Gson = GsonBuilder()
        .registerTypeAdapter(ShowDetailsResponse::class.java, ShowDetailsResponseDeserializer())
        .create()

    @Test
    fun `lit une page de liste avec total en chaîne et end_date null`() {
        val json = """
            {"total":"6460","page":1,"pages":323,"tv_shows":[
              {"id":29560,"name":"Arrow","permalink":"arrow","start_date":"2012-10-10","end_date":null,
               "country":"US","network":"The CW","status":"Ended",
               "image_thumbnail_path":"https://static.episodate.com/images/tv-show/thumbnail/29560.jpg"}
            ]}
        """.trimIndent()

        val response = gson.fromJson(json, ShowListResponse::class.java)

        assertEquals("6460", response.total)
        assertEquals(323, response.pages)
        assertEquals("arrow", response.tvShows!!.first().permalink)
        assertNull(response.tvShows!!.first().endDate)
    }

    @Test
    fun `lit une fiche avec runtime numérique et note en chaîne`() {
        val json = """
            {"tvShow":{"id":29560,"name":"Arrow","permalink":"arrow","description":"<b>Arrow</b>",
              "runtime":60,"rating":"9.2236","rating_count":"1236","countdown":null,
              "genres":["Drama","Action"],"pictures":["https://example.com/1.jpg"],
              "episodes":[{"season":1,"episode":1,"name":"Pilot","air_date":"2012-10-11 00:00:00"}]}}
        """.trimIndent()

        val details = gson.fromJson(json, ShowDetailsResponse::class.java).tvShow!!

        assertEquals("60", details.runtime)
        assertEquals("9.2236", details.rating)
        assertNull(details.countdown)
        assertEquals("Pilot", details.episodes!!.first().name)
    }

    @Test
    fun `tvShow tableau vide signifie série introuvable`() {
        val response = gson.fromJson("""{"tvShow":[]}""", ShowDetailsResponse::class.java)
        assertNull(response.tvShow)
    }
}
