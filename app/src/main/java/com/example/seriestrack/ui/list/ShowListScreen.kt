@file:OptIn(ExperimentalComposeUiApi::class)

package com.example.seriestrack.ui.list

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.seriestrack.R
import com.example.seriestrack.ui.components.EmptyView
import com.example.seriestrack.ui.components.ErrorView
import com.example.seriestrack.ui.components.FullScreenScrollable
import com.example.seriestrack.ui.preview.PreviewData
import com.example.seriestrack.ui.theme.SeriesTrackTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import java.text.NumberFormat

/** Nombre d'éléments restants avant le bas de la grille qui déclenche la page suivante. */
private const val LOAD_MORE_THRESHOLD = 6

/**
 * Point d'entrée de l'écran liste : récupère le ViewModel et relie ses états
 * à l'écran sans état [ShowListScreen]. Ne reçoit jamais le NavController.
 */
@Composable
fun ShowListRoute(
    onShowClick: (permalink: String) -> Unit,
    modifier: Modifier = Modifier,
    selectedPermalink: String? = null,
    viewModel: ShowListViewModel = viewModel(factory = ShowListViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val messageText = userMessage?.let { stringResource(it) }
    LaunchedEffect(messageText) {
        if (messageText != null) {
            snackbarHostState.showSnackbar(messageText)
            viewModel.onUserMessageShown()
        }
    }

    ShowListScreen(
        uiState = uiState,
        query = viewModel.query,
        isRefreshing = isRefreshing,
        onQueryChange = viewModel::onQueryChange,
        onSearch = viewModel::onSearch,
        onClearQuery = viewModel::onClearQuery,
        onShowClick = onShowClick,
        onLoadMore = viewModel::loadNextPage,
        onRetryLoadMore = viewModel::retryLoadMore,
        onRetry = viewModel::retry,
        onRefresh = viewModel::refresh,
        modifier = modifier,
        selectedPermalink = selectedPermalink,
        snackbarHostState = snackbarHostState,
    )
}

/** Écran liste sans état : barre de recherche en haut, grille adaptative en dessous. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowListScreen(
    uiState: ShowListUiState,
    query: String,
    isRefreshing: Boolean,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClearQuery: () -> Unit,
    onShowClick: (permalink: String) -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    selectedPermalink: String? = null,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            ShowListHeader(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = onSearch,
                onClearQuery = onClearQuery,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val bottomPadding = innerPadding.calculateBottomPadding()
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            AnimatedContent(
                targetState = uiState,
                contentKey = { it.contentKey() },
                transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) },
                label = "list-state",
            ) { state ->
                when (state) {
                    ShowListUiState.Loading -> ShowGridPlaceholder(bottomPadding = bottomPadding)

                    is ShowListUiState.Error -> FullScreenScrollable {
                        ErrorView(messageRes = state.messageRes, onRetry = onRetry)
                    }

                    is ShowListUiState.Success -> if (state.shows.isEmpty()) {
                        FullScreenScrollable {
                            EmptyView(
                                title = stringResource(R.string.empty_title),
                                message = if (state.isSearch) {
                                    stringResource(R.string.empty_message, state.query)
                                } else {
                                    stringResource(R.string.empty_popular_message)
                                },
                            )
                        }
                    } else {
                        ShowGrid(
                            state = state,
                            selectedPermalink = selectedPermalink,
                            onShowClick = onShowClick,
                            onLoadMore = onLoadMore,
                            onRetryLoadMore = onRetryLoadMore,
                            bottomPadding = bottomPadding,
                        )
                    }
                }
            }
        }
    }
}

/** Clé d'animation : une nouvelle recherche recrée la grille (retour en haut + fondu). */
private fun ShowListUiState.contentKey(): String = when (this) {
    ShowListUiState.Loading -> "loading"
    is ShowListUiState.Error -> "error"
    is ShowListUiState.Success -> if (shows.isEmpty()) "empty:$query" else "content:$query"
}

/** En-tête : logo, nom de l'application et barre de recherche. */
@Composable
private fun ShowListHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClearQuery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_tv),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = stringResource(R.string.app_tagline),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            ShowSearchField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = onSearch,
                onClear = onClearQuery,
            )
        }
    }
}

/** Grille paginée des séries. */
@Composable
private fun ShowGrid(
    state: ShowListUiState.Success,
    selectedPermalink: String?,
    onShowClick: (String) -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    bottomPadding: Dp,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)

    // Déclenche la page suivante quand on approche du bas. Le total d'éléments fait partie
    // de la clé : si une page entière tient à l'écran, la suivante est quand même demandée.
    LaunchedEffect(gridState) {
        snapshotFlow {
            val layoutInfo = gridState.layoutInfo
            val total = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            (total > 0 && lastVisible >= total - LOAD_MORE_THRESHOLD) to total
        }
            .distinctUntilChanged()
            .collect { (nearEnd, _) -> if (nearEnd) currentOnLoadMore() }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        state = gridState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottomPadding + 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "header", span = { GridItemSpan(maxLineSpan) }, contentType = "header") {
            ListSectionHeader(state = state)
        }
        items(
            items = state.shows,
            key = { show -> show.id },
            contentType = { "show" },
        ) { show ->
            ShowCard(
                show = show,
                onClick = { show.permalink?.let(onShowClick) },
                selected = selectedPermalink != null && show.permalink == selectedPermalink,
                modifier = Modifier.animateItem(),
            )
        }
        item(key = "footer", span = { GridItemSpan(maxLineSpan) }, contentType = "footer") {
            ListFooter(state = state, onRetryLoadMore = onRetryLoadMore)
        }
    }
}

/** Titre de section : « Séries populaires » ou « Résultats pour … » + total. */
@Composable
private fun ListSectionHeader(state: ShowListUiState.Success, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(top = 4.dp, bottom = 2.dp)) {
        Text(
            text = if (state.isSearch) {
                stringResource(R.string.section_results, state.query)
            } else {
                stringResource(R.string.section_popular)
            },
            style = MaterialTheme.typography.titleMedium,
        )
        state.totalResults?.let { total ->
            val formatted = remember(total) { NumberFormat.getIntegerInstance().format(total) }
            Text(
                text = pluralStringResource(
                    if (state.isSearch) R.plurals.results_count else R.plurals.shows_count,
                    total,
                    formatted,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Bas de liste : chargement de la page suivante, erreur avec « Réessayer » ou fin de liste. */
@Composable
private fun ListFooter(
    state: ShowListUiState.Success,
    onRetryLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp),
        contentAlignment = Alignment.Center,
    ) {
        when {
            state.isLoadingMore -> CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                strokeWidth = 3.dp,
            )

            state.loadMoreFailed -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.list_load_more_error),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = onRetryLoadMore) {
                    Text(stringResource(R.string.action_retry))
                }
            }

            state.endReached -> Text(
                text = stringResource(R.string.list_end),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.outline,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Grille de cartes « squelette » pendant le premier chargement. */
@Composable
private fun ShowGridPlaceholder(bottomPadding: Dp, modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        modifier = modifier.fillMaxSize(),
        userScrollEnabled = false,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 40.dp, bottom = bottomPadding + 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items(count = 8, key = { index -> "placeholder-$index" }) {
            ShowCardPlaceholder()
        }
    }
}

@Preview(name = "Liste des séries", showSystemUi = true)
@Composable
private fun ShowListScreenPreview() {
    SeriesTrackTheme {
        ShowListScreen(
            uiState = ShowListUiState.Success(
                shows = PreviewData.tvShows,
                query = "",
                totalResults = 6460,
                isLoadingMore = true,
            ),
            query = "",
            isRefreshing = false,
            onQueryChange = {},
            onSearch = {},
            onClearQuery = {},
            onShowClick = {},
            onLoadMore = {},
            onRetryLoadMore = {},
            onRetry = {},
            onRefresh = {},
        )
    }
}

@Preview(name = "Liste - erreur", showSystemUi = true)
@Composable
private fun ShowListErrorPreview() {
    SeriesTrackTheme(darkTheme = true) {
        ShowListScreen(
            uiState = ShowListUiState.Error(R.string.error_no_connection),
            query = "arrow",
            isRefreshing = false,
            onQueryChange = {},
            onSearch = {},
            onClearQuery = {},
            onShowClick = {},
            onLoadMore = {},
            onRetryLoadMore = {},
            onRetry = {},
            onRefresh = {},
        )
    }
}
