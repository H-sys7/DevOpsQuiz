// Pipeline CI/CD DevOpsQuiz : BUILD -> TEST -> RELEASE (image Docker) -> VERIFY -> DEPLOY
// Sans Maven : compilation avec javac, tests avec JUnit Platform Console Standalone.
// Si une étape échoue (compilation ou test), les suivantes ne s'exécutent pas :
// aucune version défaillante n'est déployée.

pipeline {
    agent any

    // Déclenchement automatique : Jenkins interroge GitHub toutes les minutes et lance
    // le pipeline dès qu'un nouveau commit est poussé (mécanisme équivalent au webhook,
    // utilisable même si Jenkins tourne en local et n'est pas joignable depuis GitHub).
    // Si un webhook GitHub est configuré (voir README), il déclenche le build immédiatement.
    triggers {
        pollSCM('* * * * *')
    }

    options {
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    environment {
        JUNIT_JAR      = 'lib/junit-platform-console-standalone-1.10.2.jar'
        IMAGE_NAME     = 'devopsquiz'
        CONTAINER_NAME = 'devopsquiz'
        DATA_VOLUME    = 'devopsquiz-data'
    }

    stages {
        stage('BUILD - Compilation javac') {
            steps {
                sh 'java -version && javac -version'
                sh 'rm -rf build && mkdir -p build/classes'
                sh 'javac --release 17 -encoding UTF-8 -d build/classes src/quiz/*.java'
                script {
                    env.APP_VERSION = sh(script: 'java -cp build/classes quiz.DevOpsQuizApp --version',
                                         returnStdout: true).trim()
                    currentBuild.displayName = "#${env.BUILD_NUMBER} - v${env.APP_VERSION}"
                }
                echo "Version compilée : ${env.APP_VERSION}"
            }
        }

        stage('TEST - Tests JUnit') {
            steps {
                sh 'mkdir -p build/test-classes'
                sh 'javac --release 17 -encoding UTF-8 -cp "build/classes:$JUNIT_JAR" -d build/test-classes test/quiz/*.java'
                // Code de retour non nul si un test échoue -> le pipeline s'arrête ici
                sh 'java -jar "$JUNIT_JAR" execute --class-path "build/classes:build/test-classes" --scan-class-path --fail-if-no-tests --reports-dir build/test-reports --details=tree'
            }
            post {
                always {
                    junit testResults: 'build/test-reports/*.xml', allowEmptyResults: true
                }
            }
        }

        stage('RELEASE - Image Docker') {
            steps {
                sh 'docker build -t "$IMAGE_NAME:$APP_VERSION" -t "$IMAGE_NAME:latest" .'
                sh 'docker image ls "$IMAGE_NAME"'
            }
        }

        stage('VERIFY - Vérification non interactive') {
            steps {
                // 1) Auto-vérification de l'application dans un conteneur jetable
                sh 'docker run --rm "$IMAGE_NAME:$APP_VERSION" --healthcheck'
                // 2) Le menu s'affiche et l'option 4 (Quitter) fonctionne sans terminal interactif
                sh 'printf "4\\n" | docker run --rm -i "$IMAGE_NAME:$APP_VERSION" | tee build/smoke-test.txt'
                sh 'grep -q "DEVOPS QUIZ" build/smoke-test.txt && grep -q "Merci" build/smoke-test.txt'
            }
        }

        stage('DEPLOY - Conteneur Docker') {
            steps {
                sh 'docker volume create "$DATA_VOLUME"'
                sh 'docker rm -f "$CONTAINER_NAME" || true'
                // -dit : détaché + terminal interactif (jeu en console) ; volume pour conserver les scores
                sh 'docker run -dit --name "$CONTAINER_NAME" --restart unless-stopped -v "$DATA_VOLUME:/app/data" "$IMAGE_NAME:$APP_VERSION"'
                sh 'sleep 5'
                sh 'docker inspect -f "{{.State.Running}}" "$CONTAINER_NAME" | grep -q true'
                sh 'docker ps --filter "name=$CONTAINER_NAME"'
                sh 'docker logs --tail 20 "$CONTAINER_NAME"'
            }
        }
    }

    post {
        success {
            echo "Pipeline réussi : DevOpsQuiz v${env.APP_VERSION} est déployé (conteneur ${env.CONTAINER_NAME})."
            echo "Pour jouer : docker attach ${env.CONTAINER_NAME}   (se détacher : Ctrl+P puis Ctrl+Q)"
        }
        failure {
            echo 'Pipeline en échec : le déploiement est bloqué, la version précédente reste en service.'
        }
    }
}
