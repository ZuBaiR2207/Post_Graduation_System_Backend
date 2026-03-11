# Thesis Modular Management System
## Spring Boot Microservices + React Frontend

---

## Architecture Overview

| Service              | Port | Tech                          | Responsibility                              |
|----------------------|------|-------------------------------|---------------------------------------------|
| API Gateway          | 8080 | Spring Cloud Gateway          | Single entry point, CORS, routing           |
| User Service         | 8081 | Spring Boot + Spring Security | Auth, roles, supervisor assignment          |
| Academic Service     | 8082 | Spring Boot + JPA             | Thesis tracking, meetings, evaluations      |
| Notification Service | 8083 | Spring Boot + Mail + Scheduler| Alerts, reminders, scheduled emails         |
| Document Service     | 8084 | Spring Boot + Multipart       | Secure file upload, metadata indexing       |
| React Frontend       | 3000 | React 18 + Redux + MUI        | Role-based UI for all services              |

---

## Database Setup (MySQL)

Run these commands in MySQL Workbench or MySQL CLI:

```sql
CREATE DATABASE user_db;
CREATE DATABASE academic_db;
CREATE DATABASE notification_db;
CREATE DATABASE document_db;
```

Then update the password in each service's application.properties:
```
spring.datasource.password=yourpassword
```

Files to update:
- user-service/src/main/resources/application.properties
- academic-service/src/main/resources/application.properties
- notification-service/src/main/resources/application.properties
- document-service/src/main/resources/application.properties

---

## Email Setup (Notification Service)

In notification-service/application.properties:
```
spring.mail.username=your-gmail@gmail.com
spring.mail.password=your-app-password
```
Generate an App Password in your Google Account → Security → 2-Step Verification → App Passwords.

---

## Running in STS (Spring Tool Suite)

### Import all services:
1. File → Import → Maven → Existing Maven Projects
2. Browse to: thesis-modular/ folder
3. Select all 5 pom.xml files
4. Click Finish and wait for Maven to download dependencies

### Run in this order (right-click main class → Run As → Spring Boot App):

1. GatewayApplication         (api-gateway,          port 8080)
2. UserApplication             (user-service,          port 8081)
3. AcademicApplication         (academic-service,      port 8082)
4. NotificationApplication     (notification-service,  port 8083)
5. DocumentApplication         (document-service,      port 8084)

---

## Running the React Frontend in VS Code

```bash
cd react-frontend
npm install
npm start
```

Open: http://localhost:3000

---

## User Roles

| Role       | Capabilities                                                              |
|------------|---------------------------------------------------------------------------|
| STUDENT    | Create thesis, submit, update progress, upload documents, view notifs    |
| SUPERVISOR | Review/approve theses, log meetings, submit evaluations, send notifs     |
| ADMIN      | Full access — manage users, assign supervisors, view everything          |

---

## API Endpoints Summary (all via Gateway on port 8080)

### User Service (/api/users)
- POST   /api/users/register
- POST   /api/users/login
- POST   /api/users/logout
- GET    /api/users/me
- GET    /api/users
- GET    /api/users/{id}
- GET    /api/users/role/{role}
- GET    /api/users/supervisor/{id}/students
- PUT    /api/users/{id}/profile
- PUT    /api/users/change-password
- POST   /api/users/assign-supervisor
- DELETE /api/users/{id}/deactivate

### Academic Service (/api/academic)
- POST   /api/academic/theses
- POST   /api/academic/theses/{id}/submit
- PUT    /api/academic/theses/{id}/status
- PUT    /api/academic/theses/{id}/progress
- GET    /api/academic/theses/{id}
- GET    /api/academic/theses/student/{studentId}
- GET    /api/academic/theses/supervisor/{supervisorId}
- GET    /api/academic/theses/lagging
- POST   /api/academic/meetings
- PUT    /api/academic/meetings/{id}
- DELETE /api/academic/meetings/{id}
- GET    /api/academic/meetings/thesis/{thesisId}
- POST   /api/academic/evaluations
- GET    /api/academic/evaluations/thesis/{thesisId}
- GET    /api/academic/evaluations/student/{studentId}

### Notification Service (/api/notifications)
- POST   /api/notifications/send
- GET    /api/notifications/my/{recipientId}
- GET    /api/notifications
- DELETE /api/notifications/{id}/cancel

### Document Service (/api/documents)
- POST   /api/documents/upload        (multipart/form-data)
- GET    /api/documents/{id}/download
- GET    /api/documents/{id}
- DELETE /api/documents/{id}
- PUT    /api/documents/{id}/metadata
- GET    /api/documents/my/{ownerId}
- GET    /api/documents/thesis/{thesisId}
- GET    /api/documents/templates
- GET    /api/documents/public
- GET    /api/documents/search?keyword=...

---

## Common Errors

| Error                               | Fix                                              |
|-------------------------------------|--------------------------------------------------|
| Access denied for root@localhost    | Wrong MySQL password in application.properties   |
| Port already in use                 | Change server.port in application.properties     |
| Mail send failure                   | Check SMTP credentials in notification service   |
| 403 Forbidden on API call           | User not logged in or role insufficient          |
| npm install fails                   | Ensure Node.js 18+ is installed                  |
| CORS error in browser               | Ensure all 5 Spring Boot services are running    |
