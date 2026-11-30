# AI Finance Controller

An early-stage Java application that uses the OpenAI Responses API to assess financial transactions for possible category misclassification, documentation gaps, and anomalies. Transaction inputs and AI-generated assessments are stored locally in an SQLite database.

> **Project status:** Prototype. The repository currently demonstrates a single hardcoded transaction flowing through AI analysis and SQLite persistence. It is not yet a complete finance-management or compliance platform.

## Features currently implemented

- Creates an SQLite `transactions` table if it does not already exist.
- Reads the OpenAI API key from the `OPENAI_API_KEY` environment variable.
- Sends a transaction to the OpenAI Responses API.
- Requests a JSON-formatted assessment containing:
  - `category`
  - `misclassified`
  - `missing_documentation`
  - `anomaly`
  - `reason`
  - `confidence`
- Extracts the generated text from the API response.
- Saves the transaction and AI response in SQLite.

## Technology stack

| Technology | Role |
|---|---|
| Java 25 | Application implementation |
| Maven | Build and dependency management |
| OpenAI Responses API | AI-based transaction assessment |
| SQLite | Local persistence |
| SQLite JDBC (`org.xerial:sqlite-jdbc:3.50.3.0`) | Database connectivity |
| Java `HttpClient` | HTTPS API requests |

## Project structure

```text
AI-Finance-Controller/
├── pom.xml
├── .gitignore
├── finance.db
└── src/
    └── main/
        └── java/
            └── org/
                └── example/
                    ├── Database.java
                    └── LLMApiCall.java
```

### Main components

**`LLMApiCall.java`**
- Creates the database table.
- Reads the API key from the environment.
- Defines a sample transaction (₹2,000, `Flight ticket`, category `Travel`).
- Sends the analysis request to `https://api.openai.com/v1/responses`.
- Requests JSON output and extracts the returned text.
- Saves the result through `Database.saveTransaction()`.

**`Database.java`**
- Connects to `finance.db` using SQLite JDBC.
- Creates the `transactions` table.
- Inserts the amount, description, input category, and AI response using a prepared statement.

## Database schema

The application creates the following table:

```sql
CREATE TABLE IF NOT EXISTS transactions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    amount REAL,
    description TEXT,
    input_category TEXT,
    ai_response TEXT
);
```

The database file is `finance.db`, resolved relative to the application's working directory.

## Prerequisites

- JDK 25 (the Maven compiler source and target are set to 25).
- Maven.
- An OpenAI API key with access to the model configured in `LLMApiCall.java`.

## Configuration

Set the API key as an environment variable. Do not put the key directly in source code or commit it to version control.

**Linux / macOS**
```bash
export OPENAI_API_KEY="your_api_key"
```

**Windows PowerShell**
```powershell
$env:OPENAI_API_KEY="your_api_key"
```

The model name is currently hardcoded in `LLMApiCall.java` as `gpt-5.6-luna`. Verify that this is a valid model identifier available to your API project before running the application. Change it to a model your account can access if necessary.

## Build and run

From the project root:

```bash
mvn clean package
```

Run the application using Maven:

```bash
mvn exec:java -Dexec.mainClass="org.example.LLMApiCall"
```

The repository does not currently declare the Maven Exec plugin, so if the command is unavailable, run the compiled main class from your IDE or use the Java launcher with the compiled classes and SQLite JDBC dependency on the classpath.

The application prints the HTTP status code, the extracted AI result, and a database-save confirmation when the request succeeds.

## Example assessment format

The prompt asks the model to return a JSON object with this structure:

```json
{
  "category": "Travel",
  "misclassified": false,
  "missing_documentation": "unknown",
  "anomaly": false,
  "reason": "The description indicates a flight ticket and the supplied category is Travel.",
  "confidence": 0.95
}
```

This is an illustrative example of the requested format, not a guaranteed API response.

## Current limitations

- **Hardcoded input:** The sample transaction is embedded in the Java source. There is no user input workflow yet.
- **Model configuration:** The model identifier is hardcoded rather than configurable.
- **Response parsing:** JSON is extracted through manual string scanning. A JSON library and structured parsing would be more reliable.
- **Database functionality:** Only table creation and insertion are implemented. There are no query, update, delete, or reporting operations.
- **Validation:** Transaction fields and the AI response are not comprehensively validated.
- **Error handling:** API failures are printed, but there is no retry strategy, timeout policy, or structured error handling.
- **Testing:** No automated tests are included in the supplied repository.
- **Interface:** No graphical interface, web application, or interactive command-line workflow is included.

## Recommended improvements

1. Accept transaction details through a CLI, desktop interface, or web interface.
2. Move the model identifier and other configuration into environment variables or a configuration file.
3. Use a JSON library to parse and validate the API response.
4. Add database queries for transaction history, filtering, and summaries.
5. Add input validation, API timeouts, and robust error handling.
6. Add unit and integration tests, including malformed and unsuccessful API responses.
7. Protect stored financial data and avoid logging API keys or unnecessary sensitive information.
8. Treat AI output as an advisory signal; require human review for consequential compliance decisions.

## Security and compliance note

Never commit API keys, credentials, or real sensitive financial records. The current database stores transaction descriptions and AI responses in a local SQLite file. Protect that file appropriately. An AI-generated anomaly flag is not proof of fraud, and this prototype does not independently establish regulatory compliance.

## License

No license file was included in the supplied repository. Add an appropriate `LICENSE` file before distributing or accepting external contributions.
