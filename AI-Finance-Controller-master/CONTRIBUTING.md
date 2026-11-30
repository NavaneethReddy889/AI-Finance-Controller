# Contributing to AI Finance Controller

Thank you for your interest in contributing! This guide walks you through setting up the project locally and submitting your first pull request.

## Prerequisites

| Tool | Version |
|---|---|
| JDK | 21 or later (LTS) |
| Maven | 3.9+ |
| Git | any recent version |
| OpenAI API key | required only to run the app, not for tests |

## Local Setup

1. **Fork** this repository and clone your fork:
   ```bash
   git clone https://github.com/<your-username>/AI-Finance-Controller.git
   cd AI-Finance-Controller
   ```

2. **Set your API key** (optional — only needed for running the app end-to-end):
   ```bash
   # Linux / macOS
   export OPENAI_API_KEY="your_api_key_here"
   export OPENAI_MODEL="gpt-4o-mini"   # optional, this is already the default

   # Windows PowerShell
   $env:OPENAI_API_KEY="your_api_key_here"
   ```

3. **Build and run unit tests** (no API key needed):
   ```bash
   mvn clean test
   ```

4. **Run the application interactively**:
   ```bash
   mvn exec:java
   ```

5. **Run with CLI arguments** (amount, description, category):
   ```bash
   mvn exec:java -Dexec.args="2000 'Flight ticket' Travel"
   ```

6. **Build a self-contained fat JAR**:
   ```bash
   mvn clean package
   java -jar target/ai-finance-controller-1.0.0.jar
   ```

## Branching Strategy

| Branch purpose | Naming convention |
|---|---|
| New feature | `feature/<short-description>` |
| Bug fix | `fix/<short-description>` |
| Documentation update | `docs/<short-description>` |
| Tests only | `test/<short-description>` |

Always branch from `main`.

## Submitting a Pull Request

1. Create a new branch from `main`.
2. Make your changes — keep commits small and descriptive.
3. Add or update tests to cover your change.
4. Run `mvn clean test` and confirm all tests pass.
5. Push and open a PR against `main`. Describe *what* changed and *why*.
6. Link any related issues.

## Code Style

- Standard Java conventions: `camelCase` for variables/methods, `PascalCase` for classes.
- Keep lines under 120 characters.
- Document public APIs with Javadoc.
- Use `@JsonIgnoreProperties(ignoreUnknown = true)` on all Jackson model classes.
- Avoid hardcoding values that belong in environment variables or configuration.

## Reporting Issues

Open an issue and include:
- What you expected to happen
- What actually happened
- Steps to reproduce
- Your environment (OS, JDK version, Maven version)

## Security

**Never** commit API keys, credentials, or real financial data. If you discover a security vulnerability, please open a private security advisory rather than a public issue.
