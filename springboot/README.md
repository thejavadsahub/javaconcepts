# Spring Boot demos

Five small Spring Boot 4 applications (Java 21, Gradle). Each one prints the bug first and the fix after it,
using the real framework: a real Spring proxy, a real database session, a real embedded web server and the real
Spring Security filter chain.

This is the only folder in the repo with a build tool. Everything else in this repo runs with plain `javac` and `java`.

## Requirements

- JDK 21
- Nothing else. The Gradle wrapper downloads Gradle and the libraries the first time you run it (internet needed once).

## Run a demo

On macOS and Linux use `./gradlew`, on Windows use `gradlew.bat`.

| Command | What it shows |
|---|---|
| `./gradlew runTransactional` | `@Transactional` is ignored when a method calls another method of the same class, and the fix |
| `./gradlew runSingleton` | A singleton bean that keeps per-user data shows user A's data to user B, and the fix |
| `./gradlew runLazyloading` | `LazyInitializationException` and two fixes (join fetch, DTO inside the transaction) |
| `./gradlew runAdvice` | `@RestControllerAdvice`: one class gives every controller the same error responses |
| `./gradlew runSecuritychain` | The real Spring Security filter chain, in order, and where each request is stopped |

Run all five as tests (they start each application and check the lines that tell the story):

```bash
./gradlew test
```

`./gradlew bootRun -Pdemo=advice` also works (default demo: `transactional`).

## Layout

```
src/main/java/demos/
  transactional/   OrderService (bug), OrderWriter (fix), TransactionalSelfInvocationDemo
  singleton/       CartService (bug), SafeCartService + CartStore (fix), SingletonStateDemo
  lazyloading/     Author, Book, AuthorService (two fixes), LazyLoadingDemo
  advice/          plain/ (no advice), advised/ (GlobalExceptionHandler), ControllerAdviceDemo
  security/        SecurityConfig, AuditFilter (our own filter), SecurityFilterChainDemo
```

Every demo is its own `@SpringBootApplication`, so the beans of one demo never leak into another.
The demo users in `SecurityConfig` have demo-only passwords, never use plain-text passwords in a real application.
