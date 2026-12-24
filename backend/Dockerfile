FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY . .
RUN sh ./mvnw -q -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/contact-*.jar app.jar
USER 1000
CMD ["java", "-jar", "app.jar"]
