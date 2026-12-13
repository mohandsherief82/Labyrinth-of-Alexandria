# The Labyrinth of Alexandria

## 1. Project Overview

The Labyrinth of Alexandria is a maze exploration game developed for the CSE223 project. It uses Java and Spring Boot for the backend and Angular for the frontend.

The player controls a hero navigating a maze, collecting gems, avoiding enemies and wells and reaching an exit.

The game includes:

- **Enemies:** Move according to the selected difficulty strategy.
- **Wells:** Dangerous cells that cost the hero one life and return the hero to the entrance.
- **Loopholes:** Paired cells that teleport the hero to the other location.
- **Gems:** Spawn on available floor cells and grant one life, up to the maximum of five.
- **Compass:** Indicates the direction of the exit.
- **Fog of War:** Keeps unexplored areas hidden until the hero explores them.

The hero starts with three lives. Reaching an exit wins the game; losing all lives ends the game.

## 2. Game Rules

- The maze is a rectangular grid. Width and height must each be between 8 and 40 cells.
- A maze has one entrance and at least one exit. Exits must be reachable from the entrance.
- The hero starts at the entrance with 3 lives and can have at most 5 lives.
- The hero moves one cell per turn: `UP`, `DOWN`, `LEFT`, or `RIGHT`.
- Moving into a wall or outside the maze is rejected and does not consume a turn.
- Contact with an enemy or entering a well costs one life and returns the hero to the entrance.
- Entering a loophole teleports the hero to its paired location. The teleport destination does not immediately trigger another teleport.
- Collecting a gem grants one life, up to the maximum of 5.
- Gems spawn on available floor cells according to the configured probability and maximum.
- Reaching an exit changes the game state to `WON`.
- Losing all lives changes the game state to `LOST`.
- A completed game does not accept further moves.

### Fog of War

The player sees the currently revealed area around the hero. Unexplored areas remain hidden and are revealed as the hero explores the maze.

## 3. Difficulty Levels

| Level | Enemy behavior |
|---|---|
| `EASY` | Enemies move randomly among legal neighboring cells. |
| `MEDIUM` | Enemies chase the hero when within sensing range; otherwise, they move randomly. |
| `HARD` | Enemies use shortest-path movement to chase the hero. |

The current application setup creates **two enemies** for each game. The enemy count can be configured through `GameSessionBuilder`.

Additional enemy rules:

- Enemies cannot enter walls, wells, or loopholes.
- Two enemies cannot occupy the same cell.

## 4. Technologies

| Component | Technology |
|---|---|
| Backend | Java |
| Framework | Spring Boot |
| REST API | Spring Web |
| Frontend | Angular |
| Testing | JUnit , Mockito |
| Coverage | JaCoCo |
| Backend build | Maven |
| Frontend packages | npm |

## 5. Architecture

### Backend

The backend separates HTTP communication, game operations, and core game logic:

- **API layer:** REST controllers, request/response DTOs, and exception handling.
- **Facade layer:** `GameFacade` coordinates game operations and domain components.
- **Domain layer:** Game rules, maze, hero, enemies, strategies, factories, builders, and events.
- **Adapter layer:** Reads and writes maze data in TXT and JSON formats.
- **Repository layer:** Stores active game sessions and maze data in memory.
- **Configuration:** Connects application components.

The domain logic is separated from the REST API.

### Frontend

The Angular single-page application provides the menus and game interface. Its components include the game view, maze, HUD, end-game view, menus, and shared UI components. The frontend communicates with the backend through the game service.

### Main folder structure

```text
Labyrinth-of-Alexandria/
├── server/
│   ├── src/main/java/com/alexu/cse223/labyrinth/
│   │   ├── api/              # REST controllers, DTOs, exception handling
│   │   ├── facade/           # GameFacade and HUD projection
│   │   ├── domain/
│   │   │   ├── creation/     # Maze/session builders and level factories
│   │   │   ├── engine/       # Turn processing and game rules
│   │   │   ├── events/       # Domain events and observers
│   │   │   ├── model/        # Maze, hero, enemies, cells, and game state
│   │   │   └── strategy/     # Enemy movement strategies
│   │   ├── adapter/          # TXT/JSON maze adapters
│   │   ├── repository/       # In-memory storage
│   │   └── config/           # Application configuration
│   └── src/test/java/        # Backend tests
├── client/
│   └── src/app/
│       ├── components/
│       │   ├── game/         # Game, maze, HUD, and end-game components
│       │   ├── menu/         # Main and game setup menus
│       │   └── shared/       # Reusable UI components
│       ├── models/
│       └── services/
├── mazes/                    # Supplied TXT and JSON maze files
├── docs/
│   ├── coverage/             # JaCoCo HTML report
│   ├── javadoc/              # Generated Javadoc, if generated
│   └── uml/                  # UML diagrams
├── Makefile
├── openapi.json
├── SETUP.md
├── README.md
```

## 6. Design Patterns

| Pattern | Implementation | Purpose |
|---|---|---|
| Factory / Abstract Factory | `LevelContentFactory`, `BaseLevelContentFactory`, `EasyLevelFactory`, `MediumLevelFactory`, `HardLevelFactory` | Creates level-specific enemies and movement strategies without coupling `GameSession` to concrete levels. |
| Builder | `MazeBuilder`, `GameSessionBuilder` | Constructs and validates `Maze` and `GameSession` instances step by step. |
| Singleton | `ConcreteLevelRegistry` (implementing `LevelRegistry`) | Provides a single shared registry instance for level factories. |
| Facade | `GameFacade` | Provides a simplified single entry point for `GameController` over `GameEngine`, `GameRepository`, and `EventPublisher`. |
| Observer | `EventPublisher`, `GameEventListener`, `DomainEvent`, `HudProjector`, `GameLogListener` | Broadcasts turn events (`Moved`, `GemCollected`, `TeleportedThroughLoophole`, `WellDomainEvent`, etc.) to decoupled listeners. |
| Strategy | `EnemyMovementStrategy`, `RandomWalkStrategy`, `GreedyChaseStrategy`, `ShortestPathChaseStrategy` | Makes enemy movement behavior interchangeable at runtime per difficulty level. |
| Adapter | `MazeFormatAdapter`, `TextMazeAdapter`, `JsonMazeAdapter` | Adapts external TXT and JSON maze files into `Maze` instances via `MazeBuilder`. |

## 7. Build and Run

Run all commands below from the **project root directory** (the directory containing the `Makefile`).

### First-time setup

```bash
make setup
```

This checks Java/Maven and installs the Angular dependencies.

You can also run the setup steps separately:

```bash
make setup-server
make setup-client
```

### Run backend and frontend together

```bash
make run-all
```

The Makefile starts both processes. Keep the terminal open while using the application. Press `Ctrl+C` to stop them.

### Run them separately

Open two terminals, both at the project root.

Terminal 1:

```bash
make server
```

Terminal 2:

```bash
make client
```

### Available Make commands

| Command | Description |
|---|---|
| `make` or `make help` | Displays available commands. |
| `make setup` | Checks backend tools and installs frontend dependencies. |
| `make setup-server` | Checks Java and Maven. |
| `make setup-client` | Installs frontend dependencies using npm. |
| `make server` | Starts Spring Boot. |
| `make client` | Starts Angular. |
| `make run-all` | Starts backend and frontend concurrently. |
| `make test` | Runs backend tests and JaCoCo reporting. |
| `make clean` | Cleans Maven build output and Angular `dist`; keeps `node_modules`. |

The default development URLs are:

- Frontend: `http://localhost:4200`
- Backend: `http://localhost:8080`

## 8. REST API

### Maze endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/mazes` | Lists available mazes and registered templates. |
| `POST` | `/mazes/templates` | Registers a procedural maze template. |
| `DELETE` | `/mazes/templates/{id}` | Deletes a registered maze template. |

### Game endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/games` | Starts a new game. |
| `GET` | `/games/{id}` | Retrieves the current game state. |
| `POST` | `/games/{id}/moves` | Moves the hero. |
| `GET` | `/games/{id}/hud` | Retrieves HUD information. |
| `POST` | `/games/{id}/restart` | Restarts a game. |
| `POST` | `/games/{id}/save` | Records a save timestamp for an existing session. |
| `GET` | `/games/saved` | Lists recorded saved-session information. |
| `DELETE` | `/games/{id}` | Deletes a game session. |

### Supplied maze files

Maze files are stored in the root `mazes/` directory.

| Maze ID | File | Format |
|---|---|---|
| `maze1` | `mazes/maze1.txt` | TXT |
| `maze2` | `mazes/maze2.json` | JSON |

The maze ID is based on the filename without its extension.

### Start a game

Send `POST /api/games` with a maze ID, difficulty, and seed:

```json
{
  "mazeId": "maze1",
  "level": "EASY",
  "seed": 42
}
```

Supported difficulty values are `EASY`, `MEDIUM`, and `HARD`. You can use `maze2` as the maze ID for the supplied JSON maze.

### Register a procedural maze template

Send `POST /api/mazes/templates`:

```json
{
  "id": "custom-maze",
  "seed": 42,
  "width": 12,
  "height": 12
}
```

The width and height must each be between 8 and 40.

### Move the hero

Send `POST /api/games/{id}/moves`:

```json
{
  "direction": "UP"
}
```

Supported directions are `UP`, `DOWN`, `LEFT`, and `RIGHT`.

## 9. Testing and Coverage

Run the backend test suite from the project root:

```bash
make test
```

The Maven build runs JUnit tests and the configured JaCoCo report goal. The HTML report is generated at:

```text
server/target/site/jacoco/index.html
```

The repository also contains a checked-in report under:

```text
docs/coverage/
```

The checked-in report reflects the code and test results at the time it was generated. Run `make test` to generate a report for your current working tree.

## 10. Assumptions and Design Decisions

- **Turn-based gameplay:** Each valid hero movement advances one turn (`GameEngine.playTurn`). Illegal moves (into a `Wall` or out of bounds) are rejected and do not consume a turn.
- **Fog of War:** Unexplored areas are hidden until revealed through exploration.
- **Compass:** `Compass.bearingDegrees` indicates the straight-line clockwise bearing towards `Compass.nearestExit`; it does not promise a wall-free route.
- **Enemy count:** `GameSessionBuilder` defaults to two enemies per game (configurable via the builder).
- **Enemy difficulty:** Difficulty (`Level.EASY`, `MEDIUM`, `HARD`) changes enemy movement behavior via `LevelContentFactory`, not the configured enemy count.
- **Backend responsibility:** Game rules and authoritative game-state changes are handled by the Java backend (`GameEngine`, `GameFacade`).
- **Randomness:** `SeededRandomSource` (implementing `RandomSource`) supports repeatable maze generation (`MazeGenerator`) and deterministic gameplay.
- **Session storage:** Active sessions are held in memory via `InMemoryGameRepository`.
- **Save behavior:** The save endpoint records a `SavedSessionInfo` (session ID and timestamp) in memory; it does not persist full snapshots to disk across restarts.
- **Maze files:** Supplied `.txt` and `.json` maze files are stored in the root `mazes/` directory and loaded via `TextMazeAdapter` and `JsonMazeAdapter`.
- **Procedural generation:** `MazeGenerator` and `MazeSize` (`SMALL`, `MEDIUM`, `LARGE`) generate deterministic, solvable mazes from a seed and dimensions.
- **Gem configuration:** `GameSessionBuilder` defaults to a maximum of 3 gems (`maxGems = 3`) and a spawn probability of `0.15` per turn (`gemRate = 0.15`), with hero lives capped at 5.

## 11. Presentation Video

**Video link:** [Demo Video]

[Demo Video]: https://drive.google.com/drive/folders/1h2QuXdEjKNxqRNMgHAAyNO8pcMc0OCzA
