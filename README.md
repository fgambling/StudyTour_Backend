# StudyTour Backend

Spring Boot REST API for the StudyTour platform — a study-tour management system with a WeChat Mini Program client and a React admin panel.

## Tech Stack

- **Java 20** / **Spring Boot 3.2.5**
- **Spring Security** + **JWT** (jjwt 0.11.5)
- **Spring Data JPA** + **MySQL 8**
- **Lombok** for boilerplate reduction
- Scheduled tasks for automatic status transitions

## Features

- **Auth**: WeChat login, phone/password login, admin login, sub-account login
- **Permission system**: role-based (`ROLE_ADMIN` / `ROLE_SUB_ADMIN`) + fine-grained `PERM_*` authorities for sub-accounts
- **User management**: registration approval, level/balance management
- **Activity management**: create / edit / auto status transition, participants check-in, scoring
- **Task management**: publish / accept / submit proof / review, auto-publish on schedule
- **Withdrawal management**: apply / approve / reject
- **Score management**: video / activity / mentor categories
- **File upload**: image upload with type & size validation
- **Public content**: privacy policy / user agreement

## Project Structure

```
src/main/java/com/studytour/
├── controller/      # REST endpoints
├── entity/          # JPA entities
├── repository/      # Spring Data repositories
├── config/          # Security, JWT filter, web config
├── scheduler/       # @Scheduled tasks (activity/task status)
├── dto/             # Result wrapper
└── util/            # JWT utility
```

## Getting Started

### Prerequisites

- JDK 20+
- MySQL 8.x
- Maven 3.6+

### Setup

1. Create the database:
   ```sql
   CREATE DATABASE studytour DEFAULT CHARACTER SET utf8mb4;
   ```

2. Update `src/main/resources/application.yml` if your MySQL credentials differ (default: `root` / `root`).

3. Run:
   ```bash
   mvn spring-boot:run
   ```

   The server starts at `http://localhost:8080`. JPA `ddl-auto: update` will create/update tables automatically on first run.

### Default Credentials

| Account | Username | Password |
|---------|----------|----------|
| Admin   | `admin`  | `123456` |

These can be overridden via environment variables `ADMIN_USERNAME` and `ADMIN_PASSWORD`.

### Important Environment Variables

| Name | Default | Purpose |
|------|---------|---------|
| `JWT_SECRET` | dev secret | JWT signing key (**change in production**) |
| `ADMIN_USERNAME` | `admin` | Main admin login username |
| `ADMIN_PASSWORD` | `123456` | Main admin login password |
| `UPLOAD_BASE_URL` | `http://localhost:8080/uploads` | Public URL prefix for uploaded files |

## API Overview

| Path prefix | Description |
|-------------|-------------|
| `/api/auth/**` | Login / register (public) |
| `/api/public/**` | Public content (public) |
| `/api/uploads/**` | Uploaded static files (public) |
| `/api/user/**` | Logged-in user APIs |
| `/api/activities/**` | Activities (list / detail / join) |
| `/api/tasks/**` | Tasks (list / accept / submit proof) |
| `/api/withdrawals/**` | Withdrawal apply / my records |
| `/api/admin/**` | Admin endpoints (ROLE_ADMIN or matching PERM_*) |

## Scheduled Tasks

- **Activity status** — every 60s: auto-start when `startTime` passes, auto-end when `endTime` passes.
- **Task status** — every 60s: auto-publish tasks when `publishTime` passes.

## Upload Limits

- Max file size: 5 MB
- Allowed types: `jpg / jpeg / png / gif / webp`

## License

Private project.
