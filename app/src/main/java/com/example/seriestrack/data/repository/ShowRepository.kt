package com.example.seriestrack.data.repository

import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.data.model.ShowListResponse
import com.example.seriestrack.data.remote.EpisodateApi
import com.example.seriestrack.data.remote.RetrofitInstance
import kotlin.coroutines.cancellation.CancellationException

/**
 * Seule classe qui appelle l'API. Chaque méthode renvoie un [Result] :
 * les ViewModels n'ont jamais à attraper d'exception réseau eux-mêmes.
 *
 * L'API est injectée par le constructeur, ce qui permet de la remplacer par
 * une fausse implémentation dans les tests unitaires.
 */
class ShowRepository(private val api: EpisodateApi) {

    suspend fun getPopular(page: Int): Result<ShowListResponse> =
        safeApiCall { api.getPopular(page) }

    suspend fun search(query: String, page: Int): Result<ShowListResponse> =
        safeApiCall { api.search(query, page) }

    suspend fun getDetails(permalink: String): Result<ShowDetails> =
        safeApiCall { api.getDetails(permalink).tvShow ?: throw ShowNotFoundException(permalink) }

    /**
     * Comme `runCatching`, mais laisse passer la [CancellationException] :
     * une requête annulée (nouvelle recherche, écran quitté) ne doit pas
     * être affichée comme une erreur.
     */
    private suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    companion object {
        /** Instance partagée par les ViewModels (injection de dépendances manuelle). */
        val instance: ShowRepository by lazy { ShowRepository(RetrofitInstance.api) }
    }
}

/** Levée quand `show-details` ne connaît pas le permalink demandé. */
class ShowNotFoundException(permalink: String) : Exception("Série introuvable : $permalink")
