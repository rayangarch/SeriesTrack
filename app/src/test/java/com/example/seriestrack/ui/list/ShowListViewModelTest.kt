package com.example.seriestrack.ui.list

import com.example.seriestrack.R
import com.example.seriestrack.data.model.ShowDetailsResponse
import com.example.seriestrack.data.model.ShowListResponse
import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.data.remote.EpisodateApi
import com.example.seriestrack.data.repository.ShowRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

/**
 * Tests de la pagination et de la recherche du [ShowListViewModel],
 * avec une fausse API (aucun appel réseau).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ShowListViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /** 3 pages de 20 séries ; la page 2 répète la dernière série de la page 1 (chevauchement). */
    private class FakeApi : EpisodateApi {
        val popularCalls = mutableListOf<Int>()
        val searchCalls = mutableListOf<Pair<String, Int>>()
        var failNextCall = false

        override suspend fun getPopular(page: Int): ShowListResponse {
            popularCalls += page
            delay(100)
            if (failNextCall) {
                failNextCall = false
                throw IOException("hors ligne")
            }
            return page(page, "popular")
        }

        override suspend fun search(query: String, page: Int): ShowListResponse {
            searchCalls += query to page
            delay(100)
            if (query == "zzz") return ShowListResponse(total = "0", page = 1, pages = 0, tvShows = emptyList())
            return page(page, query)
        }

        override suspend fun getDetails(permalink: String): ShowDetailsResponse =
            throw UnsupportedOperationException()

        private fun page(page: Int, prefix: String): ShowListResponse {
            val start = (page - 1) * PER_PAGE - if (page == 2) 1 else 0
            val shows = (start until start + PER_PAGE).map { id ->
                TvShow(id, "$prefix $id", "$prefix-$id", null, null, "US", "Network", "Running", null)
            }
            return ShowListResponse(total = "${PAGES * PER_PAGE}", page = page, pages = PAGES, tvShows = shows)
        }

        companion object {
            const val PAGES = 3
            const val PER_PAGE = 20
        }
    }

    private fun successState(viewModel: ShowListViewModel): ShowListUiState.Success {
        val state = viewModel.uiState.value
        assertTrue("État attendu : Success, obtenu : $state", state is ShowListUiState.Success)
        return state as ShowListUiState.Success
    }

    @Test
    fun `le premier chargement affiche la page 1 des séries populaires`() = runTest(dispatcher) {
        val api = FakeApi()
        val viewModel = ShowListViewModel(ShowRepository(api))
        advanceUntilIdle()

        val state = successState(viewModel)
        assertEquals(listOf(1), api.popularCalls)
        assertEquals(20, state.shows.size)
        assertEquals("", state.query)
        assertEquals(60, state.totalResults)
    }

    @Test
    fun `la pagination s'arrête à la dernière page et ne crée aucun doublon`() = runTest(dispatcher) {
        val api = FakeApi()
        val viewModel = ShowListViewModel(ShowRepository(api))
        advanceUntilIdle()

        repeat(5) {
            viewModel.loadNextPage()
            advanceUntilIdle()
        }

        val state = successState(viewModel)
        assertEquals(listOf(1, 2, 3), api.popularCalls)
        assertTrue(state.endReached)
        assertEquals(state.shows.size, state.shows.map { it.id }.toSet().size)
        assertEquals(59, state.shows.size)
    }

    @Test
    fun `aucun appel en double pendant un chargement`() = runTest(dispatcher) {
        val api = FakeApi()
        val viewModel = ShowListViewModel(ShowRepository(api))
        advanceUntilIdle()

        viewModel.loadNextPage()
        viewModel.loadNextPage()
        viewModel.loadNextPage()
        advanceUntilIdle()

        assertEquals(listOf(1, 2), api.popularCalls)
    }

    @Test
    fun `une recherche repart de la page 1 et effacer ramène aux populaires`() = runTest(dispatcher) {
        val api = FakeApi()
        val viewModel = ShowListViewModel(ShowRepository(api))
        advanceUntilIdle()
        viewModel.loadNextPage()
        advanceUntilIdle()

        viewModel.onQueryChange("arrow")
        advanceUntilIdle()

        assertEquals(listOf("arrow" to 1), api.searchCalls)
        assertEquals("arrow", successState(viewModel).query)
        assertEquals(20, successState(viewModel).shows.size)

        viewModel.onClearQuery()
        advanceUntilIdle()

        assertEquals("", viewModel.query)
        assertEquals("", successState(viewModel).query)
        assertEquals(listOf(1, 2, 1), api.popularCalls)
    }

    @Test
    fun `la recherche en direct ignore une seule lettre`() = runTest(dispatcher) {
        val api = FakeApi()
        val viewModel = ShowListViewModel(ShowRepository(api))
        advanceUntilIdle()

        viewModel.onQueryChange("a")
        advanceUntilIdle()

        assertTrue(api.searchCalls.isEmpty())
    }

    @Test
    fun `une recherche sans résultat donne une liste vide`() = runTest(dispatcher) {
        val api = FakeApi()
        val viewModel = ShowListViewModel(ShowRepository(api))
        advanceUntilIdle()

        viewModel.onQueryChange("zzz")
        viewModel.onSearch()
        advanceUntilIdle()

        val state = successState(viewModel)
        assertTrue(state.shows.isEmpty())
        assertTrue(state.endReached)
        assertEquals(listOf("zzz" to 1), api.searchCalls)
    }

    @Test
    fun `une erreur réseau affiche Error puis Réessayer recharge`() = runTest(dispatcher) {
        val api = FakeApi().apply { failNextCall = true }
        val viewModel = ShowListViewModel(ShowRepository(api))
        advanceUntilIdle()

        assertEquals(ShowListUiState.Error(R.string.error_network), viewModel.uiState.value)

        viewModel.retry()
        advanceUntilIdle()

        assertEquals(20, successState(viewModel).shows.size)
    }
}
