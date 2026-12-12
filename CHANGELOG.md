# Changelog

Toutes les modifications notables de ce projet sont documentées dans ce fichier.
Format inspiré de [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/), versions selon le [versionnage sémantique](https://semver.org/lang/fr/).

## [1.1.0] - 2026-12-12

### Ajouté
- Récapitulatif de fin de partie : liste des questions ratées avec leur bonne réponse.
- Journalisation (étape MONITOR) : démarrage, début et fin de partie, choix invalides, erreurs.
  Les journaux sont écrits sur la sortie d'erreur (`docker logs`) et dans `data/devopsquiz.log` (volume Docker).
- Avertissement journalisé pour chaque ligne corrompue du fichier des scores.
- 2 tests JUnit supplémentaires (récapitulatif, format des journaux).

### Modifié
- Les erreurs de lecture ou d'écriture des scores sont journalisées en `ERROR` avec le chemin du fichier.

## [1.0.0] - 2026-12-12

Première version stable.

### Ajouté
- Menu principal : commencer un quiz, consulter les règles, afficher les meilleurs scores, quitter.
- 50 questions, 10 par catégorie (Linux, Git, Jenkins, Docker, DevOps), 4 choix et une seule bonne réponse (F1).
- Choix d'une catégorie ou d'un quiz général, 10 questions tirées au hasard (F2).
- Score : 1 point par bonne réponse, note sur 10, pourcentage et message de fin (F3).
- Sauvegarde du pseudonyme, du score et de la date dans `data/scores.txt`, classement des meilleurs scores (F4).
- Gestion des saisies incorrectes et de la fin d'entrée sans arrêt brutal (F5).
- Options `--version` et `--healthcheck` (vérification non interactive pour le pipeline).
- 13 tests JUnit 5 exécutés avec JUnit Platform Console Standalone (sans Maven).
- Jenkinsfile : BUILD (javac), TEST (JUnit), RELEASE (image Docker), VERIFY, DEPLOY.
- Dockerfile basé sur `eclipse-temurin:21-jre`, volume `/app/data` pour les scores.

### Corrigé (par rapport au prototype initial)
- Deux `Scanner` étaient ouverts sur `System.in` : saisies perdues et plantage `NoSuchElementException` sans terminal interactif.
- Une catégorie ne proposait que 4 questions au lieu de 10.
- Les scores étaient écrits hors du volume Docker et étaient donc perdus à la recréation du conteneur.
- `.gitignore` était un dossier au lieu d'un fichier ; les `.class` étaient versionnés.
