# TravelTogetherKdG

**Team 2** — KdG integration project.

---

## Team members

- Maksym Durlesku
- Radostin Lazov
- Tymur Klymenko

---

## Prerequisites

- **Java 21**
- **Docker** and **Docker Compose** (for the database)
- **Gradle** (or use the included wrapper: `./gradlew` / `gradlew.bat`)

---

## Build

From the project root, run:

```bash
./gradlew build
```

On Windows (Command Prompt or PowerShell):

```bash
gradlew.bat build
```

---

## Run

### 1. Start the database

Start PostgreSQL with Docker Compose:

```bash
docker compose up -d
```

The database will be available at `localhost:5055` (database: `traveltogetherkdg`, user: `spring`, password: `spring`).

### 2. Run the application

```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

On Windows:

```bash
gradlew.bat bootRun --args="--spring.profiles.active=dev"
```

The app will use the `dev` profile and connect to the database started in step 1.

The application runs on http://localhost:8080

### 3. Stop the database (optional)

```bash
docker compose down
```

---

## Quick reference

- **Build:** `./gradlew build`
- **Run app:** `./gradlew bootRun --args='--spring.profiles.active=dev'`
- **Start DB:** `docker compose up -d`
- **Stop DB:** `docker compose down`
