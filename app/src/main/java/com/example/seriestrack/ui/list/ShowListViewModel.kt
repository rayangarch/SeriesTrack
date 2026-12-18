package com.example.seriestrack.ui.list

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.seriestrack.R
import com.example.seriestrack.data.model.ShowListResponse
import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.data.repository.ShowRepository
import com.example.seriestrack.ui.util.toMessageRes
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de l'écran liste : séries populaires, recherche et pagination.
 *
 * Règles respectées :
 * - le premier chargement est lancé dans `init` (jamais à la recomposition) ;
 * - une seule requête à la fois (`loadJob`) : aucun appel en double ;
 * - jamais de page au-delà de `pages` ;
 * - liste cumulée dédoublonnée par `id` (clé stable de la grille) ;
 * - une nouvelle recherche repart de la page 1.
 */
@OptIn(FlowPreview::class)
class ShowListViewModel(
    private val repository: ShowRepository,
) : ViewModel() {

    /** Texte saisi, conservé dans le ViewModel (survit à la rotation et à la navigation). */
    var query by mutableStateOf("")
        private set

    /** Flux de saisie utilisé pour la recherche « en direct » (debounce). */
    private val searchInput = MutableStateFlow("")

    private val _uiState = MutableStateFlow<ShowListUiState>(ShowListUiState.Loading)
    val uiState: StateFlow<ShowListUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    /** Message ponctuel affiché en Snackbar (ex. échec d'un rafraîchissement). */
    private val _userMessage = MutableStateFlow<Int?>(null)
    val userMessage: StateFlow<Int?> = _userMessage.asStateFlow()

    // --- Pagination ---
    private var activeQuery: String? = null
    private var currentPage = 0
    private var totalPages = 0
    private var totalResults: Int? = null
    private val loadedShows = mutableListOf<TvShow>()
    private val loadedIds = HashSet<Int>()
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            searchInput
                .map { it.trim() }
                // Effacer la saisie ramène tout de suite aux populaires ; sinon on attend la fin de la frappe
                .debounce { text -> if (text.isEmpty()) 0L else SEARCH_DEBOUNCE_MS }
                .filter { it.isEmpty() || it.length >= MIN_LIVE_QUERY_LENGTH }
                .distinctUntilChanged()
                .collect { applyQuery(it) }
        }
    }

    // --- Actions de l'écran ---

    fun onQueryChange(text: String) {
        query = text
        searchInput.value = text
    }

    /** Validation au clavier : la recherche part immédiatement, sans attendre le debounce. */
    fun onSearch() {
        val text = query.trim()
        if (text == activeQuery && _uiState.value is ShowListUiState.Error) {
            loadFirstPage()
        } else {
            applyQuery(text)
        }
    }

    fun onClearQuery() {
        onQueryChange("")
        applyQuery("")
    }

    /** Appelée quand l'utilisateur approche du bas de la grille. */
    fun loadNextPage() {
        val state = _uiState.value as? ShowListUiState.Success ?: return
        // Après un échec, on attend que l'utilisateur appuie sur « Réessayer »
        if (state.loadMoreFailed) return
        loadMore(state)
    }

    fun retryLoadMore() {
        val state = _uiState.value as? ShowListUiState.Success ?: return
        loadMore(state)
    }

    fun retry() = loadFirstPage()

    /** Tirer pour rafraîchir : recharge la page 1 en gardant la liste affichée en attendant. */
    fun refresh() {
        if (activeQuery == null) return
        _isRefreshing.value = true
        loadFirstPage(keepContent = _uiState.value is ShowListUiState.Success)
    }

    fun onUserMessageShown() {
        _userMessage.value = null
    }

    // --- Chargement ---

    private fun applyQuery(text: String) {
        if (text == activeQuery) return
        activeQuery = text
        loadFirstPage()
    }

    private fun loadFirstPage(keepContent: Boolean = false) {
        val text = activeQuery ?: return
        loadJob?.cancel()
        if (!keepContent) _uiState.value = ShowListUiState.Loading
        loadJob = viewModelScope.launch {
            try {
                fetch(text, page = 1)
                    .onSuccess { response ->
                        resetPagination()
                        appendPage(response, requestedPage = 1)
                        publishSuccess(text)
                    }
                    .onFailure { error ->
                        if (keepContent) {
                            // On garde la liste affichée et on prévient par une Snackbar
                            _uiState.update { current ->
                                if (current is ShowListUiState.Success) current.copy(isLoadingMore = false) else current
                            }
                            _userMessage.value = R.string.refresh_failed
                        } else {
                            _uiState.value = ShowListUiState.Error(error.toMessageRes())
                        }
                    }
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    private fun loadMore(state: ShowListUiState.Success) {
        val text = activeQuery ?: return
        if (loadJob?.isActive == true) return // une requête est déjà en cours
        if (currentPage >= totalPages) return // dernière page atteinte
        val nextPage = currentPage + 1
        _uiState.value = state.copy(isLoadingMore = true, loadMoreFailed = false)
        loadJob = viewModelScope.launch {
            fetch(text, nextPage)
                .onSuccess { response ->
                    appendPage(response, requestedPage = nextPage)
                    publishSuccess(text)
                }
                .onFailure {
                    _uiState.update { current ->
                        if (current is ShowListUiState.Success) {
                            current.copy(isLoadingMore = false, loadMoreFailed = true)
                        } else {
                            current
                        }
                    }
                }
        }
    }

    private suspend fun fetch(text: String, page: Int): Result<ShowListResponse> =
        if (text.isEmpty()) repository.getPopular(page) else repository.search(text, page)

    private fun resetPagination() {
        currentPage = 0
        totalPages = 0
        totalResults = null
        loadedShows.clear()
        loadedIds.clear()
    }

    private fun appendPage(response: ShowListResponse, requestedPage: Int) {
        currentPage = requestedPage
        totalPages = response.pages
        totalResults = response.total?.trim()?.toIntOrNull()
        response.tvShows.orEmpty().forEach { show ->
            // Une série sans permalink ne peut pas ouvrir de fiche ; un id déjà présent créerait une clé en double
            if (!show.permalink.isNullOrBlank() && loadedIds.add(show.id)) {
                loadedShows += show
            }
        }
    }

    private fun publishSuccess(text: String) {
        _uiState.value = ShowListUiState.Success(
            shows = loadedShows.toList(),
            query = text,
            totalResults = totalResults,
            endReached = currentPage >= totalPages,
        )
    }

    companion object {
        const val SEARCH_DEBOUNCE_MS = 500L
        const val MIN_LIVE_QUERY_LENGTH = 2

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ShowListViewModel(ShowRepository.instance) }
        }
    }
}
