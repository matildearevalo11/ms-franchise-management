# ms-franchise-management

Reactive REST API to manage franchises, their stores and the products of each store, built with Spring WebFlux on the Bancolombia Clean Architecture scaffold.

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

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI spec (importable in Postman): `http://localhost:8080/v3/api-docs`
- Health: `http://localhost:8080/actuator/health`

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
| `GET` | `/api/v1/franchises/{franchiseId}/stores/top-stock-products` | Get the product with the most stock of each store of the franchise | `200` |

The stock update replaces the current value with the one sent (absolute value); it does not add or subtract.

The top stock query returns one product per store (ties go to the alphabetically first name, ignoring case), leaves out stores without products and sorts the list by store name, ignoring case.

Errors follow RFC 9457 (`application/problem+json`) with the extensions `code`, `timestamp` and, for invalid requests, `errors`.

## Design principles

| Principle | How it is applied |
|---|---|
| KISS | Immutable `record`s for DTOs, one router per resource, no abstractions without a current need |
| YAGNI | Each user story adds only the gateways, error codes and classes it uses |
| DRY | Persistence operations and entity mapping are inherited from the scaffold helper `AdapterOperations` (reactive-commons `ObjectMapper`), indexes are declared once on the documents, duplicate-key translation lives in `DuplicateKeyTranslator`, name normalization in `NameKey`, business preconditions in `BusinessRules`, routes and path variables in `ApiPaths`, `201 Created` and `200 OK` responses in `ResponseFactory`, shared test code in `testFixtures` |
| Single responsibility | Router (routes and docs), handler (HTTP to use case), use case (business rules), adapter (persistence), `ApiErrorHandler` (errors to HTTP) |
| Open/closed | Adding a business error forces its HTTP mapping in an exhaustive `switch`; adding an indexed document only adds it to `MongoIndexInitializer` |
| Dependency inversion | The domain defines the gateways and depends on neither Spring, MongoDB nor HTTP |

## Configuration

| Variable | Required | Description |
|---|---|---|
| `MONGODB_URI` | No | MongoDB URI for the `local` profile. Default: `mongodb://localhost:27017/franchises` |
| `AWS_REGION` | Outside `local` | AWS region of the Secrets Manager secret |
| `DB_SECRET_NAME` | Outside `local` | Name of the secret that holds `{"uri": "mongodb+srv://..."}` |
| `CORS_ALLOWED_ORIGINS` | No | Comma separated allowed origins. Default: `http://localhost:4200` |
