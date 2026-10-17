# SWE307 Big Data - Project 2

A local personnel management and AI chat application for SWE307. The project combines **React/Vite**, **Spring Boot**, **MySQL (SCOTT EMP/DEPT)**, **Redis**, **Hadoop HDFS**, **Ollama (Llama 3.2)**, and **Nginx**.

## Architecture

```text
Browser -> Nginx :80 -> React static build
                     -> /api/* -> Spring Boot :8080
                                   |-- MySQL :3306  (EMP, DEPT, SALGRADE)
                                   |-- Redis :6379  (cache and pending writes)
                                   |-- WebHDFS :9870 -> HDFS (employee JPGs)
                                   `-- Ollama :11434 (llama3.2)
```

The React/Vite dev server runs at `http://localhost:5173` and proxies `/api` to `http://127.0.0.1:8080`. Nginx serves a production frontend build at `http://localhost`.

## Stack and prerequisites

- Java **17**; Spring Boot **3.5.7**; Gradle Wrapper **8.14.3** (no global Gradle needed)
- Node.js **24**; React **19**; Vite **8**
- MySQL **8**, Redis **6.0.16** (known tested version)
- Hadoop **3.4.2** single-node HDFS, WebHDFS on `9870`
- Ollama with model `llama3.2`; Nginx
- Recommended environment: Windows 11 + WSL2 Ubuntu 22.04, IntelliJ IDEA on Windows with a WSL Java 17 toolchain

**New teammate? Start with [docs/SETUP.md](docs/SETUP.md).** It includes service configuration, database credentials, HDFS image upload, Ollama download, IntelliJ setup and startup commands. For failures see [docs/TROUBLESHOOTING.md](docs/TROUBLESHOOTING.md).

## Quick start (after prerequisites are installed)

```bash
./scripts/check-services.sh
# In one WSL terminal, export DB_PASSWORD or configure it in IntelliJ:
cd backend && ./gradlew bootRun
# In another WSL terminal:
cd frontend && npm ci && npm run dev
```

Open `http://localhost:5173/` for personnel management and `/chat` for Llama 3.2. To serve via Nginx instead, run `./scripts/deploy-frontend.sh` after configuring Nginx as described in SETUP.

## Useful endpoints

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/health` | Backend reachability (not a full dependency health check) |
| GET | `/api/personnel` | Employee list incl. department/manager |
| GET | `/api/personnel/{empno}/image` | JPEG from HDFS |
| GET | `/api/personnel/pending` | Redis pending employee IDs |
| PUT | `/api/personnel/{empno}` | Queue salary/commission update (202) |
| POST | `/api/chat` | One-turn Llama 3.2 response |

The 20-second write-behind sync saves queued Redis changes to MySQL. The chat UI stores displayed history in browser localStorage, while the backend currently sends one user message per Ollama request (no contextual chat history).

## Sample data

The `database/scott` schema/seed is adapted from the instructor-linked [rsp/pg-scott](https://github.com/rsp/pg-scott) data for MySQL, with an added `img` filename column matching the 14 bundled JPGs under `database/scott/images/`. Use seed scripts **once on an empty database**. Photos must also be uploaded into HDFS.

## Credentials and local state

Never commit real `.env` files, database passwords, IDE workspace files, Redis contents, HDFS data directories or Ollama model binaries. `backend/src/main/resources/application.properties` expects `DB_PASSWORD` supplied through an environment variable or IntelliJ Run Configuration. `.env.example` is documentation, not an automatically loaded file.
