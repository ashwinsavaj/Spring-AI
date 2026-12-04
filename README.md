# Spring AI Hub

A Java 21 / Spring Boot REST API that forwards prompts to the OpenAI Responses API and returns the generated text.

## Features

- `POST /api/v1/chat` accepts a user message and returns an AI-generated response.
- Uses OpenAI's Responses API (`POST /v1/responses`).
- Model, API key, and API base URL are configurable through environment variables.
- Request validation and centralized JSON error responses.
- Keeps the OpenAI API key on the server; clients should never send the key in request bodies.
- Small Controller → Service → Client structure.

## Requirements

- Java 21+
- Maven 3.9+
- An OpenAI API key with API access and billing configured

## Configuration

Set these environment variables before starting the application:

| Variable | Required | Default | Purpose |
|---|---:|---|---|
| `OPENAI_API_KEY` | Yes | empty | Your OpenAI API key |
| `OPENAI_MODEL` | No | `gpt-6.2-astra` | Model used when `model` is omitted from the request |
| `OPENAI_BASE_URL` | No | `https://api.openai.com/v1` | OpenAI API base URL |

### Windows PowerShell

```powershell
$env:OPENAI_API_KEY="your_api_key"
$env:OPENAI_MODEL="gpt-6.2-astra"
```

### macOS / Linux

```bash
export OPENAI_API_KEY="your_api_key"
export OPENAI_MODEL="gpt-6.2-astra"
```

Do not put a real API key in `application.yml`, commit it to Git, or expose it in frontend code. The API key is separate from a ChatGPT subscription.

## Run the application

From the project root:

```bash
mvn spring-boot:run
```

The application starts at `http://localhost:8080`.

## API endpoints

### Health check

```http
GET /api/v1/health
```

Example response:

```json
{
  "status": "UP",
  "service": "spring-ai-hub"
}
```

### Send a prompt

```http
POST /api/v1/chat
Content-Type: application/json
```

Request:

```json
{
  "message": "Explain Java microservices architecture"
}
```

You can optionally override the configured model for an individual request:

```json
{
  "message": "Explain Java records with an example",
  "model": "gpt-6.2-astra"
}
```

Example response:

```json
{
  "success": true,
  "model": "gpt-6.2-astra",
  "responseId": "resp_...",
  "response": "Java records are a concise way to declare data-carrier classes..."
}
```

Example cURL:

```bash
curl --request POST \
  --url http://localhost:8080/api/v1/chat \
  --header 'Content-Type: application/json' \
  --data '{"message":"Explain Java microservices architecture"}'
```

## Validation and errors

- `message` is required, must not be blank, and is limited to 20,000 characters.
- `model` is optional and limited to 100 characters.
- Validation failures return HTTP `400` with field-level details.
- OpenAI authentication, quota, permission, invalid-model, and transient service errors are translated into safe API error messages.

## Run tests

```bash
mvn test
```

## Project structure

```text
spring-ai-hub/
├── src/main/java/com/ashwin/springaihub/
│   ├── client/       # OpenAI HTTP integration
│   ├── config/       # OpenAI configuration properties and RestClient
│   ├── controller/   # REST controllers
│   ├── dto/          # Request and response records
│   ├── exception/    # API exceptions and global error handling
│   ├── service/      # Application/business logic
│   └── SpringAiHubApplication.java
├── src/main/resources/application.yml
└── src/test/java/    # Unit tests
```

## Notes

- This starter forwards one prompt per request; it does not persist chat history or maintain multi-turn conversations yet.
- Model availability can vary by API project. Change `OPENAI_MODEL` to a model enabled for your API account.
- Requests are synchronous. For production use, consider adding authentication, rate limiting, request timeouts, observability, and usage-cost controls before exposing the endpoint publicly.
