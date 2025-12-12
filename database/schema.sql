
DROP TABLE IF EXISTS checkins;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS members;
DROP TABLE IF EXISTS membership_plans;
DROP TABLE IF EXISTS trainers;
DROP TABLE IF EXISTS users;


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


CREATE TABLE checkins (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    member_id INTEGER NOT NULL,
    check_in_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    check_out_time DATETIME,
    duration_minutes INTEGER,
    notes TEXT,
    FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE
);


CREATE INDEX idx_members_email ON members(email);
CREATE INDEX idx_members_status ON members(status);
CREATE INDEX idx_members_expiry ON members(expiry_date);
CREATE INDEX idx_payments_member ON payments(member_id);
CREATE INDEX idx_payments_date ON payments(payment_date);
CREATE INDEX idx_checkins_member ON checkins(member_id);
CREATE INDEX idx_checkins_date ON checkins(check_in_time);
CREATE INDEX idx_trainers_status ON trainers(status);


INSERT INTO users (username, password, full_name, role, email, phone) VALUES
('admin', 'admin123', 'System Administrator', 'admin', 'admin@gym.com', '555-0100');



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











