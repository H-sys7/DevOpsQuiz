package quiz;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Banque de questions : 10 questions par catégorie (50 au total),
 * ce qui permet de jouer 10 questions aussi bien en mode catégorie qu'en quiz général.
 */
public class QuestionBank {
    public static final String GENERAL = "Général";
    public static final List<String> CATEGORIES =
            List.of("Linux", "Git", "Jenkins", "Docker", "DevOps");

    private final List<Question> questions = new ArrayList<>();

    public QuestionBank() {
        chargerQuestions();
    }

    private void ajouter(String categorie, String enonce, char reponse,
                         String a, String b, String c, String d) {
        questions.add(new Question(enonce, new String[]{a, b, c, d}, reponse, categorie));
    }

    private void chargerQuestions() {
        // ---------- Linux ----------
        ajouter("Linux", "Quelle commande permet d'afficher le contenu d'un répertoire sous Linux ?", 'A',
                "ls", "cd", "pwd", "mkdir");
        ajouter("Linux", "Quel répertoire contient traditionnellement les fichiers de configuration système ?", 'B',
                "/bin", "/etc", "/home", "/var");
        ajouter("Linux", "Quelle commande permet de changer les permissions d'un fichier ?", 'B',
                "chown", "chmod", "chgrp", "umask");
        ajouter("Linux", "Que fait la commande ps aux ?", 'D',
                "Affiche la mémoire disponible", "Affiche l'espace disque utilisé",
                "Liste les utilisateurs connectés", "Affiche les processus en cours d'exécution");
        ajouter("Linux", "Quelle commande affiche le répertoire courant ?", 'B',
                "cd", "pwd", "ls -l", "whoami");
        ajouter("Linux", "Quelle commande recherche un motif de texte dans un fichier ?", 'C',
                "find", "sort", "grep", "cut");
        ajouter("Linux", "Quelle commande affiche les dernières lignes d'un fichier (par exemple un log) ?", 'D',
                "head", "cat", "less", "tail");
        ajouter("Linux", "Quelle commande installe un paquet sous Ubuntu ?", 'A',
                "sudo apt install", "sudo yum get", "sudo pkg add", "sudo dnf get");
        ajouter("Linux", "Avec chmod 755, quels droits a le propriétaire du fichier ?", 'B',
                "Lecture seule", "Lecture, écriture et exécution", "Écriture seule", "Aucun droit");
        ajouter("Linux", "Quel symbole redirige la sortie d'une commande vers un fichier en l'écrasant ?", 'C',
                "|", ">>", ">", "<");

        // ---------- Git / GitHub ----------
        ajouter("Git", "Quelle commande permet de cloner un dépôt distant ?", 'B',
                "git pull", "git clone", "git fetch", "git remote");
        ajouter("Git", "Quelle commande crée une nouvelle branche et bascule dessus ?", 'C',
                "git branch nouvelle", "git merge nouvelle", "git checkout -b nouvelle", "git switch nouvelle");
        ajouter("Git", "À quoi sert un fichier .gitignore ?", 'A',
                "À exclure des fichiers du suivi Git", "À supprimer des fichiers du dépôt",
                "À crypter les fichiers sensibles", "À fusionner automatiquement les branches");
        ajouter("Git", "Quelle commande fusionne la branche feature dans la branche courante ?", 'A',
                "git merge feature", "git rebase feature", "git checkout feature", "git push feature");
        ajouter("Git", "Quelle commande enregistre les modifications indexées dans l'historique local ?", 'C',
                "git add", "git push", "git commit", "git save");
        ajouter("Git", "Quelle commande envoie les commits locaux vers le dépôt distant ?", 'A',
                "git push", "git pull", "git fetch", "git send");
        ajouter("Git", "Quelle commande affiche l'état des fichiers (modifiés, indexés, non suivis) ?", 'D',
                "git log", "git show", "git diff --stat", "git status");
        ajouter("Git", "Quelle commande crée une étiquette de version comme v1.0.0 ?", 'B',
                "git branch v1.0.0", "git tag v1.0.0", "git release v1.0.0", "git version v1.0.0");
        ajouter("Git", "Quelle commande affiche l'historique des commits ?", 'C',
                "git history", "git status", "git log", "git diff");
        ajouter("Git", "Que fait la commande git pull ?", 'B',
                "Elle envoie les commits locaux", "Elle récupère et fusionne les modifications distantes",
                "Elle supprime la branche distante", "Elle crée un nouveau dépôt");

        // ---------- Jenkins ----------
        ajouter("Jenkins", "Quel fichier décrit le pipeline d'intégration continue dans Jenkins ?", 'D',
                "pom.xml", "docker-compose.yml", "build.gradle", "Jenkinsfile");
        ajouter("Jenkins", "Dans un Jenkinsfile, quel bloc contient les étapes du pipeline ?", 'A',
                "stages", "agent", "post", "environment");
        ajouter("Jenkins", "Qu'est-ce qu'un webhook GitHub configuré pour Jenkins ?", 'B',
                "Un script de déploiement", "Un déclencheur automatique de build lors d'un push",
                "Un plugin de tests", "Une sauvegarde automatique du dépôt");
        ajouter("Jenkins", "Que se passe-t-il si l'étape de test échoue dans un pipeline ?", 'B',
                "Le pipeline continue normalement", "Le pipeline est bloqué et le déploiement n'a pas lieu",
                "Le pipeline ignore l'étape suivante", "Jenkins redémarre automatiquement");
        ajouter("Jenkins", "Quel est le rôle principal de Jenkins ?", 'A',
                "Serveur d'automatisation CI/CD", "Système de gestion de versions",
                "Moteur de conteneurs", "Base de données");
        ajouter("Jenkins", "Sur quel port Jenkins écoute-t-il par défaut ?", 'B',
                "80", "8080", "3306", "22");
        ajouter("Jenkins", "Dans un Jenkinsfile déclaratif, que définit le bloc agent ?", 'C',
                "Les variables d'environnement", "Les notifications",
                "Où s'exécute le pipeline", "La liste des tests");
        ajouter("Jenkins", "Quel bloc s'exécute après les étapes, en cas de succès ou d'échec ?", 'D',
                "stages", "steps", "agent", "post");
        ajouter("Jenkins", "Quel déclencheur permet à Jenkins de surveiller périodiquement le dépôt Git ?", 'A',
                "pollSCM", "cronGit", "watchRepo", "gitHook");
        ajouter("Jenkins", "Que contient un bloc steps dans un Jenkinsfile ?", 'B',
                "La liste des plugins", "Les commandes exécutées par une étape",
                "Les identifiants GitHub", "Les tags Git");

        // ---------- Docker ----------
        ajouter("Docker", "Quelle commande construit une image Docker à partir d'un Dockerfile ?", 'D',
                "docker run", "docker create", "docker pull", "docker build");
        ajouter("Docker", "Quelle est la différence entre une image et un conteneur Docker ?", 'B',
                "Aucune, ce sont des synonymes",
                "L'image est un modèle statique, le conteneur est une instance en exécution",
                "Le conteneur est un fichier, l'image est un processus",
                "L'image s'exécute, le conteneur est stocké");
        ajouter("Docker", "Comment conserver les scores hors du conteneur Docker ?", 'A',
                "En utilisant un volume Docker", "En modifiant le Dockerfile",
                "En supprimant le conteneur", "En utilisant docker commit");
        ajouter("Docker", "Quelle commande affiche les conteneurs en cours d'exécution ?", 'B',
                "docker images", "docker ps", "docker logs", "docker exec");
        ajouter("Docker", "Quel fichier décrit la construction d'une image Docker ?", 'B',
                "Jenkinsfile", "Dockerfile", "docker.json", "Makefile");
        ajouter("Docker", "Quelle commande affiche les journaux d'un conteneur ?", 'C',
                "docker ps", "docker inspect", "docker logs", "docker top");
        ajouter("Docker", "Quelle instruction d'un Dockerfile définit l'image de base ?", 'D',
                "RUN", "COPY", "CMD", "FROM");
        ajouter("Docker", "Quelle option de docker run monte un volume ?", 'A',
                "-v", "-p", "-d", "-e");
        ajouter("Docker", "Quelle commande arrête un conteneur en cours d'exécution ?", 'B',
                "docker rm", "docker stop", "docker rmi", "docker pause");
        ajouter("Docker", "Que deviennent les données écrites dans un conteneur (hors volume) après docker rm ?", 'C',
                "Elles sont enregistrées dans l'image", "Elles sont envoyées sur Docker Hub",
                "Elles sont perdues", "Elles sont copiées sur l'hôte");

        // ---------- DevOps ----------
        ajouter("DevOps", "Que signifie l'acronyme CI/CD ?", 'A',
                "Continuous Integration / Continuous Delivery (ou Deployment)",
                "Code Integration / Code Deployment",
                "Central Infrastructure / Cloud Data",
                "Continuous Inspection / Continuous Debugging");
        ajouter("DevOps", "Quelle est la première étape de la chaîne DevOps décrite dans le projet ?", 'C',
                "BUILD", "TEST", "PLAN", "DEPLOY");
        ajouter("DevOps", "Quel est l'objectif principal d'un pipeline CI/CD ?", 'B',
                "Remplacer les développeurs", "Automatiser compilation, tests et déploiement",
                "Supprimer les tests manuels", "Réduire le nombre de commits");
        ajouter("DevOps", "Que doit-on faire si un test échoue dans le pipeline ?", 'D',
                "Déployer quand même", "Supprimer le test", "Ignorer le test",
                "Bloquer le déploiement et corriger l'erreur");
        ajouter("DevOps", "Quelle étape suit BUILD dans la chaîne DevOps du projet ?", 'C',
                "PLAN", "DEPLOY", "TEST", "MONITOR");
        ajouter("DevOps", "À quoi sert l'étape MONITOR ?", 'B',
                "À écrire le code", "À superviser l'application et analyser ses journaux",
                "À créer les branches Git", "À compiler le code");
        ajouter("DevOps", "Selon le versionnage sémantique, que signale le passage de v1.0.0 à v1.1.0 ?", 'B',
                "Une correction de bug", "Une nouvelle fonctionnalité compatible",
                "Un changement incompatible", "Une version de test");
        ajouter("DevOps", "Quel est l'intérêt principal de l'intégration continue ?", 'A',
                "Détecter les erreurs tôt, à chaque modification", "Supprimer le besoin de tests",
                "Déployer sans contrôle", "Éviter d'utiliser Git");
        ajouter("DevOps", "Que favorise la culture DevOps ?", 'D',
                "Le cloisonnement des équipes", "La suppression des tests", "Les livraisons annuelles",
                "La collaboration entre développement et exploitation");
        ajouter("DevOps", "Quel outil de ce projet sert à conteneuriser et déployer l'application ?", 'C',
                "JUnit", "Git", "Docker", "javac");
    }

    /** Toutes les questions (copie non modifiable). */
    public List<Question> getToutesLesQuestions() {
        return Collections.unmodifiableList(questions);
    }

    /**
     * Convertit la saisie du joueur en nom de catégorie.
     * Accepte le numéro du menu (1 à 6) ou le nom (sans tenir compte de la casse ni des accents de "Général").
     *
     * @return le nom de la catégorie, {@link #GENERAL}, ou null si la saisie est invalide
     */
    public static String resoudreCategorie(String saisie) {
        if (saisie == null) {
            return null;
        }
        String s = saisie.trim();
        if (s.isEmpty()) {
            return null;
        }
        if (s.matches("\\d+")) {
            int numero = Integer.parseInt(s);
            if (numero >= 1 && numero <= CATEGORIES.size()) {
                return CATEGORIES.get(numero - 1);
            }
            return numero == CATEGORIES.size() + 1 ? GENERAL : null;
        }
        if (s.equalsIgnoreCase("general") || s.equalsIgnoreCase(GENERAL)) {
            return GENERAL;
        }
        if (s.equalsIgnoreCase("Git/GitHub") || s.equalsIgnoreCase("GitHub")) {
            return "Git";
        }
        for (String categorie : CATEGORIES) {
            if (categorie.equalsIgnoreCase(s)) {
                return categorie;
            }
        }
        return null;
    }

    /** Questions d'une catégorie donnée (ou toutes pour le quiz général). */
    public List<Question> getQuestionsParCategorie(String categorie) {
        if (GENERAL.equals(categorie)) {
            return new ArrayList<>(questions);
        }
        List<Question> filtrees = new ArrayList<>();
        for (Question q : questions) {
            if (q.getCategorie().equalsIgnoreCase(categorie)) {
                filtrees.add(q);
            }
        }
        return filtrees;
    }

    /** Tire au hasard {@code nombre} questions de la catégorie (ou moins s'il n'y en a pas assez). */
    public List<Question> tirerQuestions(String categorie, int nombre) {
        List<Question> candidates = getQuestionsParCategorie(categorie);
        Collections.shuffle(candidates);
        return new ArrayList<>(candidates.subList(0, Math.min(nombre, candidates.size())));
    }
}
