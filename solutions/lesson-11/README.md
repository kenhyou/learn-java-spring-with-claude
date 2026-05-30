# Lesson 07 solution

Project at the end of Lesson 7: dev/prod **profiles**, **PostgreSQL** for prod, **Flyway** migrations.

- **Dev profile (default):** H2 in-memory, Hibernate-managed schema, Flyway disabled.
  ```bash
  ./gradlew bootRun            # uses dev → H2; no extra setup
  ```
- **Prod profile:** PostgreSQL + Flyway. **Requires Docker** (or a local PostgreSQL):
  ```bash
  docker run --name taskmanager-db -e POSTGRES_DB=taskdb \
    -e POSTGRES_USER=taskuser -e POSTGRES_PASSWORD=secret \
    -p 5432:5432 -d postgres:16
  SPRING_PROFILES_ACTIVE=prod ./gradlew bootRun
  ```

`./gradlew test` runs under the dev profile (H2), so the build does not need Docker.
