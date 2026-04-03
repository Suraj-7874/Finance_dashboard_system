# Finance Data Processing and Access Control System

Spring Boot + MySQL backend with a React + Bootstrap frontend for managing users, financial records, dashboard summaries, and role-based access control.

## Tech Stack
- Java 17
- Spring Boot 3
- Spring Web, Spring Data JPA, Validation
- MySQL 8
- React (Vite)
- Bootstrap 5
- Axios + React Router

## Features Implemented
- User management (`ADMIN` only): create, list, view, update users
- Role model: `VIEWER`, `ANALYST`, `ADMIN`
- User status: `ACTIVE`, `INACTIVE`
- Financial records CRUD with soft delete and filtering
- Dashboard summary API:
  - total income
  - total expenses
  - net balance
  - category totals
  - recent activity
  - monthly trend snapshot
- Mock authentication via `X-USER-ID` header
- Role-based endpoint protection
- Input validation and global error handling
- Data persistence in MySQL via JPA entities/repositories

## Project Structure
- `controller`: REST API endpoints
- `service`: business logic
- `repository`: JPA data access
- `entity`: database model
- `security`: mock auth and role guard
- `exception`: custom + global error responses
- `config`: web config and seed data
- `frontend`: React client app

## Local Setup
1. Create or run a MySQL server locally.
2. Update DB credentials in `src/main/resources/application.properties` if needed.
3. Run backend:
   - `mvn spring-boot:run`
4. Run frontend:
   - `cd frontend`
   - `npm install`
   - `npm run dev`
5. URLs:
   - Backend: `http://localhost:8080`
   - Frontend: `http://localhost:5173`

Create `frontend/.env` from `frontend/.env.example` if you want a custom API URL:
- `VITE_API_BASE_URL=http://localhost:8080`

## Frontend Pages
- `/login` - mock login with seeded user IDs
- `/` - dashboard summary cards and activity
- `/records` - list/filter records and create/delete (role-aware)
- `/users` - admin user management

## Mock Authentication
All `/api/**` endpoints require header:
- `X-USER-ID: <id>`

Seed users (created automatically at startup when `users` table is empty):
- `1` -> admin (`ADMIN`)
- `2` -> analyst (`ANALYST`)
- `3` -> viewer (`VIEWER`)
- `4` -> inactive-user (`INACTIVE`)

## API Endpoints

### Users (Admin only)
- `POST /api/users`
- `GET /api/users`
- `GET /api/users/{id}`
- `PUT /api/users/{id}`

### Financial Records
- `POST /api/records` (`ADMIN`, `ANALYST`)
- `GET /api/records` (`ADMIN`, `ANALYST`, `VIEWER`)
- `GET /api/records/{id}` (`ADMIN`, `ANALYST`, `VIEWER`)
- `PUT /api/records/{id}` (`ADMIN`, `ANALYST`)
- `DELETE /api/records/{id}` (`ADMIN`, soft delete)

Query filters for `GET /api/records`:
- `type=INCOME|EXPENSE`
- `category=...`
- `fromDate=YYYY-MM-DD`
- `toDate=YYYY-MM-DD`

### Dashboard
- `GET /api/dashboard/summary` (`ADMIN`, `ANALYST`, `VIEWER`)

## Sample Requests

Create record as analyst:
```bash
curl -X POST http://localhost:8080/api/records \
  -H "Content-Type: application/json" \
  -H "X-USER-ID: 2" \
  -d "{\"amount\":1200.50,\"type\":\"INCOME\",\"category\":\"Salary\",\"recordDate\":\"2026-04-01\",\"notes\":\"April salary\"}"
```

Get dashboard summary as viewer:
```bash
curl -X GET http://localhost:8080/api/dashboard/summary \
  -H "X-USER-ID: 3"
```

## Notes / Tradeoffs
- Authentication is mocked using request headers for local development simplicity.
- Authorization is enforced in backend interceptor + role annotations.
- Soft delete is used for financial records to preserve auditability.
- Monthly trend currently uses recent activity set for concise assessment logic; can be expanded to date-range based analytics later.
