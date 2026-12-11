# Utiliser une image de base Java légère
FROM openjdk:17-alpine

# Définir le dossier de travail dans le conteneur
WORKDIR /app

# Copier le code source et les fichiers de configuration
COPY src /app/src
COPY lib /app/lib

# Compiler l'application à l'intérieur du conteneur
# On crée le dossier build/classes et on compile avec javac
RUN mkdir -p build/classes && javac -d build/classes src/quiz/*.java

# Créer un volume pour conserver le fichier scores.txt en dehors du conteneur
VOLUME /app/data

# Commande exécutée au démarrage du conteneur
CMD ["java", "-cp", "build/classes", "quiz.DevOpsQuizApp"]