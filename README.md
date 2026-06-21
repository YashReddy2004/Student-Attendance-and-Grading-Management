# Student Attendance & Grading Portal

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA / Hibernate
- MySQL
- Maven
- Bean Validation

## Features

- Student and course CRUD APIs
- Student enrollment into courses
- Attendance marking with `PRESENT`, `ABSENT`, and `LATE` statuses
- Grade entry with automatic grade-letter calculation
- Dashboard APIs for overall counts and student-wise performance
- Validation, duplicate checks, and centralized exception handling


## Database Setup

Create a MySQL database:

```sql
CREATE DATABASE student_portal;
```

Update credentials if your MySQL username/password are different:

```properties
DB_USERNAME=root
DB_PASSWORD=root
```

The app uses `spring.jpa.hibernate.ddl-auto=update`, so tables are created automatically when the app starts.

## Run Locally

```bash
mvn spring-boot:run
```

Base URL:

```text
http://localhost:8080
```

## Main API Endpoints

| Module | Method | Endpoint | Purpose |
| --- | --- | --- | --- |
| Students | `POST` | `/api/students` | Create student |
| Students | `GET` | `/api/students` | List students |
| Students | `PUT` | `/api/students/{id}` | Update student |
| Courses | `POST` | `/api/courses` | Create course |
| Courses | `GET` | `/api/courses` | List courses |
| Enrollments | `POST` | `/api/enrollments` | Enroll student in course |
| Attendance | `POST` | `/api/attendance` | Mark or update attendance |
| Attendance | `GET` | `/api/attendance?studentId=1&courseId=1` | Filter attendance |
| Grades | `POST` | `/api/grades` | Add or update grade |
| Dashboard | `GET` | `/api/dashboard/overview` | Portal summary |
| Dashboard | `GET` | `/api/dashboard/students/{studentId}` | Student performance |

## Sample Requests

Create a student:

```json
{
  "fullName": "Akhil Sharma",
  "rollNumber": "CSE001",
  "email": "akhil@example.com",
  "department": "Computer Science",
  "semester": 6
}
```

Create a course:

```json
{
  "courseCode": "CS301",
  "title": "Database Management Systems",
  "instructorName": "Dr. Meera Rao",
  "credits": 4
}
```

Enroll a student:

```json
{
  "studentId": 1,
  "courseId": 1
}
```

Mark attendance:

```json
{
  "studentId": 1,
  "courseId": 1,
  "classDate": "2026-06-21",
  "status": "PRESENT",
  "remarks": "On time"
}
```

Add grade:

```json
{
  "studentId": 1,
  "courseId": 1,
  "marksObtained": 86,
  "maxMarks": 100,
  "remarks": "Good performance"
}
```

## Project Structure

```text
src/main/java/com/studentportal
├── controller
├── dto
├── exception
├── model
├── repository
└── service
```


