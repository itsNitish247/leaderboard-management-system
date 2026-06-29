# Engineering Decisions & Trade-offs

## Project Name

**Leaderboard Management System**

---

# 1. Purpose

This document captures the major architectural and implementation decisions made during the development of the Leaderboard Management System.

For each decision, the motivation, alternatives considered, and trade-offs are described. Recording these decisions helps explain why the system was designed in its current form and provides guidance for future enhancements.

---

# 2. Why Build a Generic Leaderboard Platform?

## Decision

Instead of building a leaderboard for a single game, the platform is designed as a reusable service.

Examples of supported clients:

* BGMI
* Clash of Clans
* Valorant
* Chess
* Community tournaments
* Local esports organizers

---

### Reason

Most games require the same core capabilities:

* Player management
* Score submission
* Ranking
* Top N retrieval

Rather than duplicating this logic, a centralized service can be reused across different games.

---

# 3. Why Modular Architecture?

## Decision

The application is divided into business modules.

```text
Game

Player

Score

Ranking
```

---

### Advantages

* Easier maintenance
* Clear ownership
* Better testing
* Lower coupling
* Higher cohesion

---

### Alternative Considered

Single package

```text
controller

service

repository

entity
```

---

### Why Rejected?

As the project grows, a package-by-layer structure becomes difficult to maintain.

Business modules provide better separation of concerns.

---

# 4. Why Store Score History?

## Decision

Every submitted score is stored permanently.

---

### Advantages

* Analytics
* Player history
* Fraud detection
* Audit trail
* Ability to rebuild leaderboards

---

### Alternative

Overwrite the previous score.

---

### Why Rejected?

Historical information would be permanently lost.

---

# 5. Why Separate Leaderboard from Score?

## Decision

Two separate tables are maintained.

```text
Score

Leaderboard
```

---

### Score

Stores every submission.

---

### Leaderboard

Stores only the current ranking state.

---

### Advantages

Leaderboard queries remain extremely fast because they do not scan historical records.

---

# 6. Why externalPlayerId?

## Decision

Players are identified using the identifier supplied by the game developer.

```text
externalPlayerId
```

instead of

```text
database player id
```

---

### Advantages

* Supports external identity providers
* Compatible with existing games
* Stable integration contract

---

### Alternative

Expose database IDs.

---

### Why Rejected?

Clients should never depend on internal database identifiers.

---

# 7. Why Ranking Strategy?

## Decision

Ranking behavior is configurable.

Supported strategies

```text
BEST_SCORE

CURRENT_SCORE
```

---

### Motivation

Different games rank players differently.

Examples

Temple Run

Highest score wins.

---

Clash of Clans

Current trophy count determines ranking.

---

Without configurable strategies, the platform would only support one category of games.

---

# 8. Why Configurable Leaderboard Size?

Instead of hardcoding

```text
Top 500
```

each game specifies

```text
leaderboardLimit
```

Examples

```text
Chess

100
```

---

```text
Tournament

32
```

---

```text
BGMI

500
```

---

Advantages

No code changes required for different games.

---

# 9. Why DTOs?

Entities are never exposed directly.

Instead

```text
DTO

↓

Mapper

↓

Entity
```

---

Advantages

* API stability
* Better validation
* Security
* Loose coupling

---

# 10. Why Mapper Layer?

The mapper isolates persistence models from API models.

Without a mapper

Controller

↓

Entity

↓

Database

This tightly couples the API to the persistence layer.

---

# 11. Why Business Logic Inside Services?

Repositories only perform database operations.

Business rules belong in

```text
Service
```

Examples

* Ranking calculation
* Score validation
* Player creation
* Ranking strategy selection

---

# 12. Why Top N Leaderboards?

The platform stores only the configured Top N players.

Advantages

* Smaller table
* Faster queries
* Lower storage
* Simpler ranking retrieval

---

Trade-off

Players outside the leaderboard require rebuilding or future support for extended rankings.

---

# 13. Why CURRENT_SCORE?

Some games continuously change player ratings.

Example

```text
5200

↓

4800

↓

4600
```

Leaderboard position changes accordingly.

---

# 14. Why BEST_SCORE?

Some games care only about the highest score ever achieved.

Example

```text
5000

↓

4500

Ignored
```

---

# 15. Why Use PostgreSQL?

Chosen because it provides

* ACID transactions
* Strong consistency
* Mature indexing
* Excellent Spring Boot support
* Reliable relational modeling

---

Alternative

MongoDB

Rejected because relational data and joins are central to the current design.

---

# 16. Why Not Redis Yet?

Redis is ideal for leaderboards.

However

Current project goals focus on

* Business logic
* API design
* Data modeling

rather than infrastructure complexity.

Redis is planned for Version 2.

---

# 17. Why No Authentication Yet?

Current goal

Build the ranking engine.

Authentication introduces

* JWT
* User management
* Roles
* API keys

These concerns are intentionally postponed until the core platform is stable.

---

# 18. Why No Kafka Yet?

Current score volume is small.

Synchronous processing keeps the implementation simple.

Future architecture

```text
Score API

↓

Kafka

↓

Ranking Worker

↓

Redis

↓

Database
```

---

# 19. Why No WebSockets Yet?

Leaderboard updates currently use REST.

Future versions will push live ranking changes to connected clients using WebSockets, eliminating the need for polling.

---

# 20. Why Spring Boot?

Spring Boot was selected because it provides:

* Dependency Injection
* Spring Data JPA
* Transaction Management
* Validation
* REST API support
* OpenAPI/Swagger integration

This allows development to focus on business logic rather than infrastructure setup.

---

# 21. Current Limitations

The current implementation intentionally excludes:

* Authentication
* Teams
* Tournaments
* Seasons
* Regional leaderboards
* Caching
* Distributed processing
* Rate limiting

These features are documented as part of the future roadmap.

---

# 22. Future Evolution

The architecture is designed to evolve incrementally.

Version 1

* Game registration
* Score submission
* Leaderboards

Version 2

* Teams
* Tournaments
* Seasons
* Pagination

Version 3

* Redis
* Kafka
* WebSockets
* Horizontal scaling
* Analytics

---

# 23. Lessons Learned

Building a leaderboard platform highlighted several important design principles:

* Separate historical data from operational data.
* Treat external systems as the source of truth for identity.
* Design for extension rather than modification.
* Keep business logic independent of persistence logic.
* Prefer configurable behavior over hardcoded rules.

These principles influenced the overall architecture and will continue to guide future development.

---

# 24. Conclusion

Every architectural decision in this project was made with extensibility and maintainability in mind.

Rather than optimizing prematurely for massive scale, Version 1 focuses on a clean domain model, clear separation of responsibilities, and a flexible ranking engine capable of supporting multiple game types.

Future iterations will introduce distributed components and real-time processing while preserving the existing API contracts and domain model.
