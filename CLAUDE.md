# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

A minimal Spring Boot 4.2 "hello world" service (Java 27, Maven) that exposes `GET /hello` → `"Hello World !!!"` and `GET /version` → `{"name", "version", "buildTime"}`. It is containerized and deployed to Render (link in README). Base package: `io.d4rkr0n1n.sample`.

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
- Tests are a single `@SpringBootTest` class: a context-load smoke test plus a check that `/version` reports the build's `${revision}`.
- **Versioning:** `pom.xml` never holds a real version. `<version>${revision}</version>` defaults to `0.0.0-SNAPSHOT`; builds can pass `-Drevision=X.Y.Z` (it ends up as `Implementation-Version` in the jar manifest and, via the `spring-boot-maven-plugin` `build-info` goal, in `META-INF/build-info.properties`, which `SampleController` reads as `BuildProperties` for `/version`; without build-info, e.g. run from an IDE, it returns `"version": "unknown"`). Don't commit version bumps to `pom.xml`.
- **Dockerfile** builds inside the image (`FROM maven`, `mvn package -DskipTests -Drevision=$VERSION`, build arg `VERSION`) and runs `target/app.jar`. The jar name is fixed by `<finalName>app</finalName>`, so it does not change with the version.

## CI/CD (`.github/workflows/`)

- `docker-publish.yml` ("Build and Deploy"): builds the Docker image, pushes it to `ghcr.io/<owner>/<repo>` and signs it with cosign (image build skips tests, so CI does not run `mvn test`). Triggers: `workflow_run` after each "Release" run on `main` (any conclusion): a `version` job finds the tag that run reserved (tag message contains `(run <id>)`), then `build` checks it out and pushes `<image>:X.Y.Z` (built with `VERSION=X.Y.Z`; builds run in parallel), and a serialized `promote-main` job (concurrency group `docker-promote-main`) recomputes the highest release and retags its existing image as `<image>:main` (signed), skipping if that image isn't pushed yet. Needed because tags pushed with `GITHUB_TOKEN` don't trigger workflows. Daily cron: rebuilds and promotes the highest release the same way. PRs: build only (`0.0.0-SNAPSHOT`, no push). `workflow_run` only fires for the copy of this file on the default branch.
- `release.yml`: language-agnostic, no Docker or Java steps. On push to `main` (also manual, or as a reusable workflow via `workflow_call` with optional input `branch`, default `main`; callers grant `contents: write`), reserves a git tag `vMAJOR.MINOR.PATCH` (each part a single digit 0–9; each run bumps PATCH, 9 → 0 carries into MINOR, MINOR 9 → 0 into MAJOR; MAJOR past 9 fails the run; older 4-part tags like `v0.0.1.1` are ignored) and creates a release marked Latest. Runs on any other ref are skipped. Tag pushes act as an atomic lock so parallel runs never claim the same version; a `promote-latest` job then re-marks the highest release as Latest. The tag is exposed as the workflow output `version`. It builds no images; `docker-publish.yml` builds them after it finishes.
- Dependabot updates Maven and GitHub Actions dependencies daily.
