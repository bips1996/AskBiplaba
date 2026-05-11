# AskBiplaba — project documentation

This document explains the **ideas** the code is built on, the **architecture** at a high level, how **directories and classes** fit together and **flow** at runtime, and **critical operational points** you should not miss.

---

## 1. Concepts used in the project

### 1.1 Retrieval-Augmented Generation (RAG)

Instead of asking the LLM to answer from its general training only, RAG **retrieves** snippets of *your* text that are statistically similar to the user’s question, injects them as **context** into the prompt, and asks the model to answer **grounded in that context**. If nothing was indexed or nothing matches, the app can respond with an empty index message or low-signal retrieval.

### 1.2 Embeddings

An **embedding** is a fixed-length vector of numbers representing the *meaning* of a piece of text in a model-specific space. Texts with similar meaning tend to have vectors that point in similar directions. The app calls OpenAI’s **embeddings** API to turn each text chunk into a vector, then compares vectors using **cosine similarity** to find the best-matching chunks for a question.

### 1.3 Vector store

A **vector store** holds `DocumentChunk` records: text + embedding + metadata (`SourceType`, `sourceId`). This project uses an **in-memory** implementation (`InMemoryVectorStore`): fast and simple, but **not persisted** across restarts and not shared across multiple JVM instances.

### 1.4 Chunking

Long documents exceed practical embedding and context limits. A **chunker** splits text into overlapping segments (`TextChunker` / `SimpleTextChunker`), controlled by `openai.max-chunk-chars` and `openai.chunk-overlap-chars`. Overlap helps avoid cutting sentences or facts in half at boundaries.

### 1.5 Ports and adapters (hexagonal / DIP)

Core services depend on **narrow interfaces** (`EmbeddingPort`, `ChatPort`, `TextChunker`, `VectorStore`), not on HTTP clients directly. **OpenAIEmbeddingClient** and **OpenAIChatClient** are **adapters** that implement those ports using Spring `WebClient`. That keeps orchestration testable and swappable (e.g. another embedding provider) without rewriting RAG logic.

### 1.6 Spring Boot and configuration

- **`@ConfigurationProperties`**: binds `openai.*` and `datasync.*` from `application.yml` to Java beans (`OpenAiProperties`, `DataSyncProperties`).
- **Beans**: `WebClient` instances are created in config; two clients exist (OpenAI vs external HTTP), distinguished by **`@Qualifier`** to avoid ambiguity.
- **Lazy failure for OpenAI**: the app can **start** without an API key; embedding and chat fail only when those code paths run (`OpenAiAvailability.requireApiKey`).

### 1.7 Dotenv bootstrap

Spring does not load a project-root **`.env`** file by default. **`DotEnvBootstrap`** runs before `SpringApplication.run`, copies entries into **system properties** when the OS environment does not already define a non-blank value, so placeholders like `${OPENAI_API_KEY:}` in YAML can resolve from `.env`.

### 1.8 Data sync vs ingestion

- **Data sync** (`DataSyncService` + integration components): pulls resume (Drive PDF), GitHub snapshot, and portfolio crawl **from the network**, writes normalized text as **`resume.md`**, **`github.md`**, **`portfolio.md`** under **`datasync.directory`** (default **`${user.dir}/external-data`**).
- **Ingestion** (`IngestionService`): reads only that directory’s **`*.md` / `*.txt`**, chunks, embeds, and **upserts** into the vector store. There is **no** classpath `data/` pipeline anymore; the disk folder is the single source of truth for indexed content.

### 1.9 REST and CORS

Controllers expose JSON APIs under `/api/**` and `/admin/**`. **`WebConfig`** enables broad CORS for `/api/**` so a static page or separate origin can call the backend during development.

---

## 2. Architecture (high level)

### 2.1 Logical view

```mermaid
flowchart TB
  subgraph web [Web layer]
    HC[HealthController]
    CC[ChatController]
    AC[AdminController]
    DC[DataSyncController]
    GEH[GlobalExceptionHandler]
  end

  subgraph app [Application services]
    ABS[AskBiplabaService]
    ING[IngestionService]
    DSS[DataSyncService]
  end

  subgraph ports [Ports and knowledge]
    EP[EmbeddingPort]
    CP[ChatPort]
    TC[TextChunker]
    VS[VectorStore]
  end

  subgraph integ [Integration adapters]
    OEC[OpenAIEmbeddingClient]
    OCC[OpenAIChatClient]
    GDD[GoogleDriveBinaryDownloader]
    PDF[PdfTextExtractor]
    GHF[GitHubKnowledgeFetcher]
    PSF[PortfolioSiteFetcher]
  end

  subgraph ext [External systems]
    OAI[OpenAI API]
    DRV[Google Drive]
    GH[GitHub API]
    WEB[Portfolio HTTP]
  end

  CC --> ABS
  AC --> ING
  DC --> DSS
  DC --> ING

  ABS --> VS
  ABS --> EP
  ABS --> CP

  ING --> VS
  ING --> TC
  ING --> EP

  DSS --> GDD
  DSS --> PDF
  DSS --> GHF
  DSS --> PSF

  EP -.-> OEC
  CP -.-> OCC
  OEC --> OAI
  OCC --> OAI
  GDD --> DRV
  GHF --> GH
  PSF --> WEB
```

### 2.2 Layering (packages)

| Concern | Package | Responsibility |
|--------|---------|----------------|
| Domain model | `com.askbiplaba.domain` | `DocumentChunk`, `SourceType` |
| Application ports | `com.askbiplaba.application.port` | `EmbeddingPort`, `ChatPort` |
| Configuration | `com.askbiplaba.config` | YAML binding, `WebClient` beans, qualifiers |
| Knowledge | `com.askbiplaba.knowledge.*` | Chunking and vector storage abstractions + default impl |
| Integrations | `com.askbiplaba.integration.*` | OpenAI, Drive, GitHub, portfolio HTTP/HTML |
| Use cases | `com.askbiplaba.service` | Sync orchestration, ingestion pipeline, RAG Q&A |
| HTTP API | `com.askbiplaba.web` | Controllers, DTOs, CORS, exception mapping |
| Bootstrap | `com.askbiplaba` | `AskBiplabaApplication`, `DotEnvBootstrap` |

---

## 3. Repository layout and file roles

### 3.1 Root (selected)

| Path | Role |
|------|------|
| `pom.xml` | Dependencies: Spring Web, WebFlux (`WebClient`), PDFBox, Jsoup, dotenv-java, tests. |
| `.env` / `.env.example` | Local secrets and overrides (not always committed); loaded early via dotenv. |
| `external-data/` | Default sync output + ingestion input; typically gitignored except `.gitkeep`. |
| `postman/` | API collection for manual testing. |
| `README.md` | Quick start and endpoints. |
| `docs/PROJECT.md` | This document. |

### 3.2 `src/main/java/com/askbiplaba/`

| File / area | Role |
|-------------|------|
| `AskBiplabaApplication.java` | Spring Boot entry: calls `DotEnvBootstrap.load()` then `SpringApplication.run`. |
| `DotEnvBootstrap.java` | Loads `.env` from `user.dir` into system properties when env does not win. |

| Package | Files | Role |
|---------|-------|------|
| `config` | `OpenAiProperties`, `OpenAiClientConfig`, `OpenAiAvailability`, `DataSyncProperties`, `DataSyncConfig` | Bind settings; register `WebClient` for OpenAI (`OPENAI_WEB_CLIENT`) and unauthenticated external calls (`EXTERNAL_WEB_CLIENT`). |
| `application/port` | `EmbeddingPort`, `ChatPort` | Contracts for embedding and chat. |
| `domain` | `DocumentChunk`, `SourceType` | Indexed unit: text + vector + source metadata. |
| `knowledge/chunk` | `TextChunker`, `SimpleTextChunker` | Splitting policy for ingestion. |
| `knowledge/vector` | `VectorStore`, `InMemoryVectorStore` | Upsert, clear, cosine **top-K** search. |
| `integration/openai` | `OpenAIEmbeddingClient`, `OpenAIChatClient`, `OpenAiErrorCodes` | Batched embeddings with retries/backoff; chat completions; parses `insufficient_quota` for clearer errors. |
| `integration/drive` | `GoogleDriveBinaryDownloader`, `PdfTextExtractor` | Browser-like Drive download + PDF text extraction. |
| `integration/github` | `GitHubKnowledgeFetcher` | Builds markdown from GitHub REST (profile, repos, README, commits, PRs). |
| `integration/portfolio` | `PortfolioSiteFetcher` | Same-host crawl + Jsoup text extraction. |
| `service` | `DataSyncService`, `IngestionService`, `AskBiplabaService` | Refresh-to-disk; disk-to-vectors; question-to-answer RAG. |
| `web` | `*Controller`, `WebConfig`, `GlobalExceptionHandler`, `dto/*` | HTTP surface; maps `IllegalStateException` to **400** with message body. |

### 3.3 `src/main/resources/`

| Path | Role |
|------|------|
| `application.yml` | `openai.*`, `datasync.*`, logging, server port. |
| `static/index.html` | Minimal UI: chat, pull+reindex, reindex-only. |

---

## 4. Runtime flows (low level)

### 4.1 Startup

1. `main` loads `.env` into system properties where applicable.
2. Spring starts, registers configuration properties and beans.
3. **No** automatic ingestion: the vector store starts **empty** until you refresh and/or reindex.

### 4.2 Pull data (sync) — example: `POST /api/data/refresh/all?reindex=true`

1. **`DataSyncController`** delegates to **`DataSyncService`**.
2. **`DataSyncService`** ensures `datasync.directory` exists, then:
   - Resume: **`GoogleDriveBinaryDownloader`** → **`PdfTextExtractor`** → writes `resume.md`.
   - GitHub: **`GitHubKnowledgeFetcher`** → writes `github.md`.
   - Portfolio: **`PortfolioSiteFetcher`** → writes `portfolio.md`.
3. If `reindex=true`, controller calls **`IngestionService.reindexAll()`** in the same request.

### 4.3 Reindex only — `POST /admin/reindex`

1. **`IngestionService`** clears **`VectorStore`**, lists `*.md` / `*.txt` under **`datasync.directory`**.
2. For each file: **`TextChunker.chunk`** → **`EmbeddingPort.embedTexts`** (batched inside adapter) → build **`DocumentChunk`** list with `SourceType` inferred from filename → **`VectorStore.upsert`**.

### 4.4 Chat — `POST /api/chat`

1. **`ChatController`** passes the question to **`AskBiplabaService`**.
2. Embed the question (single string) via **`EmbeddingPort`**.
3. **`VectorStore.search`** with `openai.retrieval-top-k`.
4. If hits exist, concatenate chunk text into a context block; **`ChatPort.chat`** with system instructions + user message containing context + question.
5. Return assistant text as **`ChatResponse`**.

### 4.5 Health — `GET /health`

No OpenAI usage; simple JSON status for probes.

---

## 5. Critical points to consider

### 5.1 OpenAI API key and billing

- **Embeddings**, **reindex**, and **chat** require a valid **`OPENAI_API_KEY`** (or `openai.api-key`). Missing or wrong keys produce **401**; exhausted billing often surfaces as **429** with **`insufficient_quota`** (the code surfaces explicit messages).
- Tune **`embedding-batch-size`**, **`embedding-max-chars-per-input`**, and delays if you hit rate limits or **400** payload issues on large synced files.

### 5.2 Working directory and `external-data`

- Default sync path is **`${user.dir}/external-data`**. **`user.dir`** is the JVM process working directory (often the repo root when using `mvn spring-boot:run`). Running the JAR from another cwd puts files elsewhere unless you set **`datasync.directory`** to an absolute path.

### 5.3 In-memory vector store

- Index is **lost on restart**. After a restart you need **reindex** (and sync files must still exist on disk under `datasync.directory`).
- Not suitable for horizontal scale-out without replacing the store with a shared database or hosted vector service.

### 5.4 Google Drive resume

- The Drive file must be reachable with the configured **file id** and typical **“anyone with the link”** style access for anonymous download behavior; interstitial / confirm flows are handled in **`GoogleDriveBinaryDownloader`**, but misconfigured sharing still fails.

### 5.5 GitHub

- Optional **`GITHUB_TOKEN`** improves rate limits for **`GitHubKnowledgeFetcher`**. Deep settings (repos, commits, PRs) increase **API call volume** and latency; adjust `datasync.github-*` caps accordingly.

### 5.6 Portfolio crawl

- **`PortfolioSiteFetcher`** follows **same-host** links up to **`datasync.portfolio-max-pages`** with delays; aggressive sites or large pages still affect runtime and embedding size.

### 5.7 Security and configuration hygiene

- Treat **`application.yml`**, **`.env`**, and **`GITHUB_TOKEN`** as sensitive in real deployments; prefer environment-specific config and secrets managers for production.
- **`GlobalExceptionHandler`** maps **`IllegalStateException`** to HTTP **400** with the exception message exposed to clients: user-facing for demos, but avoid leaking internal details in production without filtering.

### 5.8 Two `WebClient` beans

- **`OpenAiClientConfig.OPENAI_WEB_CLIENT`** vs **`DataSyncConfig.EXTERNAL_WEB_CLIENT`**: OpenAI adapters must use the qualified OpenAI client so Spring does not inject the external client by mistake.

### 5.9 Operational order

- Because ingestion reads **only** `datasync.directory`, a typical first-time sequence is: **configure `datasync.*`** → **refresh** (writes `*.md`) → **reindex** (or refresh with **`reindex=true`**). Chat before that yields an empty index path.

---

## 6. Related reading in-repo

- **`README.md`**: commands, endpoints, Postman import path.
- **`postman/AskBiplaba.postman_collection.json`**: runnable request set.
- **`src/main/resources/application.yml`**: authoritative defaults and property names.

---

*Document version: aligned with the layered package structure (`domain`, `application.port`, `config`, `knowledge`, `integration`, `service`, `web`) and external-only ingestion.*
