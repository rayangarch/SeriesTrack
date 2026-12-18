package com.example.seriestrack.data.remote

import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.data.model.ShowDetailsResponse
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonParseException
import java.lang.reflect.Type

/**
 * Lit la réponse `show-details` en tolérant le cas "série introuvable",
 * où l'API renvoie `{"tvShow": []}` au lieu d'un objet.
 */
class ShowDetailsResponseDeserializer : JsonDeserializer<ShowDetailsResponse> {

    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext,
    ): ShowDetailsResponse {
        if (!json.isJsonObject) throw JsonParseException("Réponse show-details inattendue")
        val element = json.asJsonObject.get("tvShow")
        val details: ShowDetails? = if (element != null && element.isJsonObject) {
            context.deserialize(element, ShowDetails::class.java)
        } else {
            null
        }
        return ShowDetailsResponse(tvShow = details)
    }
}
