# Submission Review Management System (FSD-11)

A full-stack Submission Review Management System built with **Spring Boot**, **Spring Security (JWT)**, **Spring Data JPA (MySQL)**, and a **Vanilla HTML/CSS/JS** frontend.

## Tech Stack
- **Backend:** Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA, JJWT
- **Database:** MySQL (persistent storage)
- **Frontend:** HTML5, CSS3, JavaScript (Fetch API)

## User Roles & Permissions
- **CONTRIBUTOR:**
  - Register and log in
  - Submit new entries
  - View own submissions and live status from database
  - Resubmit entries up to a **maximum of 2 resubmissions per entry** (3rd attempt is rejected)
- **REVIEWER:**
  - Register/log in with `REVIEWER` role
  - View all submissions across the system
  - Approve or reject submissions with optional reviewer comments

## API Endpoints
### Authentication
- `POST /api/auth/register` — Register a new user (`CONTRIBUTOR` or `REVIEWER`)
- `POST /api/auth/login` — Authenticate and receive JWT token + user role

### Submissions (JWT Protected)
- `POST /api/submissions` — Create a new submission (`CONTRIBUTOR` only)
- `GET /api/submissions/my` — Get logged-in contributor's submissions (`CONTRIBUTOR` only)
- `PUT /api/submissions/{id}/resubmit` — Resubmit an entry (`CONTRIBUTOR` only; max 2 resubmissions enforced)
- `GET /api/submissions` — Get all submissions (`REVIEWER` only)
- `PATCH /api/submissions/{id}/review` — Approve or reject a submission (`REVIEWER` only)

## Database Schema
### `users` Table
- `id` (BIGINT, PK, Auto Increment)
- `full_name` (VARCHAR, NOT NULL)
- `email` (VARCHAR, UNIQUE, NOT NULL)
- `password_hash` (VARCHAR, NOT NULL)
- `role` (ENUM: `CONTRIBUTOR`, `REVIEWER`)
- `created_at` (TIMESTAMP)
- `updated_at` (TIMESTAMP)

### `submissions` Table
- `id` (BIGINT, PK, Auto Increment)
- `title` (VARCHAR, NOT NULL)
- `description` (TEXT, NOT NULL)
- `submission_url` (VARCHAR)
- `status` (ENUM: `PENDING`, `APPROVED`, `REJECTED`)
- `resubmission_count` (INT, default `0`, max `2`)
- `reviewer_comment` (TEXT)
- `contributor_id` (BIGINT, FK -> `users.id`)
- `created_at` (TIMESTAMP)
- `updated_at` (TIMESTAMP)

## Steps to Run Locally
### 1. Database Setup (MySQL)
```sql
CREATE DATABASE submission_review_db;
```

### 2. Backend Setup
1. Open `backend/` in VS Code.
2. Copy `backend/.env.example` to `backend/.env` (or set environment variables in your terminal/VS Code launch config):
   - `DB_URL=jdbc:mysql://localhost:3306/submission_review_db?createDatabaseIfNotExist=true`
   - `DB_USERNAME=root`
   - `DB_PASSWORD=your_mysql_password`
   - `JWT_SECRET=YourSuperSecretKeyForJwtSigningMustBeAtLeast32CharsLong`
3. Run the Spring Boot app:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
   Backend runs on `http://localhost:8080`.

### 3. Frontend Setup
1. Open `frontend/index.html` using VS Code **Live Server** (or serve `frontend/` on `http://localhost:5500`).
2. Ensure `API_BASE_URL` in `frontend/js/config.js` points to `http://localhost:8080/api`.

## Live Deployment Links
- **Frontend URL:** `<Add your deployed frontend URL here>`
- **Backend URL:** `<Add your deployed backend URL here>`
