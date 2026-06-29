# Database Design

## Project Name

**Leaderboard Management System**

---

# 1. Overview

The database is designed to support a centralized leaderboard platform capable of handling multiple games, different ranking strategies, and historical score tracking.

Instead of storing only the latest score, the design separates **score history** from the **current leaderboard**, allowing analytics, auditing, and future ranking recalculations without losing historical data.

The schema follows normalization principles while keeping read operations efficient.

---

# 2. Database Overview

Current schema consists of four core entities.

```text
Game
   │
   │ 1
   │
   ├───────────────┐
   │               │
   │               │
Player           Score
   │               │
   └───────────────┘
          │
          │
LeaderboardEntry
```

Each module has a single responsibility.

---

# 3. Entity Responsibilities

| Entity           | Responsibility                     |
| ---------------- | ---------------------------------- |
| Game             | Stores game configuration          |
| Player           | Stores player identity             |
| Score            | Stores every submitted score       |
| LeaderboardEntry | Stores current ranking information |

---

# 4. Game Table

Represents a game registered on the platform.

## Purpose

The Game table contains configuration information required by every module.

Examples

* BGMI
* Clash of Clans
* Valorant
* Chess
* Local Tournament

---

### Columns

| Column            | Type      | Description                |
| ----------------- | --------- | -------------------------- |
| id                | BIGINT    | Primary Key                |
| name              | VARCHAR   | Game Name                  |
| developer_name    | VARCHAR   | Developer / Organizer      |
| description       | TEXT      | Game Description           |
| leaderboard_limit | INTEGER   | Maximum leaderboard size   |
| ranking_strategy  | ENUM      | BEST_SCORE / CURRENT_SCORE |
| created_at        | TIMESTAMP | Record creation            |
| updated_at        | TIMESTAMP | Last update                |

---

### Relationships

Game

↓

Players

↓

Scores

↓

Leaderboard

---

# 5. Game Modes

A game may support multiple modes.

Examples

```text
BGMI

SOLO

DUO

SQUAD
```

Instead of storing them as comma-separated values, JPA creates a collection table.

Example

```text
game_supported_modes

game_id

mode
```

---

# 6. Player Table

Represents a player belonging to a particular game.

## Important Design Decision

Players are identified using

```text
external_player_id
```

instead of the internal database id.

Reason

Player identity belongs to the game developer.

Examples

```
Steam ID

Xbox ID

PlayStation ID

Supercell Player Tag
```

The Leaderboard platform simply stores these identifiers.

---

### Columns

| Column             | Type      |
| ------------------ | --------- |
| id                 | BIGINT    |
| game_id            | FK        |
| external_player_id | VARCHAR   |
| player_name        | VARCHAR   |
| created_at         | TIMESTAMP |
| updated_at         | TIMESTAMP |

---

### Constraint

One player cannot exist twice for the same game.

```
UNIQUE

game_id

external_player_id
```

---

# 7. Score Table

The Score table stores **every score submission**.

No data is deleted or overwritten.

Example

```
Player A

4000

4500

4800

4700

5100
```

History remains available forever.

---

### Columns

| Column     | Type      |
| ---------- | --------- |
| id         | BIGINT    |
| game_id    | FK        |
| player_id  | FK        |
| mode       | ENUM      |
| score      | BIGINT    |
| created_at | TIMESTAMP |

---

### Why Store Every Score?

Reasons

* Score history
* Analytics
* Fraud detection
* Debugging
* Ranking rebuild
* Future statistics

---

# 8. Leaderboard Table

Stores ranking information.

Unlike Score, this table is optimized for reading.

---

### Columns

| Column     | Type      |
| ---------- | --------- |
| id         | BIGINT    |
| game_id    | FK        |
| player_id  | FK        |
| mode       | ENUM      |
| best_score | BIGINT    |
| rank       | INTEGER   |
| created_at | TIMESTAMP |
| updated_at | TIMESTAMP |

---

### Unique Constraint

```
game_id

player_id

mode
```

A player can only have one leaderboard entry for each game mode.

---

# 9. Relationship Diagram

```text
Game
 ├────────────── Player
 │                  │
 │                  │
 │                  ├────────── Score
 │                  │
 │                  │
 │                  └────────── LeaderboardEntry
```

---

# 10. Why Separate Score and Leaderboard?

A common mistake is storing only one score.

Example

```
Player

Current Score = 5200
```

Previous submissions disappear.

Instead

## Score

```
5200

5400

5100

5600

5300
```

History preserved.

Leaderboard

```
5600
```

Fast lookup.

---

# 11. Ranking Strategies

Every Game defines a ranking strategy.

```
BEST_SCORE
```

Highest score wins.

Example

```
5000

4500

Ignore
```

---

```
CURRENT_SCORE
```

Latest score wins.

Example

```
5200

4900

Replace
```

The Leaderboard table changes immediately.

---

# 12. Index Strategy

Indexes improve lookup performance.

Recommended indexes

Game

```
name
```

Player

```
(game_id, external_player_id)
```

Score

```
(game_id)

(player_id)

(game_id, mode)
```

Leaderboard

```
(game_id, mode)

rank

best_score DESC
```

These indexes optimize leaderboard retrieval.

---

# 13. Query Optimization

Current leaderboard query

```sql
SELECT *
FROM leaderboard
WHERE game_id = ?
AND mode = ?
ORDER BY rank
LIMIT 50;
```

Complexity

```
Very Fast
```

because Leaderboard contains only Top N players.

---

# 14. Current Database Flow

```
Register Game

↓

Create Game

↓

Submit Score

↓

Find Player

↓

Create Player (if required)

↓

Insert Score History

↓

Update Leaderboard

↓

Return Response
```

---

# 15. Future Database Expansion

The current schema is intentionally small.

Future entities

```
Season

Tournament

Team

TeamScore

Match

LeaderboardSnapshot

Region

Country

Clan

Achievement
```

The existing schema already supports these additions without redesigning the core entities.

---

# 16. Scalability Considerations

Current Version

```
PostgreSQL
```

Future

```
Redis Sorted Sets
```

Leaderboard cache

↓

Kafka

↓

Analytics

↓

Historical Warehouse

The database remains the source of truth while Redis becomes the primary read layer.

---

# 17. Design Decisions

### Separate history from ranking

Preserves all submitted scores.

---

### External Player IDs

Allows seamless integration with external games.

---

### Configurable Leaderboard Size

Different games require different leaderboard limits.

---

### Ranking Strategy

Supports multiple categories of games without modifying business logic.

---

### Normalized Relationships

Avoids duplicated data while maintaining referential integrity.

---

# 18. Conclusion

The database is designed around a simple principle:

* **Score** represents everything that happened.
* **Leaderboard** represents the current state.

Separating these responsibilities makes the system easier to extend, simplifies future analytics, and allows the leaderboard engine to evolve without losing historical data.:::
