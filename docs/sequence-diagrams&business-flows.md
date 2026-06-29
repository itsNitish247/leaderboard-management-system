# Sequence Diagrams & Business Flows

## Project Name

**Leaderboard Management System**

---

# 1. Purpose

This document describes how requests travel through the application and how each module collaborates to execute business operations.

Unlike class diagrams, sequence diagrams focus on the order of interactions between components.

---

# 2. Register Game Flow

```text
Client
   │
   │ POST /api/v1/games
   ▼
GameController
   │
   ▼
GameService
   │
   ▼
GameMapper
   │
   ▼
GameRepository
   │
   ▼
PostgreSQL
```

### Business Steps

1. Client submits game details.
2. Controller validates request.
3. Service checks if the game already exists.
4. Mapper converts DTO into Entity.
5. Repository persists the Game.
6. Response DTO is returned.

---

# 3. Submit Score Flow

This is the primary business workflow.

```text
Client
   │
POST /scores
   │
   ▼
ScoreController
   │
   ▼
ScoreService
   │
   ▼
Validate Game
   │
   ▼
Find/Create Player
   │
   ▼
Save Score History
   │
   ▼
RankingService
   │
   ▼
Update Leaderboard
   │
   ▼
Database
```

---

# 4. Internal Flow of ScoreService

```text
submitScore()

      │

      ▼

validateGame()

      │

      ▼

getOrCreatePlayer()

      │

      ▼

saveScore()

      │

      ▼

updateRanking()
```

Each method has a single responsibility.

---

# 5. Player Creation Flow

```text
Player Exists?

        │
   ┌────┴─────┐
   │          │
 Yes         No
   │          │
Update      Create Player
Name          │
   │          ▼
   └────────► Save
```

Player identity is determined using

```text
externalPlayerId
```

Player names are treated as mutable display names.

---

# 6. Ranking Update Flow

```text
Score Submitted

      │

      ▼

Find Leaderboard Entry

      │

 ┌────┴────┐

 │         │

No        Yes

 │         │

Create    Update

Entry     Existing Entry

      │

      ▼

Recalculate Rankings

      │

      ▼

Keep Top N

      │

      ▼

Save Leaderboard
```

---

# 7. Ranking Strategy Flow

The platform supports multiple ranking strategies.

## BEST_SCORE

```text
Current Best

5000

↓

New Score

4500

↓

Ignore
```

---

```text
Current Best

5000

↓

New Score

6500

↓

Update
```

---

## CURRENT_SCORE

```text
Current Score

5200

↓

New Score

4800

↓

Replace
```

Leaderboard position changes immediately.

---

# 8. Ranking Recalculation

```text
Load Leaderboard

↓

Sort Descending

↓

Rank = 1

↓

Assign Rank

↓

Rank++

↓

Repeat

↓

Delete Players Beyond Leaderboard Limit

↓

Save
```

---

# 9. Current Leaderboard Algorithm

```text
Receive Score

↓

Update Leaderboard Entry

↓

Fetch Leaderboard

↓

Sort by Score DESC

↓

Assign Ranks

↓

Remove Rank > Leaderboard Limit

↓

Persist Changes
```

Current complexity is acceptable because only Top N players are maintained.

---

# 10. Leaderboard Query Flow

```text
Client

↓

GET /rankings

↓

RankingController

↓

RankingService

↓

LeaderboardRepository

↓

Database

↓

Response
```

---

# 11. Player Rank Query

```text
Client

↓

Player Rank Request

↓

Ranking Service

↓

Leaderboard Table

↓

Return Rank
```

---

# 12. Exception Flow

```text
Controller

↓

Service

↓

Business Exception

↓

Global Exception Handler

↓

JSON Response
```

Example

```json
{
    "status":404,
    "message":"Game not found",
    "timestamp":"2026-06-29T20:00:00"
}
```

---

# 13. Complete System Flow

```text
Game Developer

      │

Register Game

      │

Submit Scores

      │

Store Score History

      │

Update Leaderboard

      │

Retrieve Rankings

      │

Display In Game
```

---

# 14. Future Bulk Upload Flow

```text
Developer

↓

POST /leaderboards/bulk

↓

Validate Game

↓

Delete Existing Leaderboard

↓

Insert Top N

↓

Return Success
```

Suitable for games that already calculate rankings internally.

---

# 15. Future Tournament Flow

```text
Tournament Created

↓

Teams Registered

↓

Match Played

↓

Scores Submitted

↓

Leaderboard Updated

↓

Winner Declared
```

---

# 16. Future Real-Time Flow

```text
Player Scores

↓

Kafka

↓

Ranking Worker

↓

Redis Sorted Set

↓

WebSocket

↓

Connected Clients
```

Clients receive live leaderboard updates without polling.

---

# 17. Design Goals

The business flows were designed with the following principles:

* Keep controllers lightweight.
* Centralize business rules in services.
* Separate score history from leaderboard state.
* Allow configurable ranking strategies.
* Keep the architecture extensible for future features such as tournaments, seasons, and team rankings.
* Support future scalability with Redis and asynchronous processing.

---

# 18. Summary

The current implementation focuses on a clear write path:

1. Register a game.
2. Submit player scores.
3. Store score history.
4. Update the leaderboard.
5. Retrieve rankings.

This workflow forms the foundation for future capabilities such as seasonal leaderboards, tournaments, team rankings, regional rankings, caching, and real-time updates without requiring significant architectural changes.
