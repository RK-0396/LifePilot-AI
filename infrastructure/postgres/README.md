# PostgreSQL

`docker-compose.yml` runs PostgreSQL 16 with a named volume (`postgres-data`).

The schema is owned by the backend: Flyway applies
`backend/lifepilot-service/src/main/resources/db/migration/V*.sql` on startup, and Hibernate only validates it
(`ddl-auto: validate`). Add schema changes as new migration files (`V2__...sql`), never by editing `V1`.

Connect to the local database:

```bash
docker compose exec postgres psql -U lifepilot -d lifepilot
```
