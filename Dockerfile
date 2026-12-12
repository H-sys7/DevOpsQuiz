# Image d'exécution de DevOpsQuiz.
# L'application est compilée ET testée par Jenkins (étapes BUILD et TEST) ; l'image ne contient
# que les classes compilées (build/classes) : on livre exactement ce qui a été testé.
#
#   Compiler d'abord :  javac --release 17 -encoding UTF-8 -d build/classes src/quiz/*.java
#   Construire       :  docker build -t devopsquiz:1.0.0 .
#   Jouer            :  docker run -it --rm -v devopsquiz-data:/app/data devopsquiz:1.0.0

# JRE 21 officielle (Eclipse Temurin). L'ancienne image openjdk:17-alpine est dépréciée.
FROM eclipse-temurin:21-jre
LABEL org.opencontainers.image.authors="Sanabel ABDELQADER, Hachim BAYO"

LABEL org.opencontainers.image.title="DevOpsQuiz" \
      org.opencontainers.image.description="Quiz informatique en console (Linux, Git, Jenkins, Docker, DevOps)"

# UTF-8 pour afficher correctement les accents ; dossier des scores et des journaux
ENV LANG=C.UTF-8 \
    DEVOPSQUIZ_DATA_DIR=/app/data

WORKDIR /app

COPY build/classes /app/classes
RUN mkdir -p /app/data

# Les scores sont conservés hors du conteneur : monter un volume sur /app/data
VOLUME ["/app/data"]

# Vérification de fonctionnement non interactive (visible dans « docker ps » : healthy / unhealthy)
HEALTHCHECK --interval=30s --timeout=10s --start-period=10s --retries=3 \
    CMD ["java", "-cp", "/app/classes", "quiz.DevOpsQuizApp", "--healthcheck"]

# ENTRYPOINT permet de passer des options : docker run devopsquiz:1.0.0 --healthcheck
ENTRYPOINT ["java", "-cp", "/app/classes", "quiz.DevOpsQuizApp"]
