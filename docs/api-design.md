# API Design

## Project Name

**Leaderboard Management System**

---

# 1. Overview

The Leaderboard Management System exposes REST APIs that allow game developers, tournament organizers, and third-party applications to integrate with the platform.

The API follows RESTful design principles and is versioned to support future backward-compatible enhancements.

Base URL

```text
/api/v1
```

---

# 2. API Design Principles

The following principles are followed throughout the project.

## RESTful Endpoints

Resources are represented using nouns.

Examples

```text
/games
/scores
/rankings
```

instead of

```text
/createGame
/getRanking
```

---

## Stateless Communication

Each request contains all required information.

The server does not maintain session state.

---

## JSON Communication

All request and response payloads use JSON.

Example

```http
Content-Type: application/json
```

---

## Standard HTTP Methods

| Method | Purpose          |
| ------ | ---------------- |
| GET    | Read data        |
| POST   | Create data      |
| PUT    | Update resources |
| DELETE | Remove resources |

Current implementation primarily uses GET and POST.

---

# 3. API Versioning

All APIs begin with

```text
/api/v1
```

Example

```text
/api/v1/games
```

Future versions

```text
/api/v2
```

allow changes without breaking existing integrations.

---

# 4. Authentication (Future)

Current Version

No authentication.

Future versions will support

* JWT
* OAuth2
* API Keys

Recommended flow

```text
Developer

↓

Login

↓

Receive API Key

↓

Submit Scores

↓

Retrieve Leaderboard
```

---

# 5. Game Module APIs

---

## Register Game

### Endpoint

```http
POST /api/v1/games
```

Purpose

Registers a new game on the platform.

---

### Request

```json
{
    "name": "BGMI",
    "developerName": "Krafton",
    "description": "Battle Royale",
    "leaderboardLimit": 500,
    "rankingStrategy": "CURRENT_SCORE",
    "supportedModes": [
        "SOLO",
        "DUO",
        "SQUAD"
    ]
}
```

---

### Response

```json
{
    "gameId": 1,
    "name": "BGMI",
    "developerName": "Krafton",
    "description": "Battle Royale",
    "leaderboardLimit": 500,
    "rankingStrategy": "CURRENT_SCORE",
    "supportedModes": [
        "SOLO",
        "DUO",
        "SQUAD"
    ]
}
```

---

### HTTP Status

| Code | Meaning             |
| ---- | ------------------- |
| 201  | Created             |
| 400  | Validation Failed   |
| 409  | Game Already Exists |

---

# 6. Score Module APIs

---

## Submit Player Score

### Endpoint

```http
POST /api/v1/scores
```

Purpose

Receives a score from the game developer.

The API automatically

* validates the game
* creates the player if required
* stores score history
* updates leaderboard

---

### Request

```json
{
    "gameId":1,
    "externalPlayerId":"P001",
    "playerName":"Nitish",
    "mode":"SOLO",
    "score":5200
}
```

---

### Response

```json
{
    "message":"Score submitted successfully."
}
```

---

### Business Flow

```text
Request

↓

Validate Game

↓

Find Player

↓

Create Player (if required)

↓

Save Score History

↓

Update Leaderboard

↓

Response
```

---

### HTTP Status

| Code | Meaning          |
| ---- | ---------------- |
| 201  | Score Stored     |
| 400  | Invalid Request  |
| 404  | Game Not Found   |
| 500  | Unexpected Error |

---

# 7. Ranking Module APIs

---

## Get Top Players

### Endpoint

```http
GET /api/v1/rankings/{gameId}
```

Query Parameters

```text
mode

page

size
```

Example

```http
GET /api/v1/rankings/1?mode=SOLO&page=0&size=50
```

---

### Response

```json
{
    "gameId":1,
    "mode":"SOLO",
    "page":0,
    "size":50,
    "players":[
        {
            "rank":1,
            "playerName":"Rahul",
            "score":6200
        },
        {
            "rank":2,
            "playerName":"Nitish",
            "score":6100
        }
    ]
}
```

---

## Get Player Rank

### Endpoint

```http
GET /api/v1/rankings/{gameId}/players/{externalPlayerId}
```

Example

```http
GET /api/v1/rankings/1/players/P001
```

---

### Response

```json
{
    "playerName":"Nitish",
    "rank":12,
    "score":5820
}
```

---

# 8. Future APIs

---

## Bulk Leaderboard Upload

Some games already maintain rankings internally.

Instead of sending scores one by one, they can upload the latest leaderboard snapshot.

```http
POST /api/v1/rankings/bulk
```

Example

```json
{
    "gameId":1,
    "mode":"SOLO",
    "players":[
        {
            "externalPlayerId":"P001",
            "playerName":"Nitish",
            "score":6200
        },
        {
            "externalPlayerId":"P002",
            "playerName":"Rahul",
            "score":6100
        }
    ]
}
```

---

## Tournament APIs

```http
POST /api/v1/tournaments

GET /api/v1/tournaments

POST /api/v1/tournaments/{id}/scores

GET /api/v1/tournaments/{id}/leaderboard
```

---

## Team APIs

```http
POST /api/v1/teams

POST /api/v1/teams/{id}/players

GET /api/v1/teams/{id}

GET /api/v1/team-rankings
```

---

# 9. Validation Rules

## Game Registration

| Field            | Validation |
| ---------------- | ---------- |
| name             | Required   |
| developerName    | Required   |
| leaderboardLimit | 10–10000   |
| supportedModes   | Minimum 1  |

---

## Score Submission

| Field            | Validation   |
| ---------------- | ------------ |
| gameId           | Required     |
| externalPlayerId | Required     |
| playerName       | Required     |
| mode             | Required     |
| score            | Must be >= 0 |

---

# 10. Error Response Format

Every API returns a consistent error model.

Example

```json
{
    "status":404,
    "message":"Game not found.",
    "timestamp":"2026-06-29T18:30:00"
}
```

---

# 11. HTTP Status Codes

| Code | Meaning               |
| ---- | --------------------- |
| 200  | Success               |
| 201  | Created               |
| 400  | Bad Request           |
| 401  | Unauthorized (Future) |
| 403  | Forbidden (Future)    |
| 404  | Resource Not Found    |
| 409  | Conflict              |
| 500  | Internal Server Error |

---

# 12. API Naming Conventions

Plural nouns are used.

Examples

```text
/games

/scores

/rankings

/teams

/tournaments
```

Resource identifiers use path variables.

Examples

```text
/games/{gameId}

/players/{externalPlayerId}

/rankings/{gameId}
```

---

# 13. Current API Flow

```text
Game Developer

↓

Register Game

↓

Receive Game ID

↓

Submit Player Scores

↓

Leaderboard Updated

↓

Retrieve Top Players
```

---

# 14. Future Improvements

Planned enhancements include:

* JWT authentication
* API key management
* Bulk score ingestion
* WebSocket live leaderboard updates
* Rate limiting
* Redis-backed ranking cache
* Asynchronous score processing with Kafka
* Audit APIs
* Season and tournament APIs

---

# 15. Conclusion

The API is designed to be simple for client applications while keeping business logic inside the service layer.

Version 1 focuses on core leaderboard capabilities:

* Game registration
* Score submission
* Ranking maintenance

Future versions will extend the API with authentication, tournaments, teams, bulk uploads, and real-time leaderboard updates without breaking existing integrations.
