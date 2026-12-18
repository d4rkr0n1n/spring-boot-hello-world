# spring-boot-hello-world

[![Static Badge](https://img.shields.io/badge/Deployed%20_On-Render-black)](https://spring-boot-hello-world-main-k2cm.onrender.com)
[![Build and Deploy](https://github.com/d4rkr0n1n/spring-boot-hello-world/actions/workflows/docker-publish.yml/badge.svg)](https://github.com/d4rkr0n1n/spring-boot-hello-world/actions/workflows/docker-publish.yml)
[![Dependabot Updates](https://github.com/d4rkr0n1n/spring-boot-hello-world/actions/workflows/dependabot/dependabot-updates/badge.svg)](https://github.com/d4rkr0n1n/spring-boot-hello-world/actions/workflows/dependabot/dependabot-updates)

A minimal Spring Boot 4.2 "hello world" service (Java 27, Maven). It is containerized, published to GitHub Container Registry, and deployed to [Render](https://spring-boot-hello-world-main-k2cm.onrender.com).

## Endpoints

| Method | Path               | Response                                              |
| ------ | ------------------ | ----------------------------------------------------- |
| GET    | `/hello`           | `Hello World !!!`                                     |
| GET    | `/version`         | JSON with `name`, `version` and `buildTime`           |
| GET    | `/actuator/health` | Spring Boot Actuator health check                     |

Example:

```sh
$ curl localhost:8080/hello
Hello World !!!

$ curl localhost:8080/version
{"name":"sample","version":"0.3.0","buildTime":"2026-12-18T10:00:00Z"}
```

`/version` reads the build metadata written by Maven. When the app runs without it (for example straight from an IDE), it returns `{"version":"unknown"}`.

## Requirements

- JDK 27
- Maven (there is no Maven wrapper in the repo)
- Docker (optional, for container builds)

## Running locally

```sh
mvn spring-boot:run        # starts on http://localhost:8080 with devtools hot restart
```

## Building and testing

```sh
mvn package                                # builds target/app.jar and runs the tests
mvn package -Drevision=0.3.0               # builds with an explicit version
mvn test                                   # runs all tests
mvn test -Dtest=SampleApplicationTests     # runs a single test class
```

The jar is always named `target/app.jar`, whatever the version.

## Docker

```sh
docker build -t sample .
docker run -p 8080:8080 sample
```

Pass `--build-arg VERSION=0.3.0` to `docker build` to set the version reported by `/version`.

Released images are published to `ghcr.io/d4rkr0n1n/spring-boot-hello-world`, tagged with the release version (`X.Y.Z`) and `main` (the highest release). Images are signed with cosign.

## Versioning and releases

`pom.xml` never holds a real version: `<version>${revision}</version>` defaults to `0.0.0-SNAPSHOT`, and release builds pass `-Drevision=X.Y.Z`. Don't commit version bumps to `pom.xml`.

Releases are automated by GitHub Actions:

1. **Release** (`release.yml`) runs on every push to `main`. It reserves the next `vMAJOR.MINOR.PATCH` tag (each part a single digit; PATCH bumps each run and carries into MINOR and MAJOR) and creates a GitHub release.
2. **Build and Deploy** (`docker-publish.yml`) runs after each release. It builds and pushes the `X.Y.Z` image, then retags the highest release as `main`. It also rebuilds the highest release daily, and builds (without pushing) on pull requests.

Dependabot keeps Maven and GitHub Actions dependencies up to date.

## License

Released into the public domain under [The Unlicense](LICENSE).
