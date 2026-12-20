<a id="readme-top"></a>

<!-- PROJECT SHIELDS -->
[![Contributors][contributors-shield]][contributors-url]
[![Forks][forks-shield]][forks-url]
[![Stargazers][stars-shield]][stars-url]
[![Issues][issues-shield]][issues-url]
[![Java][java-shield]][java-url]
[![Spring Boot][spring-shield]][spring-url]



<!-- PROJECT HEADER -->
<br />
<div align="center">
  <h3 align="center">Sirena — Custom Search Engine (V0)</h3>

  <p align="center">
    A V0 full-text search engine built in Java from first principles, prioritizing concurrent ingestion, positional inverted indexing, BM25 ranking, caching, rate limiting, and disk persistence.
    <br />
    <a href="docs/project_scope.md"><strong>Explore the docs »</strong></a>
    <br />
    <br />
    <a href="docs/TODOs/P1.md">Phase 1 Todo</a>
    &middot;
    <a href="https://github.com/your_username/Project_Sirena/issues/new?labels=bug">Report Bug</a>
    &middot;
    <a href="https://github.com/your_username/Project_Sirena/issues/new?labels=enhancement">Request Feature</a>
  </p>
</div>



<!-- TABLE OF CONTENTS -->
<details>
  <summary>Table of Contents</summary>
  <ol>
    <li>
      <a href="#about-the-project">About The Project</a>
      <ul>
        <li><a href="#built-with">Built With</a></li>
        <li><a href="#project-structure">Project Structure</a></li>
      </ul>
    </li>
    <li>
      <a href="#getting-started">Getting Started</a>
      <ul>
        <li><a href="#prerequisites">Prerequisites</a></li>
        <li><a href="#installation">Installation</a></li>
      </ul>
    </li>
    <li><a href="#usage">Usage</a></li>
    <li><a href="#roadmap">Roadmap</a></li>
    <li><a href="#contributing">Contributing</a></li>
    <li><a href="#license">License</a></li>
    <!-- <li><a href="#contact">Contact</a></li> -->
    <li><a href="#acknowledgments">Acknowledgments</a></li>
  </ol>
</details>



<!-- ABOUT THE PROJECT -->
## About The Project

**Sirena (V0)** is a custom full-text search engine implemented in Java with minimal external dependencies (no Elasticsearch, Solr, or Lucene). It focuses on backend and systems engineering fundamentals over live web crawling:

* **Multi-Source Static Ingestion:** Concurrent producer-consumer pipeline (`BlockingQueue` + worker pool) normalizing static dumps from Wikipedia, the Internet Archive, and research papers into a unified document schema.
* **Tokenizer & Positional Inverted Index:** Pure Java text processor (HTML/markup stripping, lowercasing, tokenization, stop-word removal, positional tracking) with thread-local mini-index merging and append-only disk persistence.
* **BM25 Ranking & Exact Phrase Search:** Relevance scoring and positional exact phrase matching over sorted posting lists.
* **Query Logging & Trie Autocomplete:** Prefix-tree autocomplete seeded by logged queries and indexed corpus terms.
* **Redis Hot-Query Cache & Rate Limiter:** Serialized query caching with TTL and `HIT`/`MISS` headers (graceful fallback if Redis is unavailable), protected by a per-IP token-bucket rate limiter.
* **HTTP API & Web UI:** REST endpoints (`/api/search`, `/api/suggest`, `/api/stats`) with highlighted snippets, configurable pagination, and a lightweight web interface.

<p align="right">(<a href="#readme-top">back to top</a>)</p>



### Built With

* [![Java][Java-badge]][java-url]
* [![Spring Boot][Spring-badge]][spring-url]
* [![Maven][Maven-badge]][maven-url]
* [![Redis][Redis-badge]][redis-url]

<p align="right">(<a href="#readme-top">back to top</a>)</p>



### Project Structure

```text
Project_Sirena/
├── docs/
│   ├── project_scope.md
│   └── TODOs/
│       └── P1.md
├── data/
│   ├── raw/                  # Downloaded static sample dumps (gitignored)
│   └── normalized/           # Normalized unified JSONL corpus (gitignored)
└── sirena/
    ├── mvnw / mvnw.cmd       # Maven Wrapper
    ├── pom.xml
    └── src/
        ├── main/java/com/sirena/
        │   ├── api/          # REST controllers (/api/search, /api/suggest, /api/stats)
        │   ├── service/      # Service contracts & stubs
        │   ├── model/        # Domain models (Document, Token)
        │   ├── ingest/       # Static corpus parsers & ingestion pipeline contracts
        │   ├── tokenizer/    # Pure Java tokenizer & position tracking contracts
        │   ├── index/        # Positional inverted index & append-only doc store contracts
        │   ├── cache/        # Redis hot-query cache contract
        │   └── ratelimit/    # Per-IP token-bucket rate limiter contract
        └── test/java/com/sirena/
```

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- GETTING STARTED -->
## Getting Started

Follow these steps to set up and run Sirena locally.

### Prerequisites

* **Java JDK 21+** (verified locally with `Java 24.0.2`; `pom.xml` targets Java `21`)
  ```sh
  java -version
  ```
* **Maven Wrapper** (`./mvnw` is bundled in `sirena/`, so a global Maven installation is not required)

### Installation

1. Clone the repository
   ```sh
   git clone https://github.com/your_username/Project_Sirena.git
   cd Project_Sirena/sirena
   ```
2. Build and run the test suite
   ```sh
   ./mvnw test
   ```
3. Start the Spring Boot server (default port `8080`)
   ```sh
   ./mvnw spring-boot:run
   ```

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- USAGE EXAMPLES -->
## Usage

Once the server is running on `http://localhost:8080`, the V0 API exposes three endpoints (currently scaffolded and returning `501 Not Implemented` until Phase 2–4 logic is implemented):

* **Search:** `GET /api/search?q=distributed+systems&page=0&size=10`
* **Autocomplete:** `GET /api/suggest?q=dist`
* **System & Index Stats:** `GET /api/stats`

Example request:
```sh
curl -i "http://localhost:8080/api/search?q=distributed+systems&page=0&size=10"
```

_For full system scope and constraints, see [docs/project_scope.md](docs/project_scope.md)._

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- ROADMAP -->
## Roadmap

- [x] **Phase 1.0 — Project Scaffold:** Git setup, `.gitignore`, Maven/Spring Boot 4.2.1 setup, package contracts, and REST route stubs
- [x] **Phase 1.1a — Corpus Acquisition & Normalization:** Downloaded `1,944` raw documents (`1,500` Wikipedia, `200` OpenAlex, `244` Internet Archive) and normalized `1,943` documents into `data/normalized/corpus.jsonl` with parser & corpus validation unit tests
- [x] **Phase 1.1b — Tokenizer & Position Tracking:** Implemented pure Java `StandardTokenizer` (HTML stripping, NFKC + `Locale.ROOT`, identifier preservation, `StopWords.ENGLISH`, `PorterStemmer`, and 0-based positional tracking) + unit tests (`18/18` passing)
- [ ] **Phase 2 — Core Index, BM25 & Phrase Search:** Positional inverted index, BM25 scorer, and exact phrase matching
- [ ] **Phase 3 — Concurrent Ingestion & Persistence:** Bounded `BlockingQueue` worker pool, segment merge, and on-disk index + append-only document store
- [ ] **Phase 4 — API, Snippets, Pagination & Logging:** Wire `/api/search`, `/api/suggest`, `/api/stats` with highlighted snippets, bounded pagination, query logging, and Trie autocomplete
- [ ] **Phase 5 — Caching, Rate Limiting & Web UI:** Redis hot-query cache, per-IP token-bucket rate limiter, minimal React/HTML UI, and cold vs. warm latency benchmarks

See [docs/TODOs/P1.md](docs/TODOs/P1.md) for the active Phase 1 checklist.

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- CONTRIBUTING -->
## Contributing

Contributions are welcome. If you have a suggestion that would improve Sirena, please fork the repo and create a pull request, or open an issue.

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- LICENSE -->
## License

See `LICENSE` for license details (if applicable).

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- CONTACT
## Contact

Project Link: [https://github.com/your_username/Project_Sirena](https://github.com/your_username/Project_Sirena)

<p align="right">(<a href="#readme-top">back to top</a>)</p> -->



<!-- ACKNOWLEDGMENTS -->
## Acknowledgments

* [Spring Boot Documentation](https://docs.spring.io/spring-boot/index.html)
* [Img Shields](https://shields.io)

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- MARKDOWN LINKS & IMAGES -->
[contributors-shield]: https://img.shields.io/github/contributors/your_username/Project_Sirena.svg?style=for-the-badge
[contributors-url]: https://github.com/your_username/Project_Sirena/graphs/contributors
[forks-shield]: https://img.shields.io/github/forks/your_username/Project_Sirena.svg?style=for-the-badge
[forks-url]: https://github.com/your_username/Project_Sirena/network/members
[stars-shield]: https://img.shields.io/github/stars/your_username/Project_Sirena.svg?style=for-the-badge
[stars-url]: https://github.com/your_username/Project_Sirena/stargazers
[issues-shield]: https://img.shields.io/github/issues/your_username/Project_Sirena.svg?style=for-the-badge
[issues-url]: https://github.com/your_username/Project_Sirena/issues
[java-shield]: https://img.shields.io/badge/Java-21%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white
[Java-badge]: https://img.shields.io/badge/Java-21%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white
[java-url]: https://openjdk.org/
[spring-shield]: https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white
[Spring-badge]: https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white
[spring-url]: https://spring.io/projects/spring-boot
[Maven-badge]: https://img.shields.io/badge/Maven-Wrapper-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white
[maven-url]: https://maven.apache.org/
[Redis-badge]: https://img.shields.io/badge/Redis-Planned-DC382D?style=for-the-badge&logo=redis&logoColor=white
[redis-url]: https://redis.io/
