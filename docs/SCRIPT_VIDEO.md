# Plan de la vidéo de démonstration (2 à 3 min)

Enregistrement : Android Studio › émulateur › bouton « Screen record » (ou `adb shell screenrecord`).

| Temps | À montrer | À dire (en bref) |
|---|---|---|
| 0:00 – 0:15 | Lancement de l’app, cartes squelette puis grille | « SeriesTrack, Compose + Material 3, données EpisoDate. » |
| 0:15 – 0:40 | Défiler jusqu’en bas : indicateur, page suivante | « Pagination dans le ViewModel, sans doublon ni dépassement de `pages`. » |
| 0:40 – 0:55 | Tirer pour rafraîchir | Bonus pull-to-refresh |
| 0:55 – 1:20 | Taper « arrow » sans valider (debounce), puis défiler les résultats | « Recherche en direct, repart de la page 1. » |
| 1:20 – 1:30 | Taper « zzzzz » : état « Aucun résultat » | |
| 1:30 – 1:40 | Bouton effacer : retour aux populaires | |
| 1:40 – 2:20 | Ouvrir une série en cours (ex. une série avec prochain épisode) : image, infos, genres, prochain épisode, synopsis « Lire la suite », galerie plein écran, épisodes avec en-têtes collants | « Fiche chargée par le permalink de la route typée. » |
| 2:20 – 2:30 | Bouton retour | |
| 2:30 – 2:45 | Mode avion puis « Réessayer » | Gestion des erreurs |
| 2:45 – 3:00 | Rotation en paysage / émulateur tablette : liste + fiche côte à côte | Bonus tablette, animations |
