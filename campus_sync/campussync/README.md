# CampusSync — Faculty Portal
### Full-Stack College Web Application
**Java Servlets + JDBC + MySQL + Vanilla HTML/CSS/JS**

---

## Tech Stack

| Layer      | Technology                          |
|------------|-------------------------------------|
| Frontend   | HTML5 / CSS3 / Vanilla JavaScript   |
| Backend    | Java 17, Jakarta Servlet API 6.0    |
| JDBC Layer | HikariCP connection pool + MySQL JDBC Driver |
| Database   | MySQL 8.x                           |
| Server     | Apache Tomcat 10.1+                 |
| Build      | Apache Maven 3.8+                   |
| JSON       | Gson 2.10                           |

---

## Project Structure

```
campussync/
├── pom.xml
├── sql/
│   ├── schema.sql          ← Run first — creates all tables & views
│   └── seed.sql            ← Run second — inserts sample data
└── src/
    └── main/
        ├── java/com/campussync/
        │   ├── controller/
        │   │   ├── DashboardServlet.java     GET  /api/dashboard
        │   │   ├── StudentServlet.java       GET  /api/students/*
        │   │   ├── AttendanceServlet.java    GET/POST /api/attendance/*
        │   │   ├── ApprovalsServlet.java     GET/POST /api/approvals/*
        │   │   ├── AnnouncementServlet.java  GET/POST/DELETE /api/announcements/*
        │   │   ├── ReportServlet.java        GET  /api/reports
        │   │   └── TimetableServlet.java     GET  /api/timetable
        │   ├── dao/
        │   │   ├── StudentDAO.java
        │   │   ├── AttendanceDAO.java
        │   │   ├── LeaveRequestDAO.java
        │   │   └── AnnouncementDAO.java
        │   ├── model/
        │   │   ├── Student.java
        │   │   ├── AttendanceRecord.java
        │   │   ├── LeaveRequest.java
        │   │   └── Announcement.java
        │   └── util/
        │       ├── DBUtil.java         ← HikariCP + JDBC connection pool
        │       ├── JsonUtil.java       ← JSON response helper
        │       └── CorsFilter.java     ← CORS headers for dev
        └── webapp/
            └── index.html              ← Frontend (all pages in one file)
```

---

## Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.x running locally
- Apache Tomcat 10.1+

---

## Step 1 — Set Up the Database

```sql
-- Login to MySQL
mysql -u root -p

-- Run schema
source /path/to/campussync/sql/schema.sql

-- Run seed data
source /path/to/campussync/sql/seed.sql

-- Verify
USE campussync;
SHOW TABLES;
SELECT * FROM students LIMIT 5;
```

Tables created:
- `departments`, `faculty`, `students`, `subjects`
- `faculty_subjects`, `attendance`, `leave_requests`
- `announcements`, `timetable`
- Views: `v_student_attendance`, `v_pending_approvals`

---

## Step 2 — Configure Database Connection

Edit `src/main/java/com/campussync/util/DBUtil.java`:

```java
private static final String DB_URL  = "jdbc:mysql://localhost:3306/campussync?useSSL=false&...";
private static final String DB_USER = "root";
private static final String DB_PASS = "your_mysql_password";
```

Or pass as JVM args at Tomcat startup:
```
-Ddb.url=jdbc:mysql://localhost:3306/campussync?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
-Ddb.user=root
-Ddb.password=yourpassword
```

---

## Step 3 — Build the Project

```bash
cd campussync
mvn clean package -DskipTests
```

This produces: `target/campussync.war`

---

## Step 4 — Deploy to Tomcat

```bash
# Copy WAR to Tomcat webapps
cp target/campussync.war /opt/tomcat/webapps/

# Start Tomcat
/opt/tomcat/bin/startup.sh

# OR use the manager UI at http://localhost:8080/manager
```

---

## Step 5 — Open the App

```
http://localhost:8080/campussync/index.html
```

The frontend connects to REST APIs at:
```
http://localhost:8080/campussync/api/*
```

---

## REST API Reference

| Method | Endpoint                        | Description                          |
|--------|---------------------------------|--------------------------------------|
| GET    | `/api/dashboard`                | Stats: students, leaves, attendance  |
| GET    | `/api/students`                 | All students in faculty's dept       |
| GET    | `/api/students?section=A`       | Students filtered by section         |
| GET    | `/api/students/{id}`            | Student profile + subject-wise att   |
| GET    | `/api/attendance/subjects?section=A` | Subjects for this faculty/section |
| GET    | `/api/attendance?date=&subjectId=&section=` | Existing attendance records |
| POST   | `/api/attendance`               | Bulk save attendance                 |
| GET    | `/api/approvals`                | All leave/OD requests                |
| GET    | `/api/approvals?status=pending` | Only pending requests                |
| POST   | `/api/approvals/{id}`           | Approve/reject `{ "status": "approved" }` |
| GET    | `/api/announcements`            | List announcements                   |
| POST   | `/api/announcements`            | Post new announcement                |
| DELETE | `/api/announcements/{id}`       | Delete announcement                  |
| GET    | `/api/reports`                  | Subject report + low attendance list |
| GET    | `/api/timetable`                | Weekly timetable for faculty         |

---

## Default Login (Seed Data)

| Faculty         | Email                      | Password     |
|-----------------|----------------------------|--------------|
| Dr. Ramesh Kumar| ramesh.k@campussync.edu    | faculty@123  |
| Dr. Priya Nair  | priya.n@campussync.edu     | faculty@123  |

> Passwords are stored as BCrypt hashes. Authentication servlet is the next step to add.

---

## Extending the Project

### Add Login / Session
Create a `LoginServlet` at `/api/login` that:
1. Accepts `{ email, password }` POST
2. Queries `faculty` table, verifies BCrypt hash
3. Creates `HttpSession`, stores `facultyId` and `deptId`
4. Replace hard-coded `int facultyId = 1` in each servlet with `session.getAttribute("facultyId")`

### Add Student Portal
- Create `student` login with their own session
- Expose student-specific endpoints (their own attendance, leave application)

### File Uploads (Supporting Docs)
- Add `MultipartConfig` annotation to `ApprovalsServlet`
- Store files in `/webapps/campussync/uploads/`
- Save filename to `leave_requests.supporting_doc`

---

## Sample API Response

**GET /api/students/1**
```json
{
  "student": {
    "studentId": 1,
    "regNumber": "9123128001",
    "name": "Arun Kumar",
    "section": "A",
    "cgpa": 8.7,
    "attendancePct": 91.0,
    "totalClasses": 90,
    "presentCount": 82
  },
  "subjectWise": [
    { "subjectCode": "CS301", "subjectName": "Data Structures",
      "totalClasses": 30, "presentCount": 27, "attendancePct": 90.0 }
  ]
}
```

**POST /api/attendance**
```json
{
  "date": "2026-03-21",
  "subjectId": 1,
  "periodNo": 1,
  "facultyId": 1,
  "records": [
    { "studentId": 1, "status": "P" },
    { "studentId": 2, "status": "A" }
  ]
}
```
