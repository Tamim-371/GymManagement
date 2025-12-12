-- ============================================================================
-- GYM MANAGEMENT SYSTEM - DATABASE SCHEMA
-- SQLite Database
-- ============================================================================

-- Drop existing tables if they exist (for clean setup)
DROP TABLE IF EXISTS checkins;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS members;
DROP TABLE IF EXISTS membership_plans;
DROP TABLE IF EXISTS trainers;
DROP TABLE IF EXISTS users;

-- ============================================================================
-- TABLE: users (System Users/Staff)
-- ============================================================================
CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) DEFAULT 'staff' CHECK(role IN ('admin', 'staff', 'manager')),
    email VARCHAR(100),
    phone VARCHAR(20),
    is_active INTEGER DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- TABLE: membership_plans (Gym Membership Plans)
-- ============================================================================
CREATE TABLE membership_plans (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    duration_months INTEGER NOT NULL CHECK(duration_months > 0),
    price DECIMAL(10,2) NOT NULL CHECK(price >= 0),
    features TEXT,
    max_freeze_days INTEGER DEFAULT 0,
    guest_passes INTEGER DEFAULT 0,
    status VARCHAR(20) DEFAULT 'active' CHECK(status IN ('active', 'inactive')),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- TABLE: trainers (Gym Trainers/Instructors)
-- ============================================================================
CREATE TABLE trainers (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(20),
    address TEXT,
    date_of_birth DATE,
    gender VARCHAR(10) CHECK(gender IN ('Male', 'Female', 'Other')),
    specialization VARCHAR(100),
    certification TEXT,
    hire_date DATE,
    salary DECIMAL(10,2) DEFAULT 0,
    status VARCHAR(20) DEFAULT 'active' CHECK(status IN ('active', 'inactive', 'on_leave')),
    notes TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- TABLE: members (Gym Members)
-- ============================================================================
CREATE TABLE members (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(20),
    address TEXT,
    date_of_birth DATE,
    gender VARCHAR(10) CHECK(gender IN ('Male', 'Female', 'Other')),
    emergency_contact VARCHAR(100),
    emergency_phone VARCHAR(20),
    membership_plan_id INTEGER,
    trainer_id INTEGER,
    join_date DATE DEFAULT CURRENT_DATE,
    expiry_date DATE,
    status VARCHAR(20) DEFAULT 'active' CHECK(status IN ('active', 'inactive', 'expired', 'frozen')),
    photo_path VARCHAR(255),
    notes TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (membership_plan_id) REFERENCES membership_plans(id) ON DELETE SET NULL,
    FOREIGN KEY (trainer_id) REFERENCES trainers(id) ON DELETE SET NULL
);

-- ============================================================================
-- TABLE: payments (Payment Records)
-- ============================================================================
CREATE TABLE payments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    member_id INTEGER NOT NULL,
    amount DECIMAL(10,2) NOT NULL CHECK(amount >= 0),
    payment_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    payment_method VARCHAR(50) DEFAULT 'cash' CHECK(payment_method IN ('cash', 'credit_card', 'debit_card', 'bank_transfer', 'online')),
    transaction_id VARCHAR(100),
    description TEXT,
    receipt_number VARCHAR(50),
    status VARCHAR(20) DEFAULT 'completed' CHECK(status IN ('completed', 'pending', 'failed', 'refunded')),
    processed_by INTEGER,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE,
    FOREIGN KEY (processed_by) REFERENCES users(id) ON DELETE SET NULL
);

-- ============================================================================
-- TABLE: checkins (Member Check-in/Check-out Log)
-- ============================================================================
CREATE TABLE checkins (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    member_id INTEGER NOT NULL,
    check_in_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    check_out_time DATETIME,
    duration_minutes INTEGER,
    notes TEXT,
    FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE
);

-- ============================================================================
-- INDEXES for better query performance
-- ============================================================================
CREATE INDEX idx_members_email ON members(email);
CREATE INDEX idx_members_status ON members(status);
CREATE INDEX idx_members_expiry ON members(expiry_date);
CREATE INDEX idx_payments_member ON payments(member_id);
CREATE INDEX idx_payments_date ON payments(payment_date);
CREATE INDEX idx_checkins_member ON checkins(member_id);
CREATE INDEX idx_checkins_date ON checkins(check_in_time);
CREATE INDEX idx_trainers_status ON trainers(status);

-- ============================================================================
-- SAMPLE DATA - Users
-- ============================================================================
INSERT INTO users (username, password, full_name, role, email, phone) VALUES
('admin', 'admin123', 'System Administrator', 'admin', 'admin@gym.com', '555-0100'),
('manager', 'manager123', 'John Manager', 'manager', 'manager@gym.com', '555-0101'),
('staff1', 'staff123', 'Jane Staff', 'staff', 'staff1@gym.com', '555-0102'),
('staff2', 'staff123', 'Bob Wilson', 'staff', 'staff2@gym.com', '555-0103');

-- ============================================================================
-- SAMPLE DATA - Membership Plans
-- ============================================================================
INSERT INTO membership_plans (name, description, duration_months, price, features, max_freeze_days, guest_passes, status) VALUES
('Basic Monthly', 'Basic gym access with standard equipment', 1, 29.99, 'Gym Access, Locker Room, Free Parking', 0, 0, 'active'),
('Standard Monthly', 'Full gym access with group classes', 1, 49.99, 'Gym Access, Group Classes, Locker Room, Free Parking, Sauna', 7, 2, 'active'),
('Premium Monthly', 'Premium access with personal training session', 1, 79.99, 'All Standard Features, 2 PT Sessions, Pool Access, Towel Service', 14, 4, 'active'),
('Basic Quarterly', 'Basic gym access - 3 months', 3, 79.99, 'Gym Access, Locker Room, Free Parking', 7, 1, 'active'),
('Standard Quarterly', 'Full gym access - 3 months', 3, 129.99, 'Gym Access, Group Classes, Locker Room, Free Parking, Sauna', 14, 4, 'active'),
('Premium Quarterly', 'Premium access - 3 months', 3, 199.99, 'All Standard Features, 6 PT Sessions, Pool Access, Towel Service', 21, 6, 'active'),
('Basic Annual', 'Basic gym access - 12 months (Best Value)', 12, 299.99, 'Gym Access, Locker Room, Free Parking', 30, 6, 'active'),
('Standard Annual', 'Full gym access - 12 months', 12, 499.99, 'Gym Access, Group Classes, Locker Room, Free Parking, Sauna', 45, 12, 'active'),
('Premium Annual', 'Premium access - 12 months (VIP)', 12, 799.99, 'All Features, 24 PT Sessions, Pool Access, Towel Service, Priority Booking', 60, 24, 'active'),
('Student Monthly', 'Discounted rate for students', 1, 19.99, 'Gym Access, Locker Room (Valid Student ID Required)', 0, 0, 'active');

-- ============================================================================
-- SAMPLE DATA - Trainers
-- ============================================================================
INSERT INTO trainers (first_name, last_name, email, phone, gender, specialization, certification, hire_date, salary, status) VALUES
('Mike', 'Johnson', 'mike.johnson@gym.com', '555-0201', 'Male', 'Strength Training', 'NASM-CPT, CrossFit L2', '2022-01-15', 3500.00, 'active'),
('Sarah', 'Williams', 'sarah.williams@gym.com', '555-0202', 'Female', 'Yoga & Pilates', 'RYT-500, ACE-CPT', '2022-03-20', 3200.00, 'active'),
('David', 'Brown', 'david.brown@gym.com', '555-0203', 'Male', 'HIIT & Cardio', 'ACE-CPT, AFAA', '2022-06-10', 3000.00, 'active'),
('Emily', 'Davis', 'emily.davis@gym.com', '555-0204', 'Female', 'Weight Loss & Nutrition', 'NASM-CPT, Precision Nutrition', '2022-08-01', 3300.00, 'active'),
('James', 'Miller', 'james.miller@gym.com', '555-0205', 'Male', 'Bodybuilding', 'IFBB Pro, NSCA-CSCS', '2021-11-15', 4000.00, 'active'),
('Lisa', 'Garcia', 'lisa.garcia@gym.com', '555-0206', 'Female', 'Swimming & Aquatics', 'WSI, ACE-CPT', '2023-01-10', 2800.00, 'active'),
('Robert', 'Martinez', 'robert.martinez@gym.com', '555-0207', 'Male', 'Boxing & MMA', 'USA Boxing Coach, NASM-CPT', '2023-03-15', 3600.00, 'active'),
('Jennifer', 'Taylor', 'jennifer.taylor@gym.com', '555-0208', 'Female', 'Senior Fitness', 'ACE-CPT, SFC', '2023-05-01', 2900.00, 'active');

-- ============================================================================
-- SAMPLE DATA - Members
-- ============================================================================
INSERT INTO members (first_name, last_name, email, phone, address, date_of_birth, gender, emergency_contact, emergency_phone, membership_plan_id, trainer_id, join_date, expiry_date, status) VALUES
('John', 'Smith', 'john.smith@email.com', '555-1001', '123 Main St, City', '1990-05-15', 'Male', 'Mary Smith', '555-1002', 3, 1, '2024-01-01', '2024-02-01', 'active'),
('Emma', 'Johnson', 'emma.johnson@email.com', '555-1003', '456 Oak Ave, City', '1995-08-22', 'Female', 'Tom Johnson', '555-1004', 5, 2, '2024-01-05', '2024-04-05', 'active'),
('Michael', 'Williams', 'michael.w@email.com', '555-1005', '789 Pine Rd, City', '1988-12-10', 'Male', 'Sarah Williams', '555-1006', 8, 1, '2024-01-10', '2025-01-10', 'active'),
('Olivia', 'Brown', 'olivia.brown@email.com', '555-1007', '321 Elm St, City', '1992-03-28', 'Female', 'James Brown', '555-1008', 2, 4, '2024-01-15', '2024-02-15', 'active'),
('William', 'Jones', 'william.jones@email.com', '555-1009', '654 Maple Dr, City', '1985-07-04', 'Male', 'Linda Jones', '555-1010', 9, 5, '2024-01-20', '2025-01-20', 'active'),
('Sophia', 'Garcia', 'sophia.garcia@email.com', '555-1011', '987 Cedar Ln, City', '1998-11-30', 'Female', 'Carlos Garcia', '555-1012', 10, 2, '2024-02-01', '2024-03-01', 'active'),
('James', 'Miller', 'james.m@email.com', '555-1013', '147 Birch Blvd, City', '1991-09-18', 'Male', 'Patricia Miller', '555-1014', 4, 3, '2024-02-05', '2024-05-05', 'active'),
('Isabella', 'Davis', 'isabella.d@email.com', '555-1015', '258 Walnut Way, City', '1993-02-14', 'Female', 'Robert Davis', '555-1016', 6, 4, '2024-02-10', '2024-05-10', 'active'),
('Benjamin', 'Rodriguez', 'ben.rod@email.com', '555-1017', '369 Spruce St, City', '1987-06-25', 'Male', 'Maria Rodriguez', '555-1018', 7, 5, '2024-02-15', '2025-02-15', 'active'),
('Mia', 'Martinez', 'mia.martinez@email.com', '555-1019', '741 Ash Ave, City', '1996-04-08', 'Female', 'Jose Martinez', '555-1020', 1, NULL, '2024-02-20', '2024-03-20', 'active'),
('Ethan', 'Anderson', 'ethan.a@email.com', '555-1021', '852 Hickory Ct, City', '1989-10-12', 'Male', 'Susan Anderson', '555-1022', 3, 1, '2024-03-01', '2024-04-01', 'active'),
('Charlotte', 'Thomas', 'charlotte.t@email.com', '555-1023', '963 Poplar Pl, City', '1994-01-19', 'Female', 'David Thomas', '555-1024', 5, 2, '2024-03-05', '2024-06-05', 'active'),
('Alexander', 'Jackson', 'alex.jackson@email.com', '555-1025', '159 Willow Ln, City', '1986-08-07', 'Male', 'Jennifer Jackson', '555-1026', 8, 3, '2024-03-10', '2025-03-10', 'active'),
('Amelia', 'White', 'amelia.white@email.com', '555-1027', '357 Sycamore St, City', '1997-05-23', 'Female', 'Michael White', '555-1028', 2, 4, '2024-03-15', '2024-04-15', 'active'),
('Daniel', 'Harris', 'daniel.harris@email.com', '555-1029', '468 Chestnut Ave, City', '1990-12-01', 'Male', 'Elizabeth Harris', '555-1030', 9, 5, '2024-03-20', '2025-03-20', 'active');

-- ============================================================================
-- SAMPLE DATA - Payments
-- ============================================================================
INSERT INTO payments (member_id, amount, payment_date, payment_method, description, receipt_number, status, processed_by) VALUES
(1, 79.99, '2024-01-01 10:30:00', 'credit_card', 'Premium Monthly Membership', 'RCP-2024-0001', 'completed', 1),
(2, 129.99, '2024-01-05 11:15:00', 'debit_card', 'Standard Quarterly Membership', 'RCP-2024-0002', 'completed', 2),
(3, 499.99, '2024-01-10 09:45:00', 'bank_transfer', 'Standard Annual Membership', 'RCP-2024-0003', 'completed', 1),
(4, 49.99, '2024-01-15 14:20:00', 'cash', 'Standard Monthly Membership', 'RCP-2024-0004', 'completed', 3),
(5, 799.99, '2024-01-20 16:00:00', 'credit_card', 'Premium Annual Membership', 'RCP-2024-0005', 'completed', 2),
(6, 19.99, '2024-02-01 10:00:00', 'cash', 'Student Monthly Membership', 'RCP-2024-0006', 'completed', 3),
(7, 79.99, '2024-02-05 11:30:00', 'online', 'Basic Quarterly Membership', 'RCP-2024-0007', 'completed', 1),
(8, 199.99, '2024-02-10 13:45:00', 'credit_card', 'Premium Quarterly Membership', 'RCP-2024-0008', 'completed', 2),
(9, 299.99, '2024-02-15 15:30:00', 'debit_card', 'Basic Annual Membership', 'RCP-2024-0009', 'completed', 1),
(10, 29.99, '2024-02-20 09:15:00', 'cash', 'Basic Monthly Membership', 'RCP-2024-0010', 'completed', 3),
(11, 79.99, '2024-03-01 10:45:00', 'credit_card', 'Premium Monthly Membership', 'RCP-2024-0011', 'completed', 2),
(12, 129.99, '2024-03-05 12:00:00', 'online', 'Standard Quarterly Membership', 'RCP-2024-0012', 'completed', 1),
(13, 499.99, '2024-03-10 14:30:00', 'bank_transfer', 'Standard Annual Membership', 'RCP-2024-0013', 'completed', 2),
(14, 49.99, '2024-03-15 16:15:00', 'cash', 'Standard Monthly Membership', 'RCP-2024-0014', 'completed', 3),
(15, 799.99, '2024-03-20 11:00:00', 'credit_card', 'Premium Annual Membership', 'RCP-2024-0015', 'completed', 1);

-- ============================================================================
-- SAMPLE DATA - Check-ins
-- ============================================================================
INSERT INTO checkins (member_id, check_in_time, check_out_time, duration_minutes) VALUES
(1, '2024-03-20 06:30:00', '2024-03-20 08:15:00', 105),
(2, '2024-03-20 07:00:00', '2024-03-20 08:30:00', 90),
(3, '2024-03-20 07:30:00', '2024-03-20 09:00:00', 90),
(4, '2024-03-20 08:00:00', '2024-03-20 09:30:00', 90),
(5, '2024-03-20 08:30:00', '2024-03-20 10:00:00', 90),
(1, '2024-03-21 06:45:00', '2024-03-21 08:30:00', 105),
(6, '2024-03-21 09:00:00', '2024-03-21 10:30:00', 90),
(7, '2024-03-21 10:00:00', '2024-03-21 11:30:00', 90),
(8, '2024-03-21 11:00:00', '2024-03-21 12:30:00', 90),
(9, '2024-03-21 14:00:00', '2024-03-21 15:30:00', 90),
(10, '2024-03-21 15:00:00', '2024-03-21 16:30:00', 90),
(2, '2024-03-22 07:00:00', '2024-03-22 08:45:00', 105),
(11, '2024-03-22 08:00:00', '2024-03-22 09:30:00', 90),
(12, '2024-03-22 09:00:00', '2024-03-22 10:30:00', 90),
(13, '2024-03-22 17:00:00', '2024-03-22 18:30:00', 90),
(14, '2024-03-22 18:00:00', '2024-03-22 19:30:00', 90),
(15, '2024-03-22 19:00:00', '2024-03-22 20:30:00', 90);

-- ============================================================================
-- End of Schema
-- ============================================================================
