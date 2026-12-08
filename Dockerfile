FROM maven
WORKDIR /app
COPY . .
RUN mvn package -DskipTests
EXPOSE 8080
CMD ["java", "-jar", "target/sample-0.0.1-SNAPSHOT.jar"]