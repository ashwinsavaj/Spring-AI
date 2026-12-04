# Spring AI Hub

A Java 21 and Spring Boot REST API that accepts a prompt over HTTP, sends it to an AI model through an OpenAI-compatible Responses API, and returns the generated text.

You can connect it to either:

- **Ollama** for local, no-per-request-cost model inference (recommended for development and testing).
- **OpenAI API** for hosted models, subject to your API account's model access, rate limits, and billing.

## Features

- `POST /api/v1/chat` accepts a message and returns an AI-generated response.
- Uses the OpenAI-compatible Responses API (`POST /v1/responses`).
- Supports configurable API base URL, API key, and model.
- Works with local Ollama models as well as compatible hosted APIs.
- Request validation and centralized JSON error responses.
- Controller → Service → Client separation.
- Includes a health-check endpoint.

## Technology stack

- Java 21
- Spring Boot 3.5.6
- Maven
- Spring Web `RestClient`
- Jakarta Bean Validation
- Jackson

## Requirements

- JDK 21+
- Maven 3.9+
- For local inference: [Ollama](https://ollama.com/download)
- For hosted inference: an API key and access to a compatible model

Check your Java and Maven versions:

```bash
java -version
mvn -version
```

Both commands should report that Java 21 is being used. In IntelliJ IDEA, also set the Project SDK and Maven Runner JRE to JDK 21.

## Run locally with Ollama

Ollama lets you run a model on your own computer. No OpenAI API key or OpenAI API billing is needed for this local setup.

### 1. Install Ollama and download a model

Install Ollama from [ollama.com/download](https://ollama.com/download), then open a terminal:

```bash
ollama --version
ollama pull qwen3:8b
ollama list
```

Make sure `qwen3:8b` appears in the model list. The first model download can be several gigabytes. Response speed depends on your computer's CPU, GPU, memory, and the prompt/response length.

Keep Ollama running while you use the Spring Boot application. On Windows, the Ollama desktop app normally runs its local service in the background.

### 2. Configure the Spring Boot application

The project reads these environment variables:

| Variable | Purpose |
|---|---|
| `OPENAI_BASE_URL` | AI provider API base URL |
| `OPENAI_API_KEY` | Provider key; Ollama accepts a placeholder value |
| `OPENAI_MODEL` | Model name to send with the request |

For Ollama, use the following values.

**Git Bash:**

```bash
export OPENAI_BASE_URL="http://localhost:11434/v1"
export OPENAI_API_KEY="ollama"
export OPENAI_MODEL="qwen3:8b"
```

**Windows PowerShell:**

```powershell
$env:OPENAI_BASE_URL="http://localhost:11434/v1"
$env:OPENAI_API_KEY="ollama"
$env:OPENAI_MODEL="qwen3:8b"
```

`ollama` is only a placeholder to satisfy this application's API-key configuration. It is not a real OpenAI key and is not used to authenticate with the local Ollama server.

> Important: Start Spring Boot from the same terminal in which you set the environment variables. Environment variables set in Git Bash are not automatically passed to an already-running IntelliJ IDEA process.

### 3. Start Spring Boot

From the directory containing `pom.xml`:

```bash
mvn spring-boot:run
```

The application starts at:

```text
http://localhost:8080
```

To run it from IntelliJ IDEA instead, open **Run → Edit Configurations** and add the three environment variables above to the Spring Boot run configuration.

## Alternative: connect to the OpenAI API

To use a hosted OpenAI model instead of Ollama, set the OpenAI base URL and a valid API key:

**Git Bash:**

```bash
export OPENAI_BASE_URL="https://api.openai.com/v1"
export OPENAI_API_KEY="your_api_key"
export OPENAI_MODEL="your_available_model"
```

Use a model that is currently enabled for your API account. API usage and billing are separate from a ChatGPT subscription.

Do not commit your real API key to Git. Keep it in an environment variable or a secret manager.

## API endpoints

### Health check

```http
GET http://localhost:8080/api/v1/health
```

Example response:

```json
{
  "status": "UP",
  "service": "spring-ai"
}
```

### Send a prompt

```http
POST http://localhost:8080/api/v1/chat
Content-Type: application/json
```

Request:

```json
{
  "message": "Explain Java 21 virtual threads"
}
```

You can optionally override the configured model for one request:

```json
{
  "message": "Explain Java records with an example",
  "model": "qwen3:8b"
}
```

Example response:

```json
{
  "success": true,
  "model": "qwen3:8b",
  "responseId": "resp_...",
  "response": "..."
}
```

### cURL example

```bash
curl --request POST \
  --url http://localhost:8080/api/v1/chat \
  --header "Content-Type: application/json" \
  --data '{"message":"Say hello"}'
```

## Successful Postman test

The screenshot below shows a successful request to the Spring Boot endpoint using the local `qwen3:8b` model through Ollama. Postman received **HTTP 200 OK**. The displayed `50.38 s` is the duration of this captured test run; actual response times depend on the machine and prompt.

![Successful Postman request to Spring AI Hub](docs/images/postman-chat-success.png)<img width="887" height="451" alt="image" src="https://github.com/user-attachments/assets/387ede71-1745-44f6-8b93-b77408230787" />


## Validation and error responses

- `message` is required, must not be blank, and is limited to 20,000 characters.
- `model` is optional and limited to 100 characters.
- Invalid request bodies return HTTP `400`.
- Provider errors are returned as structured API errors.

Troubleshooting:

| Symptom | What to check |
|---|---|
| API key is not configured | Set `OPENAI_API_KEY`. For local Ollama, use `ollama` as the placeholder value. |
| Authentication failed | Confirm the base URL points to the intended provider. For Ollama, use `http://localhost:11434/v1`, not the OpenAI cloud URL. |
| Invalid URI scheme | Check that the base URL starts with `http://` or `https://`; watch for a missing leading `h`. |
| Model not found / bad request | Run `ollama list` and make sure the configured model name matches an installed model. |
| Connection refused | Confirm Ollama is installed and its local service is running. |
| Quota or rate limit | For a hosted provider, check that provider's usage, billing, and rate limits. Local Ollama requests do not consume OpenAI API credits. |

## Run tests

```bash
mvn test
```

## Project structure

```text
spring-ai-hub/
├── docs/
│   └── images/
│       └── postman-chat-success.png
├── src/
│   ├── main/
│   │   ├── java/com/ashwin/springaihub/
│   │   │   ├── client/       # AI provider HTTP integration
│   │   │   ├── config/       # Provider properties and RestClient
│   │   │   ├── controller/   # REST endpoints
│   │   │   ├── dto/          # Request and response models
│   │   │   ├── exception/    # API exceptions and global handler
│   │   │   ├── service/      # Application logic
│   │   │   └── SpringAiHubApplication.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/com/ashwin/springaihub/
├── .env.example
├── .gitignore
├── pom.xml
└── README.md
```

## Current scope and possible next steps

This project currently sends a single prompt per request. It does not persist chat history or maintain multi-turn conversations. It also returns a completed response rather than streaming tokens.

Potential future enhancements:

- Streaming responses using Server-Sent Events (SSE).
- Conversation history and persistence.
- Support for multiple AI providers behind a common interface.
- Authentication, rate limiting, and usage monitoring.
- Docker support and deployment configuration.

## Security notes

- Never commit API keys, tokens, or other secrets.
- Do not put provider credentials in Postman request bodies or frontend code.
- The local Ollama placeholder key is for local development only.
- Add authentication and request limits before exposing this service outside your trusted development environment.
