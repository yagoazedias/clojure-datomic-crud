# clojure-datomic-crud

Basic CRUD HTTP API using Clojure, Datomic Pro, and PostgreSQL.

## Stack

- **Clojure** with `deps.edn`
- **Datomic Pro** (peer mode) backed by **PostgreSQL**
- **Reitit** for HTTP routing
- **Muuntaja** for JSON content negotiation
- **Ring + Jetty** as the HTTP server
- **Docker Compose** for PostgreSQL + Datomic transactor

## Project structure

```
src/app/
  core.clj    - entry point (-main)
  db.clj      - Datomic connection (reads env vars)
  schema.clj  - user schema definition
  users.clj   - CRUD operations (create!, find-all, find-by-id, update!, delete!)
  server.clj  - Reitit routes + JSON serialization

docker/transactor/
  Dockerfile            - downloads Datomic Pro at build time using DATOMIC_USER/PASSWORD
  transactor.properties - points transactor at postgres container
  entrypoint.sh         - injects license key via sed, runs ensure-transactor-schema, starts transactor
```

## HTTP API

| Method | Path         | Body              | Description       |
|--------|--------------|-------------------|-------------------|
| GET    | /users       |                   | List all users    |
| POST   | /users       | {name, email}     | Create user       |
| GET    | /users/:id   |                   | Get user by UUID  |
| PUT    | /users/:id   | {name?, email?}   | Update user       |
| DELETE | /users/:id   |                   | Retract user      |

## Running

### 1. Start infrastructure

```bash
docker-compose up --build
```

> **WSL2 note:** `sudo docker-compose` does not connect to Docker Desktop's daemon.
> Run docker commands as your regular user (not root). If you get a permission
> error, open a fresh WSL terminal (after `newgrp docker`) and run from there,
> or ensure Docker Desktop WSL integration is enabled.

### 2. Start the app

```bash
clojure -M:run
```

Server starts on port 3000 (override with `PORT` env var).

### 3. Datomic Maven credentials

The peer library is downloaded from `https://my.datomic.com/repo`.
Add credentials to `~/.m2/settings.xml`:

```xml
<settings>
  <servers>
    <server>
      <id>datomic</id>
      <username>yagoazedias@gmail.com</username>
      <password>23gr5mgf@</password>
    </server>
  </servers>
</settings>
```

## Environment variables

Stored in `.env` (gitignored). See `.env.example` for the full list.

- `DATOMIC_USER` / `DATOMIC_PASSWORD` — my.datomic.com credentials (for Docker build)
- `DATOMIC_LICENSE_KEY` — transactor license key
- `POSTGRES_HOST/PORT/DB/USER/PASS` — defaults to localhost:5432/datomic/datomic/datomic
- `PORT` — HTTP port, default 3000

## Known issues / next steps

- Docker permission issue in Claude Code session: `sudo docker` doesn't reach Docker Desktop
  daemon. Fix: run `docker-compose up --build` directly in a WSL terminal (not via Claude Code).
- Maven credentials for `clojure -M:run` need to be set in `~/.m2/settings.xml`.
