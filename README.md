# Chrona

Chrona is an AI-powered organizational memory system based on the architecture document `Chrona - System Architecture Document (v1.0).pdf`.

## Implemented foundation

- Backend Spring Boot API with the locked routes: `POST /api/upload`, `POST /api/query`, `GET /api/graph`, `GET /api/timeline?date=`, and `GET /api/node/{id}`.
- Demo seed route: `POST /api/demo/seed` loads a Nimbus Commerce memory graph.
- In-memory Cognee-shaped adapter so ingestion, graph retrieval, timeline filtering, and query evidence work before Cognee Cloud credentials are wired to a real client.
- Parser stubs for meeting transcripts, ADRs, incident reports, and pull request summaries.
- React/Vite frontend with dashboard, graph explorer, upload modal, timeline filter, demo data loading, and why-reasoning search.

## Requirements

- JDK 21, Maven 3.9+, Node.js 20+.
- Optional later integrations: Ollama with Qwen 3 and Cognee Cloud credentials.

## Run backend

```bash
cd backend
mvn spring-boot:run
```

## Run frontend

From the Chrona root:

```bash
npm install
npm run dev
```

Or directly from `frontend/`:

```bash
cd frontend
npm install
npm run dev
```

The Vite dev server proxies `/api` calls to `http://localhost:8080`.

## Test with dummy data

Option 1: Open the Dashboard and click `Load Nimbus demo data`.

Option 2: Call the seed API directly:

```bash
curl -X POST http://localhost:8080/api/demo/seed
```

Option 3: Upload sample files from `demo-data/` through the Dashboard upload form.

Good test questions:

- `Why are we using PostgreSQL?`
- `What caused stale cart totals?`
- `How did checkout architecture evolve?`
- `What incident led to the outbox decision?`

## Cognee configuration

The app currently uses `InMemoryCogneeClient` as a local stand-in for Cognee Cloud. The abstraction point is `backend/src/main/java/com/chrona/cognee/CogneeClient.java`.

Put Cognee credentials in environment variables, not source code:

```bash
set COGNEE_API_KEY=your_api_key_here
set COGNEE_PROJECT_ID=your_project_id_here
set CHRONA_MEMORY_PROVIDER=cognee
```

PowerShell:

```powershell
$env:COGNEE_API_KEY="your_api_key_here"
$env:COGNEE_PROJECT_ID="your_project_id_here"
$env:CHRONA_MEMORY_PROVIDER="cognee"
```

The placeholders are read from `backend/src/main/resources/application.yml`. A real `CogneeCloudClient` still needs to be implemented against Cognee's API before `CHRONA_MEMORY_PROVIDER=cognee` can replace the in-memory adapter.

## Next development slices

1. Replace `InMemoryCogneeClient` with a real `CogneeCloudClient`.
2. Replace the rule-based `OllamaClient` extraction stub with Ollama/Qwen JSON extraction.
- Add persistence and broader Nimbus Commerce demo data, including 20 meetings, 15 decisions, PRs, and incidents.
4. Add API and component tests once dependencies are installed.
