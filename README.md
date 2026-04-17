# 🎯 Hobby Progress Tracking System
### A full-stack Java Spring Boot MVC Web Application

---

## 🛠️ Technology Stack
| Layer | Technology |
|---|---|
| Backend | Java 17 + Spring Boot 3.2 (MVC) |
| ORM | Spring Data JPA + Hibernate |
| Database | MySQL 8 |
| Templates | Thymeleaf |
| UI | Bootstrap 5 + Font Awesome 6 |
| Charts | Chart.js 4 |
| Build | Maven (wrapper included) |

---

## ⚙️ Prerequisites

1. **Java 17+** — must be installed and `JAVA_HOME` set
2. **MySQL 8** — must be running locally
3. **Maven** — Maven Wrapper (`mvnw.cmd`) is included, no install needed

---

## 🗄️ Step 1 — Set Up the Database

Open MySQL Workbench or the MySQL CLI and run:

```sql
CREATE DATABASE hobby_tracker
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

Then optionally run the full setup script for schema + sample data:
```
src/main/resources/schema.sql
```

---

## ⚙️ Step 2 — Configure Database Credentials

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hobby_tracker?useSSL=false&serverTimezone=UTC
spring.datasource.username=root        # ← change to your MySQL username
spring.datasource.password=root        # ← change to your MySQL password
```

---

## 🚀 Step 3 — Run the Application

### Option A — Using Maven Wrapper (Windows)
```powershell
# Set JAVA_HOME first if not in your system PATH
$env:JAVA_HOME = "C:\path\to\your\jdk"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

# Run
.\mvnw.cmd spring-boot:run
```

### Option B — Build JAR and Run
```powershell
.\mvnw.cmd clean package -DskipTests
java -jar target\hobby-tracker-1.0.0.jar
```

### Option C — Open in IntelliJ IDEA / Eclipse
- Import as a Maven project
- Run `HobbyTrackerApplication.java`

---

## 🌐 Access the Application

Open your browser and go to:
```
http://localhost:8080
```

---

## 📁 Project Structure

```
tracker/
├── pom.xml
├── mvnw.cmd                           ← Maven wrapper (Windows)
├── .mvn/wrapper/
│   └── maven-wrapper.properties
└── src/main/
    ├── java/com/hobbytracker/
    │   ├── HobbyTrackerApplication.java   ← Main entry point
    │   ├── config/
    │   │   └── DataInitializer.java       ← Seeds default user on startup
    │   ├── model/
    │   │   ├── User.java
    │   │   ├── Hobby.java
    │   │   ├── Progress.java
    │   │   └── Goal.java
    │   ├── repository/
    │   │   ├── UserRepository.java
    │   │   ├── HobbyRepository.java
    │   │   ├── ProgressRepository.java
    │   │   └── GoalRepository.java
    │   ├── service/
    │   │   ├── UserService.java
    │   │   ├── HobbyService.java
    │   │   ├── ProgressService.java
    │   │   ├── GoalService.java
    │   │   └── AnalyticsService.java
    │   └── controller/
    │       ├── HomeController.java
    │       ├── HobbyController.java
    │       ├── ProgressController.java
    │       ├── GoalController.java
    │       ├── AnalyticsController.java
    │       └── ProfileController.java
    └── resources/
        ├── application.properties
        ├── schema.sql                 ← Full DB setup + seed data
        └── templates/
            ├── layout.html            ← Shared sidebar + topbar fragment
            ├── home.html
            ├── dashboard.html
            ├── analytics.html
            ├── profile.html
            ├── error.html
            ├── hobbies/
            │   ├── list.html
            │   └── form.html
            ├── progress/
            │   ├── list.html
            │   └── form.html
            └── goals/
                ├── list.html
                └── form.html
```

---

## 🧠 OOP Architecture

```
Controller → Service → Repository → JPA Entity → MySQL
```

| Layer | Classes |
|---|---|
| **Models** | `User`, `Hobby`, `Progress`, `Goal` — encapsulated JPA entities |
| **Repositories** | Spring Data JPA interfaces with custom JPQL queries |
| **Services** | `HobbyService`, `ProgressService`, `GoalService`, `AnalyticsService`, `UserService` |
| **Controllers** | MVC controllers with `@GetMapping`/`@PostMapping`, flash messages, pagination |

---

## 📊 Application Pages

| URL | Page |
|---|---|
| `/` | 🏠 Home — Hero section + feature cards |
| `/dashboard` | 📊 Dashboard — 5 stat cards + recent hobbies |
| `/hobbies` | ⭐ Hobbies — CRUD table with search + category filter |
| `/progress` | 📈 Progress — Log sessions with hours, rating, notes |
| `/goals` | 🏆 Goals — Set goals, toggle complete/pending |
| `/analytics` | 📉 Analytics — 4 Chart.js charts + day-range selector |
| `/profile` | 👤 Profile — View and edit name/email/bio |

---

## 🎨 Features

- ✅ Full CRUD for Hobbies, Progress logs, Goals
- ✅ Search + category filter for hobbies
- ✅ Pagination on all list views
- ✅ Total hours calculation per hobby
- ✅ Weekly hours dashboard stat
- ✅ Goal completion percentage bar
- ✅ 4 Chart.js charts (line, bar, doughnut) with date-range toggle
- ✅ Dark sidebar + responsive Bootstrap 5 layout
- ✅ Flash success/error messages
- ✅ Form validation (server-side)
- ✅ Single default user (id = 1), no auth required

---

## 🔧 Troubleshooting

| Problem | Fix |
|---|---|
| `Communications link failure` | Make sure MySQL is running on port 3306 |
| `Access denied for user 'root'` | Update username/password in `application.properties` |
| `Unknown database 'hobby_tracker'` | Run `CREATE DATABASE hobby_tracker;` in MySQL |
| `java` not found | Set `JAVA_HOME` and add to `PATH` |
| Port 8080 already in use | Change `server.port=8081` in `application.properties` |
