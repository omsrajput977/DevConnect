# DevConnect API — Spring Boot Lab 01

- **Group**: Group C (starter: `https://github.com/ayushsharmasst/DevConnectGroupC`)
- **Base Package**: `com.devconnect.DevConnect`
- **Java / Spring Boot**: Java 17, Spring Boot 4.1.2, Spring Data JPA, PostgreSQL

## 1. Local Database & Application Setup

### Prerequisites
- Java 17 (`JAVA_HOME` pointing to JDK 17)
- Maven 3.9+ (or `./mvnw`)
- PostgreSQL running on `localhost:5432`

### Database Configuration
Create a PostgreSQL database and user (no credentials are committed in `application.properties`):

```sql
CREATE USER devconnect_user WITH PASSWORD 'your_password';
CREATE DATABASE devconnectc OWNER devconnect_user;
GRANT ALL ON SCHEMA public TO devconnect_user;
```

Provide database credentials via environment variables when starting the application:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/devconnectc
export DB_USERNAME=devconnect_user
export DB_PASSWORD=your_password

./mvnw spring-boot:run
```

Alternatively, create `src/main/resources/application-local.properties` (gitignored) and run with `--spring.profiles.active=local`.

The server runs on `http://localhost:8080`.

---

## 2. Endpoints

### Health
- `GET /health` — Health check string
- `GET /api/v1/status` — Service metadata JSON

### Developers (`/api/v1/developers`)
| Method | Path | Description | Success Status | Error Statuses |
|---|---|---|---|---|
| `POST` | `/api/v1/developers` | Create a developer profile | `201 Created` | `400`, `409` (duplicate email/phone) |
| `GET` | `/api/v1/developers` | List all developers | `200 OK` | — |
| `GET` | `/api/v1/developers/{id}` | Retrieve developer by ID | `200 OK` | `404` |
| `GET` | `/api/v1/developers/search?skill={skill}` | Case-insensitive skill search | `200 OK` | `400` (blank skill) |
| `PUT` | `/api/v1/developers/{id}` | Full replacement of mutable fields | `200 OK` | `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update | `200 OK` | `400`, `404`, `409` |

### Projects (`/api/v1/projects`)
| Method | Path | Description | Success Status | Error Statuses |
|---|---|---|---|---|
| `POST` | `/api/v1/projects` | Create a project | `201 Created` | `400`, `404` (missing owner/member), `409` (duplicate owner+title or duplicate member) |
| `GET` | `/api/v1/projects` | List all projects | `200 OK` | — |
| `GET` | `/api/v1/projects/{projectId}` | Retrieve project by ID | `200 OK` | `404` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Case-insensitive tech stack skill search | `200 OK` | `400` (blank skill) |
| `GET` | `/api/v1/projects/developer/{developerId}` | Projects owned or joined by developer | `200 OK` | `404` (unknown developer) |
| `PUT` | `/api/v1/projects/{projectId}` | Full replacement of mutable fields | `200 OK` | `400`, `404`, `409` |
| `PATCH` | `/api/v1/projects/{projectId}` | Partial update | `200 OK` | `400`, `404`, `409` |

---

## 3. DTO Contracts & Update Semantics

### Developer DTOs
- **CreateDeveloperRequest** (`POST`): `name` (required), `phoneNumber` (required, unique), `email` (required, unique), `bio` (required), `city`, `skills` (`List<String>`), `githubUrl`, `linkedInUrl`, `yearsOfExperience` (`Double`).
- **UpdateDeveloperRequest** (`PUT`): Same mutable fields as create. Replaces all mutable fields; omitted optional fields (`city`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`) are cleared to `null`, and omitted/empty `skills` clears skills. Server-controlled fields (`id`, `createdAt`, `updatedAt`, `ownedProjects`, `joinedProjects`) are preserved/managed by JPA.
- **PatchDeveloperRequest** (`PATCH`): Tracks field presence:
  - **Omitted fields** stay unchanged.
  - **Explicit `null` on nullable fields** (`city`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skills`) clears them (`null` or empty list for `skills`).
  - **Explicit `null` (or blank) on required fields** (`name`, `phoneNumber`, `email`, `bio`) returns `400 Bad Request`.
- **DeveloperResponse**: `id`, `name`, `phoneNumber`, `email`, `bio`, `city`, `skills` (`List<SkillSummaryResponse>`), `linkedInUrl`, `githubUrl`, `yearsOfExperience`, `createdAt`, `updatedAt`, `ownedProjects` (`List<ProjectSummaryResponse>`), `joinedProjects` (`List<JoinedProjectSummaryResponse>`).

### Project DTOs
- **CreateProjectRequest** (`POST`): `projectTitle` (required), `projectDescription` (required), `projectOwnerId` (required `Developer` ID), `techStack` (`List<String>` resolved to `Skill` entities), `gitHubUrl`, `members` (`List<ProjectMemberRequest>` with `developerId` and `role`: `ADMIN`, `MENTOR`, or `MEMBER`).
- **UpdateProjectRequest** (`PUT`): Replaces all mutable project fields, `techStack`, and `members`; omitted optional fields (`gitHubUrl`, `techStack`, `members`) are cleared. `projectId` and `projectCreatedAt` remain server-controlled.
- **PatchProjectRequest** (`PATCH`): Tracks field presence:
  - **Omitted fields** stay unchanged.
  - **Explicit `null` on nullable fields** (`gitHubUrl`, `techStack`, `members`) clears them (`null` or empty list).
  - **Explicit `null` (or blank) on required fields** (`projectTitle`, `projectDescription`, `projectOwnerId`) returns `400 Bad Request`.
- **ProjectResponse**: `projectId`, `projectTitle`, `projectDescription`, `gitHubUrl`, `projectCreatedAt`, `projectOwner` (`DeveloperSummaryResponse`), `techStack` (`List<SkillSummaryResponse>`), `members` (`List<ProjectMemberResponse>`).

---

## 4. Verification Performed

1. **Automated Integration Tests (`mvn test`)**:
   - `DevConnectApplicationTests#contextLoads`
   - `DevConnectApiIntegrationTests#developerCrudSearchAndConflictFlow`
   - `DevConnectApiIntegrationTests#projectCrudSearchAndDeveloperRelationshipFlow`
   - All 3 tests passed against local PostgreSQL.
2. **Live HTTP + Restart Persistence Verification**:
   - Imported/executed full CRUD, `PUT` vs `PATCH` (including explicit `null` handling), matching & nonmatching skill searches, projects-by-developer lookup (owned + joined without duplicates), unknown ID (`404`), and conflict (`409`) flows against `http://localhost:8080`.
   - Restarted the Spring Boot server and verified persisted rows in PostgreSQL (`developers`, `projects`, `skills`, `developer_skills`, `project_tech_stack`, `project_members`) and API responses remained intact with bounded DTO JSON and no recursive entity serialization.
3. **Postman Collection**:
   - Included at [`postman/DevConnect_Lab01.postman_collection.json`](postman/DevConnect_Lab01.postman_collection.json).

### Incomplete Work
- None for Lab 01 scope. Both `Developer` and `Project` modules are implemented end to end with DTOs, service mapping, and JPA repository queries.
