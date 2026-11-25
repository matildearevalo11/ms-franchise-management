# ms-franchise-management

Reactive REST API to manage franchises, their branches and the products of each branch, built with Spring WebFlux on the Bancolombia Clean Architecture scaffold.

## Requirements

- JDK 17 or later to run Gradle (the Java 17 toolchain is downloaded automatically)
- MongoDB available on `localhost:27017` for the `local` profile

## Build

```bash
./gradlew build
```

## Run

```bash
./gradlew :app-service:bootRun --args='--spring.profiles.active=local'
```
