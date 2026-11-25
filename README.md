# ms-franchise-management

Reactive REST API to manage franchises, their branches and the products of each branch, built with Spring WebFlux on the Bancolombia Clean Architecture scaffold.

## Requirements

- JDK 17 or later to run Gradle (the Java 17 toolchain is downloaded automatically)
- MongoDB available on `localhost:27017` for the `local` profile

## Build and test

```bash
./gradlew build
```

Compiles every module, validates the architecture, runs all tests and fails if a module drops below 80% line coverage.

Mutation tests run on demand:

```bash
./gradlew pitest
```

## Run locally

```bash
./gradlew :app-service:bootRun --args='--spring.profiles.active=local'
```

- API: `http://localhost:8080/api/v1/franchises`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI spec (importable in Postman): `http://localhost:8080/v3/api-docs`
- Health: `http://localhost:8080/actuator/health`

## Configuration

| Variable | Required | Description |
|---|---|---|
| `MONGODB_URI` | No | MongoDB URI for the `local` profile. Default: `mongodb://localhost:27017/franchises` |
| `AWS_REGION` | Outside `local` | AWS region of the Secrets Manager secret |
| `DB_SECRET_NAME` | Outside `local` | Name of the secret that holds `{"uri": "mongodb+srv://..."}` |
| `CORS_ALLOWED_ORIGINS` | No | Comma separated allowed origins. Default: `http://localhost:4200` |
