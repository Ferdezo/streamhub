# StreamHub

VOD aggregator platform demonstrating schema-driven architecture with JSON Schema as the single source of truth.

## Architecture

```
JSON Schema (Single Source of Truth)
         │
         ├──► Backend: Java classes generated via jsonschema2pojo
         │              Polymorphic deserialization via Jackson
         │
         └──► Frontend: TypeScript types generated via generate-types.js
                        Dynamic UI rendering based on schema metadata
```

## Prerequisites

- Java 25+
- Maven 3.9+
- Node.js 18+

## Running the Application

### 1. Start Backend (Spring Boot)

```bash
cd streamhub
mvn spring-boot:run
```

Backend runs at http://localhost:8080

### 2. Start Frontend (React)

```bash
cd streamhub/frontend
npm install
npm start
```

Frontend runs at http://localhost:3000

## Project Structure

```
streamhub/
├── src/main/resources/schemas/providers/   # JSON Schema - Single Source of Truth
│   ├── netflix-session.json
│   ├── hbo-session.json
│   └── amazon-session.json
├── src/main/java/com/streamhub/
│   ├── model/
│   │   └── StreamingSession.java           # Common interface
│   ├── generated/                          # Auto-generated from schemas
│   │   ├── NetflixSession.java
│   │   ├── HBOSession.java
│   │   ├── AmazonSession.java
│   │   └── VideoQuality.java
│   ├── provider/
│   │   ├── StreamingProvider.java
│   │   ├── DefaultIntegration.java         # Template for new providers
│   │   ├── netflix/NetflixIntegration.java
│   │   ├── hbo/HBOMaxIntegration.java
│   │   └── amazon/AmazonPrimeIntegration.java
│   ├── config/
│   │   ├── PolymorphicSessionObjectMapper.java  # Jackson polymorphic config
│   │   └── WebConfig.java
│   ├── service/StreamingService.java
│   └── web/
│       ├── StreamingController.java
│       └── dto/
│           ├── PlayRequest.java            # Contains StreamingSession
│           └── PlayResponse.java           # Returns StreamingSession
└── frontend/
    ├── scripts/generate-types.js           # TypeScript generator
    └── src/
        ├── types/
        │   ├── generated.ts                # Auto-generated from schemas
        │   └── api.ts
        └── App.tsx                         # Schema-driven UI
```

## Adding a New Provider

### 1. Create JSON Schema

```bash
# src/main/resources/schemas/providers/disney-session.json
```

```json
{
  "type": "object",
  "javaType": "com.streamhub.generated.DisneySession",
  "javaInterfaces": ["com.streamhub.model.StreamingSession"],
  "properties": {
    "providerType": { "type": "string", "default": "disney" },
    "contentId": { "type": "string" },
    "title": { "type": "string" },
    "userId": { "type": "string" }
  },
  "required": ["contentId", "title", "userId"]
}
```

### 2. Create Provider Integration

```java
// Using DefaultIntegration (simplest)
providers.put("disney", new DefaultIntegration("Disney+"));

// Or custom implementation
public class DisneyIntegration implements StreamingProvider {
    @Override
    public String startSession(StreamingSession session) {
        log.info("Starting Disney+ session: {}", session);
        return "DISNEY-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
    }
}
```

### 3. Register Provider

Add to `StreamingConfig` providers map and controller endpoints.

### 4. Regenerate Frontend Types

```bash
cd frontend
npm run generate-types
```

Frontend automatically adapts - no code changes needed.

## API

### POST /api/play

Request (polymorphic session):
```json
{
  "session": {
    "providerType": "netflix",
    "contentId": "WT-001",
    "title": "The Witcher",
    "userId": "geralt-of-rivia",
    "quality": "UHD_4K"
  }
}
```

Response:
```json
{
  "sessionId": "NETFLIX-ABC12",
  "status": "playing",
  "session": {
    "providerType": "netflix",
    "contentId": "WT-001",
    "title": "The Witcher",
    "userId": "geralt-of-rivia",
    "quality": "UHD_4K"
  }
}
```

### GET /api/providers

Returns available streaming providers.

### GET /api/catalog

Returns available content catalog.

## Schema-Driven Features

### Backend
- **jsonschema2pojo**: Generates Java classes from JSON schemas
- **Jackson Polymorphic**: Auto-discovers `StreamingSession` implementations
- **PolymorphicSessionObjectMapper**: Registers subtypes based on `providerType`

### Frontend
- **generate-types.js**: Generates TypeScript from schemas
- **SESSION_FIELDS**: Field metadata (labels, types, providers)
- **PROVIDER_CONFIG**: Provider capabilities (hasQuality, etc.)
- **Dynamic rendering**: UI adapts to schema changes automatically

## Adding a New Field

1. Add field to JSON schema(s)
2. Run `mvn compile` (regenerates Java)
3. Run `npm run generate-types` (regenerates TypeScript)
4. Both backend and frontend automatically handle the new field
