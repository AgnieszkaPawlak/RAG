# RAG Demo — AI-Powered Test Risk Analysis

A Java-based demonstration of **Retrieval-Augmented Generation (RAG)** applied to software testing. The application identifies relevant user stories from a local corpus and leverages LLMs to generate targeted risk assessments and test recommendations.

## Architecture Overview

1. **User query** — The tester describes the area of interest (e.g., "update booking")
2. **Document retrieval** — Cosine similarity is used to rank and select the most relevant user story from the embedded corpus
3. **Prompt construction** — The retrieved document and user query are injected into a structured prompt template
4. **LLM inference** — The prompt is sent to a language model, which returns a prioritized list of risks to test against

## Available Implementations

| Class | LLM Provider | Notes |
|---|---|---|
| `GeminiApiRAG` | Google Gemini (cloud) | Requires a Google AI API key |
| `OllamaRAG` | Ollama (local) | Runs entirely on-premise, no API key needed |

## Prerequisites

- **Java 21+**
- **Maven 3.8+**
- For `GeminiApiRAG`: API key from [Google AI Studio](https://aistudio.google.com/apikey)
- For `OllamaRAG`: [Ollama](https://ollama.com/) installed locally

### Ollama Setup

1. Download and install Ollama from [ollama.com](https://ollama.com/)
2. Verify the installation:
   ```bash
   ollama --version
   ```
3. Pull a model (e.g., `phi3`):
   ```bash
   ollama pull phi3
   ```
4. Confirm the model is available:
   ```bash
   ollama list
   ```
5. Start the Ollama server (runs on `http://localhost:11434` by default):
   ```bash
   ollama serve
   ```

## Configuration

Copy the environment template and populate it with your credentials:

```bash
cp .env.example .env
```

| Variable | Used by | Default | Description |
|---|---|---|---|
| `GEMINI_API_KEY` | `GeminiApiRAG` | — | Google AI API key (required) |
| `GEMINI_MODEL` | `GeminiApiRAG` | `gemini-2.5-flash` | Gemini model identifier |
| `OLLAMA_URL` | `OllamaRAG` | `http://localhost:11434/api/generate` | Ollama API endpoint |
| `OLLAMA_MODEL` | `OllamaRAG` | `phi3` | Local model name |

## Build & Run

### Compile

```bash
mvn clean compile
```

### Run with Gemini (cloud)

```bash
mvn compile exec:java -Dexec.mainClass="GeminiApiRAG"
```

### Run with Ollama (local)

```bash
mvn compile exec:java -Dexec.mainClass="OllamaRAG"
```

> **Tip:** In VS Code with the Java Extension Pack, click the **Run** button above the `main` method.

## Project Structure

```
src/main/java/
  GeminiApiRAG.java            # Gemini-backed RAG pipeline
  OllamaRAG.java               # Ollama-backed RAG pipeline
src/main/resources/data/      # User story corpus (plain text documents)
.env.example                  # Environment variable template
pom.xml                       # Maven project descriptor
```
