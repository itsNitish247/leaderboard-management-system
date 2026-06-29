# Leaderboard Management System

## Overview

Leaderboard Management System is a backend platform built to manage player rankings across different games and competitions. It provides a centralized API for game registration, score submission, and leaderboard management, allowing game developers and tournament organizers to integrate leaderboard functionality without implementing their own ranking system.

The project currently supports configurable leaderboard sizes, multiple game modes, historical score tracking, and different ranking strategies such as **BEST_SCORE** and **CURRENT_SCORE**.

---

## Features

### Game Management

* Register games
* Configure supported game modes
* Configure leaderboard size
* Configure ranking strategy

### Player Management

* Automatic player registration
* External player identification
* Display name updates

### Score Management

* Historical score tracking
* Multiple game mode support
* Immutable score history

### Ranking Engine

* Automatic rank recalculation
* Configurable leaderboard size
* Support for multiple ranking strategies
* Top N leaderboard maintenance

---

## Technology Stack

| Category              | Technology                  |
| --------------------- | --------------------------- |
| Language              | Java 17                     |
| Framework             | Spring Boot                 |
| Database              | PostgreSQL                  |
| ORM                   | Spring Data JPA / Hibernate |
| Build Tool            | Maven                       |
| API Documentation     | OpenAPI / Swagger           |
| Validation            | Jakarta Validation          |
| Boilerplate Reduction | Lombok                      |

---

## Project Structure

```text
src/main/java/com/leaderboard

├── common
├── config
├── exception
├── game
├── player
├── ranking
└── score
```

Each module follows a layered architecture consisting of:

* Controller
* Service
* Repository
* Entity
* DTO
* Mapper

---

## Architecture

```text
                Client

                  │

                  ▼

          Spring Boot REST APIs

                  │

      ┌───────────┼───────────┐

      ▼           ▼           ▼

   Game        Score      Ranking

      └───────────┼───────────┘

                  ▼

             PostgreSQL
```

---

## Implemented Features

* Game registration
* Player registration
* Historical score tracking
* Live leaderboard updates
* Configurable ranking strategies
* Configurable leaderboard size
* Global exception handling
* Swagger documentation

---

## API Overview

| Method | Endpoint                                               | Description                 |
| ------ | ------------------------------------------------------ | --------------------------- |
| POST   | `/api/v1/games`                                        | Register a game             |
| POST   | `/api/v1/scores`                                       | Submit a player score       |
| GET    | `/api/v1/rankings/{gameId}`                            | Get leaderboard *(Planned)* |
| GET    | `/api/v1/rankings/{gameId}/players/{externalPlayerId}` | Get player rank *(Planned)* |

---

## Getting Started

### Prerequisites

* Java 17
* Maven
* PostgreSQL
* Git

### Clone Repository

```bash
git clone https://github.com/itsNitish247/leaderboard-management-system.git

cd leaderboard-management-system
```

### Create Database

```sql
CREATE DATABASE leaderboard_db;
```

### Configure Database

Update `application.properties`.

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/leaderboard_db
spring.datasource.username=postgres
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
```

### Run the Application

```bash
mvn spring-boot:run
```

or run `LeaderboardApplication.java` from your IDE.

### Swagger

```
http://localhost:8080/swagger-ui/index.html
```

---

## Documentation

Detailed documentation is available in the `docs/` directory.

* architecture.md
* database-design.md
* api-design.md
* sequence-diagrams.md
* engineering-decisions.md
* future-enhancements.md

---

## Future Enhancements

* Team Leaderboards
* Tournament Management
* Seasonal Rankings
* Bulk Leaderboard Upload
* Redis Caching
* Kafka Integration
* WebSocket Support
* Authentication & Authorization

---

## Author

**Nitish Kumar P**

Software Engineer

GitHub: https://github.com/itsNitish247

LinkedIn: https://linkedin.com/in/itsNitish247
