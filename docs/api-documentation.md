# API documentation

Base URL: `http://localhost:8080/api/v1`. Interactive docs: `http://localhost:8080/swagger-ui.html`
(OpenAPI JSON at `/v3/api-docs`).

Errors use RFC 7807 problem details:

```json
{ "status": 400, "title": "Bad Request", "detail": "Validation failed", "errors": { "title": "must not be blank" } }
```

## Assistant

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/assistant/chat` | Send a natural-language message to the agent |
| GET | `/assistant/history?limit=50` | Recent conversation, oldest first |

```http
POST /api/v1/assistant/chat
Content-Type: application/json

{ "message": "I have a meeting with Rahul tomorrow at 11 AM. Remind me two hours before. Also, create a task to prepare the API documentation." }
```

```json
{ "response": "Done! I set a reminder for your meeting with Rahul tomorrow at 9:00 AM and created the task \"Prepare the API documentation\"." }
```

## Tasks

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/tasks` | Create task (`201`; `200` with the existing task if it is a duplicate) |
| GET | `/tasks` | All tasks |
| GET | `/tasks/pending` | Open tasks (pending or in progress) |
| GET | `/tasks/due?start=2026-12-14&end=2026-12-20` | Open tasks due in a range |
| GET | `/tasks/{id}` | One task |
| PUT | `/tasks/{id}` | Update task |
| PATCH | `/tasks/{id}/complete` | Complete task |
| DELETE | `/tasks/{id}` | Delete task |

Body for POST/PUT:

```json
{ "title": "Prepare API documentation", "description": "Swagger + README", "dueDate": "2026-12-20", "status": "PENDING" }
```

## Reminders

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/reminders` | Create reminder |
| GET | `/reminders` | All reminders |
| GET | `/reminders/upcoming` | Reminders not yet delivered |
| GET | `/reminders/notifications?minutes=60` | Reminders delivered in the last N minutes |
| DELETE | `/reminders/{id}` | Delete reminder |

`reminderTime` is a local date-time in `APP_TIMEZONE`; responses include the offset:

```json
{ "title": "Call Rahul", "reminderTime": "2026-12-20T20:00" }
```

## Notes

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/notes` | Save note `{ "title": "Wi-Fi", "content": "Password is ..." }` |
| GET | `/notes?q=wifi` | List notes, optionally filtered |
| DELETE | `/notes/{id}` | Delete note |

## Expenses

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/expenses` | Record expense `{ "amount": 450, "category": "Food", "description": "Dinner", "expenseDate": "2026-12-19" }` |
| GET | `/expenses?month=2026-12` | List expenses (all if `month` omitted) |
| GET | `/expenses/summary?month=2026-12` | Total and per-category breakdown (current month by default) |

```json
{ "month": "2026-12", "currency": "INR", "total": 620.50, "count": 3,
  "byCategory": [ { "category": "Food", "total": 500.00 }, { "category": "Travel", "total": 120.50 } ] }
```

## Activity

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/activity?limit=10` | Latest items across tasks, reminders, notes and expenses |

## Agent tools

These are not HTTP endpoints; the agent calls them through Spring AI tool calling.

| User instruction | Tool |
|------------------|------|
| Add a task for tomorrow | `createTask` |
| Show my pending tasks | `getPendingTasks` |
| What is due this week? | `getTasksDueBetween` |
| Mark my Java task completed | `completeTask` |
| Move the gym task to Friday | `updateTask` |
| Remind me at 8 PM | `createReminder` |
| What reminders do I have? | `getUpcomingReminders` |
| Save this note | `saveNote` |
| What was my Wi-Fi password? | `searchNotes` |
| I spent ₹450 on dinner | `recordExpense` |
| How much did I spend this month? | `getMonthlyExpenses` |
| What did I do recently? | `getRecentActivity` |
