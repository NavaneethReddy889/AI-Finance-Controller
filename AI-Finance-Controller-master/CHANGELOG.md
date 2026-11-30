# Changelog

All notable changes to AI Finance Controller are documented here.

Format follows [Keep a Changelog](https://keepachangelog.com/en/1.0.0/).  
Versioning follows [Semantic Versioning](https://semver.org/).

---

## [1.0.0] – 2026-11-30

### Added
- Interactive CLI input for transaction details (amount, description, category).
- CLI argument mode: pass `amount description category` directly on the command line.
- `Transaction` record for type-safe, immutable transaction representation.
- `AIAssessment` POJO with Jackson annotations for structured AI response parsing.
- Proper JSON serialisation/deserialisation using Jackson (`jackson-databind`).
- `Database.getAllTransactions()` — retrieves full transaction history as a list.
- `Database.printHistory()` — pretty-prints transaction history to stdout.
- `Database.deleteTransaction(int id)` — removes a record by primary key.
- `created_at` timestamp column in the `transactions` table.
- JUnit 5 unit tests for `Database` and `LLMApiCall` logic (no API key required).
- GitHub Actions CI workflow (`maven.yml`) — builds and runs tests on every push and PR.
- Maven Shade plugin for a self-contained executable fat JAR.
- Maven Exec plugin declared in `pom.xml` so `mvn exec:java` works out of the box.
- `CONTRIBUTING.md` with setup, branching, and PR guidelines.
- `LICENSE` (MIT).
- `config.properties.example` for configuration reference.

### Changed
- Switched from OpenAI Responses API (`/v1/responses`) to Chat Completions API
  (`/v1/chat/completions`) for broader stability and model support.
- Model identifier now read from the `OPENAI_MODEL` environment variable
  (default: `gpt-4o-mini`).
- Java compiler target updated from 25 to 21 (LTS).
- `pom.xml` `artifactId` renamed from `OpenAIJavaJdk` to `ai-finance-controller`.
- HTTP client now has explicit connect (30 s) and request (60 s) timeouts.

### Fixed
- `finance.db` and `*.db` added to `.gitignore` — database file no longer tracked.
- `mvn exec:java` now works (Exec plugin was missing from `pom.xml` previously).
- Replaced the non-existent model `gpt-5.6-luna` with configurable real model.
- Replaced fragile manual string scanning with robust Jackson JSON parsing.

---

## [0.1.0] – 2026-11-28  *(initial prototype)*

### Added
- Proof-of-concept: single hardcoded transaction analysed via OpenAI Responses API.
- SQLite persistence with `Database.createTable()` and `Database.saveTransaction()`.
- Basic `pom.xml` with `sqlite-jdbc` dependency.
