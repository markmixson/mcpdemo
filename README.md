# MCP Demo Project

This project is a demonstration of integrating **Spring AI** with the **Model Context Protocol (MCP)**. It showcases how an LLM can interact with local services (acting as MCP tools) to perform specific actions like calling a dummy key service.

## Overview

The application is a Spring Boot service that:
1.  Exposes an AI-powered endpoint (`/ai/generate`).
2.  Uses **Spring AI** to orchestrate conversations with an LLM.
3.  Uses the **MCP (Model Context Protocol)** to expose local Java services as tools that the LLM can invoke.
4.  Secures the endpoints using **Spring Security** and **Keycloak** (OAuth2/JWT).

## Running the Tests

The project includes integration tests which requires several environment variables and system properties to be set correctly to simulate a real-world environment.

### Prerequisites

- Java 25 or higher
- Maven (or `./mvnw`)
- A docker environment that can be accessed by testcontainers

### Running via Maven Command Line

To run the tests successfully, you must provide the necessary configuration for the AI model and the base URL. Use the following command structure:

#### Linux / macOS (Bash/Zsh)
```bash
MCPDEMO_BASE_URL="your-model-base-url" MCPDEMO_MODEL="your-model-name" MCPDEMO_API_KEY="your-api-key" MCPDEMO_HAVE_MODEL="1" MCPDEMO_KEYCLOAK_TEST_URL="keycloak-url" \
./mvnw test
```

#### Windows (PowerShell)
```powershell
$env:MCPDEMO_HAVE_MODEL="1"
$env:MCPDEMO_BASE_URL="your-model-base-url"
$env:MCPDEMO_MODEL="your-model-name"
$env:MCPDEMO_API_KEY="your-api-key"
$env:MCPDEMO_KEYCLOAK_TEST_URL="keycloak-url"
./mvnw test
```

### Parameter Explanations

| Parameter | Type | Description |
| :--- | :--- | :--- |
| `MCPDEMO_HAVE_MODEL` | Environment Variable | Needed to run McpdemoApplicationTests, can set to `1`. |
| `MCPDEMO_BASE_URL` | Environment Variable | The base URL of the LLM provider's API. |
| `MCPDEMO_MODEL` | Environment Variable | The specific model identifier to use (e.g., `gpt-4o`, `claude-3-5-sonnet`). |
| `MCPDEMO_API_KEY` | Environment Variable | Your API key for the chosen model provider. |
| `MCPDEMO_KEYCLOAK_TEST_URL` | Environment Variable | Needed to run TestKeyCloakTokenGenerator.  Provides a test JWT to allow remote clients to run the dummy test service. Not needed to run McpdemoApplicationTests |

## Remote MCP Keycloak

To make a remote MCP call, you'll need to start a keycloak server:
```
$ docker run -d --name keycloak -p 8080:8080 -e KEYCLOAK_ADMIN=admin -e KEYCLOAK_ADMIN_PASSWORD=admin -v ./src/test/resources/test-realm.json:/opt/keycloak/data/import/myrealm.json quay.io/keycloak/keycloak:26.6 start-dev --import-realm
```

Then run tests with `MCPDEMO_KEYCLOAK_TEST_URL` set:
```
MCPDEMO_KEYCLOAK_TEST_URL="http://localhost:8080" MCPDEMO_BASE_URL="http://localhost:11434/v1" MCPDEMO_MODEL="gemma-4-26B-A4B-it-qat-4bit" MCPDEMO_API_KEY="my-api-key" MCPDEMO_HAVE_MODEL=1 mvn clean install
```

You should see something like this in the logs (but with a longer):
```
token from url http://localhost:8080: long-string-here
```

Take the token and apply it to your mcp configuration.  For example with omlx:
```
{
  "servers": {
    "dummy-key-service": {
      "transport": "streamable-http",
      "url": "http://localhost:18080/mcp",
      "enabled": true,
      "timeout": 60,
      "headers": { "Authorization": "Bearer long-string-here"  }
    }
  }
}
```

Then set .vscode/launch.json:
```
{
  "configurations": [
    {
      "type": "java",
      "name": "Spring Boot-McpdemoApplication<mcpdemo>",
      "request": "launch",
      "cwd": "${workspaceFolder}",
      "mainClass": "markmixson.mcpdemo.McpdemoApplication",
      "projectName": "mcpdemo",
      "env": {
        "MCPDEMO_API_KEY": "banana",
        "MCPDEMO_BASE_URL": "http://localhost:11434/v1",
        "MCPDEMO_MODEL": "gemma-4-26B-A4B-it-qat-4bit",
        "MCPDEMO_JWT_REALM": "test",
        "spring.security.oauth2.resourceserver.jwt.issuer-uri": "http://localhost:8080",
        "server.port": 18080
      },
      "args": "",
      "envFile": "${workspaceFolder}/.env"
    }
  ]
}
```

And run run the app.  You may need to restart omlx.


## Key Features
- **Spring AI Integration**: Seamless connection between LLMs and application logic.
- **MCP Protocol**: Standardized way to expose tools to AI agents.
- **OAuth2 Security**: Robust protection using JWT tokens via Keycloak.
