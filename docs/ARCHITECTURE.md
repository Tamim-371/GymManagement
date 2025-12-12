# Gym Management System - Architecture Document

## 1. Project Structure

```
GymManagementSystem/
├── src/
│   └── gym/
│       ├── model/           # POJO/Entity classes
│       │   ├── Member.java
│       │   ├── MembershipPlan.java
│       │   ├── Trainer.java
│       │   ├── Payment.java
│       │   ├── CheckIn.java
│       │   └── User.java
│       │
│       ├── dao/             # Data Access Objects (JDBC/SQLite)
│       │   ├── MemberDAO.java
│       │   ├── MembershipPlanDAO.java
│       │   ├── TrainerDAO.java
│       │   ├── PaymentDAO.java
│       │   ├── CheckInDAO.java
│       │   └── UserDAO.java
│       │
│       ├── service/         # Business Logic + Collections
│       │   ├── MemberService.java
│       │   ├── MembershipPlanService.java
│       │   ├── TrainerService.java
│       │   ├── PaymentService.java
│       │   ├── CheckInService.java
│       │   ├── AuthService.java
│       │   └── ReportService.java
│       │
│       ├── ui/              # Swing GUI Components
│       │   ├── LoginFrame.java
│       │   ├── MainDashboard.java
│       │   └── panels/
│       │       ├── MembersPanel.java
│       │       ├── MembershipPlansPanel.java
│       │       ├── TrainersPanel.java
│       │       ├── PaymentsPanel.java
│       │       ├── CheckInPanel.java
│       │       ├── ReportsPanel.java
│       │       └── SettingsPanel.java
│       │
│       ├── util/            # Utility Classes
│       │   ├── DatabaseConnection.java
│       │   ├── InputValidator.java
│       │   ├── FileExporter.java
│       │   ├── LoggerUtil.java
│       │   └── ConfigManager.java
│       │
│       ├── threads/         # Multithreading Classes
│       │   ├── AutoRefreshThread.java
│       │   ├── MembershipExpiryChecker.java
│       │   └── BackgroundDataLoader.java
│       │
│       └── Main.java        # Application Entry Point
│
├── lib/                     # External Libraries
│   └── sqlite-jdbc-x.x.x.jar
│
├── database/                # SQLite Database Files
│   └── gym_database.db
│
├── exports/                 # Exported Files (CSV, TXT)
│
├── logs/                    # Application Logs
│
├── config/                  # Configuration Files
│   └── app.properties
│
└── docs/                    # Documentation
    ├── ARCHITECTURE.md
    ├── REPORT.pdf
    └── SETUP.md
```

## 2. Database Schema

### Tables

#### users
| Column     | Type         | Constraints              |
|------------|--------------|--------------------------|
| id         | INTEGER      | PRIMARY KEY AUTOINCREMENT|
| username   | VARCHAR(50)  | UNIQUE NOT NULL          |
| password   | VARCHAR(255) | NOT NULL                 |
| full_name  | VARCHAR(100) | NOT NULL                 |
| role       | VARCHAR(20)  | DEFAULT 'staff'          |
| created_at | DATETIME     | DEFAULT CURRENT_TIMESTAMP|

#### members
| Column           | Type         | Constraints              |
|------------------|--------------|--------------------------|
| id               | INTEGER      | PRIMARY KEY AUTOINCREMENT|
| first_name       | VARCHAR(50)  | NOT NULL                 |
| last_name        | VARCHAR(50)  | NOT NULL                 |
| email            | VARCHAR(100) | UNIQUE                   |
| phone            | VARCHAR(20)  |                          |
| address          | TEXT         |                          |
| date_of_birth    | DATE         |                          |
| gender           | VARCHAR(10)  |                          |
| membership_plan_id| INTEGER     | FOREIGN KEY              |
| join_date        | DATE         | DEFAULT CURRENT_DATE     |
| expiry_date      | DATE         |                          |
| status           | VARCHAR(20)  | DEFAULT 'active'         |
| created_at       | DATETIME     | DEFAULT CURRENT_TIMESTAMP|

#### membership_plans
| Column       | Type          | Constraints              |
|--------------|---------------|--------------------------|
| id           | INTEGER       | PRIMARY KEY AUTOINCREMENT|
| name         | VARCHAR(100)  | NOT NULL                 |
| description  | TEXT          |                          |
| duration_months| INTEGER     | NOT NULL                 |
| price        | DECIMAL(10,2) | NOT NULL                 |
| features     | TEXT          |                          |
| status       | VARCHAR(20)   | DEFAULT 'active'         |
| created_at   | DATETIME      | DEFAULT CURRENT_TIMESTAMP|

#### trainers
| Column        | Type          | Constraints              |
|---------------|---------------|--------------------------|
| id            | INTEGER       | PRIMARY KEY AUTOINCREMENT|
| first_name    | VARCHAR(50)   | NOT NULL                 |
| last_name     | VARCHAR(50)   | NOT NULL                 |
| email         | VARCHAR(100)  | UNIQUE                   |
| phone         | VARCHAR(20)   |                          |
| specialization| VARCHAR(100)  |                          |
| hire_date     | DATE          |                          |
| salary        | DECIMAL(10,2) |                          |
| status        | VARCHAR(20)   | DEFAULT 'active'         |
| created_at    | DATETIME      | DEFAULT CURRENT_TIMESTAMP|

#### payments
| Column        | Type          | Constraints              |
|---------------|---------------|--------------------------|
| id            | INTEGER       | PRIMARY KEY AUTOINCREMENT|
| member_id     | INTEGER       | FOREIGN KEY NOT NULL     |
| amount        | DECIMAL(10,2) | NOT NULL                 |
| payment_date  | DATETIME      | DEFAULT CURRENT_TIMESTAMP|
| payment_method| VARCHAR(50)   |                          |
| description   | TEXT          |                          |
| status        | VARCHAR(20)   | DEFAULT 'completed'      |

#### checkins
| Column      | Type     | Constraints              |
|-------------|----------|--------------------------|
| id          | INTEGER  | PRIMARY KEY AUTOINCREMENT|
| member_id   | INTEGER  | FOREIGN KEY NOT NULL     |
| check_in_time| DATETIME| DEFAULT CURRENT_TIMESTAMP|
| check_out_time| DATETIME|                         |

## 3. Class Relationships (UML Text Format)

```
┌─────────────────┐       ┌─────────────────────┐
│     Member      │───────│   MembershipPlan    │
├─────────────────┤  N:1  ├─────────────────────┤
│ - id            │       │ - id                │
│ - firstName     │       │ - name              │
│ - lastName      │       │ - durationMonths    │
│ - email         │       │ - price             │
│ - membershipPlanId      │ - features          │
└─────────────────┘       └─────────────────────┘
        │
        │ 1:N
        ▼
┌─────────────────┐       ┌─────────────────────┐
│    Payment      │       │      CheckIn        │
├─────────────────┤       ├─────────────────────┤
│ - id            │       │ - id                │
│ - memberId      │       │ - memberId          │
│ - amount        │       │ - checkInTime       │
│ - paymentDate   │       │ - checkOutTime      │
└─────────────────┘       └─────────────────────┘

┌─────────────────┐       ┌─────────────────────┐
│    Trainer      │       │       User          │
├─────────────────┤       ├─────────────────────┤
│ - id            │       │ - id                │
│ - firstName     │       │ - username          │
│ - specialization│       │ - password          │
│ - salary        │       │ - role              │
└─────────────────┘       └─────────────────────┘
```

## 4. MVC Architecture

```
┌──────────────────────────────────────────────────────────────┐
│                         VIEW (UI)                            │
│  ┌─────────┐ ┌──────────┐ ┌──────────┐ ┌──────────────────┐ │
│  │LoginFrame│ │Dashboard │ │ Panels   │ │ JTable/JForm     │ │
│  └─────────┘ └──────────┘ └──────────┘ └──────────────────┘ │
└──────────────────────────────────────────────────────────────┘
                              │ Events
                              ▼
┌──────────────────────────────────────────────────────────────┐
│                    CONTROLLER (Service)                      │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────────────────┐│
│  │MemberService│ │PaymentService│ │Collections (ArrayList)  ││
│  └─────────────┘ └─────────────┘ └─────────────────────────┘│
└──────────────────────────────────────────────────────────────┘
                              │ Data Access
                              ▼
┌──────────────────────────────────────────────────────────────┐
│                       MODEL (DAO)                            │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────────────────┐│
│  │MemberDAO│ │TrainerDAO│ │PaymentDAO│ │SQLite (JDBC)       ││
│  └─────────┘ └─────────┘ └─────────┘ └─────────────────────┘│
└──────────────────────────────────────────────────────────────┘
```

## 5. GUI Screen Flow

```
┌─────────────────┐
│   LOGIN SCREEN  │
│  ┌───────────┐  │
│  │ Username  │  │
│  │ Password  │  │
│  │  [Login]  │  │
│  └───────────┘  │
└────────┬────────┘
         │ Success
         ▼
┌─────────────────────────────────────────────────────────────┐
│                    MAIN DASHBOARD                            │
│  ┌─────────────────────────────────────────────────────────┐│
│  │ [Members] [Plans] [Trainers] [Payments] [Reports] [Settings]│
│  └─────────────────────────────────────────────────────────┘│
│  ┌─────────────────────────────────────────────────────────┐│
│  │                   STATISTICS CARDS                       ││
│  │  Total Members | Active Plans | Monthly Revenue | etc.  ││
│  └─────────────────────────────────────────────────────────┘│
│  ┌─────────────────────────────────────────────────────────┐│
│  │              JTabbedPane CONTENT AREA                    ││
│  │  ┌─────────────────────────────────────────────────────┐││
│  │  │ Selected Panel (Members/Plans/Trainers/etc.)        │││
│  │  │ ┌─────────────────────────────────────────────────┐ │││
│  │  │ │ JTable with Data                                │ │││
│  │  │ └─────────────────────────────────────────────────┘ │││
│  │  │ [Add] [Edit] [Delete] [Refresh] [Export]            │││
│  │  └─────────────────────────────────────────────────────┘││
│  └─────────────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────────────┘
```

## 6. Features Implementation Mapping

| Requirement          | Implementation                                    |
|----------------------|---------------------------------------------------|
| Swing GUI            | JFrame, JPanel, JTable, JTabbedPane, JComboBox   |
| Event Handling       | ActionListener, MouseListener on all buttons     |
| JDBC (SQLite)        | PreparedStatement in all DAO classes             |
| Collections          | ArrayList for caching, HashMap for sessions      |
| Exception Handling   | try/catch/finally in all database operations     |
| File I/O             | Export to CSV, TXT; Config file loading; Logging |
| Multithreading       | Auto-refresh, Membership expiry checker thread   |
