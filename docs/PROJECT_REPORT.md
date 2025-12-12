# Gym Management System
## Java Swing Desktop Application

---

### Project Report

**Course:** [Course Name]
**Instructor:** [Instructor Name]
**Submission Date:** [Date]

---

## Team Members

| Name | Student ID | Role |
|------|------------|------|
| [Student Name 1] | [ID] | Project Lead / Backend Developer |
| [Student Name 2] | [ID] | Database Design / DAO Implementation |
| [Student Name 3] | [ID] | GUI Development / UI Design |
| [Student Name 4] | [ID] | Testing / Documentation |

---

## 1. Abstract

This report presents the design and implementation of a comprehensive **Gym Management System** developed using Java Swing for the graphical user interface and SQLite for data persistence. The system provides a complete solution for managing gym operations including member registration, membership plans, trainer assignments, payment processing, and check-in/check-out tracking.

The application demonstrates the practical implementation of core Java concepts including Object-Oriented Programming (OOP), JDBC database connectivity, Collections Framework, Exception Handling, File I/O operations, and Multithreading. The system follows the Model-View-Controller (MVC) architectural pattern ensuring clean separation of concerns and maintainable code structure.

**Keywords:** Java Swing, SQLite, JDBC, MVC Architecture, Desktop Application, Gym Management

---

## 2. System Overview

### 2.1 Introduction

The Gym Management System is a desktop application designed to streamline and automate daily gym operations. The system replaces manual record-keeping with a digital solution that provides real-time data management, reporting capabilities, and automated membership tracking.

### 2.2 Objectives

- Develop a user-friendly GUI for gym staff to manage operations
- Implement secure user authentication with role-based access
- Create a robust database system for storing member, trainer, and payment information
- Provide automated membership expiry tracking and notifications
- Enable data export functionality for reporting purposes
- Demonstrate proficiency in Java programming concepts

### 2.3 System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                        │
│  ┌─────────┐ ┌──────────┐ ┌─────────┐ ┌─────────────────┐  │
│  │ Login   │ │Dashboard │ │ Panels  │ │ Dialogs/Alerts  │  │
│  │ Frame   │ │  Frame   │ │(7 tabs) │ │                 │  │
│  └─────────┘ └──────────┘ └─────────┘ └─────────────────┘  │
├─────────────────────────────────────────────────────────────┤
│                    BUSINESS LOGIC LAYER                      │
│  ┌───────────────┐ ┌───────────────┐ ┌─────────────────┐   │
│  │ AuthService   │ │ MemberService │ │ PaymentService  │   │
│  │ ReportService │ │ TrainerService│ │ CheckInService  │   │
│  └───────────────┘ └───────────────┘ └─────────────────┘   │
├─────────────────────────────────────────────────────────────┤
│                    DATA ACCESS LAYER                         │
│  ┌───────────────┐ ┌───────────────┐ ┌─────────────────┐   │
│  │   UserDAO     │ │   MemberDAO   │ │   PaymentDAO    │   │
│  │  TrainerDAO   │ │   PlanDAO     │ │   CheckInDAO    │   │
│  └───────────────┘ └───────────────┘ └─────────────────┘   │
├─────────────────────────────────────────────────────────────┤
│                    DATABASE LAYER                            │
│              ┌──────────────────────┐                       │
│              │   SQLite Database    │                       │
│              │   (gym_database.db)  │                       │
│              └──────────────────────┘                       │
└─────────────────────────────────────────────────────────────┘
```

### 2.4 Database Schema

The system uses SQLite with the following tables:

| Table | Description | Key Fields |
|-------|-------------|------------|
| users | System users (admin, staff) | id, username, password, role |
| members | Gym members | id, name, email, plan_id, expiry_date |
| membership_plans | Available plans | id, name, duration, price, features |
| trainers | Gym trainers | id, name, specialization, salary |
| payments | Payment records | id, member_id, amount, date, method |
| checkins | Check-in/out logs | id, member_id, check_in, check_out |

---

## 3. Screenshots

### 3.1 Login Screen
[Screenshot Placeholder - Login screen with username/password fields and login button]

### 3.2 Main Dashboard
[Screenshot Placeholder - Dashboard showing statistics cards and navigation tabs]

### 3.3 Members Management
[Screenshot Placeholder - Members panel with table, search, and CRUD form]

### 3.4 Payments Panel
[Screenshot Placeholder - Payments panel with revenue summary and payment form]

### 3.5 Check-In System
[Screenshot Placeholder - Check-in panel showing currently in gym and today's check-ins]

### 3.6 Reports & Export
[Screenshot Placeholder - Reports panel with export buttons and report viewer]

---

## 4. Tools and Technologies

| Category | Technology | Purpose |
|----------|------------|---------|
| Programming Language | Java 8+ | Core application development |
| IDE | NetBeans IDE | Development environment |
| GUI Framework | Java Swing | User interface components |
| Database | SQLite 3 | Data persistence |
| Database Connectivity | JDBC (sqlite-jdbc) | Database operations |
| Build Tool | Manual / NetBeans | Project compilation |
| Version Control | Git (optional) | Source code management |

### 4.1 External Libraries

- **sqlite-jdbc-3.42.0.0.jar** - SQLite JDBC driver for database connectivity

---

## 5. Implemented Features

### 5.1 Core Features

| Feature | Description | Status |
|---------|-------------|--------|
| User Authentication | Secure login with role-based access | ✓ Implemented |
| Member Management | Full CRUD operations for members | ✓ Implemented |
| Membership Plans | Plan creation and assignment | ✓ Implemented |
| Trainer Management | Trainer records and assignments | ✓ Implemented |
| Payment Processing | Record and track payments | ✓ Implemented |
| Check-In System | Member check-in/check-out tracking | ✓ Implemented |
| Reports & Export | Generate and export reports | ✓ Implemented |
| Settings Panel | Application configuration | ✓ Implemented |

### 5.2 Advanced Features

| Feature | Description |
|---------|-------------|
| Auto-Refresh | Background thread updates data automatically |
| Expiry Notifications | Alerts for expiring memberships |
| Search & Filter | Real-time filtering in all tables |
| Data Validation | Comprehensive input validation |
| Logging System | Application activity logging |
| Configuration Management | Persistent settings storage |

---

## 6. Implementation of Required Concepts

### 6.1 Swing GUI + Event Handling

The application extensively uses Java Swing components for the graphical user interface:

**Components Used:**
- `JFrame` - Main windows (LoginFrame, MainDashboard)
- `JPanel` - Container panels for organizing components
- `JTabbedPane` - Navigation between different management sections
- `JTable` with `DefaultTableModel` - Data display in tabular format
- `JButton`, `JTextField`, `JComboBox` - User input controls
- `JOptionPane` - Dialog messages and confirmations
- `JScrollPane` - Scrollable containers for tables and text areas

**Event Handling Implementation:**
```java
// ActionListener for button clicks
loginButton.addActionListener(e -> performLogin());

// KeyAdapter for keyboard events
passwordField.addKeyListener(new KeyAdapter() {
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            performLogin();
        }
    }
});

// ListSelectionListener for table selection
table.getSelectionModel().addListSelectionListener(e -> {
    if (!e.getValueIsAdjusting()) {
        loadSelectedRecord();
    }
});
```

**Location:** `gym.ui` package (LoginFrame.java, MainDashboard.java, all Panel classes)

---

### 6.2 JDBC - Database CRUD Operations

The application uses JDBC with SQLite for all database operations:

**Connection Management:**
```java
public class DatabaseConnection {
    private static final String DB_URL = "jdbc:sqlite:database/gym_database.db";

    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
        }
        return connection;
    }
}
```

**CRUD Implementation Example (MemberDAO):**
```java
// CREATE
public int insert(Member member) {
    String sql = "INSERT INTO members (first_name, last_name, ...) VALUES (?, ?, ...)";
    PreparedStatement pstmt = conn.prepareStatement(sql);
    pstmt.setString(1, member.getFirstName());
    // ... set other parameters
    pstmt.executeUpdate();
}

// READ
public Member findById(int id) {
    String sql = "SELECT * FROM members WHERE id = ?";
    PreparedStatement pstmt = conn.prepareStatement(sql);
    pstmt.setInt(1, id);
    ResultSet rs = pstmt.executeQuery();
    // Map ResultSet to Member object
}

// UPDATE
public boolean update(Member member) {
    String sql = "UPDATE members SET first_name = ?, ... WHERE id = ?";
    PreparedStatement pstmt = conn.prepareStatement(sql);
    // Set parameters and execute
}

// DELETE
public boolean delete(int id) {
    String sql = "DELETE FROM members WHERE id = ?";
    PreparedStatement pstmt = conn.prepareStatement(sql);
    pstmt.setInt(1, id);
    return pstmt.executeUpdate() > 0;
}
```

**Location:** `gym.dao` package (UserDAO.java, MemberDAO.java, PaymentDAO.java, etc.)

---

### 6.3 Collections Framework

The application utilizes multiple Collection types for data management:

**ArrayList - Data Caching:**
```java
public class MemberService {
    private ArrayList<Member> memberCache = new ArrayList<>();

    public List<Member> getAllMembers() {
        if (memberCache.isEmpty()) {
            memberCache.addAll(memberDAO.findAll());
        }
        return new ArrayList<>(memberCache);
    }
}
```

**HashMap - Fast Lookups and Statistics:**
```java
public class PaymentService {
    private HashMap<String, Double> revenueCache = new HashMap<>();

    public Map<String, Double> getRevenueByMethod() {
        HashMap<String, Double> breakdown = new HashMap<>();
        for (Payment p : payments) {
            breakdown.merge(p.getMethod(), p.getAmount(), Double::sum);
        }
        return breakdown;
    }
}
```

**LinkedList - Queue Implementation:**
```java
public class MemberService {
    private LinkedList<String> recentSearches = new LinkedList<>();

    private void addToRecentSearches(String keyword) {
        recentSearches.remove(keyword); // Remove if exists
        recentSearches.addFirst(keyword); // Add to front
        while (recentSearches.size() > MAX_RECENT) {
            recentSearches.removeLast(); // Remove oldest
        }
    }
}
```

**Location:** `gym.service` package (MemberService.java, PaymentService.java, AuthService.java)

---

### 6.4 Exception Handling

Comprehensive exception handling is implemented throughout the application:

**Try-Catch-Finally Pattern:**
```java
public Member findById(int id) {
    Connection conn = null;
    PreparedStatement pstmt = null;
    ResultSet rs = null;

    try {
        conn = dbConnection.getConnection();
        pstmt = conn.prepareStatement(SELECT_BY_ID);
        pstmt.setInt(1, id);
        rs = pstmt.executeQuery();

        if (rs.next()) {
            return mapResultSetToMember(rs);
        }
    } catch (SQLException e) {
        LoggerUtil.error("Database error: " + e.getMessage());
        throw new RuntimeException("Failed to retrieve member", e);
    } finally {
        closeResources(rs, pstmt);
    }
    return null;
}
```

**Custom Error Messages:**
```java
try {
    int id = memberService.createMember(member);
    JOptionPane.showMessageDialog(this, "Member added successfully!");
} catch (Exception e) {
    JOptionPane.showMessageDialog(this,
        "Error adding member: " + e.getMessage(),
        "Error", JOptionPane.ERROR_MESSAGE);
}
```

**Location:** All DAO classes, Service classes, and UI event handlers

---

### 6.5 File I/O Streams

The application implements File I/O for multiple purposes:

**CSV Export (FileWriter):**
```java
public String exportMembersToCSV() {
    String filename = "exports/members_" + timestamp + ".csv";
    try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
        writer.println("ID,Name,Email,Phone,Plan,Status,Expiry Date");
        for (Member m : members) {
            writer.printf("%d,%s,%s,%s,%s,%s,%s%n",
                m.getId(), m.getFullName(), m.getEmail(),
                m.getPhone(), m.getPlanName(), m.getStatus(),
                m.getExpiryDate());
        }
        return filename;
    } catch (IOException e) {
        LoggerUtil.error("Export failed: " + e.getMessage());
        return null;
    }
}
```

**Logging System (FileWriter with append):**
```java
public static void info(String message) {
    String logEntry = formatLogEntry("INFO", message);
    try (PrintWriter writer = new PrintWriter(
            new FileWriter(logFile, true))) {
        writer.println(logEntry);
    } catch (IOException e) {
        System.err.println("Log write failed");
    }
}
```

**Configuration Loading (Properties + FileInputStream):**
```java
public void loadConfiguration() {
    try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
        properties.load(fis);
    } catch (IOException e) {
        loadDefaults();
    }
}
```

**Location:** `gym.util` package (FileExporter.java, LoggerUtil.java, ConfigManager.java)

---

### 6.6 Multithreading

The application implements three threading mechanisms:

**1. Auto-Refresh Thread:**
```java
public class AutoRefreshThread extends Thread {
    private volatile boolean running = true;
    private volatile boolean paused = false;

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(refreshInterval);
                if (!paused) {
                    SwingUtilities.invokeLater(() -> {
                        notifyListeners();
                    });
                }
            } catch (InterruptedException e) {
                if (!running) break;
            }
        }
    }
}
```

**2. Membership Expiry Checker:**
```java
public class MembershipExpiryChecker extends Thread {
    @Override
    public void run() {
        while (running) {
            List<Member> expiring = checkExpiringMemberships();
            if (!expiring.isEmpty()) {
                SwingUtilities.invokeLater(() -> {
                    notifyExpiryListeners(expiring);
                });
            }
            Thread.sleep(checkInterval);
        }
    }
}
```

**3. Background Data Loader (SwingWorker):**
```java
public class BackgroundDataLoader extends SwingWorker<Void, Integer> {
    @Override
    protected Void doInBackground() {
        publish(25); // Update progress
        loadMembers();
        publish(50);
        loadPayments();
        publish(75);
        loadTrainers();
        publish(100);
        return null;
    }

    @Override
    protected void process(List<Integer> chunks) {
        progressBar.setValue(chunks.get(chunks.size() - 1));
    }
}
```

**Thread Safety with SwingUtilities:**
```java
// Updating GUI from background thread
SwingUtilities.invokeLater(() -> {
    statusLabel.setText("Data refreshed");
    table.repaint();
});
```

**Location:** `gym.threads` package (AutoRefreshThread.java, MembershipExpiryChecker.java, BackgroundDataLoader.java)

---

## 7. Challenges and Solutions

### Challenge 1: Thread Safety with Swing
**Problem:** Updating GUI components from background threads caused inconsistent behavior.
**Solution:** Used `SwingUtilities.invokeLater()` to ensure all GUI updates occur on the Event Dispatch Thread (EDT).

### Challenge 2: Database Connection Management
**Problem:** Multiple concurrent database operations caused connection conflicts.
**Solution:** Implemented singleton pattern for DatabaseConnection with proper connection state checking.

### Challenge 3: Real-time Data Synchronization
**Problem:** Data displayed in tables became stale after operations.
**Solution:** Implemented listener pattern for auto-refresh and manual refresh buttons on all panels.

### Challenge 4: Memory Management with Large Data
**Problem:** Loading all data at once caused performance issues.
**Solution:** Implemented caching in service layer with ArrayList and lazy loading for improved performance.

### Challenge 5: Input Validation
**Problem:** Invalid user input caused database errors and application crashes.
**Solution:** Created comprehensive InputValidator utility class with regex patterns for email, phone, and other fields.

---

## 8. Conclusion

The Gym Management System successfully demonstrates the practical application of core Java programming concepts in building a real-world desktop application. The system provides a comprehensive solution for gym management with an intuitive user interface, robust data management, and automated features.

### Key Achievements:
- Fully functional CRUD operations for all entities
- Clean MVC architecture promoting maintainability
- Comprehensive use of Collections Framework
- Robust exception handling throughout
- File I/O for exports, logging, and configuration
- Background threads for auto-refresh and expiry checking

### Future Enhancements:
- Email notifications for membership expiry
- Barcode/QR code scanning for check-in
- Mobile companion application
- Cloud database synchronization
- Advanced reporting with charts and graphs

---

## 9. References

1. Oracle Java Documentation - https://docs.oracle.com/javase/tutorial/
2. SQLite JDBC Driver - https://github.com/xerial/sqlite-jdbc
3. Java Swing Tutorial - https://docs.oracle.com/javase/tutorial/uiswing/
4. Design Patterns: Elements of Reusable Object-Oriented Software (Gang of Four)

---

## Appendix A: Project Structure

```
GymManagementSystem/
├── src/
│   └── gym/
│       ├── Main.java
│       ├── model/
│       │   ├── User.java
│       │   ├── Member.java
│       │   ├── MembershipPlan.java
│       │   ├── Trainer.java
│       │   ├── Payment.java
│       │   └── CheckIn.java
│       ├── dao/
│       │   ├── UserDAO.java
│       │   ├── MemberDAO.java
│       │   ├── MembershipPlanDAO.java
│       │   ├── TrainerDAO.java
│       │   ├── PaymentDAO.java
│       │   └── CheckInDAO.java
│       ├── service/
│       │   ├── AuthService.java
│       │   ├── MemberService.java
│       │   ├── MembershipPlanService.java
│       │   ├── TrainerService.java
│       │   ├── PaymentService.java
│       │   ├── CheckInService.java
│       │   └── ReportService.java
│       ├── util/
│       │   ├── DatabaseConnection.java
│       │   ├── LoggerUtil.java
│       │   ├── ConfigManager.java
│       │   ├── InputValidator.java
│       │   └── FileExporter.java
│       ├── threads/
│       │   ├── AutoRefreshThread.java
│       │   ├── MembershipExpiryChecker.java
│       │   └── BackgroundDataLoader.java
│       └── ui/
│           ├── LoginFrame.java
│           ├── MainDashboard.java
│           └── panels/
│               ├── MembersPanel.java
│               ├── MembershipPlansPanel.java
│               ├── TrainersPanel.java
│               ├── PaymentsPanel.java
│               ├── CheckInPanel.java
│               ├── ReportsPanel.java
│               └── SettingsPanel.java
├── database/
│   └── schema.sql
├── config/
│   └── app.properties
├── lib/
│   └── sqlite-jdbc-3.42.0.0.jar
├── exports/
├── logs/
└── docs/
    ├── ARCHITECTURE.md
    └── PROJECT_REPORT.md
```

---

## Appendix B: Default Login Credentials

| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | Administrator |
| manager | manager123 | Manager |
| staff1 | staff123 | Staff |
| staff2 | staff123 | Staff |

---

*End of Report*
