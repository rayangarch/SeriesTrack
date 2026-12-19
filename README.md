# SeriesTrack

Application Android en **Kotlin / Jetpack Compose / Material 3** qui affiche les séries TV de l’API publique [EpisoDate](https://www.episodate.com/api) : liste paginée avec recherche, puis fiche détaillée de chaque série. Aucune donnée n’est stockée sur l’appareil.

| | |
|---|---|
| **Binôme** | Rayan GARCH · Ilyasse Dounia |
| **Formation** | ESILV |
| **Vidéo de démonstration** | *([https://youtu.be/khkP7cT4uDI](https://youtube.com/shorts/c5xhZVHew8I?feature=share))* |
| **APK** | onglet **Releases** du dépôt (`SeriesTrack-debug.apk`) |

---

## Sommaire

1. [Fonctionnalités](#fonctionnalités)
2. [Captures d’écran](#captures-décran)
3. [Étape 0 : structure JSON de l’API](#étape-0--structure-json-de-lapi)
4. [Architecture](#architecture)
5. [Choix techniques](#choix-techniques)
6. [Bonus réalisés](#bonus-réalisés)
7. [Tests](#tests)
8. [Compiler et installer](#compiler-et-installer)
9. [Répartition du travail](#répartition-du-travail)

---

## Fonctionnalités

### Écran 1 · Liste des séries
- Barre de recherche Material 3 en haut (`OutlinedTextField`) avec icône loupe et bouton « effacer » animé.
- Sans recherche : séries populaires (`most-popular`). Recherche validée au clavier **ou** en direct pendant la saisie (debounce 500 ms).
- Effacer la recherche ramène immédiatement aux séries populaires.
- `LazyVerticalGrid` adaptative (`GridCells.Adaptive(156.dp)`) : vignette, nom, chaîne, pays et pastille de statut colorée.
- Pagination automatique en bas de liste, pour les populaires comme pour la recherche, sans jamais dépasser `pages`.
- États gérés : chargement initial (cartes « squelette » animées), page suivante (indicateur en bas), erreur avec **Réessayer** (plein écran ou en bas de liste), aucun résultat, fin de liste.
- Tirer pour rafraîchir (`PullToRefreshBox`).

### Écran 2 · Fiche détaillée
- Chargée par `show-details` avec le **permalink** reçu en argument de navigation typée.
- Grande image, affiche, nom, chaîne · pays, statut.
- Carte d’informations : dates de début et de fin, durée d’un épisode, note /10 et nombre de votes.
- Bouton « Voir la bande-annonce » (YouTube) quand l’API fournit `youtube_link`.
- Genres en puces dans une `LazyRow`.
- Encart **Prochain épisode** si `countdown` n’est pas `null` (code SxxExx, titre, date, « Dans 3 jours »).
- Synopsis **sans balises HTML**, repliable (« Lire la suite »).
- Galerie (`pictures`) dans une `LazyRow` ; un appui ouvre une visionneuse plein écran à balayer.
- Épisodes groupés par saison avec un **`stickyHeader`** par saison.
- Bouton retour dans la barre du haut ; états chargement et erreur identiques à l’écran 1.

Tout le contenu de la fiche défile dans **une seule `LazyColumn`**, de l’image jusqu’aux épisodes.

---

## Captures d’écran

| Liste des séries | Recherche | Fiche détaillée |
|:---:|:---:|:---:|
| <img src="docs/screenshots/liste.png" width="260" alt="Liste des séries populaires"> | <img src="docs/screenshots/recherche.png" width="260" alt="Résultats de recherche"> | <img src="docs/screenshots/fiche.png" width="260" alt="Fiche détaillée de The Flash"> |
| Séries populaires, grille paginée | Recherche « luc » : résultats et fin de liste | Image, infos, genres, synopsis |

---

## Étape 0 : structure JSON de l’API

URL de base : `https://www.episodate.com/api/`. Trois endpoints GET, sans clé.

### `most-popular?page=1` et `search?q=arrow&page=1`

Même structure pour les deux :

```json
{
  "total": "6460",
  "page": 1,
  "pages": 323,
  "tv_shows": [
    {
      "id": 29560,
      "name": "Arrow",
      "permalink": "arrow",
      "start_date": "2012-10-10",
      "end_date": null,
      "country": "US",
      "network": "The CW",
      "status": "Ended",
      "image_thumbnail_path": "https://static.episodate.com/images/tv-show/thumbnail/29560.jpg"
    }
  ]
}
```

| Champ | Type JSON | Peut être null | Remarque |
|---|---|---|---|
| `total` | **chaîne** (`"6460"`) | non | nombre envoyé entre guillemets → `String?` puis `toIntOrNull()` |
| `page`, `pages` | nombre | non | `pages` = dernière page à ne pas dépasser (0 si aucun résultat) |
| `tv_shows` | tableau | non (vide si aucun résultat) | 20 séries par page |
| `id` | nombre | non | clé stable des items de la grille |
| `name`, `permalink` | chaîne | rarement | le permalink sert d’argument de navigation |
| `start_date`, `end_date` | chaîne | **oui** (`end_date` null si la série continue) | formats variables : `"2012-10-10"`, parfois `"2012-10"` ou `"2012"` |
| `country`, `network`, `status` | chaîne | oui | `status` : `Running`, `Ended`, `Canceled/Ended`, `To Be Determined`, `In Development`, `New Series` |
| `image_thumbnail_path` | chaîne (URL) | oui | vignette au format portrait |

### `show-details?q=arrow`

```json
{
  "tvShow": {
    "id": 29560,
    "name": "Arrow",
    "permalink": "arrow",
    "url": "https://www.episodate.com/tv-show/arrow",
    "description": "<b>Arrow</b> is an American television series…<br>…",
    "description_source": "…",
    "start_date": "2012-10-10",
    "end_date": null,
    "country": "US",
    "status": "Ended",
    "runtime": 60,
    "network": "The CW",
    "youtube_link": "hTv13EjlLNg",
    "image_path": "https://static.episodate.com/images/tv-show/full/29560.jpg",
    "image_thumbnail_path": "https://static.episodate.com/images/tv-show/thumbnail/29560.jpg",
    "rating": "9.2236",
    "rating_count": "1236",
    "countdown": null,
    "genres": ["Drama", "Action", "Crime"],
    "pictures": ["https://static.episodate.com/images/episode/29560-….jpg"],
    "episodes": [
      { "season": 1, "episode": 1, "name": "Pilot", "air_date": "2012-10-11 00:00:00" }
    ]
  }
}
```

| Champ | Type JSON | Peut être null | Remarque |
|---|---|---|---|
| `description` | chaîne | oui | **contient du HTML** (`<b>`, `<br>`, `<p>`, entités `&amp;`…) → nettoyée par `HtmlCleaner` |
| `runtime` | nombre | oui | lu en `String?` pour tolérer une valeur vide ou entre guillemets |
| `rating`, `rating_count` | **chaînes** (`"9.2236"`) | oui | converties avec `toDoubleOrNull()` / `toIntOrNull()` |
| `youtube_link` | chaîne | oui | identifiant de vidéo, pas une URL complète |
| `image_path` | chaîne (URL) | oui | grande image |
| `genres` | tableau de chaînes | non (peut être vide) | |
| `pictures` | tableau d’URL | non (peut être vide) | galerie |
| `countdown` | objet `{season, episode, name, air_date}` | **oui** | prochain épisode annoncé |
| `episodes` | tableau d’objets | non (peut être vide) | `air_date` au format `"yyyy-MM-dd HH:mm:ss"` **en GMT** |

**Cas particulier :** pour un permalink inconnu, l’API renvoie `{"tvShow": []}` (un tableau vide au lieu d’un objet). Un `JsonDeserializer` dédié (`ShowDetailsResponseDeserializer`) transforme ce cas en `tvShow = null`, puis le Repository renvoie une erreur « Série introuvable » au lieu de faire planter Gson.

**Conséquence sur les modèles :** Gson ignore la nullabilité Kotlin ; tous les champs qui peuvent manquer sont donc déclarés nullables (`String?`, `List<…>?`). Ces particularités sont vérifiées par `JsonParsingTest`.

---

## Architecture

MVVM, une seule activité, Navigation Compose à routes typées, un ViewModel par écran et un Repository unique qui parle à l’API.

```mermaid
flowchart LR
    subgraph UI
        A[ShowListScreen] -->|événements| B[ShowListViewModel]
        B -->|StateFlow ShowListUiState| A
        C[ShowDetailScreen] -->|événements| D[ShowDetailViewModel]
        D -->|StateFlow ShowDetailUiState| C
    end
    B --> E[ShowRepository]
    D --> E
    E -->|Result T| B
    E -->|Result T| D
    E --> F[EpisodateApi - Retrofit]
    F --> G[(episodate.com/api)]
```

```
com.example.seriestrack
├── MainActivity.kt                 setContent { SeriesTrackTheme { AppNavHost() } }
├── navigation
│   ├── Routes.kt                   @Serializable ShowList, ShowDetail(permalink)
│   └── AppNavHost.kt               NavHost, transitions, choix téléphone / tablette
├── data
│   ├── model                       TvShow, ShowListResponse, ShowDetailsResponse, ShowDetails (+ Episode, Countdown)
│   ├── remote                      EpisodateApi (3 endpoints), RetrofitInstance, ShowDetailsResponseDeserializer
│   └── repository                  ShowRepository → Result<T>
└── ui
    ├── list                        ShowListUiState, ShowListViewModel, ShowListScreen, ShowCard, ShowSearchField
    ├── detail                      ShowDetailUiState (+ modèle d’affichage), ShowDetailViewModel, ShowDetailMapper, ShowDetailScreen
    ├── adaptive                    ShowListDetailLayout (liste + fiche côte à côte)
    ├── components                  LoadingView, ErrorView, EmptyView, PosterImage, StatusBadge, FullScreenScrollable
    ├── util                        HtmlCleaner, DateFormatter, ErrorMessages
    ├── preview                     PreviewData (données fictives des @Preview)
    └── theme                       Color, Theme, Type, Shape
```

**Règles respectées**
- Les écrans ne reçoivent jamais le `NavController` : ils exposent `onShowClick` et `onBack`.
- Chaque écran a une version *Route* (relie le ViewModel) et une version sans état (testable en `@Preview`).
- Aucun appel réseau dans un composable : chargement dans `init` du ViewModel, jamais à la recomposition.
- États scellés `Loading / Success / Error` exposés en `StateFlow`, collectés avec `collectAsStateWithLifecycle()`.
- `ShowDetailViewModel` lit le permalink avec `savedStateHandle.toRoute<ShowDetail>()`.
- `key` stable sur toutes les listes Lazy (l’`id` de la série dans la grille).
- Chaque composable réutilisable expose `modifier: Modifier = Modifier`.
- Toutes les chaînes visibles sont dans `strings.xml` (avec pluriels).
- Aucune persistance : ni base de données, ni DataStore, ni SharedPreferences, ni cache HTTP disque.

---

## Choix techniques

**Pagination (dans `ShowListViewModel`)** : page courante, nombre total de pages et liste cumulée sont gardés dans le ViewModel. Une seule requête à la fois (`loadJob`), donc aucun appel en double pendant un chargement ; la page suivante n’est jamais demandée au-delà de `pages`. La liste est dédoublonnée par `id`, ce qui évite aussi un crash de la grille (deux items avec la même `key`). La grille déclenche `loadNextPage()` quand le dernier élément visible approche du bas (`snapshotFlow` sur `layoutInfo`).

**Recherche** : le texte saisi est conservé dans le ViewModel (`mutableStateOf`, recommandé pour un champ texte). Une nouvelle recherche annule la requête en cours et repart de la page 1. La recherche en direct attend 500 ms après la dernière frappe et ignore les saisies d’une seule lettre ; la touche « Rechercher » du clavier lance la recherche tout de suite.

**Erreurs** : le Repository renvoie un `Result<T>` (en laissant passer l’annulation de coroutine). Les exceptions sont traduites en messages clairs : pas de connexion, délai dépassé, serveur indisponible, données illisibles, série introuvable.

**Description** : `HtmlCleaner` (Kotlin pur, testé) supprime les balises, garde les sauts de ligne et décode les entités HTML.

**Dates** : `DateFormatter` accepte les différents formats de l’API, affiche les dates dans la langue de l’appareil (« 11 oct. 2012 ») et convertit les heures GMT des épisodes dans le fuseau local. `SimpleDateFormat` est utilisé car `java.time` demande l’API 26 (minSdk = 24).

**Respect de l’API** : un seul appel par page, rien en boucle, rien à la recomposition ; les données survivent à la rotation grâce aux ViewModels.

---

## Bonus réalisés

| Bonus | Réalisation |
|---|---|
| Recherche « en direct » avec debounce | `debounce` de 500 ms sur le flux de saisie, `distinctUntilChanged`, 2 lettres minimum |
| Tirer pour rafraîchir | `PullToRefreshBox` ; en cas d’échec, la liste reste affichée et une Snackbar prévient |
| Mise en page tablette / paysage | à partir de 720 dp de large, liste et fiche côte à côte (`ShowListDetailLayout`), série sélectionnée surlignée, retour système qui ferme la fiche |
| Animations soignées | transitions glissées entre écrans, `animateItem()` sur la grille, `AnimatedContent` entre les états, `AnimatedVisibility` du bouton effacer, cartes squelette, synopsis qui se déplie (`animateContentSize`) |
| Injection de dépendances avec Hilt | non réalisé (injection manuelle par `ViewModelProvider.Factory`) |

---

## Tests

Tests unitaires JVM dans `app/src/test` (`./gradlew testDebugUnitTest`) :

- `ShowListViewModelTest` : première page, arrêt à la dernière page, aucun doublon, aucun appel en double, recherche depuis la page 1, retour aux populaires, liste vide, erreur puis « Réessayer » (fausse API, temps virtuel des coroutines).
- `JsonParsingTest` : `total` en chaîne, `end_date` null, `runtime` numérique, `tvShow: []`.
- `ShowDetailMapperTest`, `HtmlCleanerTest`, `DateFormatterTest`.

`@Preview` disponibles : carte de série (clair et sombre), état d’erreur, état vide, chargement, liste complète, fiche détaillée (clair, sombre, erreur), panneau tablette vide.

---

## Compiler et installer

Prérequis : Android Studio récent (Ladybug ou plus), JDK 17, SDK Android 35.

1. Cloner le dépôt puis l’ouvrir dans Android Studio (**File › Open**).
2. Laisser Gradle se synchroniser (**Sync Now**).
3. Lancer sur un émulateur ou un téléphone (API 24 minimum) avec ▶.

En ligne de commande : `./gradlew assembleDebug` produit `app/build/outputs/apk/debug/app-debug.apk`.

**Intégration continue** : le workflow `.github/workflows/android.yml` compile l’APK à chaque push et le joint au build (onglet **Actions**). Pousser un tag publie automatiquement l’APK dans une release :

```bash
git tag v1.0.0
git push origin v1.0.0
```

---

## Répartition du travail

| Membre | Contributions |
|---|---|
| Rayan GARCH | Étape 0 (inspection JSON), couche `data` (modèles, Retrofit, Repository), écran liste : grille, pagination, recherche et debounce, tests du ViewModel |
| Ilyasse Dounia | Navigation typée, écran fiche détaillée (stickyHeader, galerie, prochain épisode), thème Material 3, mise en page tablette, animations, README et vidéo |

---

## Crédits

- Données : [EpisoDate API](https://www.episodate.com/api).
- Icônes : Material Icons (licence Apache 2.0).
