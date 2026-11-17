# The Labyrinth of Alexandria - CSE223 Project

## Quick Start Guide (Using Makefile)

If you are new to the project or setting up your environment for the first time, follow these simple commands:

1. **Setup Frontend Dependencies (First time only):**
```bash
make setup-client

```

*Checks for Node.js, installs the Angular CLI if missing, and runs `npm install` inside the client folder.*

2. **Run Everything at Once (Backend + Frontend):**
```bash
make run-all

```


*Launches both the Spring Boot server (Port 8080) and Angular live server (Port 4200) concurrently.*

3. **Or Run Services Individually:**

* **Start Backend only:** `make server`
* **Start Frontend only:** `make client`


4. **Run Tests & Code Coverage:**

```bash
make test

```

*Runs the JUnit test suite and generates the JaCoCo coverage report.*

5. **Clean Build Artifacts:**

```bash
make clean

```

---

## Codebase Folder Structure & Navigation

The project follows a clean **three-layered architecture** separating the Spring Boot backend, the Angular frontend, and project documentation:

```text
├── server/                   # Spring Boot Backend (Java)
│   ├── src/main/java/com/alexu/teamnn/labyrinth/
│   │   ├── api/              # REST Controllers, DTOs, and Exception Handlers
│   │   ├── facade/           # GameFacade (Single entry point into the domain)
│   │   ├── domain/           # Core game rules & models (Zero Spring dependencies!)
│   │   │   ├── model/        # Maze, Cell, Hero, Enemy, Gem, GameState
│   │   │   ├── engine/       # Turn loop, collision checking, and rules
│   │   │   ├── strategy/     # Enemy movement patterns (Easy, Medium, Hard)
│   │   │   ├── events/       # Observer pattern infrastructure (feeds the HUD)
│   │   │   ├── creation/     # Factories and Builders
│   │   │   ├── adapter/      # Maze format and DTO adapters
│   │   │   └── repository/   # In-memory session data storage
│   │   └── config/           # Spring configuration and wiring
│   └── src/test/java/        # JUnit 5 and Mockito automated test suite
│
├── client/                   # Angular Frontend (Single-Page Application)
│   └── src/app/
│       ├── components/       # Visual UI views (Game board, menus, HUD)
│       ├── services/         # TypeScript services interacting with REST API
│       └── models/           # TypeScript interfaces mirroring backend DTOs
│
└── docs/                     # Documentation and Deliverables
    ├── uml/                  # Use-case, sequence, and class diagrams
    ├── javadoc/              # Generated public method documentation
    ├── coverage/             # JaCoCo HTML test coverage report (>80%)
    └── report.pdf            # Final project report and contribution statement

```
