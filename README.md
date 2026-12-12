# Hibernate course — stage "lessons 35+" (branch `lesson-35-onwards`)

This branch is the **next stage** of the [Hibernate course](https://github.com/DmitryDerkach/Hibernate) project: the work of **3 May – 22 June 2022** that was never committed. `main` is the course up to the commit "Lesson 30-34" (the branches `Lesson_N` are its steps); here the project goes on with the lessons about **inheritance, auditing, caching and the repository layer**.

The commits of the stage have the dates of the files (11 working days); the first of them is on top of `Lesson 30-34`. The last commit is the [2026 clean-up](#2026-clean-up).

## What the stage contains

| Theme | Classes |
|---|---|
| Mapped superclasses | `BaseEntity`, `AuditableEntity` + the listener `AuditableListener` |
| New entities | `Chat`, `UserChat` (many-to-many with its own columns), `Payment` (`@Audited`, `@Version`), `Audit`, `LocaleInfo`, `Language`; `Manager` and `Programmer` (the inheritance lesson, left commented out) |
| Listeners and interceptors | `UserChatListener`, `AuditTableListener` (writes `Audit` rows before insert and delete), `GlobalInterceptor` |
| Cache and Envers | second-level cache (JCache + Ehcache), `@Audited` entities (Envers) |
| Repository layer | `Repository<K, E>`, `RepositoryBase`, `UserRepository`, `CompanyRepository`, `PaymentRepository`; DTOs (`UserReadDto`, `UserCreateDto`, `CompanyReadDto`) and mappers; `UserService` |
| Data and tests | `TestDataImporter` (companies, users, chats, payments), a test `hibernate.cfg.xml` for H2, `HibernateRunnerTest` (9 tests), examples in `HibernateRunner` |

## How to run

A **JDK 11+** is needed (Docker for the runner). Maven is downloaded by the wrapper.

```bash
cd hibernate
./mvnw test                      # 9 tests on H2 (in memory): no database needed
docker compose -f ../docker-compose.yml up -d --wait   # PostgreSQL on port 5436 (postgres/postgres)
./mvnw -q compile exec:java      # the runner: imports the demo data, finds a user, creates a user through UserService
docker compose -f ../docker-compose.yml down -v
```

On Windows PowerShell use `.\mvnw.cmd`. The runner can be started again and again: the tables are created again on every start (`hbm2ddl.auto=create`).

## 2026 clean-up

- `pom.xml` is the fixed one of `main` (Java 11, reload4j instead of log4j 1.2, current dependencies) plus the stage's libraries: Envers and JCache 5.5.6 → **5.6.15** (the version of Hibernate itself), Ehcache 3.10.8 (its old JAXB dependency is excluded: its `pom` is only in repositories that Maven blocks), H2 and JUnit 4 with the vintage engine (the test is written for JUnit 4).
- The connection (`localhost:5432`, password `1234` of my computer) → the Docker database of `docker-compose.yml`; `-Dhibernate.*` overrides come from `main`'s `HibernateUtil`. `hbm2ddl.auto` `validate` → `create` (the stage has tables that the course schema does not have).
- The test configuration mapped `Programmer` and `Manager`, which are commented out, and did not map `Payment`; it had no column type for the JSON column on H2 (`H2JsonDialect` in the tests).
- Two tests (`deleteCompany`, `oneToMany`) used companies with ids 8 and 5 of my database; they save their own data now. The runner used the user and the company with id 1; it imports the demo data first.
- Not published: the file `hibernate.log` (a dump of system properties with my user name and paths).
