# Hibernate — the course, lesson by lesson, with the SQL it writes

[![Build, run and test](https://github.com/DmitryDerkach/Hibernate/actions/workflows/ci.yml/badge.svg)](https://github.com/DmitryDerkach/Hibernate/actions/workflows/ci.yml)
[![Open in GitHub Codespaces](https://github.com/codespaces/badge.svg)](https://codespaces.new/DmitryDerkach/Hibernate?quickstart=1)

[![Hibernate under the hood — the interactive page](docs/images/page-hero.png)](https://dmitryderkach.github.io/Hibernate/)

My **Hibernate** course from **dmdev**, 6–22 April 2022: 23 commits, one branch per lesson. It continues the JDBC and
servlet lessons ([JDBC](https://github.com/DmitryDerkach/JDBC) →
[Http_Servlets](https://github.com/DmitryDerkach/Http_Servlets) → … →
[Maven](https://github.com/DmitryDerkach/Maven)). There I wrote the SQL and the DAO by hand. Here the same users and companies
are plain Java objects, and **Hibernate writes the SQL**.

In 2022 I rewrote `HibernateRunner.main` for every lesson, so each lesson's demo survived only in its own branch.
In 2026 they were gathered back into one program: [`CourseRunner`](hibernate/src/main/java/com/dmitry/runner/CourseRunner.java)
replays every lesson on empty tables and prints the SQL Hibernate sends.

## Three ways to see it work

| | How | What you get |
|---|---|---|
| 🌐 **In the browser, nothing to install** | [**dmitryderkach.github.io/Hibernate**](https://dmitryderkach.github.io/Hibernate/) | Every lesson: my code of 2022 next to every SQL statement Hibernate sent for it, the four entity states, and the two bugs of the 2022 code. Recorded by CI from the current code |
| ☁️ **GitHub Codespaces** | the **Open in GitHub Codespaces** button above | A cloud machine with JDK 17 and Docker runs `./run.sh` by itself: PostgreSQL and the whole course in the terminal. Then `./run.sh lesson14`, `./run.sh test` |
| 💻 **On your computer** | `./run.sh` (Linux, macOS, Git Bash) or `.\run.ps1` (Windows PowerShell) | See [How to run](#how-to-run) |

![A lesson on the page: the code on the left, the SQL on the right](docs/images/page-lessons.png)

## The lessons and their branches

Every branch is a snapshot of the project right after that lesson, exactly as I pushed it in 2022. `main` is the
last one plus the 2026 clean-up. Lessons without a branch changed no code (3–5, 16–17), or their changes are in the
next branch (11 = 10, 13 = 12, 23 is in `Lesson_22`, 26 in `Lesson_25`, 28 in `Lesson_27`, 31–34 in `Lesson_30`). The
topics are reconstructed from the code.

| Lesson | Branch | Topic | In `CourseRunner` |
|---|---|---|---|
| 1–2 | [`Lesson_1`](../../tree/Lesson_1) | `hibernate.cfg.xml`, `Configuration`, `SessionFactory` / `Session`, the first `@Entity`, `session.save`, column names in snake_case | `lesson2` |
| 6 | [`Lesson_6`](../../tree/Lesson_6) | How an ORM builds SQL: an `insert` from `@Table` / `@Column` with the Reflection API (a test) | `lesson6` |
| 7 | [`Lesson_7`](../../tree/Lesson_7) | Enum column, `@Enumerated(EnumType.STRING)` | `lesson7` |
| 8 | [`Lesson_8`](../../tree/Lesson_8) | `AttributeConverter`: `Birthday` ↔ `date`, age is computed | `lesson8` |
| 9 | [`Lesson_9`](../../tree/Lesson_9) | Custom types: a JSON string in a `jsonb` column (`JsonBinaryType`, a `UserType` of my own) | `lesson9` |
| 10–11 | [`Lesson_10`](../../tree/Lesson_10) | `session.get` | `lesson10` |
| 12–13 | [`Lesson_12`](../../tree/Lesson_12) | First-level cache, dirty checking, `flush`, `evict` / `clear` | `lesson12` |
| 14 | [`Lesson_14`](../../tree/Lesson_14) | **Entity states**: transient, persistent, detached, removed; `saveOrUpdate`, `refresh`, `merge`, `delete`; `HibernateUtil` | `lesson14` |
| 15–18 | [`Lesson_15`](../../tree/Lesson_15), [`Lesson_18`](../../tree/Lesson_18) | Logging the states: slf4j + log4j, `@Slf4j`, a log file | `lesson15` |
| 19 | [`Lesson_19`](../../tree/Lesson_19) | `@Embeddable PersonalInfo`: three columns, no table | `lesson19` |
| 20 | [`Lesson_20`](../../tree/Lesson_20) | Generated id, `@GeneratedValue(IDENTITY)` | `lesson20` |
| 21 | [`Lesson_21`](../../tree/Lesson_21) | Composite key, `@EmbeddedId` | `lesson21` (the key itself only in the branch) |
| 22–23 | [`Lesson_22`](../../tree/Lesson_22) | `@ManyToOne`: users and their company | `lesson23` |
| 24 | [`Lesson_24`](../../tree/Lesson_24) | `fetch = LAZY` and proxies, `optional = false` | `lesson24` |
| 25–26 | [`Lesson_25`](../../tree/Lesson_25) | `cascade`: a new company is saved with the user | `lesson26` |
| 27–28 | [`Lesson_27`](../../tree/Lesson_27) | `@OneToMany(mappedBy)`, both sides in sync (`addUser`), cascade from the company | `lesson27` |
| 29 | [`Lesson_29`](../../tree/Lesson_29) | `equals` / `hashCode` / `toString` of linked entities | `lesson29` |
| 30–34 | [`Lesson_30`](../../tree/Lesson_30) | `@OneToOne`: a user and their profile | `lesson30` |
| — | `main` | 2026: the two bugs of the 2022 code, replayed on the fixed code | `fixes2026` |

## Project structure

```
hibernate/
├── pom.xml, mvnw, mvnw.cmd, .mvn/      Maven (Wrapper: Maven 3.9.16)
├── db/01_schema.sql                     the tables (2026; in 2022 they were created by hand)
└── src/
    ├── main/java/com/dmitry/
    │   ├── entity/      User, Company, Profile (@Entity), PersonalInfo (@Embeddable), Birthday, Role
    │   ├── converter/   BirthdayConverter (AttributeConverter, lesson 8)
    │   ├── type/        JsonType (a UserType of my own, lesson 9)
    │   ├── util/        HibernateUtil (the SessionFactory), Database (2026: empty tables before a lesson or a test)
    │   └── runner/      HibernateRunner (the last main of 2022), CourseRunner (2026: every lesson)
    ├── main/resources/  hibernate.cfg.xml, log4j.xml
    └── test/java/       JUnit 5 tests on PostgreSQL
run.sh, run.ps1                          one command for everything (2026)
docker-compose.yml                       PostgreSQL 18 on port 5436 (2026)
site/                                    the GitHub Pages page and the script that records it (2026)
.devcontainer/                           GitHub Codespaces (2026)
```

## Under the hood

### Objects in, SQL out

```mermaid
sequenceDiagram
    participant C as my code
    participant S as Session<br/>(persistence context)
    participant H as Hibernate
    participant DB as PostgreSQL
    C->>S: session.save(user)
    S->>H: user is persistent now
    H->>DB: insert into users (...) values (...)
    C->>S: user.getPersonalInfo().setLastname("Petrov")
    Note over S: nothing is sent yet - only the object changed
    C->>S: commit() or flush()
    S->>H: dirty checking - compare every persistent object with its snapshot
    H->>DB: update users set ... where id=?
    C->>S: session.get(User.class, 1L) again
    S-->>C: the same object from the cache, no select
```

`lesson12` shows exactly this: one `select`, one `update` after `flush`, and a second `get` that returns the same
object (`user1 == user2: true`) without going to the database.

### The four states of an entity (lesson 14)

```mermaid
stateDiagram-v2
    direction LR
    [*] --> Transient: new User()
    Transient --> Persistent: save / persist / saveOrUpdate
    Persistent --> Detached: evict / clear / close
    Detached --> Persistent: merge / update
    Persistent --> Removed: delete
    Removed --> [*]: DELETE at commit
    note right of Persistent: get and createQuery load objects straight into this state
```

My comments in lesson 14 (kept in `CourseRunner.lesson14`) explain it: *«По отношению к любой из сессий User нах-ся в
состоянии Transient»*. The same object is transient for one session and persistent for another.

### The tables

```mermaid
erDiagram
    company ||--o{ users : "company_id"
    users ||--o| profile : "user_id"
    company {
        serial id PK
        varchar name UK
    }
    users {
        bigserial id PK
        varchar firstname "PersonalInfo"
        varchar lastname "PersonalInfo"
        date birth_date "PersonalInfo, Birthday"
        varchar username UK
        varchar role "enum Role"
        jsonb info "JSON"
        int company_id FK
    }
    profile {
        bigserial id PK
        bigint user_id FK
        varchar street
        char language
    }
```

There is no `hbm2ddl.auto`, so Hibernate does not create the tables. In 2022 I created them by hand in my local
database. In 2026 they were reconstructed from the entities into [`db/01_schema.sql`](hibernate/db/01_schema.sql).

### Two bugs of the 2022 code

![The two bugs on the page](docs/images/page-bugs.png)

**Deleting one user deleted the whole company.** `User.company` was `@ManyToOne(cascade = ALL)`, and ALL includes
REMOVE:

```mermaid
flowchart LR
    d["session.delete(anna)"]:::me --> a["DELETE anna"]:::del
    a -- "User.company: cascade ALL (2022)" --> c["DELETE company Google"]:::del
    c -- "Company.users: cascade ALL" --> o["DELETE oleg"]:::del
    classDef me fill:#EEEBE3,stroke:#8C877A,color:#22211D
    classDef del fill:#FAE2E0,stroke:#C2413B,color:#22211D
```

I checked it on the 2022 code: after deleting `anna`, the company and `oleg` were gone too. Now the cascade on the
"many" side only saves (`PERSIST`, `MERGE`, `SAVE_UPDATE`), so a new company is still saved together with a new user
(lessons 23 and 26), and `MappingTest.deletingOneUserKeepsTheCompanyAndTheColleagues` checks it.
`Company.users` stays cascade ALL as in the course: deleting the company deletes its users (the test `deleteCompany`).

**An extra UPDATE after every INSERT.** `Birthday` had no `equals`, so Hibernate's dirty check could not tell whether it
changed and always assumed it did. Every saved user with a birthday got an `update` right after its `insert`, and
Hibernate warned in the log: *HHH000481: Encountered Java type [class com.dmitry.entity.Birthday] for which we could
not locate a JavaTypeDescriptor and which does not appear to implement equals and/or hashCode*.

### From here to Spring Data JPA

| Here (2022) | In a Spring Boot application |
|---|---|
| `hibernate.cfg.xml` + `HibernateUtil` | `spring.datasource.*`, `spring.jpa.*` in `application.yml`; Boot builds the `EntityManagerFactory` (a `SessionFactory`) |
| `openSession()`, `beginTransaction()`, `commit()` | `@Transactional`: Spring opens the session and the transaction and commits at the end |
| `session.save / get / delete` | `repository.save / findById / delete` of a `JpaRepository`, which calls the same Hibernate methods |
| `createQuery("from User where ...")` | Query methods such as `findByUsername(String)`; Spring writes the HQL |
| entity states, first-level cache, dirty checking | The same: change an entity inside `@Transactional` and the UPDATE happens at commit, without `save` |
| `cascade`, `fetch`, `mappedBy`, `@Embeddable` | The same annotations, from `jakarta.persistence` in Spring Boot 3 instead of `javax.persistence` |
| `show_sql` + `format_sql` | `spring.jpa.show-sql=true`, the first thing to switch on when something is slow (the N+1 problem) |

### What I wrote in 2022 and what was added in 2026

- **2022 (mine):** the entities, `BirthdayConverter`, `JsonType` (then a stub), `HibernateUtil`, `HibernateRunner`,
  `hibernate.cfg.xml`, `log4j.xml`, the five tests of `HibernateRunnerTest`, and the code of every lesson in its branch.
  `CourseRunner` is that code, copied back from the branches with my comments.
- **2026:** everything marked `fix 2026` / `2026:` in those files, `CourseRunner` and `Database`, the tests
  `MappingTest`, `CourseRunnerTest`, `JsonTypeTest`, the schema, the scripts, CI, `site/`, `.devcontainer/` and this
  README. The Russian `Описание (2026)` comments explain each class.

## How to run

### Requirements

- **JDK 11 or newer** (checked in CI on 11, 17 and 21). Maven is not needed: `hibernate/mvnw` downloads Maven 3.9.16.
- **Docker**, for PostgreSQL 18.

### One command

```bash
./run.sh            # Linux, macOS, Git Bash on Windows
```

```powershell
.\run.ps1           # Windows PowerShell
```

| Command | What it does |
|---|---|
| `./run.sh` or `./run.sh course` | starts PostgreSQL in Docker (port 5436), re-creates the tables and runs every lesson (`CourseRunner`). Each lesson starts on empty tables and prints the SQL Hibernate sends |
| `./run.sh lesson14` | one lesson (`./run.sh list` shows them all; also `fixes2026`) |
| `./run.sh runner` | the last `main` of 2022 (`HibernateRunner`) on empty tables |
| `./run.sh test` | 17 JUnit 5 tests on the database |
| `./run.sh reset` | re-creates the tables (empty) |
| `./run.sh stop` | stops the database |

PowerShell: `.\run.ps1 <command>`. Another port: `DB_PORT=5440 ./run.sh` (`$env:DB_PORT = "5440"` in PowerShell).

Example: `./run.sh lesson12`, with Hibernate's output shortened.

```text
Lesson 12: the first-level cache, dirty checking, flush
Hibernate: truncate table profile, users, company restart identity cascade
Hibernate: insert into public.users (company_id, info, birth_date, firstname, lastname, role, username) values (?, ?, ?, ?, ?, ?, ?)
-- (2026: the lesson starts here; the inserts above prepared its data)
Hibernate: select user0_.id as id1_0_0_, ... from public.users user0_ left outer join company ... where user0_.id=?
Hibernate: update public.users set company_id=?, info=?, birth_date=?, firstname=?, lastname=?, role=?, username=? where id=?
-- 2026: user1 == user2: true
```

### Without the scripts

```bash
docker compose up -d --wait            # PostgreSQL 18 on port 5436, tables from hibernate/db
cd hibernate
./mvnw compile exec:java               # the whole course (mvnw.cmd on Windows)
./mvnw compile exec:java -Dexec.args="lesson14"
./mvnw test
```

### Your own PostgreSQL

Create the tables with `hibernate/db/01_schema.sql` and pass the address:
`-Dhibernate.connection.url=jdbc:postgresql://localhost:5432/mydb` (also `hibernate.connection.username` and
`.password`). Every `hibernate.*` system property overrides `hibernate.cfg.xml` (`HibernateUtil`). The course and
the tests empty the tables `users`, `company` and `profile`.

### In an IDE

Open the `hibernate` folder as a Maven project and run `com.dmitry.runner.CourseRunner` (program argument: a lesson,
for example `lesson14`). The database must be running (`docker compose up -d`).

## 2026 clean-up

Bugs fixed (each place is marked `fix 2026` in the code):

- `User.company` `@ManyToOne(cascade = ALL)`: deleting one user deleted their company and all its users. Now the
  cascade only saves.
- `Birthday` without `equals` / `hashCode`: an extra UPDATE after every INSERT (HHH000481).
- The tests worked only with my 2022 database. They took companies with ids 8 and 5 (`IllegalArgumentException` and
  `NullPointerException` elsewhere), inserted the same `username` / `name` every run, and had no assertions. Now every
  test empties the tables, creates its data and checks the result. 5 tests of 2022 + 12 new.
- The reflection demo of lesson 6 left `username` out of its `insert`: `@Column(unique = true)` has an empty name.
- `JsonType` was an IDE stub (every method `null` / `false`) and `JsonTypeTest` was empty. Both are written now and
  tested on a real `jsonb` column.
- `Birthday.getAge()` and `Profile.setUser(null)` threw `NullPointerException`.
- Dependencies with known vulnerabilities: log4j 1.2.17 (through `slf4j-log4j12`) → reload4j 1.2.27 with the same
  `log4j.xml`; jackson-databind 2.11.0 → 2.21.8; PostgreSQL JDBC 42.2.23 → 42.7.14. Hibernate 5.5.6 → 5.6.15 (the last
  5.x), Lombok 1.18.22 → 1.18.48 (`provided`), Java 10 → 11.
- `hibernate.cfg.xml`: password `1234` and my local database → the Docker database (`postgres` / `postgres`, port
  5436), overridable with `-Dhibernate.connection.url`.
- Typos in my comments of lesson 14 (*состаянии*, *Зыкрываем*, *кэшэ*, *РС* in Cyrillic) and `ivan@gamil.com`,
  `columNames`, `declaredFileds` — fixed in `CourseRunner` and the tests. The branches keep the 2022 text.

Infrastructure: `CourseRunner` (every lesson back in one program), `db/01_schema.sql`, `docker-compose.yml`,
Maven Wrapper, `run.sh` / `run.ps1`, JUnit 5, CI on Java 11, 17 and 21 (tests, the whole course twice with a
byte-for-byte comparison, a lesson, the last `main` twice), GitHub Pages `site/`, GitHub Codespaces. Every fix was
undone once in a copy, and each time a test or a CI check failed.

Housekeeping: removed from git `hibernate.log` (714 lines of my 2022 runs, including the system properties of my
computer) and an Eclipse `workspace/.../target` folder; removed the leftovers of the web-app archetype (`index.jsp`,
`web.xml`, servlet/JSP/JSTL dependencies in a jar project); `groupId hibernate` / `artifactId com` →
`com.dmitry` / `hibernate`. These remain in the history and in the branches.

## Known issues

Not bugs, left as in 2022:

- The branches `Lesson_N` are the code as it was after each lesson, with the 2022 settings (password `1234`, port
  5432, no schema file). Run the course from `main`.
- `lesson21` and `lesson24` can't show `@EmbeddedId` and `LAZY` on the final entities, which use a numeric id and
  `EAGER`. That code is in the branches `Lesson_21` and `Lesson_24`.
- `Company.users` is `cascade = ALL`: deleting a company deletes its users. That is what the course demonstrates.
- The `@TypeDef` name is `"derkach"`. `User` keeps its commented-out hand-written getters and `equals` from lesson 2,
  from before Lombok. Some imports are unused, and `// TODO Auto-generated` remains in `Birthday`.
- Hibernate's built-in connection pool ("not for production use" in the log), as in the course.
