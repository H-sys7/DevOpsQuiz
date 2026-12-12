# DevOpsQuiz

Application Java en mode console qui évalue les connaissances sur **Linux, Git/GitHub, Jenkins, Docker et les principes DevOps**, accompagnée d'une chaîne CI/CD complète :
**PLAN → CODE → BUILD → TEST → RELEASE → DEPLOY → OPERATE → MONITOR**.

Mini-projet DevOps – L3 MIAGE APP. Équipe : **Sanabel ABDELQADER**, **Hachim BAYO**.

---

## 1. Fonctionnalités

| Réf. | Fonctionnalité |
|------|----------------|
| F1 | 50 questions (10 par catégorie : Linux, Git, Jenkins, Docker, DevOps), 4 choix A/B/C/D, une seule bonne réponse |
| F2 | Choix d'une catégorie ou d'un quiz général, puis 10 questions tirées au hasard |
| F3 | 1 point par bonne réponse, note sur 10, pourcentage et message de fin |
| F4 | Sauvegarde du pseudonyme, du score et de la date dans `data/scores.txt` |
| F5 | Saisies incorrectes redemandées, fin d'entrée gérée : l'application ne plante pas |

Menu principal :

```
DEVOPS QUIZ
1. Commencer un quiz
2. Consulter les règles
3. Afficher les meilleurs scores
4. Quitter
Votre choix :
```

## 2. Structure du dépôt

```
DevOpsQuiz/
├── src/quiz/                 Code source
│   ├── DevOpsQuizApp.java    Point d'entrée, menu, --version, --healthcheck
│   ├── Quiz.java             Déroulement d'une partie et calcul du score
│   ├── QuestionBank.java     Banque de 50 questions, catégories
│   ├── Question.java         Une question à 4 choix
│   ├── ScoreManager.java     Sauvegarde / lecture / classement des scores
│   └── Saisie.java           Lecture robuste du clavier
├── test/quiz/                Tests JUnit 5
├── lib/                      junit-platform-console-standalone-1.10.2.jar
├── Jenkinsfile               Pipeline CI/CD
├── Dockerfile                Image d'exécution
├── CHANGELOG.md              Historique des versions
└── README.md
```

## 3. Prérequis

Développé sous Ubuntu 26.04 (OpenJDK 25) et macOS. Jenkins et Docker tournent sous Ubuntu 26.04.

| Outil | Version testée | Installation |
|-------|----------------|--------------|
| JDK | 17 ou plus (testé avec OpenJDK 25) | `sudo apt install openjdk-21-jdk` |
| Git | 2.x | `sudo apt install git` |
| Docker | 24 ou plus (testé avec 29.1.3) | `sudo apt install docker.io` |
| Jenkins | LTS (testé avec 2.580.3) | voir section 7 |

Aucun Maven ni Gradle : la compilation se fait avec `javac`, les tests avec le JAR JUnit fourni dans `lib/`.

```bash
git clone https://github.com/H-sys7/DevOpsQuiz.git
cd DevOpsQuiz
```

## 4. Compiler et lancer avec javac / java

```bash
# Compilation : les .class sont rangés dans build/classes
mkdir -p build/classes
javac --release 17 -encoding UTF-8 -d build/classes src/quiz/*.java

# Lancer le jeu
java -cp build/classes quiz.DevOpsQuizApp

# Afficher la version / vérification non interactive
java -cp build/classes quiz.DevOpsQuizApp --version
java -cp build/classes quiz.DevOpsQuizApp --healthcheck
```

Les scores sont écrits dans `./data/scores.txt` (dossier modifiable avec la variable `DEVOPSQUIZ_DATA_DIR`).

## 5. Tests JUnit (sans Maven)

```bash
mkdir -p build/test-classes
javac --release 17 -encoding UTF-8 \
      -cp "build/classes:lib/junit-platform-console-standalone-1.10.2.jar" \
      -d build/test-classes test/quiz/*.java

java -jar lib/junit-platform-console-standalone-1.10.2.jar execute \
     --class-path "build/classes:build/test-classes" \
     --scan-class-path --reports-dir build/test-reports
```

Tests présents : bonne réponse, mauvaise réponse, calcul du score, catégorie valide, saisie invalide, plus des tests sur la banque de questions, la sauvegarde ou le classement des scores, les lignes corrompues et la vérification de fonctionnement.
Le code de retour est différent de 0 si un test échoue : c'est ce qui bloque le pipeline.

## 6. Docker

L'image contient uniquement les classes compilées : **il faut compiler avant de construire** (section 4).

```bash
docker build -t devopsquiz:1.0.0 -t devopsquiz:latest .

# Jouer (mode interactif obligatoire pour un jeu en console : -it)
docker volume create devopsquiz-data
docker run -it --rm -v devopsquiz-data:/app/data devopsquiz:latest

# Vérification non interactive (utilisée par le pipeline)
docker run --rm devopsquiz:latest --healthcheck
printf "4\n" | docker run --rm -i devopsquiz:latest
```

Les scores sont stockés dans le **volume nommé `devopsquiz-data`**, monté sur `/app/data` : ils survivent à la suppression et à la recréation du conteneur.

## 7. Pipeline Jenkins

### Installation de Jenkins (Ubuntu)

```bash
sudo wget -O /etc/apt/keyrings/jenkins-keyring.asc https://pkg.jenkins.io/debian-stable/jenkins.io-2023.key
echo "deb [signed-by=/etc/apt/keyrings/jenkins-keyring.asc] https://pkg.jenkins.io/debian-stable binary/" \
  | sudo tee /etc/apt/sources.list.d/jenkins.list > /dev/null
sudo apt update && sudo apt install -y fontconfig openjdk-21-jdk jenkins
sudo usermod -aG docker jenkins          # Jenkins doit pouvoir lancer docker
sudo systemctl restart jenkins
sudo cat /var/lib/jenkins/secrets/initialAdminPassword
```

Ouvrir http://localhost:8080 et installer les plugins suggérés (Git, Pipeline, JUnit).

### Création du job

1. *Nouvel item* → nom `DevOpsQuiz` → type **Pipeline**.
2. *Pipeline* → Definition : **Pipeline script from SCM** → SCM : **Git**.
3. Repository URL : `https://github.com/H-sys7/DevOpsQuiz.git` (dépôt public, sinon ajouter un identifiant GitHub avec un token).
4. Branch Specifier : `*/main` – Script Path : `Jenkinsfile`.
5. Enregistrer puis **Lancer un build** une première fois (cela active le déclencheur défini dans le Jenkinsfile).

### Étapes du pipeline

| Étape | Action |
|-------|--------|
| BUILD | `javac` → `build/classes`, lecture de la version (`--version`) |
| TEST | compilation des tests, exécution avec JUnit Platform Console, publication du rapport |
| RELEASE | `docker build` → images `devopsquiz:<version>` et `devopsquiz:latest` |
| VERIFY | `--healthcheck` et partie non interactive (choix 4) dans un conteneur jetable |
| DEPLOY | remplacement du conteneur `devopsquiz` (`-dit`, volume `devopsquiz-data`) |

Si BUILD ou TEST échoue, les étapes suivantes ne sont pas exécutées : **aucune version défaillante n'est déployée**, l'ancien conteneur reste en service.

### Déclenchement automatique

- **Mécanisme retenu : `pollSCM('* * * * *')`** dans le Jenkinsfile. Jenkins vérifie le dépôt chaque minute et lance le pipeline dès qu'un nouveau commit arrive sur `main`. Ce mécanisme fonctionne même quand Jenkins tourne en local, sans être joignable depuis Internet.
- **Webhook GitHub (si Jenkins est joignable)** : cocher *GitHub hook trigger for GITScm polling* dans le job, puis dans GitHub → *Settings → Webhooks* ajouter `http://<adresse-publique>:8080/github-webhook/` (type `application/json`, évènement *push*). En local, une adresse publique peut être obtenue avec un tunnel (`ngrok http 8080`).

## 8. Exploitation (OPERATE)

```bash
docker ps                                # conteneurs actifs (état + santé)
docker ps -a                             # tous les conteneurs
docker images devopsquiz                 # images et versions
docker attach devopsquiz                 # jouer dans le conteneur déployé (Ctrl+P puis Ctrl+Q pour se détacher)
docker stop devopsquiz                   # arrêter
docker start devopsquiz                  # redémarrer
docker restart devopsquiz
docker rm -f devopsquiz                  # supprimer le conteneur (le volume reste)
docker volume inspect devopsquiz-data
docker run --rm -v devopsquiz-data:/app/data alpine cat /app/data/scores.txt   # lire les scores
```

**Image et conteneur** : l'image est un modèle figé, en lecture seule, construit à partir du Dockerfile (système de base, JRE et classes compilées). Le conteneur est une instance de cette image en cours d'exécution, avec son propre processus et sa propre couche modifiable. On peut lancer plusieurs conteneurs à partir d'une même image. Ce qui est écrit dans un conteneur, hors volume, disparaît quand on le supprime : c'est pour cela que les scores sont placés dans un volume.

## 9. Supervision (MONITOR)

Depuis la v1.1.0, l'application journalise ses évènements au format `AAAA-MM-JJ HH:MM:SS [NIVEAU] message` :

| Niveau | Évènements |
|--------|-----------|
| INFO | démarrage (version, Java, dossier de données), début et fin de partie (joueur, catégorie, score), arrêt |
| WARN | choix de menu invalide, ligne corrompue dans `scores.txt`, entrée standard fermée |
| ERROR | échec de lecture ou d'écriture des scores, erreur inattendue (avec la pile d'appels) |

Les journaux sont écrits sur la sortie d'erreur, donc visibles avec `docker logs`, et dans `/app/data/devopsquiz.log`, dans le volume.

```bash
docker logs devopsquiz                   # journaux du conteneur
docker logs -f --tail 50 devopsquiz      # suivi en direct
docker logs devopsquiz 2>&1 | grep -E "WARN|ERROR"
docker exec devopsquiz tail -n 30 /app/data/devopsquiz.log
docker inspect --format '{{.State.Health.Status}}' devopsquiz
```

## 10. Branches et versions

- `main` : versions validées et déployées (tags `vX.Y.Z`).
- `develop` : intégration.
- `feature/...` : une branche par fonctionnalité, fusionnée dans `develop`.

Les versions sont décrites dans [CHANGELOG.md](CHANGELOG.md). La version affichée par l'application est la constante `VERSION` de `DevOpsQuizApp.java`. Elle sert aussi à étiqueter l'image Docker.
