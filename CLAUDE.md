# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

A minimal Spring Boot 4.2 "hello world" service (Java 27, Maven) that exposes `GET /hello` → `"Hello World !!!"`. It is containerized and deployed to Render (link in README). Base package: `io.d4rkr0n1n.sample`.

## Commands

There is no Maven wrapper (`mvnw`) in the repo; a local `mvn` and JDK 27 are required.

```sh
mvn spring-boot:run                       # run locally on :8080 (devtools enabled for hot restart)
mvn package                               # build target/app.jar (runs tests)
mvn package -Drevision=0.3.0              # build with an explicit version (as releases do)
mvn test                                  # run all tests
mvn test -Dtest=SampleApplicationTests    # single test class
mvn test -Dtest=SampleApplicationTests#contextLoads   # single test method
docker build -t sample . && docker run -p 8080:8080 sample   # add --build-arg VERSION=0.3.0 to set the version
```

No linter or formatter is configured.

## Architecture notes

- Dependencies include `spring-boot-starter-actuator` and `spring-boot-starter-data-rest` alongside webmvc, so actuator endpoints (e.g. `/actuator/health`) and a Spring Data REST root are exposed in addition to `/hello`. Data REST currently has no repositories.
- Tests are a single `@SpringBootTest` context-load smoke test.
- **Versioning:** `pom.xml` never holds a real version. `<version>${revision}</version>` defaults to `0.0.0-SNAPSHOT`; builds can pass `-Drevision=X.Y.Z` (it ends up as `Implementation-Version` in the jar manifest). Don't commit version bumps to `pom.xml`.
- **Dockerfile** builds inside the image (`FROM maven`, `mvn package -DskipTests -Drevision=$VERSION`, build arg `VERSION`) and runs `target/app.jar`. The jar name is fixed by `<finalName>app</finalName>`, so it does not change with the version.

## CI/CD (`.github/workflows/`)

- `docker-image.yml` ("Docker Image"): reusable workflow (`workflow_call` only) holding all Docker logic: build, push to `ghcr.io/<owner>/<repo>`, sign with cosign. Inputs: `release-tag` (e.g. `v0.3.0` → image tag and app version `0.3.0`; empty → version `0.0.0-SNAPSHOT` with metadata-action's default tags) and `push` (default true; skips login, push and signing when false). Callers must grant `packages: write` and `id-token: write`. The image build skips tests, so CI does not run `mvn test`.
- `docker-publish.yml` ("Build and Deploy"): on push/PR to `main` and a daily cron, calls `docker-image.yml` to build the snapshot image; on non-PR events it is pushed tagged `main`.
- `release.yml`: language-agnostic, no Docker or Java steps. On push to `main` (also manual, or as a reusable workflow via `workflow_call` with optional input `branch`, default `main`; callers grant `contents: write`), reserves a git tag `vMAJOR.MINOR.PATCH` (each part a single digit 0–9; each run bumps PATCH, 9 → 0 carries into MINOR, MINOR 9 → 0 into MAJOR; MAJOR past 9 fails the run; older 4-part tags like `v0.0.1.1` are ignored) and creates a release marked Latest. Runs on any other ref are skipped. Tag pushes act as an atomic lock so parallel runs never claim the same version; a `promote-latest` job then re-marks the highest release as Latest. The tag is exposed as the workflow output `version`. Release images are not built: the only image published is the `main` one from `docker-publish.yml`.
- Dependabot updates Maven and GitHub Actions dependencies daily.
