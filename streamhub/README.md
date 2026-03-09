# StreamHub

VOD aggregator platform demonstrating **manual implementation** without code generation.

## Architecture

```
Manual Implementation (No Single Source of Truth)
         │
         ├──► Backend: Hand-written Java classes
         │              - NetflixSession.java
         │              - HBOSession.java
         │              - AmazonSession.java
         │              - VideoQuality.java (enum)
         │
         └──► Frontend: Hand-written TypeScript types
                        - generated.ts (manually maintained)
```

## Prerequisites

- Java 25+
- Maven 3.9+
- Node.js 18+

## Quick Start

```bash
cd streamhub
make install    # Install frontend dependencies (first time only)
make build      # Build backend
make run        # Start both backend and frontend
```

## Makefile Commands

| Command | Description |
|---------|-------------|
| `make install` | Install frontend npm dependencies |
| `make build` | Build backend |
| `make run-backend` | Start Spring Boot (http://localhost:8080) |
| `make run-frontend` | Start React dev server (http://localhost:3000) |
| `make run` | Start both backend and frontend |
| `make test` | Run backend tests |
| `make clean` | Clean build artifacts |

## Running Manually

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
├── src/main/java/com/streamhub/
│   ├── model/
│   │   └── StreamingSession.java           # Common interface
│   ├── provider/
│   │   ├── StreamingProvider.java
│   │   ├── DefaultIntegration.java
│   │   ├── netflix/
│   │   │   ├── NetflixSession.java         # Manual DTO
│   │   │   ├── VideoQuality.java           # Manual enum
│   │   │   └── NetflixIntegration.java
│   │   ├── hbo/
│   │   │   ├── HBOSession.java             # Manual DTO
│   │   │   └── HBOMaxIntegration.java
│   │   └── amazon/
│   │       ├── AmazonSession.java          # Manual DTO
│   │       └── AmazonPrimeIntegration.java
│   ├── config/
│   │   ├── PolymorphicSessionObjectMapper.java
│   │   └── WebConfig.java
│   ├── service/StreamingService.java
│   └── web/
│       ├── StreamingController.java
│       └── dto/
│           ├── PlayRequest.java
│           └── PlayResponse.java
└── frontend/
    └── src/
        ├── types/
        │   ├── generated.ts                # Manual TypeScript types
        │   └── api.ts
        └── App.tsx

## Adding a New Field (e.g., `bitrate` to Netflix)

**With manual implementation, you must modify multiple files:**

### 1. Java Session Class
```java
// src/main/java/com/streamhub/provider/netflix/NetflixSession.java
private Integer bitrate;

public Integer getBitrate() { return bitrate; }
public void setBitrate(Integer bitrate) { this.bitrate = bitrate; }
public NetflixSession withBitrate(Integer bitrate) {
    this.bitrate = bitrate;
    return this;
}
```

### 2. TypeScript Interface
```typescript
// frontend/src/types/generated.ts
export interface NetflixSession {
  providerType?: 'netflix';
  contentId: string;
  title: string;
  userId: string;
  quality?: VideoQuality;
  bitrate?: number;  // ADD THIS
}
```

### 3. TypeScript PROVIDER_CONFIG
```typescript
// frontend/src/types/generated.ts
'netflix': {
  interfaceName: 'NetflixSession',
  fields: ['contentId', 'title', 'userId', 'quality', 'bitrate'] as const,  // ADD 'bitrate'
  hasQuality: true,
  qualityDefault: 'HD'
}
```

### 4. TypeScript SESSION_FIELDS
```typescript
// frontend/src/types/generated.ts
bitrate: {
  label: 'Bitrate',
  isEnum: false,
  enumType: undefined,
  providers: ['netflix'] as const
}
```

### 5. Update toString() in Java
```java
// NetflixSession.java
@Override
public String toString() {
    return "NetflixSession{" +
            "providerType='" + providerType + '\'' +
            ", contentId='" + contentId + '\'' +
            ", title='" + title + '\'' +
            ", userId='" + userId + '\'' +
            ", quality=" + quality +
            ", bitrate=" + bitrate +  // ADD THIS
            '}';
}
```

**Total: 5 files to modify for one field!**

## Adding a New Enum Field

Even more work required:

1. Create Java enum class
2. Add field to Java session class (getter, setter, builder method)
3. Add TypeScript type union
4. Add to ENUM_CONFIG with values, selectable, labels
5. Add to interface
6. Add to PROVIDER_CONFIG fields
7. Add to SESSION_FIELDS with isEnum: true

**Total: 7+ locations to modify!**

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

## The Problem with Manual Approach

| Change | Files to Modify |
|--------|-----------------|
| Add simple field to one provider | 5 files |
| Add enum field to one provider | 7+ files |
| Add field to all providers | 15+ files |
| Rename a field | All files containing the field |

**This is why schema-driven approaches exist** - to maintain a Single Source of Truth and generate code automatically.
