package quiz;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuestionBank {
    private List<Question> questions;

    public QuestionBank() {
        questions = new ArrayList<>();
        chargerQuestions();
    }

    private void chargerQuestions() {
        // Catégorie Linux
        questions.add(new Question("Quelle commande affiche le contenu d'un répertoire ?", new String[]{"ls", "cd", "pwd", "mkdir"}, 'A', "Linux"));
        questions.add(new Question("Quel répertoire contient les fichiers de configuration ?", new String[]{"bin", "etc", "home", "var"}, 'B', "Linux"));
        questions.add(new Question("Quelle commande change les permissions ?", new String[]{"chown", "chmod", "chgrp", "umask"}, 'B', "Linux"));
        questions.add(new Question("Que fait la commande ps aux ?", new String[]{"Affiche les processus", "Affiche l'espace disque", "Liste les utilisateurs", "Affiche la mémoire"}, 'A', "Linux"));

        // Catégorie Git
        questions.add(new Question("Quelle commande clone un dépôt ?", new String[]{"git pull", "git clone", "git fetch", "git remote"}, 'B', "Git"));
        questions.add(new Question("Quelle commande crée une branche et bascule dessus ?", new String[]{"git branch n", "git checkout -b n", "git merge n", "git switch n"}, 'B', "Git"));
        questions.add(new Question("À quoi sert le .gitignore ?", new String[]{"Exclure des fichiers", "Supprimer des fichiers", "Crypter des fichiers", "Fusionner des branches"}, 'A', "Git"));
        questions.add(new Question("Quelle commande fusionne la branche feature ?", new String[]{"git merge feature", "git rebase feature", "git checkout feature", "git push feature"}, 'A', "Git"));

        // Catégorie Jenkins
        questions.add(new Question("Quel fichier décrit le pipeline Jenkins ?", new String[]{"pom.xml", "Jenkinsfile", "build.gradle", "docker-compose.yml"}, 'B', "Jenkins"));
        questions.add(new Question("Quel bloc contient les étapes du pipeline ?", new String[]{"agent", "stages", "post", "environment"}, 'B', "Jenkins"));
        questions.add(new Question("Qu'est-ce qu'un webhook ?", new String[]{"Script de déploiement", "Déclencheur auto de build", "Plugin de tests", "Sauvegarde auto"}, 'B', "Jenkins"));
        questions.add(new Question("Que se passe-t-il si l'étape test échoue ?", new String[]{"Le pipeline continue", "Le déploiement est bloqué", "L'étape suivante est ignorée", "Jenkins redémarre"}, 'B', "Jenkins"));

        // Catégorie Docker
        questions.add(new Question("Quelle commande construit une image ?", new String[]{"docker run", "docker build", "docker pull", "docker create"}, 'B', "Docker"));
        questions.add(new Question("Différence entre image et conteneur ?", new String[]{"Aucune", "Modèle statique vs instance", "Fichier vs processus", "Image s'exécute"}, 'B', "Docker"));
        questions.add(new Question("Comment conserver les scores hors du conteneur ?", new String[]{"Volume Docker", "Modifier Dockerfile", "Supprimer conteneur", "docker commit"}, 'A', "Docker"));
        questions.add(new Question("Quelle commande liste les conteneurs actifs ?", new String[]{"docker images", "docker ps", "docker logs", "docker exec"}, 'B', "Docker"));

        // Catégorie DevOps
        questions.add(new Question("Que signifie CI/CD ?", new String[]{"Continuous Integration/Delivery", "Code Integration/Deploy", "Central Infra/Cloud Data", "Continuous Inspect/Debug"}, 'A', "DevOps"));
        questions.add(new Question("Première étape de la chaîne DevOps ?", new String[]{"BUILD", "PLAN", "TEST", "DEPLOY"}, 'B', "DevOps"));
        questions.add(new Question("Objectif principal d'un pipeline CI/CD ?", new String[]{"Remplacer devs", "Automatiser build/tests/deploy", "Supprimer tests", "Réduire commits"}, 'B', "DevOps"));
        questions.add(new Question("Si un test échoue, on doit ?", new String[]{"Déployer quand même", "Bloquer et corriger", "Ignorer le test", "Supprimer le test"}, 'B', "DevOps"));
    }

    public List<Question> getQuestionsParCategorie(String categorie) {
        if (categorie.equalsIgnoreCase("Général")) {
            List<Question> copie = new ArrayList<>(questions);
            Collections.shuffle(copie);
            return copie.subList(0, 10); // Retourne 10 questions au hasard
        } else {
            List<Question> filtrees = new ArrayList<>();
            for (Question q : questions) {
                if (q.getCategorie().equalsIgnoreCase(categorie)) {
                    filtrees.add(q);
                }
            }
            return filtrees;
        }
    }
}
