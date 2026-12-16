# QueueLess

**QueueLess** is a Java-based smart queue and appointment management system with AI-powered wait-time prediction, built for organizations such as hospitals, banks, and government service centers.

## Features
- **User Authentication:** Register and log in to book and manage appointments.
- **Organization & Department Browsing:** Search organizations and view available departments.
- **Smart Appointment Booking:** Book appointments, generate tokens, and track live queue status.
- **AI Wait-Time & Hourly Forecast:** Built-in wait-time prediction and hourly crowd forecasting per department.
- **Queue Management:** Advance active department queues and cancel appointments in real time.

## Tech Stack
- **Backend:** Java 21, Spring Boot, Spring Web MVC, Spring Data JPA, Jakarta Validation
- **Database:** MySQL
- **Frontend:** HTML, CSS, JavaScript, Bootstrap 5
- **Testing:** JUnit, Mockito, Spring Boot Test

## Project Structure
```text
QueueLess/
├── ai-service/              # Optional wait-time microservice
├── backend/
│   └── queueless/           # Spring Boot (Java 21) REST API & services
│       ├── src/main/java/com/queueless/
│       │   ├── config/      # CORS & initial data seeding
│       │   ├── controller/  # REST controllers
│       │   ├── dto/         # Request & response DTOs
│       │   ├── entity/      # JPA entities (User, Hospital, Department, Appointment)
│       │   ├── exception/   # Global exception handling
│       │   ├── repository/  # Spring Data JPA repositories
│       │   └── service/     # Business logic & AI wait-time service
│       ├── src/main/resources/application.properties
│       ├── src/test/        # Unit & application tests
│       └── pom.xml
└── frontend/                # Web UI (HTML, CSS, JS, Bootstrap)
    ├── css/
    ├── js/
    ├── index.html
    ├── login.html
    ├── register.html
    └── dashboard.html
```

## Getting Started

### Prerequisites
- Java 21 (JDK 21)
- MySQL Server running on `localhost:3306`

### 1. Configure the Database
Update `backend/queueless/src/main/resources/application.properties` with your MySQL username and password (the database `queueless_db` is auto-created if missing):
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/queueless_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 2. Run the Backend (Spring Boot)
From `backend/queueless`:
```powershell
.\mvnw.cmd spring-boot:run
```
The backend server starts on `http://localhost:8081`.

### 3. Open the Frontend
Open `frontend/index.html` in your browser (or serve the `frontend/` folder using VS Code Live Server).

### 4. Run Tests
From `backend/queueless`:
```powershell
.\mvnw.cmd test
```

## Main API Endpoints
| Area | Endpoints |
| :--- | :--- |
| **Users** | `POST /api/users/register`, `POST /api/users/login` |
| **Organizations** | `GET /api/hospitals`, `GET /api/hospitals/search`, `GET /api/organizations` |
| **Departments & Forecast** | `GET /api/hospitals/{hospitalId}/departments`, `GET /api/hospitals/{hospitalId}/departments/{departmentId}/forecast` |
| **Appointments & Queue** | `POST /api/appointments/book`, `GET /api/appointments/user/{userId}`, `GET /api/appointments/{appointmentId}/live`, `PATCH /api/appointments/{appointmentId}/cancel`, `POST /api/appointments/queue/advance/{departmentId}` |
