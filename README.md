# Sirena — Custom Search Engine (V0)

A V0 full-text search engine built in Java with Spring Boot, featuring a concurrent static ingestion pipeline, pure Java positional inverted index, BM25 ranking, exact phrase search, Trie autocomplete, Redis hot-query caching, and per-IP token-bucket rate limiting.

## Tech Stack
- **Java:** `24.0.2` (target bytecode: Java 21)
- **Build Tool:** Maven Wrapper (`./mvnw` inside `sirena/`)
- **Framework:** Spring Boot `4.2.1` (Web)

## Project Structure
- `sirena/src/main/java/com/sirena/api/` — REST controllers (`/api/search`, `/api/suggest`, `/api/stats`)
- `sirena/src/main/java/com/sirena/service/` — Service interfaces & stubs
- `sirena/src/main/java/com/sirena/model/` — Domain models (`Document`, `Token`)
- `sirena/src/main/java/com/sirena/ingest/` — Static corpus parsers & concurrent ingestion pipeline contracts
- `sirena/src/main/java/com/sirena/tokenizer/` — Pure Java tokenizer & positional tracking contracts
- `sirena/src/main/java/com/sirena/index/` — Positional inverted index & append-only document store contracts
- `sirena/src/main/java/com/sirena/cache/` — Hot-query cache contract
- `sirena/src/main/java/com/sirena/ratelimit/` — Per-IP token-bucket rate limiter contract
- `data/raw/` — Downloaded static sample dumps (gitignored)
- `data/normalized/` — Normalized unified JSONL corpus output (gitignored)

## Running & Testing
```bash
cd sirena
./mvnw test
./mvnw spring-boot:run
```
