package com.example.seriestrack.ui.adaptive

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.os.bundleOf
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.seriestrack.R
import com.example.seriestrack.ui.components.EmptyView
import com.example.seriestrack.ui.detail.ShowDetailRoute
import com.example.seriestrack.ui.detail.ShowDetailViewModel
import com.example.seriestrack.ui.list.ShowListRoute
import com.example.seriestrack.ui.theme.SeriesTrackTheme

/**
 * Mise en page tablette / paysage (bonus) : la liste à gauche, la fiche de la
 * série sélectionnée à droite. Chaque fiche garde son propre ShowDetailViewModel.
 */
@Composable
fun ShowListDetailLayout(modifier: Modifier = Modifier) {
    var selectedPermalink by rememberSaveable { mutableStateOf<String?>(null) }

    // Le bouton retour ferme d'abord la fiche affichée à droite
    BackHandler(enabled = selectedPermalink != null) { selectedPermalink = null }

    Row(modifier = modifier.fillMaxSize()) {
        ShowListRoute(
            onShowClick = { permalink -> selectedPermalink = permalink },
            selectedPermalink = selectedPermalink,
            modifier = Modifier
                .weight(0.5f)
                .fillMaxHeight(),
        )
        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Box(
            modifier = Modifier
                .weight(0.5f)
                .fillMaxHeight(),
        ) {
            AnimatedContent(
                targetState = selectedPermalink,
                transitionSpec = {
                    (fadeIn(tween(300)) + slideInHorizontally(tween(300)) { width -> width / 10 })
                        .togetherWith(fadeOut(tween(150)))
                },
                label = "detail-pane",
            ) { permalink ->
                if (permalink == null) {
                    DetailPanePlaceholder()
                } else {
                    ShowDetailRoute(
                        onBack = { selectedPermalink = null },
                        showBackButton = false,
                        viewModel = paneDetailViewModel(permalink),
                    )
                }
            }
        }
    }
}

/**
 * Crée (ou retrouve) le ShowDetailViewModel d'une série affichée dans le panneau.
 *
 * On lui fournit le permalink comme le ferait la navigation (arguments par défaut
 * de son SavedStateHandle) : le ViewModel le relit avec `toRoute<ShowDetail>()`
 * exactement comme en mode téléphone.
 */
@Composable
private fun paneDetailViewModel(permalink: String): ShowDetailViewModel {
    val owner = checkNotNull(LocalViewModelStoreOwner.current) { "Aucun ViewModelStoreOwner" }
    val baseExtras = (owner as? HasDefaultViewModelProviderFactory)?.defaultViewModelCreationExtras
        ?: CreationExtras.Empty
    val extras = MutableCreationExtras(baseExtras).apply {
        set(DEFAULT_ARGS_KEY, bundleOf("permalink" to permalink))
    }
    return viewModel(
        viewModelStoreOwner = owner,
        key = "show-detail-$permalink",
        factory = ShowDetailViewModel.Factory,
        extras = extras,
    )
}

@Composable
private fun DetailPanePlaceholder(modifier: Modifier = Modifier) {
    EmptyView(
        title = stringResource(R.string.pane_placeholder_title),
        message = stringResource(R.string.pane_placeholder_message),
        modifier = modifier,
    )
}

@Preview(name = "Panneau vide (tablette)", showBackground = true, widthDp = 400, heightDp = 500)
@Composable
private fun DetailPanePlaceholderPreview() {
    SeriesTrackTheme {
        DetailPanePlaceholder()
    }
}
