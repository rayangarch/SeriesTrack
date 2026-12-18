@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalComposeUiApi::class,
)

package com.example.seriestrack.ui.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.seriestrack.R
import com.example.seriestrack.ui.components.ErrorView
import com.example.seriestrack.ui.components.LoadingView
import com.example.seriestrack.ui.components.PosterImage
import com.example.seriestrack.ui.components.ShowStatus
import com.example.seriestrack.ui.components.StatusBadge
import com.example.seriestrack.ui.preview.PreviewData
import com.example.seriestrack.ui.theme.RatingStar
import com.example.seriestrack.ui.theme.SeriesTrackTheme

/**
 * Point d'entrée de la fiche : récupère le ViewModel (qui lit lui-même le permalink
 * dans la route) et transmet l'état à l'écran sans état. Ne reçoit jamais le NavController.
 */
@Composable
fun ShowDetailRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = true,
    viewModel: ShowDetailViewModel = viewModel(factory = ShowDetailViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ShowDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::retry,
        modifier = modifier,
        showBackButton = showBackButton,
    )
}

/** Fiche détaillée sans état : tout le contenu défile dans une seule LazyColumn. */
@Composable
fun ShowDetailScreen(
    uiState: ShowDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = true,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    val title = (uiState as? ShowDetailUiState.Success)?.show?.name.orEmpty()
                    Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState,
            contentKey = { it::class },
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) },
            label = "detail-state",
            modifier = Modifier.padding(top = innerPadding.calculateTopPadding()),
        ) { state ->
            when (state) {
                ShowDetailUiState.Loading -> LoadingView()
                is ShowDetailUiState.Error -> ErrorView(messageRes = state.messageRes, onRetry = onRetry)
                is ShowDetailUiState.Success -> ShowDetailContent(show = state.show)
            }
        }
    }
}

@Composable
private fun ShowDetailContent(show: ShowDetailUi, modifier: Modifier = Modifier) {
    var viewerStartIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    LazyColumn(modifier = modifier.fillMaxSize()) {
        item(key = "hero", contentType = "hero") {
            DetailHero(show = show)
        }
        item(key = "facts", contentType = "facts") {
            FactsCard(
                show = show,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
            )
        }
        show.trailerUrl?.let { url ->
            item(key = "trailer", contentType = "trailer") {
                TrailerButton(
                    url = url,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
                )
            }
        }
        if (show.genres.isNotEmpty()) {
            item(key = "genres", contentType = "genres") {
                GenresRow(genres = show.genres, modifier = Modifier.padding(top = 20.dp))
            }
        }
        show.nextEpisode?.let { next ->
            item(key = "next-episode", contentType = "next-episode") {
                NextEpisodeCard(
                    next = next,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp),
                )
            }
        }
        item(key = "synopsis", contentType = "synopsis") {
            SynopsisSection(
                description = show.description,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp),
            )
        }
        if (show.pictures.isNotEmpty()) {
            item(key = "gallery", contentType = "gallery") {
                GallerySection(
                    pictures = show.pictures,
                    showName = show.name,
                    onPictureClick = { index -> viewerStartIndex = index },
                    modifier = Modifier.padding(top = 24.dp),
                )
            }
        }
        item(key = "episodes-title", contentType = "section-title") {
            SectionTitle(
                title = stringResource(R.string.detail_episodes),
                trailing = pluralStringResource(R.plurals.episodes_count, show.episodeCount, show.episodeCount),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 4.dp),
            )
        }
        if (show.seasons.isEmpty()) {
            item(key = "no-episodes", contentType = "empty") {
                Text(
                    text = stringResource(R.string.detail_no_episodes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
        show.seasons.forEach { season ->
            stickyHeader(key = "season-${season.number}", contentType = "season-header") {
                SeasonHeader(season = season)
            }
            itemsIndexed(
                items = season.episodes,
                // L'index garantit l'unicité même si l'API renvoie deux fois le même numéro d'épisode
                key = { index, episode -> "episode-${season.number}-${episode.episode}-$index" },
                contentType = { _, _ -> "episode" },
            ) { _, episode ->
                EpisodeRow(episode = episode)
            }
        }
        item(key = "bottom-inset", contentType = "spacer") {
            Spacer(
                Modifier
                    .padding(bottom = 24.dp)
                    .windowInsetsBottomHeight(WindowInsets.navigationBars),
            )
        }
    }

    viewerStartIndex?.let { start ->
        PictureViewer(
            pictures = show.pictures,
            startIndex = start,
            showName = show.name,
            onDismiss = { viewerStartIndex = null },
        )
    }
}

/** Grande image, affiche, nom, chaîne · pays et statut. */
@Composable
private fun DetailHero(show: ShowDetailUi, modifier: Modifier = Modifier) {
    val background = MaterialTheme.colorScheme.background
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp),
    ) {
        PosterImage(
            url = show.imageUrl ?: show.thumbnailUrl,
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.45f to background.copy(alpha = 0.15f),
                        1f to background,
                    ),
                ),
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .width(104.dp)
                    .aspectRatio(2f / 3f),
            ) {
                PosterImage(
                    url = show.thumbnailUrl ?: show.imageUrl,
                    contentDescription = stringResource(R.string.cd_poster, show.name),
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                Text(
                    text = show.name,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                val subtitle = listOfNotNull(
                    show.network ?: stringResource(R.string.unknown_network),
                    show.country,
                ).joinToString(" · ")
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
                StatusBadge(status = show.status, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

/** Dates de début et de fin, durée d'un épisode et note. */
@Composable
private fun FactsCard(show: ShowDetailUi, modifier: Modifier = Modifier) {
    val unknown = stringResource(R.string.unknown_value)
    val endValue = show.endDate ?: if (ShowStatus.from(show.status) == ShowStatus.RUNNING) {
        stringResource(R.string.detail_still_running)
    } else {
        unknown
    }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(vertical = 14.dp),
        ) {
            FactItem(
                icon = rememberVectorPainter(Icons.Filled.DateRange),
                label = stringResource(R.string.detail_start),
                value = show.startDate ?: unknown,
                modifier = Modifier.weight(1f),
            )
            FactDivider()
            FactItem(
                icon = rememberVectorPainter(Icons.Filled.DateRange),
                label = stringResource(R.string.detail_end),
                value = endValue,
                modifier = Modifier.weight(1f),
            )
            FactDivider()
            FactItem(
                icon = painterResource(R.drawable.ic_schedule),
                label = stringResource(R.string.detail_runtime),
                value = show.runtimeMinutes?.let { stringResource(R.string.detail_runtime_value, it) } ?: unknown,
                modifier = Modifier.weight(1f),
            )
            FactDivider()
            FactItem(
                icon = rememberVectorPainter(Icons.Filled.Star),
                iconTint = RatingStar,
                label = stringResource(R.string.detail_rating),
                value = show.ratingText?.let { stringResource(R.string.detail_rating_value, it) } ?: unknown,
                supporting = if (show.ratingCount != null && show.ratingCountText != null) {
                    pluralStringResource(R.plurals.detail_rating_votes, show.ratingCount, show.ratingCountText)
                } else {
                    null
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun FactItem(
    icon: Painter,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    supporting: String? = null,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(painter = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp),
        )
        supporting?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun FactDivider() {
    VerticalDivider(
        modifier = Modifier
            .fillMaxHeight()
            .padding(vertical = 6.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

/** Ouvre la bande-annonce dans YouTube ou le navigateur. */
@Composable
private fun TrailerButton(url: String, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    FilledTonalButton(
        onClick = { runCatching { uriHandler.openUri(url) } },
        modifier = modifier.fillMaxWidth(),
    ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.detail_trailer))
    }
}

/** Genres affichés en puces dans une LazyRow. */
@Composable
private fun GenresRow(genres: List<String>, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.detail_genres),
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(items = genres, key = { genre -> genre }) { genre ->
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ) {
                    Text(
                        text = genre,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
            }
        }
    }
}

/** Encart « Prochain épisode », affiché seulement si `countdown` n'est pas null. */
@Composable
private fun NextEpisodeCard(next: NextEpisodeUi, modifier: Modifier = Modifier) {
    val relative = relativeDayLabel(next.daysUntil)
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.detail_next_episode),
                    style = MaterialTheme.typography.labelMedium,
                )
                val code = stringResource(R.string.detail_episode_code, next.season, next.episode)
                Text(
                    text = next.name?.let { "$code · $it" } ?: code,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                next.airDate?.let { date ->
                    Text(
                        text = stringResource(R.string.detail_airs_on, date),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            relative?.let {
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun relativeDayLabel(daysUntil: Long?): String? {
    if (daysUntil == null || daysUntil < 0L) return null
    val days = daysUntil.toInt()
    return when (days) {
        0 -> stringResource(R.string.detail_airs_today)
        1 -> stringResource(R.string.detail_airs_tomorrow)
        else -> pluralStringResource(R.plurals.detail_airs_in_days, days, days)
    }
}

/** Description (HTML déjà nettoyé), repliable avec « Lire la suite ». */
@Composable
private fun SynopsisSection(description: String, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var hasOverflow by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        SectionTitle(title = stringResource(R.string.detail_synopsis))
        Spacer(Modifier.height(8.dp))
        if (description.isBlank()) {
            Text(
                text = stringResource(R.string.detail_no_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (expanded) Int.MAX_VALUE else 6,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = { result -> if (!expanded) hasOverflow = result.hasVisualOverflow },
                modifier = Modifier.animateContentSize(),
            )
            if (hasOverflow || expanded) {
                TextButton(
                    onClick = { expanded = !expanded },
                    contentPadding = PaddingValues(horizontal = 0.dp),
                ) {
                    Text(
                        stringResource(if (expanded) R.string.detail_read_less else R.string.detail_read_more),
                    )
                }
            }
        }
    }
}

/** Galerie d'images dans une LazyRow ; un appui ouvre la visionneuse plein écran. */
@Composable
private fun GallerySection(
    pictures: List<String>,
    showName: String,
    onPictureClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.detail_gallery),
            trailing = pluralStringResource(R.plurals.pictures_count, pictures.size, pictures.size),
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(
                items = pictures,
                key = { index, url -> "$index|$url" },
            ) { index, url ->
                PosterImage(
                    url = url,
                    contentDescription = stringResource(R.string.cd_picture, index + 1, showName),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .width(240.dp)
                        .aspectRatio(16f / 9f)
                        .clickable { onPictureClick(index) },
                )
            }
        }
    }
}

/** Visionneuse plein écran : on fait défiler les images horizontalement. */
@Composable
private fun PictureViewer(
    pictures: List<String>,
    startIndex: Int,
    showName: String,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val pagerState = rememberPagerState(initialPage = startIndex.coerceIn(0, pictures.lastIndex)) { pictures.size }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                key = { page -> "$page|${pictures[page]}" },
            ) { page ->
                PosterImage(
                    url = pictures[page],
                    contentDescription = stringResource(R.string.cd_picture, page + 1, showName),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = Color.White,
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.detail_picture_position, pagerState.currentPage + 1, pictures.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier.padding(end = 12.dp),
                )
            }
        }
    }
}

/** En-tête collant d'une saison (stickyHeader). */
@Composable
private fun SeasonHeader(season: SeasonUi, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (season.number <= 0) {
                        stringResource(R.string.detail_specials)
                    } else {
                        stringResource(R.string.detail_season, season.number)
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = pluralStringResource(R.plurals.episodes_count, season.episodes.size, season.episodes.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

/** Ligne d'épisode : numéro, titre et date de diffusion. */
@Composable
private fun EpisodeRow(episode: EpisodeUi, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ) {
            Text(
                text = stringResource(R.string.detail_episode_number, episode.episode),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = episode.name ?: stringResource(R.string.detail_episode_untitled, episode.episode),
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            episode.airDate?.let { date ->
                Text(
                    text = date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Titre de section avec une information optionnelle à droite. */
@Composable
private fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    trailing: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        trailing?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(name = "Fiche détaillée", showSystemUi = true)
@Composable
private fun ShowDetailScreenPreview() {
    SeriesTrackTheme {
        ShowDetailScreen(
            uiState = ShowDetailUiState.Success(PreviewData.showDetail),
            onBack = {},
            onRetry = {},
        )
    }
}

@Preview(name = "Fiche détaillée - sombre", showSystemUi = true)
@Composable
private fun ShowDetailScreenDarkPreview() {
    SeriesTrackTheme(darkTheme = true) {
        ShowDetailScreen(
            uiState = ShowDetailUiState.Success(PreviewData.showDetail),
            onBack = {},
            onRetry = {},
        )
    }
}

@Preview(name = "Fiche détaillée - erreur", showBackground = true)
@Composable
private fun ShowDetailErrorPreview() {
    SeriesTrackTheme {
        ShowDetailScreen(
            uiState = ShowDetailUiState.Error(R.string.error_not_found),
            onBack = {},
            onRetry = {},
        )
    }
}
