# Campus Equipment Lending (Lab 02)

Spring Boot REST API for managing campus lending desks (`LendingDeskProfile`) and physical equipment units (`EquipmentItem`) persisted in PostgreSQL.

## 1. Setup & Database Instructions

### Prerequisites
- Java 21+
- Docker & Docker Compose (or local PostgreSQL 16)

### Start PostgreSQL

    docker compose up -d

- **Database:** `campus_lending` (`jdbc:postgresql://localhost:5432/campus_lending`)
- **Credentials:** `lending_user` / `lending_password`
- **Schema strategy:** `spring.jpa.hibernate.ddl-auto=update` (tables and records persist across restarts)

### Run the Application

    ./mvnw spring-boot:run

The server starts on `http://localhost:8080`.

## 2. DTO Decisions & `PATCH` Null Handling

- **Entity Isolation:** `LendingDeskProfile` and `EquipmentItem` entities remain strictly inside the persistence and service layers. Controllers accept request DTOs and return response DTOs (`CreateRequest`, `ReplaceRequest`, `PatchRequest`, `Response`).
- **`POST` & `PUT` (`CreateRequest` / `ReplaceRequest`):** Require all editable fields (`deskName`, `email`, `summary`, `tags` for profiles; `assetName`, `description`, `tags`, `ownerId` for listings) with Jakarta Bean Validation (`@NotBlank`, `@Email`, `@NotEmpty`, `@NotNull`), returning `400 Bad Request` on missing or blank fields.
- **`PATCH` (`PatchRequest`) Explicit `null` Handling:** Both omitted fields and explicit `"field": null` entries deserialize as `null` in the Java record. The service layer treats `null` as "do not modify," preserving the existing database value, while rejecting non-null blank strings or empty tag lists with `400 Bad Request`.

## 3. Endpoint Examples & Verification Results

- **Create Profile (`POST /api/profiles`) -> `201 Created`:**

      curl -i -X POST http://localhost:8080/api/profiles -H "Content-Type: application/json" -d '{"deskName":"Media Lab Lending Desk","email":"media-desk@example.test","summary":"Camera and audio equipment","tags":["media","audio"]}'

- **Create Listing (`POST /api/listings`) -> `201 Created`:**

      curl -i -X POST http://localhost:8080/api/listings -H "Content-Type: application/json" -d '{"assetName":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","tags":["camera"],"ownerId":1}'

- **Mixed-Case Tag Search (`GET /api/profiles/search?tag=MeDiA`, `GET /api/listings/search?tag=CaMeRa`) -> `200 OK`:** Returns matching records case-insensitively without duplicates; unmatched tags return `[]`.
- **Owner Lookup (`GET /api/listings/by-owner/1`) -> `200 OK`:** Returns all listings belonging to profile `1` (returns `404 Not Found` for unknown owner `999`).
- **Partial Update (`PATCH /api/listings/1`) -> `200 OK`:** Sending `{"description":"Updated description","assetName":null}` updates `description` while preserving `assetName`.
- **Full Replace (`PUT /api/profiles/1`) -> `200 OK`:** Replaces all editable fields while preserving generated `id`.
- **Error Checks:** Invalid payloads return `400 Bad Request`, missing IDs (`/api/profiles/999`) return `404 Not Found`, and case-insensitive duplicate emails (`MEDIA-DESK@EXAMPLE.TEST`) return `409 Conflict`.
- **Restart Persistence:** Confirmed `GET /api/profiles` and `GET /api/listings` return previously saved records after stopping and restarting the Spring Boot application.

## 4. API Request Checklist

| Method | Endpoint | Expected Status | Purpose |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/profiles` | `201` / `400` / `409` | Create lending desk profile |
| `GET` | `/api/profiles` | `200` | List all profiles |
| `GET` | `/api/profiles/{id}` | `200` / `404` | Retrieve profile by ID |
| `PUT` | `/api/profiles/{id}` | `200` / `400` / `404` / `409` | Full replace profile |
| `PATCH` | `/api/profiles/{id}` | `200` / `400` / `404` / `409` | Partial update profile |
| `GET` | `/api/profiles/search?tag=...` | `200` / `400` | Case-insensitive tag search |
| `POST` | `/api/listings` | `201` / `400` / `404` | Create equipment listing |
| `GET` | `/api/listings` | `200` | List all listings |
| `GET` | `/api/listings/{id}` | `200` / `404` | Retrieve listing by ID |
| `PUT` | `/api/listings/{id}` | `200` / `400` / `404` | Full replace listing |
| `PATCH` | `/api/listings/{id}` | `200` / `400` / `404` | Partial update listing |
| `GET` | `/api/listings/search?tag=...` | `200` / `400` | Case-insensitive tag search |
| `GET` | `/api/listings/by-owner/{ownerId}` | `200` / `404` | Retrieve listings by owner desk |
