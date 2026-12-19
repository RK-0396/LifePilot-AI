# Database design

PostgreSQL 16. The schema lives in
`backend/lifepilot-service/src/main/resources/db/migration/V1__initial_schema.sql` and is applied by Flyway on
startup. Hibernate runs with `ddl-auto: validate`.

```mermaid
erDiagram
    USERS ||--o{ TASKS : owns
    USERS ||--o{ REMINDERS : owns
    USERS ||--o{ NOTES : owns
    USERS ||--o{ EXPENSES : records
    USERS ||--o{ CHAT_HISTORY : has

    USERS { uuid id PK
        string name
        string email
        timestamptz created_at }
    TASKS { uuid id PK
        uuid user_id FK
        string title
        text description
        date due_date
        string status
        timestamptz created_at
        timestamptz completed_at }
    REMINDERS { uuid id PK
        uuid user_id FK
        string title
        timestamptz reminder_time
        boolean notified
        timestamptz notified_at
        timestamptz created_at }
    NOTES { uuid id PK
        uuid user_id FK
        string title
        text content
        timestamptz created_at }
    EXPENSES { uuid id PK
        uuid user_id FK
        decimal amount
        string category
        text description
        date expense_date
        timestamptz created_at }
    CHAT_HISTORY { uuid id PK
        uuid user_id FK
        string role
        text message
        timestamptz created_at }
```

## Tables

| Table | Purpose | Notes |
|-------|---------|-------|
| `users` | Owner of all data | `email` is unique |
| `tasks` | Personal tasks | `status` is `PENDING`, `IN_PROGRESS` or `COMPLETED`; `completed_at` set on completion |
| `reminders` | Scheduled reminders | `notified`/`notified_at` set by the scheduler after delivery |
| `notes` | Free-text notes | Searched with case-insensitive `LIKE` on title and content |
| `expenses` | Expenses | `amount NUMERIC(12,2)`, must be > 0 |
| `chat_history` | Conversation memory | `role` is `USER` or `ASSISTANT` |

## Indexes

| Index | Used by |
|-------|---------|
| `idx_tasks_user_status` | Open-task queries |
| `idx_tasks_user_due_date` | "Tasks due this week" |
| `idx_reminders_due` | Scheduler claim query |
| `idx_reminders_user_time` | Reminder lists |
| `idx_notes_user_created` | Note lists |
| `idx_expenses_user_date` | Monthly summaries |
| `idx_chat_history_user_created` | Loading recent conversation |

## Changing the schema

Add a new file such as `V2__add_task_priority.sql`. Never edit a migration that has already been applied.
