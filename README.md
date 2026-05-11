# AskBiplaba

Small **Spring Boot 3** app: pull your resume (Google Drive), GitHub, and portfolio into **`external-data/`**, **chunk + embed** that text with **OpenAI**, keep vectors **in memory**, and answer questions with **RAG**. 
## Bring up the app

**Requirements:** Java 17, Maven 3.8+.

1. Clone the repo and `cd` into it (keep this as the process **working directory** so default `datasync.directory` → `./external-data` is correct).
2. Set **`OPENAI_API_KEY`** (shell `export`, IDE env, or a **`.env`** file next to `pom.xml` — loaded before Spring reads `application.yml`). Embeddings, reindex, and chat need it; health and refresh-only calls can run without it.
3. Adjust **`src/main/resources/application.yml`** `datasync.*` (Drive file id, GitHub username, portfolio URL) for your sources.
4. Run:

```bash
export OPENAI_API_KEY=sk-...   # optional if already in .env / IDE
mvn spring-boot:run
```

5. Open [http://localhost:8080/](http://localhost:8080/) for the static UI, or [http://localhost:8080/health](http://localhost:8080/health). Typical first use: **Pull from portals** (or `POST /api/data/refresh/all?reindex=true`), then ask via **Send** or `POST /api/chat` with `{"question":"..."}`.

**Postman:** [`postman/AskBiplaba.postman_collection.json`](postman/AskBiplaba.postman_collection.json) (`baseUrl` → `http://localhost:8080`).

**Production-style run:** `mvn spring-boot:run -Dspring-boot.run.profiles=prod` (still set the API key the same way).
