# NetBeans Setup & Running Instructions
## Gym Management System

This guide provides step-by-step instructions for setting up and running the Gym Management System in NetBeans IDE.

---

## Prerequisites

Before you begin, ensure you have the following installed:

1. **Java Development Kit (JDK) 8 or higher**
   - Download from: https://www.oracle.com/java/technologies/downloads/
   - Verify installation: Open command prompt and run `java -version`

2. **NetBeans IDE 8.2 or higher** (Apache NetBeans 12+ recommended)
   - Download from: https://netbeans.apache.org/download/

3. **SQLite JDBC Driver**
   - Download from: https://github.com/xerial/sqlite-jdbc/releases
   - Get `sqlite-jdbc-3.42.0.0.jar` (or latest version)

---

## Step 1: Create New Project in NetBeans

### Option A: Create New Java Application

1. Open NetBeans IDE
2. Go to **File → New Project**
3. Select **Java with Ant** → **Java Application**
4. Click **Next**
5. Configure the project:
   - **Project Name:** `GymManagementSystem`
   - **Project Location:** Choose your preferred location
   - **Create Main Class:** Uncheck this option (we'll add our own)
6. Click **Finish**

### Option B: Import Existing Project

If you have the complete project folder:

1. Go to **File → Open Project**
2. Navigate to the `GymManagementSystem` folder
3. Select the project and click **Open Project**

---

## Step 2: Set Up Project Structure

Create the following folder structure in your project:

```
GymManagementSystem/
├── src/
│   └── gym/
│       ├── model/
│       ├── dao/
│       ├── service/
│       ├── util/
│       ├── threads/
│       └── ui/
│           └── panels/
├── database/
├── config/
├── lib/
├── exports/
├── logs/
└── docs/
```

### Creating Packages in NetBeans:

1. Right-click on **Source Packages** (src)
2. Select **New → Java Package**
3. Create the following packages:
   - `gym`
   - `gym.model`
   - `gym.dao`
   - `gym.service`
   - `gym.util`
   - `gym.threads`
   - `gym.ui`
   - `gym.ui.panels`

### Creating Non-Source Folders:

1. In the **Files** tab (not Projects tab), right-click on project root
2. Select **New → Folder**
3. Create folders: `database`, `config`, `lib`, `exports`, `logs`, `docs`

---

## Step 3: Add SQLite JDBC Driver

### Method 1: Add to Project Libraries

1. Download `sqlite-jdbc-3.42.0.0.jar` from:
   https://github.com/xerial/sqlite-jdbc/releases

2. Copy the JAR file to the `lib/` folder in your project

3. In NetBeans:
   - Right-click on **Libraries** under your project
   - Select **Add JAR/Folder**
   - Navigate to `lib/sqlite-jdbc-3.42.0.0.jar`
   - Click **Open**

### Method 2: Using Maven (if using Maven project)

Add to `pom.xml`:
```xml
<dependency>
    <groupId>org.xerial</groupId>
    <artifactId>sqlite-jdbc</artifactId>
    <version>3.42.0.0</version>
</dependency>
```

---

## Step 4: Add Source Files

### Copy All Java Files:

1. Copy all `.java` files to their respective packages:

| File(s) | Package Location |
|---------|------------------|
| `Main.java` | `src/gym/` |
| `User.java`, `Member.java`, `MembershipPlan.java`, `Trainer.java`, `Payment.java`, `CheckIn.java` | `src/gym/model/` |
| `UserDAO.java`, `MemberDAO.java`, `MembershipPlanDAO.java`, `TrainerDAO.java`, `PaymentDAO.java`, `CheckInDAO.java` | `src/gym/dao/` |
| `AuthService.java`, `MemberService.java`, `MembershipPlanService.java`, `TrainerService.java`, `PaymentService.java`, `CheckInService.java`, `ReportService.java` | `src/gym/service/` |
| `DatabaseConnection.java`, `LoggerUtil.java`, `ConfigManager.java`, `InputValidator.java`, `FileExporter.java` | `src/gym/util/` |
| `AutoRefreshThread.java`, `MembershipExpiryChecker.java`, `BackgroundDataLoader.java` | `src/gym/threads/` |
| `LoginFrame.java`, `MainDashboard.java` | `src/gym/ui/` |
| `MembersPanel.java`, `MembershipPlansPanel.java`, `TrainersPanel.java`, `PaymentsPanel.java`, `CheckInPanel.java`, `ReportsPanel.java`, `SettingsPanel.java` | `src/gym/ui/panels/` |

### Adding Files via NetBeans:

1. Right-click on the target package
2. Select **New → Java Class** (for new files) or
3. Copy files directly from File Explorer to the package folder

---

## Step 5: Add Configuration and Database Files

### Configuration File:

1. Copy `app.properties` to the `config/` folder
2. Or create it manually with this content:

```properties
# Application Settings
app.name=Gym Management System
app.version=1.0.0

# Refresh Settings
refresh.interval=30000
expiry.check.interval=60000

# Database Settings
database.path=database/gym_database.db

# Export Settings
export.directory=exports

# Logging Settings
logging.enabled=true
logging.level=INFO
```

### Database Schema:

1. Copy `schema.sql` to the `database/` folder
2. The application will automatically initialize the database on first run
3. Alternatively, you can manually create the database using SQLite tools

---

## Step 6: Set Main Class

1. Right-click on your project
2. Select **Properties**
3. Go to **Run** category
4. Set **Main Class** to: `gym.Main`
5. Click **OK**

---

## Step 7: Build and Run

### Build the Project:

1. Right-click on project → **Clean and Build**
   - Or press `Shift + F11`
2. Check the **Output** window for any errors
3. Fix any compilation errors if they occur

### Run the Application:

1. Press `F6` or click the **Run** button
   - Or right-click project → **Run**
2. The splash screen should appear
3. Login screen will display

### Default Login Credentials:

| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | Administrator |
| manager | manager123 | Manager |
| staff1 | staff123 | Staff |

---

## Step 8: Testing the Application

### Test Each Feature:

1. **Login System**
   - Login with admin/admin123
   - Verify role-based access

2. **Dashboard**
   - Check statistics display correctly
   - Verify auto-refresh is working (status bar shows refresh time)

3. **Members Management**
   - Add a new member
   - Edit an existing member
   - Delete a member
   - Search for members

4. **Membership Plans**
   - View existing plans
   - Add/Edit/Delete plans

5. **Trainers**
   - Manage trainer records

6. **Payments**
   - Record a new payment
   - View revenue summaries

7. **Check-In System**
   - Check in a member
   - Check out a member
   - View current gym occupancy

8. **Reports**
   - Generate member statistics
   - Export data to CSV
   - Export reports to TXT

9. **Settings**
   - Test database connection
   - Modify refresh intervals

---

## Troubleshooting

### Issue: "Class not found: org.sqlite.JDBC"

**Solution:** The SQLite JDBC driver is not properly added.
1. Verify `sqlite-jdbc-3.42.0.0.jar` is in the `lib/` folder
2. Verify it's added to project Libraries
3. Clean and rebuild the project

### Issue: "Cannot find main class gym.Main"

**Solution:**
1. Verify Main.java is in the `gym` package
2. Check project properties → Run → Main Class is set to `gym.Main`
3. Clean and rebuild

### Issue: Database file not created

**Solution:**
1. Verify the `database/` folder exists
2. Check write permissions on the project folder
3. Check the Output window for specific errors

### Issue: Tables don't exist / Data not loading

**Solution:**
1. Go to Settings panel in the application
2. Click "Initialize Database" button
3. Verify `schema.sql` file exists in `database/` folder

### Issue: GUI looks different / distorted

**Solution:**
1. This may happen due to different Look and Feel settings
2. The application uses System Look and Feel by default
3. Resize the window or restart the application

### Issue: Application hangs on startup

**Solution:**
1. Check if another instance is already running
2. Delete the database file and restart (data will be reinitialized)
3. Check the `logs/` folder for error messages

---

## Project Verification Checklist

Before submission, verify:

- [ ] All packages are properly structured
- [ ] All Java files compile without errors
- [ ] SQLite JDBC driver is in classpath
- [ ] Database initializes correctly
- [ ] Login works with default credentials
- [ ] All CRUD operations work (Members, Plans, Trainers, Payments)
- [ ] Check-in/Check-out functions work
- [ ] Export to CSV/TXT produces files in `exports/` folder
- [ ] Logs are created in `logs/` folder
- [ ] Auto-refresh thread is working
- [ ] Expiry notification appears for expiring memberships

---

## Creating Executable JAR

To create a distributable JAR file:

1. Right-click project → **Clean and Build**
2. Find the JAR file in `dist/GymManagementSystem.jar`
3. To run:
   ```bash
   java -jar GymManagementSystem.jar
   ```

**Note:** When distributing, include:
- The JAR file
- The `lib/` folder with sqlite-jdbc JAR
- The `database/` folder with schema.sql
- The `config/` folder with app.properties

---

## Quick Reference: File Locations

| Item | Location |
|------|----------|
| Main entry point | `src/gym/Main.java` |
| Login screen | `src/gym/ui/LoginFrame.java` |
| Dashboard | `src/gym/ui/MainDashboard.java` |
| Database schema | `database/schema.sql` |
| Database file | `database/gym_database.db` (auto-created) |
| Configuration | `config/app.properties` |
| Log files | `logs/gym_log_YYYY-MM-DD.log` |
| Export files | `exports/` |
| JDBC Driver | `lib/sqlite-jdbc-3.42.0.0.jar` |

---

## Support

If you encounter issues not covered in this guide:

1. Check the `logs/` folder for detailed error messages
2. Review the code comments for implementation details
3. Consult the PROJECT_REPORT.md for architecture information
4. Verify all dependencies are correctly configured

---

*Good luck with your project!*
