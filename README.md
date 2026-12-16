# DevConnect – Spring Boot Lab 01 (Group C)

## 1. Project Overview
REST API for managing **Developers** (`/api/v1/developers`) and **Projects** (`/api/v1/projects`) using PostgreSQL, JPA relationships, and request/response DTOs.

## 2. Setup & Database
- **Prerequisites:** Java 17+, PostgreSQL (`localhost:5432`), Maven Wrapper.
- **Database:** `devconnect` | **User:** `devconnect` | **Password:** `${DB_PASSWORD}` (`src/main/resources/application.properties`; no credentials committed).
- **Run:**
  ```powershell
  $env:DB_PASSWORD="your-postgres-password"   # or: setx DB_PASSWORD "your-postgres-password"
  .\mvnw.cmd spring-boot:run
  ```

## 3. API Endpoints
- **Developers (`/api/v1/developers`):**
  - `POST /` (`201`, `400`, `409` on duplicate email/phone) | `GET /` (`200`) | `GET /{id}` (`200`, `404`)
  - `GET /search?skill={skill}` (`200`) | `PUT /{id}` (`200`, `400`, `404`, `409`) | `PATCH /{id}` (`200`, `400`, `404`, `409`)
- **Projects (`/api/v1/projects`):**
  - `POST /` (`201`, `400`, `404` if `ownerId` missing) | `GET /` (`200`, `404` if empty) | `GET /{projectId}` (`200`, `404`)
  - `GET /search?skill={skill}` (`200`, `404` if empty) | `GET /developer/{developerId}` (`200`, `404` if empty/unknown)
  - `PUT /{projectId}` (`200`, `400`, `404`) | `PATCH /{projectId}` (`200`, `400`, `404`)

## 4. Request & Response DTOs
Controllers accept and return DTOs only. IDs (`id`, `projectId`), creation timestamps (`createdAt`, `projectCreatedAt`), and `updatedAt` are server-controlled.
- **Developer:** `CreateDeveloperRequest` / `UpdateDeveloperRequest` / `PatchDeveloperRequest` (`name`, `email`, `phoneNumber`, `bio`, `city`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `skills`); `DeveloperResponse` adds `id`, `createdAt`, `updatedAt`.
- **Project:** `CreateProjectRequest` / `UpdateProjectRequest` / `PatchProjectRequest` (`projectTitle`, `projectDescription`, `ownerId`, `techStack`, `githubUrl`); `ProjectResponse` returns `projectId`, `projectTitle`, `projectDescription`, `ownerId`, `ownerName`, `techStack`, `githubUrl`, `projectCreatedAt`.
- **PATCH & `null` handling:** Omitted fields and explicit `null` values deserialize to `null` and keep existing values unchanged; non-null fields overwrite (blank required text fields return `400`).

## 5. Verification Performed
- `.\mvnw.cmd -o "-Daether.syncContext.named.factory=noop" test` passed (`1` test, `0` failures, `0` errors) with zero Hibernate DDL/permission errors.
- Live HTTP requests verified create/retrieve/list, `PUT` and `PATCH` (unchanged omitted fields), matching and non-matching skill searches, projects by developer ID, unknown IDs (`404`), duplicate email/phone (`409`), DTO contracts, and PostgreSQL persistence across an application restart.

## 6. Incomplete Work
- None. *(HTTP checks were run via live PowerShell requests matching `DevConnect.postman_collection.json` rather than inside the Postman desktop UI.)*

## 7. Postman Collection
- `DevConnect.postman_collection.json` contains importable requests for all mandatory Developer and Project endpoints and edge cases.
