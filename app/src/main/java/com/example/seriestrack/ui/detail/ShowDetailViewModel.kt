package com.example.seriestrack.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.example.seriestrack.data.repository.ShowRepository
import com.example.seriestrack.navigation.ShowDetail
import com.example.seriestrack.ui.util.toMessageRes
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel de la fiche détaillée.
 *
 * Le permalink est lu directement dans la route typée via
 * `savedStateHandle.toRoute<ShowDetail>()` : l'écran n'a pas à le transmettre.
 */
class ShowDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ShowRepository,
) : ViewModel() {

    val permalink: String = savedStateHandle.toRoute<ShowDetail>().permalink

    private val _uiState = MutableStateFlow<ShowDetailUiState>(ShowDetailUiState.Loading)
    val uiState: StateFlow<ShowDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun retry() = load()

    private fun load() {
        if (loadJob?.isActive == true) return
        _uiState.value = ShowDetailUiState.Loading
        loadJob = viewModelScope.launch {
            _uiState.value = repository.getDetails(permalink).fold(
                onSuccess = { details -> ShowDetailUiState.Success(details.toUiModel()) },
                onFailure = { error -> ShowDetailUiState.Error(error.toMessageRes()) },
            )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ShowDetailViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    repository = ShowRepository.instance,
                )
            }
        }
    }
}
