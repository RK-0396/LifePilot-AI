# Architecture

LifePilot AI is a **single-agent** application: one LLM-backed agent with several tools. The tools are plain
Spring beans whose methods are annotated with Spring AI's `@Tool`.

```
             React Frontend (Vite, port 5173 / 3000)
                    |
               REST API (/api/v1)
                    |
            Spring Boot Backend (port 8080)
                    |
          PersonalAssistantAgent
                    |
             Spring AI ChatClient  ---> OpenAI
                    |
               Tool Calling
                    |
   +---------+-----------+---------+----------+-----------+
   |         |           |         |          |           |
TaskTools ReminderTools NotesTools ExpenseTools HistoryTools
   |         |           |         |          |
   +---------+-----------+---------+----------+
                    |
              Service layer  <---  REST controllers
                    |
            Spring Data JPA
                    |
               PostgreSQL (schema managed by Flyway)
```

## Request flow

"Add a task to complete my Java interview preparation tomorrow":

1. `ChatController` receives `POST /api/v1/assistant/chat`.
2. `PersonalAssistantAgent` builds the prompt: system rules + current date-time and timezone + the last
   `lifepilot.chat.history-size` messages from `chat_history` + the new user message.
3. The model selects `createTask` and returns arguments (`title`, `dueDate=2026-12-20`).
4. Spring AI invokes `TaskTools.createTask`, which validates the arguments (`ToolInputs`) and calls `TaskService`.
5. `TaskService` applies business rules (duplicate check, ownership) and saves the task.
6. The tool result (`Task created: ...`) goes back to the model, which writes the final answer.
7. Both the user message and the answer are stored in `chat_history`.

The LLM only decides *which* tool to call and with *what* arguments. Java code validates the arguments, applies
the rules and performs the database operations. Invalid arguments raise `IllegalArgumentException`; Spring AI
returns the message to the model so it can fix the call or ask the user.

## Components

| Component | Responsibility |
|-----------|----------------|
| `PersonalAssistantAgent` | Builds the prompt, registers tools, stores chat history |
| `TaskTools` | `createTask`, `getPendingTasks`, `getTasksDueBetween`, `completeTask`, `updateTask` |
| `ReminderTools` | `createReminder`, `getUpcomingReminders` |
| `NotesTools` | `saveNote`, `searchNotes` |
| `ExpenseTools` | `recordExpense`, `getMonthlyExpenses` |
| `HistoryTools` | `getRecentActivity` |
| `*Service` | Business rules and persistence, shared by tools and REST controllers |
| `ReminderScheduler` | Every 30 s, delivers due reminders |
| `CurrentUserService` | Resolves the owner of every query (default user in the MVP) |

## Reminders

Saving a reminder does not notify anyone by itself. `ReminderScheduler` calls
`ReminderService.processDueReminders()` every `lifepilot.reminders.poll-interval-ms`:

1. Claims due reminders with `SELECT ... FOR UPDATE SKIP LOCKED`, so several backend instances never pick the
   same row.
2. Sends each one through every `NotificationChannel` bean. The MVP ships `InAppNotificationChannel`.
3. Marks a reminder `notified` only after delivery succeeds; failures are retried on the next run.

The UI polls `GET /api/v1/reminders/notifications` and shows a banner for recently delivered reminders.
To add e-mail or push delivery, add another `NotificationChannel` implementation.

## Time handling

`lifepilot.timezone` (default `Asia/Kolkata`) defines "today" and how local reminder times are interpreted. The
agent's system prompt includes the current date-time in that zone so the model can resolve "tomorrow" or "two
hours before". Timestamps are stored as `TIMESTAMPTZ` (UTC).

## Users and security

The MVP is single-user: `CurrentUserService` creates and returns a default user (`lifepilot.default-user.*`).
Every repository query is still scoped by `user_id`, and tools never accept a user id from the model. When
adding authentication (roadmap phase 7), resolve the user from the security context in `CurrentUserService`.
