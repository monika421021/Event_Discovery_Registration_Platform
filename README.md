# Event Discovery & Registration Platform (EventHub)

EventHub is a full-stack, enterprise-grade Event Management, Discovery, and Registration platform. Organizers can publish events, manage attendee rosters, and view real-time occupancy statistics, while Participants can discover upcoming tech conferences/workshops, search/filter events by category and date, and reserve or cancel event registrations.

---

## 🚀 Tech Stack

- **Frontend**: React 18, Vite, React Router v6, Axios (with request/response interceptors), Tailwind CSS, Lucide Icons
- **Backend**: Java 21, Spring Boot 3.2.4, Spring Web, Spring Data JPA, Spring Security (JWT authentication), Bean Validation
- **Database**: PostgreSQL 16 (via Docker Compose), H2 (in-memory test profile)
- **Security**: Stateless JWT with roles (`ORGANIZER`, `PARTICIPANT`), BCrypt password hashing
- **Concurrency & Transaction Control**: Pessimistic Locking (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) on Event capacity checks to prevent registration race conditions

---

## 🔑 Seed User Credentials (Demo Ready)

The system automatically initializes seed data on startup. You can log in using these credentials:

| Role | Email | Password | Purpose |
|---|---|---|---|
| **Organizer** | `organizer@example.com` | `password123` | Main Organizer (manages tech conferences, views roster & stats) |
| **Organizer 2** | `sarah.organizer@example.com` | `password123` | Secondary Organizer (tests multi-tenant ownership security) |
| **Participant 1** | `participant1@example.com` | `password123` | Active participant with existing registrations |
| **Participant 2** | `participant2@example.com` | `password123` | Active participant |
| **Participant 3** | `participant3@example.com` | `password123` | Active participant |

*Note: You can also register new Organizer or Participant accounts using the Signup page.*

---

## 🛠️ Step-by-Step Run Instructions

### 1. Database Setup (Local PostgreSQL / pgAdmin)
Ensure PostgreSQL is running locally on Windows (e.g., via pgAdmin) with the following parameters:
- **Host**: `localhost`
- **Port**: `5433`
- **Database**: `event_platform` (Create this database in pgAdmin if not already created)
- **Username**: `postgres`
- **Password**: Set your local `DB_PASSWORD` environment variable

### 2. Run Backend REST API
Open a terminal in `EventHub/backend`:
```bash
cd backend
mvn spring-boot:run
```
*The Spring Boot API starts on `http://localhost:8088`. Data seeder will populate demo users and events automatically on startup.*

### 3. Run Frontend Development Server
Open a separate terminal in `EventHub/frontend`:
```bash
cd frontend
npm install
npm run dev
```
*The React application will start on `http://localhost:5173` (proxied to backend at `http://localhost:8088`).*

---

## 🧪 Running Tests & Building Production Bundles

### Run Backend Integration & Unit Tests
Run the Spring Boot automated test suite (covering Auth, Event CRUD, Security ownership checks, Duplicate registration rejection, Capacity race-conditions, and Cancellation):
```bash
cd backend
mvn clean test
```

### Build Production Bundle
```bash
# Build Backend JAR artifact
cd backend
mvn clean package -DskipTests

# Build Frontend Static Assets
cd frontend
npm run build
```

---

## 📁 Project Structure

```
EventHub/
├── docker-compose.yml
├── README.md
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/eventhub/
│       │   │   ├── config/              # DataInitializer & CORS
│       │   │   ├── controller/          # Auth, Event, Registration, Organizer controllers
│       │   │   ├── dto/                 # Request/Response DTOs
│       │   │   ├── entity/              # User, Event, Registration JPA Entities
│       │   │   ├── exception/           # GlobalExceptionHandler & custom exceptions
│       │   │   ├── repository/         # Spring Data JPA Repositories
│       │   │   ├── security/           # JWT Token Provider, Filters, SecurityConfig
│       │   │   └── service/            # AuthService, EventService, RegistrationService, StatisticsService
│       │   └── resources/
│       │       └── application.yml
│       └── test/
│           ├── java/com/eventhub/       # Auth, Event, & Registration Integration Tests
│           └── resources/
│               └── application-test.yml # H2 Test DB Configuration
└── frontend/
    ├── package.json
    ├── vite.config.js
    ├── tailwind.config.js
    └── src/
        ├── api/                         # Axios client with JWT interceptor
        ├── components/                  # Navbar, Footer, ProtectedRoute, Toast, Modal
        ├── context/                     # AuthContext (login/signup/logout/role management)
        └── pages/                       # Login, Signup, EventListing, EventDetails,
                                         # MyRegistrations, OrganizerDashboard, CreateEvent,
                                         # EditEvent, EventParticipants, EventStatistics
```

---

## 🛡️ Business Logic & Architectural Decisions

1. **Thread-Safe Capacity Enforcement**:
   - Registrations acquire a pessimistic write lock (`SELECT ... FOR UPDATE`) on the target Event row inside a database transaction before evaluating available capacity. This guarantees atomic increment and prevents race conditions from exceeding max capacity under concurrent requests.
2. **Resource Ownership Verification**:
   - Organizers can only edit, cancel, or inspect attendee rosters and statistics for events they own (`event.organizer.id == currentUserId`). Access attempts on other organizers' events trigger `403 Forbidden`.
3. **DTO Decoupling**:
   - Domain JPA entities are never returned directly over the wire. Custom DTOs (e.g., `EventResponse`, `RegistrationResponse`) sanitize passwords, compute dynamic seat counts, and format payloads cleanly.
4. **Unified Error Payload**:
   - All errors (400, 401, 403, 404, 409) return a consistent JSON schema:
     ```json
     {
       "success": false,
       "message": "Human readable error summary",
       "errorCode": "ERROR_CODE"
     }
     ```
