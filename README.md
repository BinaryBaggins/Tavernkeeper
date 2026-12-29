# Tavernkeeper

> Every community deserves a tavern.

Tavernkeeper is a modular Discord bot designed for community
management, member progression, virtual economies and role automation.

## Project status

Early development.

## Requirements

- Java 25 or later
- Apache Maven

## Configuration

Tavernkeeper supports configuration through environment
variables and an optional `.env` file.

Copy `.env.example` to `.env` in the project root and
provide your Discord bot token.

| Variable        | Required | Default                | Description                      |
| --------------- | -------- | ---------------------- | -------------------------------- |
| `DISCORD_TOKEN` | Yes      | —                      | Discord bot authentication token |
| `DATABASE_PATH` | No       | `data/tavernkeeper.db` | SQLite database location         |

Configuration is resolved in the following order:

1. Environment variables
2. Local `.env` file
3. Application defaults

Environment variables take precedence over values defined
in `.env`.

Never commit the `.env` file or share your Discord bot token.

## Local development (Visual Studio Code)

1. Clone the repository.
2. Install Java 25 and Maven.
3. Open the project in Visual Studio Code.
4. Install the Extension Pack for Java.
5. Configure the `.env` file.
6. Create `.vscode/launch.json` with the following configuration:

    ```json
    {
        "version": "0.2.0",
        "configurations": [
            {
                "type": "java",
                "name": "Tavernkeeper",
                "request": "launch",
                "mainClass": "io.github.binarybaggins.tavernkeeper.App",
                "cwd": "${workspaceFolder}",
                "vmArgs": "--enable-native-access=ALL-UNNAMED",
                "console": "integratedTerminal"
            }
        ]
    }
    ```

7. Press `F5` to start Tavernkeeper.
8. Press `Ctrl+C` in the integrated terminal to shut down
   Tavernkeeper gracefully.

The database and its parent directory are created automatically
during application startup. Database migrations are managed
by Flyway.

### Security

Tavernkeeper loads `.env` directly through dotenv-java.
Do not configure `envFile` in the VS Code launch configuration,
as this may expose credentials in the generated terminal command.

The `.env` file, local IDE configuration and runtime database
are excluded from version control.

## Server configuration

Tavernkeeper supports independent configuration for each
Discord server.

Optional features are disabled by default and must be
explicitly enabled by a server administrator. Disabling
a feature preserves its configuration and accumulated data.

### Available commands

| Command              | Description                                         | Required permission |
| -------------------- | --------------------------------------------------- | ------------------- |
| `/ping`              | Check bot responsiveness                            | None                |
| `/settings show`     | Display server settings                             | None                |
| `/settings language` | Change the server language                          | Manage Server       |
| `/features list`     | List available features and their activation states | None                |

Feature activation and deactivation commands will become
available once optional features are implemented.

### Default settings

- Language: English
- Optional features: Disabled

Server configuration is persisted in SQLite and retained
across application restarts.

### Architecture

Tavernkeeper follows a modular monolith architecture:

- Features own their business logic, configuration and persistence.
- Server configuration is isolated by guild ID.
- Feature activation is managed centrally through a thread-safe,
  database-backed cache.
- Discord permissions are enforced at command execution time.
- Database schema changes are managed through Flyway.

#### Runtime infrastructure

- Slash commands are synchronized during startup before
  application readiness is announced.
- Runtime database operations initiated by Discord commands
  and listeners are delegated to a dedicated database worker.
- A bounded task queue prevents uncontrolled memory growth
  under heavy load.
- Database-backed commands use deferred interaction responses
  and provide feedback when the executor rejects a task.
- During graceful shutdown, the database executor drains
  accepted tasks before the Discord connection is closed,
  subject to a shutdown timeout.
- Guild registrations are periodically reconciled every five
  minutes to recover missed or failed registrations.
- Configuration mutations ensure guild registration before
  persisting dependent data.
- Independent termination of the Discord connection initiates
  JVM shutdown and database executor cleanup.

#### Progression domain

The progression domain defines the mechanics of experience
acquisition and levelling independently of Discord and persistence.

- Levels follow the cumulative experience curve `XP(L) = L³ + 99L`,
  starting at level zero.
- Level thresholds and experience calculations use overflow-safe
  integer arithmetic.
- Default message experience ranges from 15 to 25 XP, with a
  per-member, per-guild cooldown of 60 seconds.
- Experience modifiers stack additively, with individual modifiers
  ranging from -100% to +900%.
- Channel modifiers follow hierarchical inheritance, with the
  nearest explicitly configured modifier taking precedence.
- Applicable role modifiers are combined additively.
- Channel and role exclusions override experience modifiers.
- Cooldown eligibility is determined using message creation
  timestamps and the last successful activity award.
- Weekly, monthly, yearly and custom leaderboard periods use UTC
  calendar dates with inclusive starts and exclusive ends.

The progression domain is implemented and tested, but is not yet
integrated with persistence or Discord activity processing.

## Testing

```powershell
mvn clean verify
```

Unit tests do not require a Discord connection or bot token.

## Code formatting

Spotless uses the same Eclipse JDT profile as Ainulindale.
The profile is checked into [config/formatting/Ainulindale.xml](config/formatting/Ainulindale.xml).
Run these commands from the repository root with JDK 25 and Maven 3.9.x.

Format Java sources and tests with:

```sh
mvn spotless:apply
```

Check formatting without changing files with:

```sh
mvn spotless:check
```

The Maven `verify` phase and the CI Formatting job both check formatting.

## Contributing

Create a feature branch and submit a pull request.
All changes must pass the automated CI checks before merging.

## License

Tavernkeeper is licensed under the MIT License.
See [LICENSE](LICENSE) for details.
