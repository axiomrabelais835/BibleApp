# BibleApp - TP Noté Licence 3

Projet d'application Android biblique développée avec Jetpack Compose et Material Design 3.

## Membres du groupe
- **Rabelais** (ALLOMAVO Rabelais) - Branche `feature/Rabelais`
- **Elisee** (SEKE Elisée) - Branche `feature/Elisee`
- **Kyria** (SANGA Kyrielle) - Branche `feature/Kyria`
- **Lize** (AKPLOGAN Lize) - Branche `feature/Lize`

## Répartition des tâches
- **Rabelais (Fondation du projet)** :
  - Configuration de Jetpack Compose & Material 3 dans Gradle.
  - Ressources de chaînes (`res/values/strings.xml`) avec versets en français (Louis Segond 1910).
  - Modèle de données (`model/Verse.kt` et `model/VerseData.kt`).
  - Composants de base Atomes (`ui/atoms/` : `VerseReferenceBadge`, `VerseBodyText`, `ActionIconAtom`).
  - Thème Material 3 (`ui/theme/`).
  - Documentation du projet (`README.md`).
- **Elisee (Molécules UI)** :
  - Création des composants molécules dans `ui/molecules/` (cartes de versets, barres d'actions).
- **Kyria (Composants UI)** :
  - Création des composants de liste et de filtres dans `ui/components/`.
- **Lize (Écrans & Intégration)** :
  - Assemblage des écrans dans `ui/screens/` et intégration de la vue principale dans `MainActivity.kt`.

## Capture d'écran finale
<img width="741" height="617" alt="image" src="https://github.com/user-attachments/assets/dd66f7e3-1ba6-42ff-aaa4-d0c83b05dee9" />


