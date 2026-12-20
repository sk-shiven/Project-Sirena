# Project Scope Statement

**Purpose:** This document defines the boundaries, deliverables, and constraints of the project to ensure alignment among stakeholders and manage expectations throughout the project lifecycle.

## Project Overview

**Project Name:** Sirena - Custom Search Engine (V0)

**Project Manager:** Self-directed

**Project Start Date:** December 20, 2026

**Estimated Completion Date:** January 3, 2027 (2-Week V0 Target)

## Project Objectives

To design and build a V0 full-text search engine in Java from first principles, prioritizing backend and systems engineering fundamentals—concurrent ingestion queues, custom positional inverted indexing, BM25 ranking, caching, rate limiting, and disk persistence—over live web crawling. The system will index static corpora from Wikipedia, the Internet Archive, and research papers, and expose a low-latency search API paired with a clean web UI.

## Scope Description

V0 covers an offline, multi-threaded ingestion pipeline and an online query service backed by a custom Java positional inverted index persisted to disk. Users can execute ranked keyword and exact phrase queries across static documents sourced from Wikipedia, the Internet Archive, and research papers, receive highlighted snippets with configurable pagination, benefit from Trie-based autocomplete seeded by logged queries and indexed terms, and observe Redis hot-query caching and API rate limiting in action via a lightweight web interface.

## Deliverables

- **Multi-Source Static Ingestion Pipeline**: Concurrent producer-consumer pipeline (`BlockingQueue` + worker pool) that parses and normalizes static dumps from Wikipedia, the Internet Archive, and research papers (e.g., arXiv metadata/PDF text extracts) into a unified document schema.
- **Tokenizer & Positional Inverted Index**: Pure Java text processor (HTML/markup stripping, lowercasing, tokenization, stop-word removal, positional tracking) that builds thread-local mini-indexes, merges them, and persists the index plus an append-only document store to disk.
- **BM25 Ranking & Exact Phrase Engine**: Retrieval module supporting TF-IDF/BM25 relevance scoring and positional exact phrase matching (e.g., `"distributed systems"`) over sorted posting lists.
- **Query Logging & Trie Autocomplete**: Query logging service capturing user search strings and frequencies to power a prefix-tree (Trie) autocomplete endpoint alongside indexed corpus terms.
- **Pagination & Snippet Generator**: Result formatter returning highlighted contextual snippets around matched terms/phrases, with a default page size and user-configurable pagination preferences.
- **Redis Hot-Query Cache & Rate Limiter**: Caching layer storing serialized query responses in Redis with TTL and cache `HIT`/`MISS` headers (graceful fallback if unavailable), protected by a per-IP token-bucket rate limiter.
- **HTTP API & Lightweight Web UI**: REST endpoints (`/api/search`, `/api/suggest`, `/api/stats`) connected to a minimal React/HTML search interface displaying results, snippets, autocomplete dropdown, pagination controls, and latency/cache status.

## Exclusions

- Live HTTP web crawling, BFS frontier scheduling, and `robots.txt` politeness enforcement (deferred to V1).
- Semantic / vector embedding search and RAG-based answer generation.
- Fuzzy matching / spell correction (e.g., Levenshtein distance or BK-trees).
- Distributed multi-node index sharding and replication.
- User authentication, accounts, or personalized ranking profiles.

## Constraints

- **Backend Language & Dependencies**: Core engine (tokenizer, positional inverted index, BM25 scorer, Trie, rate limiter) must be implemented in Java with minimal external dependencies—no external search engines (Elasticsearch, Solr, Lucene).
- **Static Data Sources Only**: V0 ingestion is strictly limited to offline static datasets from Wikipedia, the Internet Archive, and research papers.
- **Pagination Constraint**: Queries must enforce a system default page size (e.g., `size=10`) while allowing user-preference overrides within a bounded maximum cap (e.g., `1–50` results per page) to protect response latency and memory.
- **Single-Node Resource Budget**: The entire index, document store, Redis cache, and API server must run cleanly on a single local development machine without paid cloud infrastructure.

## Assumptions

- Clean, structured static dumps (JSON/JSONL/XML) for Wikipedia, Internet Archive items, and research paper metadata/abstracts are readily downloadable and fit within local disk limits.
- Read traffic is bursty and contains repeated queries, making Redis hot-query caching effective for reducing p95 latency.
- Logged queries collected during V0 testing and usage are sufficient to populate and demonstrate frequency-based Trie autocomplete suggestions.
- An offline batch indexing model is acceptable for V0; real-time incremental document updates are not required before V1.

## Key Milestones

| Milestone | Expected Date | Description |
| :--- | :--- | :--- |
| **1. Corpus & Tokenizer Setup** | December 20, 2026 | Download and normalize static samples from Wikipedia, Internet Archive, and research papers; complete tokenizer and position-tracking unit tests. |
| **2. Core Index, BM25 & Phrase Search** | December 22, 2026 | Implement positional inverted index, BM25 scorer, and exact phrase matching; verify relevance and accuracy via CLI. |
| **3. Concurrent Ingestion & Persistence** | December 24, 2026 | Add bounded `BlockingQueue` worker pool, segment merge step, and on-disk persistence (index + append-only doc store) for fast server restarts. |
| **4. API, Snippets, Pagination & Logging** | December 27, 2026 | Expose `/api/search`, `/api/suggest`, and `/api/stats` with default + user-preference pagination, highlighted snippets, query logging, and Trie autocomplete. |
| **5. Caching, Rate Limiting & Web UI** | January 3, 2027 | Integrate Redis hot-query cache and token-bucket rate limiter, connect the minimal React/HTML UI, and run cold vs. warm latency benchmarks. |
