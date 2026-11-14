# WorkSphere — Enterprise Project & Team Management System

<p align="center">
  <strong>A full-stack enterprise application for managing employees, departments, projects, tasks, and team collaboration.</strong>
</p>

---

## 🏗️ Technology Stack

| Layer | Technologies |
|---|---|
| **Frontend** | React 18, Vite, Tailwind CSS, React Router, Axios, Recharts |
| **Backend** | Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA, Hibernate |
| **Database** | MySQL 8.x |
| **Authentication** | JWT (access + refresh tokens), BCrypt |
| **Documentation** | Swagger / OpenAPI 3.0 |
| **Testing** | JUnit 5, Mockito, MockMvc |
| **Deployment** | AWS EC2, Nginx |

---

## 📋 Features

### Three Role-Based Dashboards
- **Admin** — Organization-wide analytics, employee/department/project management
- **Project Manager** — Project oversight, task assignment, team management
- **Employee** — Personal task tracking, collaboration, notifications

### Core Modules
- ✅ JWT Authentication with refresh token rotation
- ✅ Employee Management (CRUD, search, filter, pagination)
- ✅ Department Management
- ✅ Project Management with team member assignment
- ✅ Task Management with status tracking and priority levels
- ✅ Task Comments and Collaboration
- ✅ In-App Notification System
- ✅ Dashboard Analytics with Recharts visualizations
- ✅ Audit Logging

---

## 📂 Project Structure

```
WorkSphere/
├── backend/          # Spring Boot REST API
├── frontend/         # React SPA (Vite)
├── database/         # SQL schema and ER diagram
├── docs/             # Architecture and API documentation
├── .gitignore
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Node.js 18+
- MySQL 8.0+
- Maven 3.9+

### Database Setup

```sql
CREATE DATABASE worksphere_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'worksphere_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON worksphere_db.* TO 'worksphere_user'@'localhost';
FLUSH PRIVILEGES;
```

### Backend

```bash
cd backend
# Set environment variables (or edit application-dev.yml)
export DB_USERNAME=worksphere_user
export DB_PASSWORD=your_password
export JWT_SECRET=YourSecretKeyThatIsAtLeast256BitsLong

./mvnw spring-boot:run
# API available at http://localhost:8080
# Swagger UI at http://localhost:8080/swagger-ui.html
```

### Frontend

```bash
cd frontend
npm install
npm run dev
# App available at http://localhost:5173
```

---

## 📊 Database Schema

The application uses **12 normalized MySQL tables**:

`roles` · `users` · `employees` · `departments` · `projects` · `project_members` · `tasks` · `comments` · `notifications` · `audit_logs` · `refresh_tokens` · `password_reset_tokens`

See [`database/schema.sql`](database/schema.sql) for the complete DDL.

---

## 🔒 Security

- JWT access tokens (15 min) + HttpOnly refresh token cookies (7 days)
- BCrypt password hashing (strength 10)
- Role-based API authorization (ADMIN, PROJECT_MANAGER, EMPLOYEE)
- CORS restricted to allowed origins
- All secrets externalized to environment variables
- SQL injection protected via parameterized JPA queries

---

## 📄 License

This project is developed for educational and portfolio purposes.

---

## 👤 Author

Built as a placement-ready enterprise project demonstrating full-stack Java development.
