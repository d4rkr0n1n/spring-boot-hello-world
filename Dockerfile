FROM maven
# Set by the release workflow from the git tag (e.g. 0.3.0); local builds keep the default.
ARG VERSION=0.0.0-SNAPSHOT
WORKDIR /app
COPY . .
RUN mvn package -DskipTests -Drevision=${VERSION}
EXPOSE 8080
CMD ["java", "-jar", "target/app.jar"]
