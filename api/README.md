# API Specs (Spec-Driven Development)

This directory contains OpenAPI specifications that drive the API contract.

## Workflow

1. **Edit the spec first** — `planned-workouts-api.yaml` is the source of truth for the Planned Workouts API.
2. **Generate models** — Run `./boot/gradlew openApiGenerate` (from project root) or `./gradlew openApiGenerate` (from `boot/`) to generate Kotlin DTOs from the spec.
3. **Implement** — Controllers and services use the generated models; the spec defines the contract.

## Specs

| Spec | Description |
|------|-------------|
| `planned-workouts-api.yaml` | Read-only API for planned workouts (TrainingPeaks, etc.). Designed for AI assistants (e.g. Claude via MCP) to read workout descriptions and structure. |

## Generated Output

Models are generated into `boot/build/generated/openapi/src/main/kotlin/` under `org.freekode.tp2intervals.api.generated.model`. The build compiles them automatically when you run `./boot/gradlew build` or `compileKotlin`.

## Adding a New Endpoint

1. Add the path and schema to the appropriate `.yaml` spec.
2. Run `openApiGenerate`.
3. Implement the controller (or wire the generated API if using server generation).
4. Add mappers from domain models to API DTOs if needed.

## Prior Art

If you have an existing spec structure from another project (e.g. different conventions, directory layout, or tooling), you can replace this scaffold. The key integration point is the `openApiGenerate` task in `boot/build.gradle.kts` — update the `inputSpec` path to point at your spec location.
