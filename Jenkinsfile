pipeline {
    agent any

    stages {
        stage('BUILD - Compilation') {
            steps {
                echo 'Compilation du code Java avec javac...'
                // Création du dossier et compilation
                sh 'mkdir -p build/classes'
                sh 'javac -d build/classes src/quiz/*.java'
            }
        }

        stage('TEST - Tests JUnit') {
            steps {
                echo 'Compilation et exécution des tests...'
                // Compilation des tests avec le JAR JUnit
                sh 'mkdir -p build/test-classes'
                sh 'javac -cp "build/classes:lib/junit-platform-console-standalone-1.10.2.jar" -d build/test-classes test/quiz/*.java'
                
                // Exécution des tests (bloquera le pipeline si un test échoue)
                sh 'java -jar lib/junit-platform-console-standalone-1.10.2.jar --class-path "build/classes:build/test-classes" --scan-class-path'
            }
        }

        stage('DEPLOY - Docker') {
            steps {
                echo 'Construction de l image Docker et déploiement...'
                // Construction de l'image
                sh 'docker build -t devopsquiz-app:v1.0.0 .'
                
                // Arrêt et suppression de l'ancien conteneur s'il existe
                sh 'docker stop devopsquiz-container || true'
                sh 'docker rm devopsquiz-container || true'
                
                // Lancement du nouveau conteneur avec le volume pour les scores
                // Note : -it est nécessaire pour une application en mode console
                sh 'docker run -d --name devopsquiz-container -v $(pwd)/data:/app/data devopsquiz-app:v1.0.0'
            }
        }
    }
    
    post {
        success {
            echo 'Pipeline réussi ! L application est déployée.'
        }
        failure {
            echo 'Le pipeline a échoué. Déploiement annulé.'
        }
    }
}