# Architecture Documentation

## Project Name

**Leaderboard Management System**

---

# 1. Overview

The Leaderboard Management System is a backend platform designed to provide a centralized ranking service for online games, esports tournaments, and community competitions.

Instead of every game developer implementing and maintaining their own leaderboard infrastructure, this platform exposes REST APIs that allow external clients to register games, submit player scores, and retrieve live leaderboards.

The primary objective of the project is to build a scalable leaderboard engine that supports multiple ranking strategies while remaining flexible enough to integrate with different types of games.

The platform is designed as a generic service rather than being tied to a single game.

---

# 2. Problem Statement

Every multiplayer game requires some form of ranking.

Examples include:

* Clash of Clans
* PUBG
* BGMI
* Valorant
* Chess
* Community tournaments
* Local esports events

Although the ranking logic differs from game to game, the underlying problems remain the same:

* Store player scores
* Maintain rankings
* Display Top N players
* Handle score updates
* Support multiple game modes
* Scale with increasing player count

Rather than implementing these features repeatedly for every application, this project provides a reusable leaderboard platform.

---

# 3. High Level Architecture

```
                   +----------------------+
                   |   Game Developer     |
                   +----------+-----------+
                              |
                              |
                       REST API Calls
                              |
                              |
              +---------------v----------------+
              |        Spring Boot API         |
              +---------------+----------------+
                              |
        +---------------------+---------------------+
        |                     |                     |
        |                     |                     |
   Game Module          Score Module        Ranking Module
        |                     |                     |
        +---------------------+---------------------+
                              |
                         PostgreSQL
```

The system follows a modular architecture where each module is responsible for a single business capability.

---

# 4. Architecture Style

The application follows a layered architecture.

```
Controller

↓

Service

↓

Repository

↓

Database
```

Each layer has a clearly defined responsibility.

### Controller

Responsible for

* Receiving requests
* Validation
* Returning responses

Controllers never contain business logic.

---

### Service

Responsible for

* Business rules
* Ranking calculations
* Player creation
* Score validation

All domain logic exists inside the service layer.

---

### Repository

Responsible for

* Database access
* CRUD operations
* Custom queries

Repositories never contain business rules.

---

### Database

Responsible for persistent storage.

---

# 5. Modules

## Game Module

Responsible for managing games registered in the platform.

Responsibilities

* Register new games
* Configure supported game modes
* Configure leaderboard size
* Configure ranking strategy

Example

```
Game

BGMI

Leaderboard Size : 500

Ranking Strategy : CURRENT_SCORE
```

---

## Player Module

Represents a player belonging to a specific game.

Important design decision

Players are identified using

```
externalPlayerId
```

instead of the database primary key.

Reason

The game developer owns player identity.

Example

```
Supercell Player ID

Steam ID

Xbox ID

PlayStation ID
```

The leaderboard platform simply stores these identifiers.

Player names are treated as display names and may change over time.

---

## Score Module

Stores every score submission.

This table acts as immutable history.

Example

```
Player A

4500

4700

5100

4800
```

The system never loses historical submissions.

Benefits

* Analytics
* Audit
* Anti-cheat
* Score history
* Debugging

---

## Ranking Module

Responsible for maintaining the leaderboard.

Unlike the Score module, this module stores only the latest ranking information required for displaying the leaderboard.

Responsibilities

* Update player ranking
* Maintain Top N players
* Recalculate ranks
* Apply ranking strategy

---

# 6. Request Flow

Register Game

```
Client

↓

POST /games

↓

GameController

↓

GameService

↓

GameRepository

↓

Database
```

---

Submit Score

```
Client

↓

POST /scores

↓

ScoreController

↓

ScoreService

↓

Validate Game

↓

Find/Create Player

↓

Store Score History

↓

RankingService

↓

Update Leaderboard

↓

Database
```

---

# 7. Ranking Strategies

Different games calculate rankings differently.

Instead of hardcoding one algorithm, the platform supports configurable ranking strategies.

## BEST_SCORE

Used by games where the highest score should always be preserved.

Examples

* Temple Run
* Subway Surfers
* Speed Run Games

Logic

```
Current Best = 5000

New Score = 4500

Ignore
```

```
Current Best = 5000

New Score = 6500

Update
```

---

## CURRENT_SCORE

Used by games where rankings change continuously.

Examples

* Clash of Clans
* BGMI
* PUBG
* Valorant

Logic

```
Current Score = 5200

New Score = 4800

Replace
```

The player's leaderboard position changes immediately.

---

# 8. Why Score and Leaderboard are Separate Tables

Many systems overwrite player scores.

This project intentionally separates them.

## Score Table

Stores every submission.

```
4500

4700

5100

5300

5000
```

---

## Leaderboard Table

Stores only the value used for ranking.

```
5300
```

Benefits

* Historical analysis
* Faster leaderboard queries
* Simpler ranking updates
* Ability to rebuild rankings

---

# 9. Why externalPlayerId?

Using database IDs would tightly couple game developers to this platform.

Instead, developers provide their own identifiers.

Example

```
Player ID

P001

P002

P003
```

Internally

```
Database

1

2

3
```

The platform maps external IDs to internal records.

---

# 10. Top N Leaderboard

Each game configures

```
leaderboardLimit
```

Example

```
BGMI

500

Chess

100

Tournament

32
```

This allows different games to expose different leaderboard sizes without changing the implementation.

---

# 11. Design Decisions

### Modular Architecture

Chosen to isolate business domains.

---

### DTO Pattern

Prevents exposing entities directly.

---

### Mapper Layer

Separates API models from persistence models.

---

### Service Layer

Contains all business logic.

Repositories remain data access components only.

---

### History Preservation

Score submissions are never overwritten.

---

### Configurable Ranking Strategy

Supports multiple categories of games.

---

# 12. Current Limitations

Current version intentionally keeps the implementation simple.

Not yet implemented

* Team rankings
* Tournament rankings
* Seasonal rankings
* Regional rankings
* Redis caching
* Authentication
* Authorization
* Rate limiting
* WebSocket updates

---

# 13. Future Architecture

```
Client

↓

API Gateway

↓

Spring Boot

↓

Redis Leaderboard

↓

Kafka

↓

PostgreSQL

↓

Analytics
```

Redis can maintain sorted sets for O(log n) leaderboard updates.

Kafka can process score submissions asynchronously.

WebSockets can broadcast live leaderboard updates.

---

# 14. Scalability Roadmap

Version 1

* Register games
* Submit scores
* Maintain leaderboard

Version 2

* Team support
* Tournament support
* Pagination
* Player profile

Version 3

* Redis
* Kafka
* WebSockets
* Distributed ranking
* Caching

---

# 15. Conclusion

The objective of this project is not simply to demonstrate CRUD operations.

Instead, the project focuses on designing a reusable leaderboard platform capable of supporting different categories of games through configurable ranking strategies.

The architecture separates score history from ranking data, maintains clear module boundaries, and is designed to evolve toward a distributed, highly scalable system without requiring major architectural changes.
