# Image d'exécution de DevOpsQuiz

FROM eclipse-temurin:21-jre
LABEL org.opencontainers.image.authors="Sanabel ABDELQADER, Hachim BAYO"

LABEL org.opencontainers.image.title="DevOpsQuiz" \
      org.opencontainers.image.description="Quiz informatique en console (Linux, Git, Jenkins, Docker, DevOps)"

ENV LANG=C.UTF-8 \
    DEVOPSQUIZ_DATA_DIR=/app/data

WORKDIR /app

COPY build/classes /app/classes
RUN mkdir -p /app/data

VOLUME ["/app/data"]

HEALTHCHECK --interval=30s --timeout=10s --start-period=10s --retries=3 \
    CMD ["java", "-cp", "/app/classes", "quiz.DevOpsQuizApp", "--healthcheck"]

ENTRYPOINT ["java", "-cp", "/app/classes", "quiz.DevOpsQuizApp"]
