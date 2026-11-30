# 💰 AI Finance Controller

An AI-powered financial transaction compliance and anomaly detection tool built with **Java 21** and **OpenAI**. Submit a transaction and get back an instant AI assessment — category validation, misclassification detection, missing documentation hints, and anomaly flags — all stored in a local **SQLite** database.

---

## ✨ Features

| Feature | Description |
|---|---|
| 🤖 **AI Assessment** | Analyses each transaction via OpenAI's Chat Completions API |
| ✅ **Compliance Check** | Flags misclassified or anomalous transactions |
| 📋 **Documentation Hints** | Tells you what supporting documents may be missing |
| 🗄️ **Local Persistence** | Saves all results to a local SQLite `finance.db` |
| 🖥️ **Dual Input Mode** | Interactive CLI prompts *or* direct command-line arguments |
| 📜 **Transaction History** | View a formatted history table of past transactions |

---

## 🏗️ Project Structure

```
ai-finance-controller/
├── src/
│   ├── main/java/org/example/
│   │   ├── LLMApiCall.java      # Entry point — orchestrates the full flow
│   │   ├── Transaction.java     # Immutable value object for a transaction
│   │   ├── AIAssessment.java    # Jackson POJO for the AI JSON response
│   │   └── Database.java        # SQLite data-access layer (CRUD)
│   └── test/java/org/example/
│       ├── LLMApiCallTest.java  # Unit tests for API helpers
│       └── DatabaseTest.java    # Unit tests for the data layer
├── config.properties.example    # Configuration reference (copy & fill in)
├── finance.db                   # SQLite database (auto-created on first run)
├── pom.xml                      # Maven build descriptor
└── .github/workflows/maven.yml  # GitHub Actions CI pipeline
```

---

## 🚀 Getting Started

### Prerequisites

- **Java 21+** (Temurin / OpenJDK)
- **Maven 3.8+**
- An **OpenAI API key** — get one at [platform.openai.com/api-keys](https://platform.openai.com/api-keys)

### 1. Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/AI-Finance-Controller.git
cd AI-Finance-Controller
```

### 2. Set your OpenAI API key

```bash
# Linux / macOS
export OPENAI_API_KEY="sk-..."

# Windows (Command Prompt)
set OPENAI_API_KEY=sk-...
```

> **Optionally**, set the model (default is `gpt-4o-mini`):
> ```bash
> export OPENAI_MODEL=gpt-4o
> ```

### 3. Run the application

#### Interactive mode (prompts for input)

```bash
mvn exec:java
```

#### Argument mode (amount, description, category)

```bash
mvn exec:java -Dexec.args="2000 'Flight ticket' Travel"
```

#### Fat-JAR mode (after building)

```bash
mvn package -DskipTests
java -jar target/ai-finance-controller-1.0.0.jar 2000 "Flight ticket" Travel
```

---

## 🧠 AI Assessment Output

For each transaction, the AI returns a structured JSON assessment rendered like this:

```
┌─ AI Assessment ─────────────────────────────────────────
│  Category           : Travel
│  Misclassified      : ✓  No
│  Missing Docs       : Boarding pass or e-ticket
│  Anomaly Detected   : ✓  No
│  Confidence         : 92%
│  Reason             : Amount is consistent with domestic air travel; category matches.
└─────────────────────────────────────────────────────────
```

### Assessment fields

| Field | Type | Description |
|---|---|---|
| `category` | string | AI-suggested category for the transaction |
| `misclassified` | boolean | Whether the user-supplied category looks wrong |
| `missing_documentation` | string | Documents that should accompany this transaction |
| `anomaly` | boolean | Whether the transaction looks unusual |
| `confidence` | float (0–1) | Model's confidence in its assessment |
| `reason` | string | Plain-English explanation |

---

## 🗄️ Database Schema

Transactions are stored in `finance.db` (SQLite):

```sql
CREATE TABLE transactions (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    amount         REAL    NOT NULL,
    description    TEXT    NOT NULL,
    input_category TEXT    NOT NULL,
    ai_response    TEXT,                             -- raw JSON from OpenAI
    created_at     TEXT DEFAULT (datetime('now'))
);
```

---

## ⚙️ Configuration

Copy `config.properties.example` to `config.properties` and fill in your values:

```properties
# Required
OPENAI_API_KEY=your_openai_api_key_here

# Optional — defaults to gpt-4o-mini
OPENAI_MODEL=gpt-4o-mini
```

> **Never commit `config.properties`** — it is already listed in `.gitignore`.

---

## 🧪 Running Tests

```bash
mvn test
```

Tests cover transaction resolution logic, API response parsing, and the SQLite data layer. The database tests use an in-memory SQLite instance so they leave no files behind.

---

## 🔄 CI/CD

A **GitHub Actions** workflow (`.github/workflows/maven.yml`) runs on every push and pull request to `main`/`master`:

1. Checks out the repository
2. Sets up JDK 21 (Temurin)
3. Runs the full test suite (`mvn test`)
4. Packages the fat JAR (`mvn package`)
5. Uploads the JAR as a build artifact (retained for 7 days)

---

## 📦 Dependencies

| Dependency | Version | Purpose |
|---|---|---|
| `org.xerial:sqlite-jdbc` | 3.46.1.3 | SQLite JDBC driver |
| `com.fasterxml.jackson.core:jackson-databind` | 2.17.2 | JSON serialisation / deserialisation |
| `org.junit.jupiter:junit-jupiter` | 5.11.3 | Unit & integration testing |

---

## 📄 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
