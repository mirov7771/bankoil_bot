# Этап сборки
FROM gradle:8.4-jdk21-alpine AS build

WORKDIR /app

# Копируем только необходимые файлы для сборки
COPY build.gradle.kts settings.gradle.kts ./
COPY gradle ./gradle
COPY gradlew ./
RUN chmod +x gradlew

# Скачиваем зависимости
RUN ./gradlew dependencies --no-daemon

# Копируем исходный код и собираем JAR
COPY src ./src
RUN ./gradlew bootJar --no-daemon

# Этап запуска
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Копируем собранный JAR из этапа сборки
COPY --from=build /app/build/libs/*.jar app.jar

# Открываем порт 8080
EXPOSE 8080

# Запускаем приложение
ENTRYPOINT ["java", "-jar", "app.jar"]
