# ms-franchise-management

Reactive REST API to manage franchises, their stores and the products of each store, built with Spring WebFlux on the Bancolombia Clean Architecture scaffold, persisted in MongoDB Atlas and deployed on AWS ECS Fargate with Terraform.

## Requirements

- Docker, to run the API and MongoDB locally with Docker Compose
- JDK 17 or later, only to build and test with Gradle (the Java 17 toolchain is downloaded automatically)

## Run locally

```bash
docker compose up --build
```

Builds the image from `deployment/Dockerfile` and starts the API with a MongoDB 7 container.

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI spec (importable in Postman): `http://localhost:8080/v3/api-docs`
- Health: `http://localhost:8080/actuator/health`

To run the API from Gradle instead, start only the database and use the `local` profile:

```bash
docker compose up -d mongodb
./gradlew :app-service:bootRun --args='--spring.profiles.active=local'
```

## Build and test

```bash
./gradlew build
```

Compiles every module, validates the architecture, runs all tests and fails if a module drops below 80% line coverage.

Mutation tests run on demand:

```bash
./gradlew pitest
```

## Deploy to AWS

Step by step guide: [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md).

## Endpoints

| Method | Path | Description | Success |
|---|---|---|---|
| `POST` | `/api/v1/franchises` | Create a franchise | `201` |
| `PATCH` | `/api/v1/franchises/{franchiseId}/name` | Rename a franchise | `200` |
| `POST` | `/api/v1/franchises/{franchiseId}/stores` | Add a store to a franchise | `201` |
| `PATCH` | `/api/v1/franchises/{franchiseId}/stores/{storeId}/name` | Rename a store of the franchise | `200` |
| `POST` | `/api/v1/franchises/{franchiseId}/stores/{storeId}/products` | Add a product to a store of the franchise | `201` |
| `DELETE` | `/api/v1/franchises/{franchiseId}/stores/{storeId}/products/{productId}` | Delete a product from a store of the franchise | `204` |
| `PATCH` | `/api/v1/franchises/{franchiseId}/stores/{storeId}/products/{productId}/stock` | Replace the stock of a product of the store | `200` |
| `PATCH` | `/api/v1/franchises/{franchiseId}/stores/{storeId}/products/{productId}/name` | Rename a product of the store | `200` |
| `GET` | `/api/v1/franchises/{franchiseId}/stores/top-stock-products` | Get the product with the most stock of each store of the franchise | `200` |

The stock update replaces the current value with the one sent (absolute value); it does not add or subtract.

The top stock query returns one product per store (ties go to the alphabetically first name, ignoring case), leaves out stores without products and sorts the list by store name, ignoring case.

Errors follow RFC 9457 (`application/problem+json`) with the extensions `code`, `timestamp` and, for invalid requests, `errors`.

## Resilience

Every MongoDB call goes through `MongoResilience` in the driven adapter:

| Pattern | Behaviour |
|---|---|
| Timeout | Each attempt fails after 2 s (`504 TIMEOUT`) |
| Circuit breaker | Opens when 50% of the last 10 calls fail (minimum 5 calls) and rejects calls for 10 s without touching the database (`503 SERVICE_UNAVAILABLE`); business errors do not count as failures |
| Retry | Up to 3 attempts with exponential backoff (200 ms, 400 ms) for reads, updates and deletes; inserts and streams are not retried by the application, because a repeated insert could report a false conflict and a repeated stream would emit duplicates (inserts rely on the driver's `retryWrites`) |

The values live in `application.yaml` under `adapters.mongo.resilience`.

Backpressure is native in WebFlux: demand (`request(n)`) travels from the HTTP connection through every Reactor operator down to the MongoDB reactive driver, which fetches documents in batches according to that demand. The top stock query also bounds its concurrency with `flatMapSequential(fn, 8)`: at most 8 stores are queried at the same time and the results keep the store order.

## Design principles

| Principle | How it is applied |
|---|---|
| KISS | Immutable `record`s for DTOs, one router per resource, no abstractions without a current need |
| YAGNI | Each user story adds only the gateways, error codes and classes it uses |
| DRY | Persistence operations and entity mapping are inherited from the scaffold helper `AdapterOperations` (reactive-commons `ObjectMapper`), indexes are declared once on the documents, duplicate-key translation lives in `DuplicateKeyTranslator`, name normalization in `NameKey`, business preconditions in `BusinessRules`, resilience in `MongoResilience`, routes and path variables in `ApiPaths`, `201 Created` and `200 OK` responses in `ResponseFactory`, shared test code in `testFixtures` |
| Single responsibility | Router (routes and docs), handler (HTTP to use case), use case (business rules), adapter (persistence), `ApiErrorHandler` (errors to HTTP) |
| Open/closed | Adding a business or technical error forces its HTTP mapping in an exhaustive `switch`; adding an indexed document only adds it to `MongoIndexInitializer` |
| Dependency inversion | The domain defines the gateways and depends on neither Spring, MongoDB nor HTTP |

## Configuration

| Variable | Required | Description |
|---|---|---|
| `MONGODB_URI` | No | MongoDB URI for the `local` profile. Default: `mongodb://localhost:27017/franchises` |
| `AWS_REGION` | Outside `local` | AWS region of the Secrets Manager secret |
| `DB_SECRET_NAME` | Outside `local` | Name of the secret that holds `{"uri": "mongodb+srv://..."}` |
| `CORS_ALLOWED_ORIGINS` | No | Comma separated allowed origins. Default: `http://localhost:4200` |
