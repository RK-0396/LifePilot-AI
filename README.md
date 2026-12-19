# LifePilot AI — Your Personal AI Assistant

LifePilot AI is a personal assistant that **performs actions** instead of only chatting. Tell it what you need in
plain language and it creates tasks, schedules reminders, saves notes and tracks expenses in PostgreSQL.

> "I have a meeting with Rahul tomorrow at 11 AM. Remind me two hours before. Also, create a task to prepare the
> API documentation."

LifePilot creates a reminder for tomorrow at 9:00 AM and a task, stores both, and confirms only what the database
actually saved.

It is a beginner-friendly **single-agent** project: one Spring AI agent with several Java tools.

## Features

| Feature | What you can do |
|---------|-----------------|
| Smart reminders | Schedule reminders; a background job delivers them as in-app notifications |
| Task management | Create, update, complete and list tasks; duplicates are detected |
| Personal notes | Save information and search it later |
| Expense tracking | Record expenses and get monthly summaries by category |
| Conversational interface | Do all of the above in natural language; chat history is stored |
| Dashboard | Today's tasks, upcoming reminders, monthly spend and recent activity |

## Tech stack

| Layer | Technology |
|-------|------------|
| Frontend | React 18 + TypeScript (Vite) |
| Backend | Java 21 + Spring Boot 3.5 |
| AI | Spring AI 1.1 (`ChatClient` + `@Tool` tool calling) |
| LLM | OpenAI API (default `gpt-4o-mini`) |
| Database | PostgreSQL 16 + Flyway migrations |
| ORM / API | Spring Data JPA, Spring Web, Jakarta Validation |
| Scheduling | Spring Scheduler |
| API docs | springdoc-openapi (Swagger UI) |
| Deployment | Docker Compose |

## Architecture

```
React UI ──REST──> Spring Boot ──> PersonalAssistantAgent ──> ChatClient ──> OpenAI
                        │                    │
                        │              Tool calling
                        │     Task / Reminder / Notes / Expense / History tools
                        │                    │
                        └──> Service layer <─┘ ──> Spring Data JPA ──> PostgreSQL
```

The LLM chooses the tool and its arguments; Java services validate them, enforce business rules and write to the
database. REST controllers and AI tools share the same services. See [docs/architecture.md](docs/architecture.md).

## Quick start (Docker)

Requirements: Docker with Compose and an [OpenAI API key](https://platform.openai.com/api-keys).

```bash
cp .env.example .env        # then set OPENAI_API_KEY (and DB_PASSWORD)
docker compose up --build
```

| URL | What |
|-----|------|
| http://localhost:3000 | LifePilot UI |
| http://localhost:8080/swagger-ui.html | Swagger UI |
| http://localhost:8080/actuator/health | Health check |

Everything except the chat works without an OpenAI key; the chat returns a clear error until a key is set.

## Local development

Requirements: JDK 21, Maven 3.9+, Node 20+, Docker (for PostgreSQL).

```bash
# 1. Database
docker compose up -d postgres

# 2. Backend (http://localhost:8080)
cd backend/lifepilot-service
export OPENAI_API_KEY=sk-...      # PowerShell: $env:OPENAI_API_KEY="sk-..."
mvn spring-boot:run

# 3. Frontend (http://localhost:5173, proxies /api to :8080)
cd frontend/lifepilot-ui
npm install
npm run dev
```

Run the backend tests with `mvn test` (no database or API key needed).

## Configuration

| Variable | Default | Purpose |
|----------|---------|---------|
| `OPENAI_API_KEY` | — | OpenAI key (required for chat) |
| `OPENAI_MODEL` | `gpt-4o-mini` | Chat model |
| `DB_URL` | `jdbc:postgresql://localhost:5432/lifepilot` | JDBC URL |
| `DB_USERNAME` / `DB_PASSWORD` | `lifepilot` / `lifepilot` | Database credentials |
| `APP_TIMEZONE` | `Asia/Kolkata` | Zone for "today", "tomorrow", "8 PM" |
| `APP_CURRENCY` | `INR` | Currency used in summaries |
| `DEFAULT_USER_NAME` / `DEFAULT_USER_EMAIL` | `LifePilot User` / `user@lifepilot.local` | Single MVP user |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://localhost:3000` | Allowed browser origins |

Keep API keys in environment variables or `.env` (ignored by git). Never commit them.

## Try it

Open the **Assistant** page and try:

1. `Create a task to prepare for my Java interview tomorrow.`
2. `Show me all my pending tasks.`
3. `Remind me to call Rahul at 8 PM tomorrow.`
4. `I spent ₹450 on dinner today. Record it.`
5. `How much have I spent this month?`

Ambiguous requests such as `Remind me tomorrow` make the assistant ask what and when, instead of inventing a
reminder.

## Project structure

```
LifePilot-AI/
├── backend/lifepilot-service/     Spring Boot + Spring AI service
│   └── src/main/java/com/lifepilot/
│       ├── agent/                 PersonalAssistantAgent (single agent)
│       ├── tools/                 @Tool classes used by the agent
│       ├── controller/            REST API
│       ├── service/               Business logic shared by tools and REST
│       ├── entity/ repository/ dto/
│       ├── scheduler/ notification/  Reminder delivery
│       ├── config/ exception/
│   └── src/main/resources/db/migration/   Flyway SQL
├── frontend/lifepilot-ui/         React + TypeScript UI
├── infrastructure/postgres/       Database notes
├── docs/                          Architecture, API and database docs
├── docker-compose.yml
└── .env.example
```

## Documentation

- [Architecture](docs/architecture.md)
- [API documentation](docs/api-documentation.md)
- [Database design](docs/database-design.md)

## Roadmap

| Phase | Implementation | Status |
|-------|----------------|--------|
| 1 | Spring Boot + PostgreSQL | Done |
| 2 | Spring AI + ChatClient | Done |
| 3 | Task tools | Done |
| 4 | Reminder and notes tools | Done |
| 5 | Expense tools | Done |
| 6 | React dashboard | Done |
| 7 | Authentication | Planned (`CurrentUserService` is the extension point) |
| 8 | E-mail / push reminder channels | Planned (`NotificationChannel`) |
