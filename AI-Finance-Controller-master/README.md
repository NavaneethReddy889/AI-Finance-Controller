# AI Finance Controller

> **AI-powered transaction compliance and anomaly detection for financial workflows.**
> Built with Java 21, OpenAI, and SQLite — a portfolio project demonstrating applied AI in fintech.

[![Java CI](https://github.com/YOUR_USERNAME/AI-Finance-Controller/actions/workflows/maven.yml/badge.svg)](https://github.com/YOUR_USERNAME/AI-Finance-Controller/actions/workflows/maven.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Java 21](https://img.shields.io/badge/Java-21%20LTS-blue)](https://openjdk.org/projects/jdk/21/)

---

## What it does

AI Finance Controller accepts a financial transaction (amount, description, category) and asks an OpenAI language model whether it is correctly classified, whether documentation is missing, and whether it looks anomalous. The assessment — a structured JSON object — is stored in a local SQLite database for auditing.

---

## Architecture

```mermaid
flowchart LR
    A["User Input\n(CLI args or interactive)"] --> B["LLMApiCall.java\nMain Orchestrator"]
    B --> C["OpenAI\nChat Completions API\ngpt-4o-mini"]
    C --> D["Jackson\nJSON Parser"]
    D --> E["AIAssessment.java\nStructured Result"]
    E --> F["Database.java\nSQLite Persistence"]
    E --> G["Console\nFormatted Report"]
    F --> H[("finance.db\nLocal Storage")]
```

---

## Features

| Feature | Status |
|---|---|
| Interactive CLI input or argument mode | ✅ |
| AI transaction classification & anomaly detection | ✅ |
| Structured JSON response with Jackson | ✅ |
| SQLite persistence with timestamps | ✅ |
| Transaction history viewer | ✅ |
| Delete transaction by ID | ✅ |
| Configurable model via environment variable | ✅ |
| Self-contained fat JAR | ✅ |
| GitHub Actions CI pipeline | ✅ |
| JUnit 5 unit tests | ✅ |

---

## Sample output

```
── New Transaction ─────────────────────────────────────────
  Amount (₹)   : 2000
  Description  : Flight ticket
  Category     : Travel
─────────────────────────────────────────────────────────────

Analysing: Transaction{amount=₹2000.00, description='Flight ticket', category='Travel'}
Model    : gpt-4o-mini

┌─ AI Assessment ─────────────────────────────────────────
│  Category           : Travel
│  Misclassified      : ✓  No
│  Missing Docs       : unknown
│  Anomaly Detected   : ✓  No
│  Confidence         : 95%
│  Reason             : Description 'Flight ticket' aligns with the Travel category.
└─────────────────────────────────────────────────────────

✅  Transaction saved to finance.db

View transaction history? [y/N] y

╔══ Transaction History ══════════════════════════════════════╗
  ID   │ Amount (₹)  │ Description            │ Category     │ Recorded At
  ─────┼────────────┼────────────────────────┼──────────────┼──────────────────────
  1    │ 2000.0     │ Flight ticket           │ Travel       │ 2026-11-30 17:08:42
╚═════════════════════════════════════════════════════════════╝
```

---

## Technology stack

| Technology | Role |
|---|---|
| Java 21 (LTS) | Application implementation |
| Maven | Build and dependency management |
| OpenAI Chat Completions API | AI-based transaction assessment |
| Jackson (`jackson-databind`) | JSON serialisation / deserialisation |
| SQLite | Local persistence |
| SQLite JDBC (`org.xerial:sqlite-jdbc`) | Database connectivity |
| Java `HttpClient` | HTTPS API requests |
| JUnit 5 | Unit testing |
| GitHub Actions | Continuous integration |

---

## Project structure

```
AI-Finance-Controller/
├── .github/
│   └── workflows/
│       └── maven.yml              # CI: build + test on every push
├── src/
│   ├── main/java/org/example/
│   │   ├── AIAssessment.java      # Jackson-mapped AI response model
│   │   ├── Database.java          # SQLite data-access layer
│   │   ├── LLMApiCall.java        # Main class & OpenAI client
│   │   └── Transaction.java       # Immutable transaction record
│   └── test/java/org/example/
│       ├── DatabaseTest.java      # JUnit 5 database tests
│       └── LLMApiCallTest.java    # JUnit 5 parsing & logic tests
├── .gitignore
├── CHANGELOG.md
├── CONTRIBUTING.md
├── LICENSE
├── README.md
├── config.properties.example      # Configuration template
└── pom.xml
```

---

## Prerequisites

| Tool | Minimum version |
|---|---|
| JDK | 21 |
| Maven | 3.9+ |
| OpenAI API key | — |

---

## Setup & configuration

**1. Clone the repository**
```bash
git clone https://github.com/YOUR_USERNAME/AI-Finance-Controller.git
cd AI-Finance-Controller
```

**2. Set environment variables**

```bash
# Linux / macOS
export OPENAI_API_KEY="sk-..."
export OPENAI_MODEL="gpt-4o-mini"   # optional — this is the default

# Windows PowerShell
$env:OPENAI_API_KEY="sk-..."
$env:OPENAI_MODEL="gpt-4o-mini"
```

> Never put your API key directly in source code or commit it to version control.

---

## Build and run

**Run tests** (no API key required):
```bash
mvn clean test
```

**Run interactively** (prompts for input):
```bash
mvn exec:java
```

**Run with CLI arguments** (`amount` `description` `category`):
```bash
mvn exec:java -Dexec.args="2000 'Flight ticket' Travel"
```

**Build a fat JAR** and run it anywhere:
```bash
mvn clean package
java -jar target/ai-finance-controller-1.0.0.jar 500 "Lunch" "Food"
```

---

## Database schema

```sql
CREATE TABLE IF NOT EXISTS transactions (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    amount          REAL    NOT NULL,
    description     TEXT    NOT NULL,
    input_category  TEXT    NOT NULL,
    ai_response     TEXT,
    created_at      TEXT    DEFAULT (datetime('now'))
);
```

---

## AI assessment format

The model is asked to return a JSON object with this exact structure:

```json
{
  "category": "Travel",
  "misclassified": false,
  "missing_documentation": "unknown",
  "anomaly": false,
  "reason": "The description 'Flight ticket' aligns with the supplied category Travel.",
  "confidence": 0.95
}
```

---

## Known limitations

- **No multi-transaction batch input** — one transaction per run.
- **Local database only** — no cloud sync, multi-user support, or export.
- **AI output is advisory** — not a substitute for formal compliance review.
- **No authentication** — the app and database have no access controls.

---

## Roadmap

1. Accept a CSV file of transactions for batch processing.
2. Add a simple web UI (Spring Boot or Javalin).
3. Export transaction history to CSV / PDF.
4. Support multiple AI providers (Gemini, Claude).
5. Add Docker support for one-command deployment.

---

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for setup instructions, branching strategy, and PR guidelines.

---

## Security notice

Never commit API keys, credentials, or real financial records. The local `finance.db` file contains transaction descriptions and AI responses — treat it as sensitive data. An AI-generated anomaly flag is not proof of fraud and does not establish regulatory compliance.

---

## License

This project is licensed under the [MIT License](LICENSE).
