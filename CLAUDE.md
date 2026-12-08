# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

A minimal Spring Boot 4.2 "hello world" service (Java 27, Maven) that exposes `GET /hello` → `"Hello World !!!"`. It is containerized and deployed to Render (link in README). Base package: `io.d4rkr0n1n.sample`.

## Commands

There is no Maven wrapper (`mvnw`) in the repo; a local `mvn` and JDK 27 are required.

```sh
mvn spring-boot:run                       # run locally on :8080 (devtools enabled for hot restart)
mvn package                               # build target/sample-0.0.1-SNAPSHOT.jar (runs tests)
mvn test                                  # run all tests
mvn test -Dtest=SampleApplicationTests    # single test class
mvn test -Dtest=SampleApplicationTests#contextLoads   # single test method
docker build -t sample . && docker run -p 8080:8080 sample
```

No linter or formatter is configured.

## Architecture notes

- Dependencies include `spring-boot-starter-actuator` and `spring-boot-starter-data-rest` alongside webmvc, so actuator endpoints (e.g. `/actuator/health`) and a Spring Data REST root are exposed in addition to `/hello`. Data REST currently has no repositories.
- Tests are a single `@SpringBootTest` context-load smoke test.
- **Dockerfile** builds inside the image (`FROM maven`, `mvn package -DskipTests`) and runs the jar by its hard-coded name `target/sample-0.0.1-SNAPSHOT.jar`. Changing `artifactId` or `version` in `pom.xml` requires updating the Dockerfile `CMD`.

## CI/CD (`.github/workflows/`)

- `docker-publish.yml` ("Build and Deploy"): on push/PR to `main`, `v*.*.*` tags, and a daily cron, builds the Docker image; on non-PR events pushes it to `ghcr.io/<owner>/<repo>` and signs it with cosign. Note the image build skips tests, so CI does not run `mvn test`.
- `release.yml`: on push to `main`, reserves a git tag `vMAJOR.MINOR.PATCH` (each part a single digit 0–9, carries over; MAJOR past 9 fails the run; older 4-part tags like `v0.0.1.1` are ignored). Runs only on `main` (the `dev` branch is not used): each run bumps MINOR, resets PATCH, and creates a release marked Latest. Tag pushes act as an atomic lock so parallel runs never claim the same version; a `promote-latest` job then re-marks the highest main release as Latest.
- Dependabot updates Maven and GitHub Actions dependencies daily.
