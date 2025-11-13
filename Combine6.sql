-- BuildSmart Unified Database Schema with HR Integration + IT Admin
-- Combined Project Management + Finance + Delivery System + HR Management + IT Administration
-- SQL Server schema for production use

-- Create database (run this first if creating new database)
-- CREATE DATABASE BuildSmartDB;
-- GO
-- USE BuildSmartDB;
-- GO

-- ========================================
-- CORE TABLES
-- ========================================

-- Projects table (Enhanced for both PM and Finance)
CREATE TABLE projects (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(255) NOT NULL,
    location NVARCHAR(255) NULL,
    start_date DATE NULL,
    end_date DATE NULL,
    total_budget DECIMAL(18,2) NOT NULL DEFAULT 0,
    budget DECIMAL(15,2) NULL,  -- Additional budget field for PM compatibility
    status NVARCHAR(30) NULL,   -- PLANNING, ACTIVE, COMPLETED, DELAYED
    description NVARCHAR(MAX) NULL,
    created_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2 DEFAULT SYSUTCDATETIME()
);
GO

-- Tasks table (Project Management)
CREATE TABLE tasks (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(255) NOT NULL,
    description NVARCHAR(MAX) NULL,
    due_date DATE NULL,
    assigned_to NVARCHAR(255) NULL,
    status NVARCHAR(50) NULL,   -- NEW, IN_PROGRESS, DONE, BLOCKED, COMPLETED
    project_id BIGINT NOT NULL,
    created_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    CONSTRAINT FK_Tasks_Project FOREIGN KEY (project_id)
        REFERENCES projects(id) ON DELETE CASCADE
);
GO

-- Expenses table (Finance)
CREATE TABLE expenses (
    id INT IDENTITY(1,1) PRIMARY KEY,
    project_id BIGINT NOT NULL,
    expense_date DATE NOT NULL,
    category VARCHAR(50) NOT NULL,  -- MATERIALS, LABOR, OVERHEADS
    description NVARCHAR(4000) NULL,
    amount DECIMAL(18,2) NOT NULL,
    receipt_path NVARCHAR(500) NULL,
    vendor NVARCHAR(255) NULL,
    created_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    CONSTRAINT FK_Expenses_Project FOREIGN KEY (project_id)
        REFERENCES projects(id) ON DELETE NO ACTION
);
GO

-- Payment Requests table (Finance)
CREATE TABLE payment_requests (
    id INT IDENTITY(1,1) PRIMARY KEY,
    project_id BIGINT NOT NULL,
    request_date DATE NOT NULL DEFAULT CAST(SYSDATETIME() AS DATE),
    amount DECIMAL(18,2) NOT NULL,
    category VARCHAR(50) NULL,  -- MATERIALS, LABOR, OVERHEADS
    description NVARCHAR(4000) NULL,
    requested_by NVARCHAR(255) NULL,
    notes NVARCHAR(4000) NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',  -- PENDING, APPROVED, REJECTED, PAID
    created_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    CONSTRAINT FK_PaymentRequests_Project FOREIGN KEY (project_id)
        REFERENCES projects(id) ON DELETE NO ACTION
);
GO

-- ========================================
-- IT ADMINISTRATION TABLES
-- ========================================

-- Roles table (IT Admin)
CREATE TABLE roles (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(50) NOT NULL UNIQUE,  -- e.g. ROLE_ADMIN, ROLE_FINANCE, ROLE_PM, ROLE_HR, ROLE_SITE
    description NVARCHAR(255) NULL,
    created_at DATETIME2 DEFAULT SYSUTCDATETIME()
);
GO

-- Users table (IT Admin)
CREATE TABLE users (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    username NVARCHAR(50) NOT NULL UNIQUE,
    full_name NVARCHAR(100) NULL,
    email NVARCHAR(100) UNIQUE NULL,
    password NVARCHAR(255) NOT NULL,  -- BCrypt hash
    phone NVARCHAR(20) NULL,
    active BIT NOT NULL DEFAULT 1,
    role_id BIGINT NOT NULL,
    created_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    CONSTRAINT FK_Users_Role FOREIGN KEY (role_id)
        REFERENCES roles(id) ON DELETE NO ACTION
);
GO

-- Activity Log table (IT Admin)
CREATE TABLE activity_logs (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id BIGINT NULL,
    action NVARCHAR(100) NOT NULL,
    description NVARCHAR(MAX) NULL,
    ip_address NVARCHAR(45) NULL,
    user_agent NVARCHAR(500) NULL,
    created_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    CONSTRAINT FK_ActivityLogs_User FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE SET NULL
);
GO

-- Reports table (IT Admin)
CREATE TABLE reports (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    title NVARCHAR(255) NOT NULL,
    description NVARCHAR(MAX) NULL,
    report_type NVARCHAR(50) NOT NULL,  -- USER_ACTIVITY, SYSTEM_USAGE, FINANCIAL_SUMMARY, etc.
    status NVARCHAR(20) NOT NULL DEFAULT 'DRAFT',  -- DRAFT, GENERATED, ARCHIVED
    generated_by BIGINT NULL,
    file_path NVARCHAR(500) NULL,
    created_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    CONSTRAINT FK_Reports_User FOREIGN KEY (generated_by)
        REFERENCES users(id) ON DELETE SET NULL
);
GO

-- System Settings table (IT Admin)
CREATE TABLE system_settings (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    setting_key NVARCHAR(100) NOT NULL UNIQUE,
    setting_value NVARCHAR(MAX) NULL,
    description NVARCHAR(255) NULL,
    category NVARCHAR(50) NULL,  -- SECURITY, NOTIFICATION, SYSTEM, etc.
    updated_by BIGINT NULL,
    created_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    CONSTRAINT FK_SystemSettings_User FOREIGN KEY (updated_by)
        REFERENCES users(id) ON DELETE SET NULL
);
GO

-- ========================================
-- HR MANAGEMENT TABLES (Enhanced)
-- ========================================

-- Employees table (Enhanced HR Management)
CREATE TABLE employees (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    full_name NVARCHAR(255) NOT NULL,
    employee_id NVARCHAR(20) NOT NULL UNIQUE,
    nic_number NVARCHAR(20) NOT NULL UNIQUE,
    phone_number NVARCHAR(10) NOT NULL,
    email NVARCHAR(255) NULL,
    address NVARCHAR(MAX) NOT NULL,
    hire_date DATE NOT NULL,
    job_role NVARCHAR(100) NOT NULL CHECK (job_role IN (
        'Project Manager', 'Site Engineer', 'Worker', 'Safety Officer', 
        'HR Executive', 'Finance Assistant', 'Procurement Officer', 
        'Training Coordinator', 'Supervisor', 'Quality Inspector'
    )),
    department NVARCHAR(100) NOT NULL,
    emergency_contact NVARCHAR(15) NOT NULL,
    salary DECIMAL(18,2) NULL,
    notes NVARCHAR(1000) NULL,
    status NVARCHAR(50) NOT NULL DEFAULT 'Active' CHECK (status IN ('Active', 'Inactive', 'On Leave')),
    created_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2 DEFAULT SYSUTCDATETIME()
);
GO

-- ========================================
-- DELIVERY SYSTEM TABLES
-- ========================================

-- Deliveries table (Delivery Management)
CREATE TABLE deliveries (
    id INT IDENTITY(1,1) PRIMARY KEY,
    item NVARCHAR(255) NOT NULL,
    qty INT NOT NULL CHECK (qty > 0),
    date NVARCHAR(50) NOT NULL,
    status NVARCHAR(100) NOT NULL DEFAULT 'Pending' CHECK (status IN ('Pending', 'In Transit', 'Delivered', 'Cancelled')),
    project_id BIGINT NULL,  -- Optional link to projects
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT FK_Deliveries_Project FOREIGN KEY (project_id)
        REFERENCES projects(id) ON DELETE SET NULL
);
GO

-- Materials table (Inventory Management)
CREATE TABLE materials (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(255) NOT NULL,
    category NVARCHAR(100) NOT NULL,
    quantity INT NOT NULL CHECK (quantity >= 0),
    unit NVARCHAR(50) NOT NULL,
    supplier NVARCHAR(255) NOT NULL,
    project_id BIGINT NULL,  -- Optional link to projects
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT FK_Materials_Project FOREIGN KEY (project_id)
        REFERENCES projects(id) ON DELETE SET NULL
);
GO

-- Safety table (Safety Management with Employee Integration)
CREATE TABLE safety (
    id INT IDENTITY(1,1) PRIMARY KEY,
    type NVARCHAR(100) NOT NULL CHECK (type IN ('Inspection', 'Incident', 'Training', 'Audit')),
    date NVARCHAR(50) NOT NULL,
    description NVARCHAR(MAX) NOT NULL,
    status NVARCHAR(50) NOT NULL DEFAULT 'Open' CHECK (status IN ('Open', 'In Progress', 'Closed', 'Resolved')),
    employee_id BIGINT NULL, -- Foreign key to employees table
    project_id BIGINT NULL,  -- Optional link to projects
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT FK_Safety_Employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE SET NULL,
    CONSTRAINT FK_Safety_Project FOREIGN KEY (project_id)
        REFERENCES projects(id) ON DELETE SET NULL
);
GO

-- ========================================
-- SITE MANAGER TABLES
-- ========================================

-- Site Reports table (Site Manager Daily Reports)
CREATE TABLE site_reports (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    report_date DATE NOT NULL,
    author NVARCHAR(255) NOT NULL,
    summary NVARCHAR(MAX) NOT NULL,
    detailed_report NVARCHAR(MAX) NULL,
    status NVARCHAR(50) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'SUBMITTED', 'REVIEWED', 'APPROVED')),
    photos NVARCHAR(500) NULL,  -- Comma-separated file paths
    attachments NVARCHAR(500) NULL,  -- Comma-separated file paths
    project_id BIGINT NOT NULL,
    created_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    CONSTRAINT FK_SiteReports_Project FOREIGN KEY (project_id)
        REFERENCES projects(id) ON DELETE CASCADE
);
GO

-- Site Issues table (Site Manager Issue Tracking)
CREATE TABLE site_issues (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    title NVARCHAR(255) NOT NULL,
    description NVARCHAR(MAX) NULL,
    severity NVARCHAR(20) NOT NULL CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    status NVARCHAR(20) NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED')),
    category NVARCHAR(50) NULL CHECK (category IN ('SAFETY', 'MATERIAL', 'EQUIPMENT', 'PERSONNEL', 'QUALITY')),
    reported_by NVARCHAR(255) NULL,
    assigned_to NVARCHAR(255) NULL,
    resolution NVARCHAR(MAX) NULL,
    photos NVARCHAR(500) NULL,  -- Comma-separated file paths
    project_id BIGINT NULL,
    employee_id BIGINT NULL,  -- Optional link to employees
    created_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    CONSTRAINT FK_SiteIssues_Project FOREIGN KEY (project_id)
        REFERENCES projects(id) ON DELETE SET NULL,
    CONSTRAINT FK_SiteIssues_Employee FOREIGN KEY (employee_id)
        REFERENCES employees(id) ON DELETE SET NULL
);
GO

-- ========================================
-- INDEXES FOR PERFORMANCE
-- ========================================

-- Projects indexes
CREATE INDEX IDX_Projects_Status ON projects(status);
CREATE INDEX IDX_Projects_Dates ON projects(start_date, end_date);
GO

-- Tasks indexes
CREATE INDEX IDX_Tasks_Project ON tasks(project_id);
CREATE INDEX IDX_Tasks_Status ON tasks(status);
CREATE INDEX IDX_Tasks_DueDate ON tasks(due_date);
CREATE INDEX IDX_Tasks_AssignedTo ON tasks(assigned_to);
GO

-- Expenses indexes
CREATE INDEX IDX_Expenses_Project ON expenses(project_id);
CREATE INDEX IDX_Expenses_Date ON expenses(expense_date);
CREATE INDEX IDX_Expenses_Category ON expenses(category);
GO

-- Payment Requests indexes
CREATE INDEX IDX_PaymentRequests_Project ON payment_requests(project_id, request_date DESC, id DESC);
CREATE INDEX IDX_PaymentRequests_Status ON payment_requests(status);
GO

-- IT Admin indexes
CREATE INDEX IDX_Users_Username ON users(username);
CREATE INDEX IDX_Users_Email ON users(email);
CREATE INDEX IDX_Users_Role ON users(role_id);
CREATE INDEX IDX_Users_Active ON users(active);
CREATE INDEX IDX_Roles_Name ON roles(name);
CREATE INDEX IDX_ActivityLogs_User ON activity_logs(user_id);
CREATE INDEX IDX_ActivityLogs_CreatedAt ON activity_logs(created_at);
CREATE INDEX IDX_Reports_Type ON reports(report_type);
CREATE INDEX IDX_Reports_Status ON reports(status);
CREATE INDEX IDX_SystemSettings_Key ON system_settings(setting_key);
GO

-- Employee indexes
CREATE INDEX IDX_Employees_EmployeeId ON employees(employee_id);
CREATE INDEX IDX_Employees_NIC ON employees(nic_number);
CREATE INDEX IDX_Employees_JobRole ON employees(job_role);
CREATE INDEX IDX_Employees_Status ON employees(status);
CREATE INDEX IDX_Employees_Department ON employees(department);
CREATE INDEX IDX_Employees_HireDate ON employees(hire_date);
CREATE INDEX IDX_Employees_FullName ON employees(full_name);
GO

-- Delivery System indexes
CREATE INDEX IDX_Deliveries_Status ON deliveries(status);
CREATE INDEX IDX_Deliveries_Date ON deliveries(date);
CREATE INDEX IDX_Deliveries_Project ON deliveries(project_id);
GO

CREATE INDEX IDX_Materials_Name ON materials(name);
CREATE INDEX IDX_Materials_Supplier ON materials(supplier);
CREATE INDEX IDX_Materials_Project ON materials(project_id);
GO

CREATE INDEX IDX_Safety_Type ON safety(type);
CREATE INDEX IDX_Safety_Date ON safety(date);
CREATE INDEX IDX_Safety_Employee ON safety(employee_id);
CREATE INDEX IDX_Safety_Project ON safety(project_id);
GO

-- Site Manager indexes
CREATE INDEX IDX_SiteReports_Project ON site_reports(project_id);
CREATE INDEX IDX_SiteReports_Author ON site_reports(author);
CREATE INDEX IDX_SiteReports_Status ON site_reports(status);
CREATE INDEX IDX_SiteReports_Date ON site_reports(report_date);
GO

CREATE INDEX IDX_SiteIssues_Project ON site_issues(project_id);
CREATE INDEX IDX_SiteIssues_Status ON site_issues(status);
CREATE INDEX IDX_SiteIssues_Severity ON site_issues(severity);
CREATE INDEX IDX_SiteIssues_Category ON site_issues(category);
CREATE INDEX IDX_SiteIssues_ReportedBy ON site_issues(reported_by);
CREATE INDEX IDX_SiteIssues_AssignedTo ON site_issues(assigned_to);
CREATE INDEX IDX_SiteIssues_Employee ON site_issues(employee_id);
CREATE INDEX IDX_SiteIssues_CreatedAt ON site_issues(created_at);
GO

-- ========================================
-- SAMPLE DATA
-- ========================================

-- Sample Roles
INSERT INTO roles (name, description) VALUES
('ROLE_IT', 'System Administrator - Full access to all modules'),
('ROLE_ADMIN', 'Admin Coordinator - Access to admin module'),
('ROLE_FINANCE', 'Finance Executive - Access to finance and payment modules'),
('ROLE_PM', 'Project Manager - Access to project management and task modules'),
('ROLE_HR', 'HR Executive - Access to employee and HR management modules'),
('ROLE_SITE', 'Site Manager - Access to site management and safety modules');
GO

-- Sample Users (with hardcoded IT admin and role-based users)
INSERT INTO users (username, full_name, email, password, phone, active, role_id)
VALUES
-- 1. IT Admin
('it', 'thenuja', 'thenuja@gmail.com', '123it', '0770000000', 1, 1),

-- 2. Finance
('finance', 'kaveen', 'kaween@gmail.com', '123finance', '01256987638', 1, 3),

-- 3. Project
('project', 'sadeshi', 'sadeshi@gmail.com', '123project', '0136548952', 1, 4),

-- 4. Site
('site', 'anoja', 'anoja@gmail.com', '123site', '7854632589', 1, 6),

-- 5. Admin
('admin', 'yasith', 'yasith@gmail.com', '123admin', '2549657841', 1, 2),

-- 6. HR
('hr', 'chamindu', 'chamindu@gmail.com', '123hr', '7536951248', 1, 5);

GO

-- Sample Projects (with enhanced PM fields)
INSERT INTO projects (name, location, start_date, end_date, total_budget, budget, status, description) VALUES
('Downtown Office Complex', 'Downtown City Center', '2024-01-15', '2024-12-31', 2500000.00, 2500000.00, 'ACTIVE', 'Modern 20-floor office complex with retail space on ground floor'),
('Residential Tower A', 'Suburb Area', '2024-02-01', '2025-02-28', 1800000.00, 1800000.00, 'PLANNING', 'Luxury residential tower with 30 units and amenities'),
('Shopping Mall Renovation', 'Mall District', '2024-03-01', '2024-10-31', 1200000.00, 1200000.00, 'ACTIVE', 'Complete renovation of existing shopping mall with new anchor stores'),
('Hospital Wing Extension', 'Medical District', '2024-04-01', '2024-11-30', 900000.00, 900000.00, 'PLANNING', 'New emergency wing with 50 beds and advanced equipment');
GO

-- Sample Tasks for Projects
INSERT INTO tasks (name, description, due_date, assigned_to, status, project_id) VALUES
-- Downtown Office Complex tasks
('Foundation Excavation', 'Excavate foundation for the main building structure', '2024-02-15', 'John Smith', 'COMPLETED', 1),
('Steel Framework Installation', 'Install steel framework for floors 1-10', '2024-05-30', 'Mike Johnson', 'IN_PROGRESS', 1),
('Electrical Systems Planning', 'Design and plan electrical systems for all floors', '2024-04-15', 'Sarah Wilson', 'IN_PROGRESS', 1),
('HVAC Installation', 'Install heating, ventilation, and air conditioning systems', '2024-07-31', 'David Brown', 'NEW', 1),

-- Residential Tower A tasks
('Permit Applications', 'Submit all required building permits and approvals', '2024-01-31', 'Lisa Davis', 'COMPLETED', 2),
('Site Preparation', 'Clear and prepare construction site', '2024-03-15', 'Robert Miller', 'NEW', 2),
('Foundation Design', 'Finalize foundation design and engineering plans', '2024-02-28', 'Emily Chen', 'IN_PROGRESS', 2),

-- Shopping Mall Renovation tasks
('Demolition Phase 1', 'Remove old fixtures and prepare renovation areas', '2024-03-31', 'Tom Wilson', 'COMPLETED', 3),
('New Store Layout', 'Design layout for new anchor stores', '2024-05-15', 'Anna Garcia', 'IN_PROGRESS', 3),
('Electrical Upgrade', 'Upgrade electrical systems for modern requirements', '2024-06-30', 'James Lee', 'NEW', 3),

-- Hospital Wing Extension tasks
('Medical Equipment Planning', 'Plan placement and requirements for medical equipment', '2024-05-01', 'Dr. Patricia Moore', 'NEW', 4),
('Safety Compliance Review', 'Ensure all designs meet healthcare safety standards', '2024-04-30', 'Michael Taylor', 'NEW', 4);
GO

-- Sample Expenses
INSERT INTO expenses (project_id, expense_date, category, description, amount, vendor) VALUES
-- Downtown Office Complex expenses
(1, '2024-09-15', 'MATERIALS', 'Steel beams delivery - Phase 2', 45000.00, 'SteelCo Industries'),
(1, '2024-09-12', 'LABOR', 'Weekly crew wages - Construction Team A', 28500.00, 'Construction Team A'),
(1, '2024-09-10', 'OVERHEADS', 'Equipment rental - Crane services', 12000.00, 'Crane Services Inc'),
(1, '2024-09-08', 'MATERIALS', 'Concrete supplies - Foundation work', 35600.00, 'Concrete Supply Co'),
(1, '2024-09-05', 'LABOR', 'Overtime wages - Weekend work', 18750.00, 'Construction Team A'),

-- Residential Tower A expenses
(2, '2024-09-14', 'MATERIALS', 'Brick delivery for exterior walls', 25000.00, 'Brick Supply Ltd'),
(2, '2024-09-11', 'LABOR', 'Masonry work - Week 1', 18000.00, 'Expert Masonry Team'),
(2, '2024-09-09', 'OVERHEADS', 'Site security services', 5000.00, 'Security Pro Services'),

-- Shopping Mall Renovation expenses
(3, '2024-09-13', 'MATERIALS', 'Glass panels for storefronts', 32000.00, 'Glass Works Ltd'),
(3, '2024-09-07', 'LABOR', 'Interior design consultation', 15000.00, 'Modern Design Studio'),

-- Hospital Wing Extension expenses
(4, '2024-09-13', 'MATERIALS', 'Medical-grade windows and doors', 45000.00, 'Medical Glass Works'),
(4, '2024-09-07', 'LABOR', 'Specialized healthcare design consultation', 12000.00, 'Healthcare Design Studio');
GO

-- Sample Payment Requests
INSERT INTO payment_requests (project_id, request_date, amount, category, requested_by, notes, status) VALUES
(1, '2024-09-16', 15000.00, 'LABOR', 'Site Engineer A', 'Progress payment for construction crew - Week 2', 'PENDING'),
(1, '2024-09-18', 22000.00, 'MATERIALS', 'Procurement Manager', 'Steel delivery invoice payment', 'APPROVED'),
(2, '2024-09-17', 8000.00, 'OVERHEADS', 'Project Manager B', 'Security services advance payment', 'PENDING'),
(3, '2024-09-19', 12000.00, 'LABOR', 'Design Coordinator', 'Interior design milestone payment', 'APPROVED'),
(4, '2024-09-20', 18000.00, 'MATERIALS', 'Medical Equipment Specialist', 'Medical-grade materials advance', 'PENDING');
GO

-- Sample Employees (Enhanced HR Data)
INSERT INTO employees (full_name, employee_id, nic_number, phone_number, email, address, hire_date, job_role, department, emergency_contact, salary, notes, status) VALUES
('John Smith', 'EMP001', '123456789V', '0771234567', 'john.smith@buildsmart.com', '123 Main Street, Colombo', '2023-01-15', 'Safety Officer', 'Safety & Compliance', '0779876543', 75000.00, 'Experienced safety officer with 5 years in construction', 'Active'),
('Sarah Johnson', 'EMP002', '234567890V', '0772345678', 'sarah.johnson@buildsmart.com', '456 Park Avenue, Kandy', '2023-02-01', 'Site Engineer', 'Engineering', '0778765432', 85000.00, 'Civil engineer specialized in high-rise construction', 'Active'),
('Mike Wilson', 'EMP003', '345678901V', '0773456789', 'mike.wilson@buildsmart.com', '789 Oak Street, Galle', '2023-01-20', 'Project Manager', 'Project Management', '0777654321', 120000.00, 'Senior project manager with 10 years experience', 'Active'),
('Lisa Brown', 'EMP004', '456789012V', '0774567890', 'lisa.brown@buildsmart.com', '321 Pine Road, Negombo', '2023-03-01', 'Safety Officer', 'Safety & Compliance', '0776543210', 72000.00, 'Safety specialist focusing on workplace training', 'Active'),
('David Davis', 'EMP005', '567890123V', '0775678901', 'david.davis@buildsmart.com', '654 Elm Street, Kurunegala', '2023-02-15', 'Worker', 'Construction', '0775432109', 45000.00, 'Skilled construction worker with welding expertise', 'Active'),
('Emily Chen', 'EMP006', '678901234V', '0776789012', 'emily.chen@buildsmart.com', '987 Maple Avenue, Anuradhapura', '2023-04-01', 'HR Executive', 'Human Resources', '0774321098', 68000.00, 'HR professional with recruitment and training experience', 'Active'),
('Robert Miller', 'EMP007', '789012345V', '0777890123', 'robert.miller@buildsmart.com', '147 Cedar Lane, Jaffna', '2023-03-15', 'Finance Assistant', 'Finance', '0773210987', 55000.00, 'Finance specialist handling project accounting', 'Active'),
('Anna Garcia', 'EMP008', '890123456V', '0778901234', 'anna.garcia@buildsmart.com', '258 Birch Street, Ratnapura', '2023-05-01', 'Procurement Officer', 'Procurement', '0772109876', 62000.00, 'Procurement expert with supplier relationship management', 'Active');
GO

-- Sample Deliveries
INSERT INTO deliveries (item, qty, date, status, project_id) VALUES
('Office Supplies', 25, '2024-10-01', 'Delivered', 1),
('Computer Equipment', 5, '2024-10-02', 'In Transit', 1),
('Furniture Set', 10, '2024-10-03', 'Pending', 2),
('Stationery Items', 50, '2024-10-01', 'Delivered', 3),
('Printer Paper', 100, '2024-10-04', 'Pending', 4);
GO

-- Sample Materials
INSERT INTO materials (name, category, quantity, unit, supplier, project_id) VALUES
('Steel Pipes', 'Construction Materials', 500, 'pieces', 'ABC Steel Corporation', 1),
('Concrete Blocks', 'Construction Materials', 200, 'units', 'BuildMart Supplies', 1),
('Electrical Cables', 'Electrical', 1000, 'meters', 'ElectroTech Solutions', 2),
('Paint Buckets', 'Finishing Materials', 75, 'buckets', 'ColorWorks Ltd', 3),
('Safety Helmets', 'Safety Equipment', 150, 'pieces', 'SafeGuard Equipment', 4);
GO

-- Sample Safety Records (with employee linking)
INSERT INTO safety (type, date, description, status, employee_id, project_id) VALUES
('Inspection', '2024-10-01', 'Monthly safety inspection of warehouse facilities completed. All equipment functioning properly.', 'Closed', 1, 1),
('Incident', '2024-09-28', 'Minor slip incident in loading dock area. Employee received first aid, no serious injuries.', 'Resolved', 2, 1),
('Training', '2024-09-25', 'Safety training session conducted for new employees on proper lifting techniques.', 'Closed', 1, 2),
('Audit', '2024-09-20', 'Quarterly safety audit completed. Compliance rating: 95%. Minor recommendations provided.', 'Closed', 4, 3),
('Inspection', '2024-09-15', 'Fire safety equipment inspection completed. All extinguishers and alarms tested successfully.', 'Closed', 1, 4);
GO

-- Sample Site Reports
INSERT INTO site_reports (report_date, author, summary, detailed_report, status, project_id) VALUES
('2024-10-01', 'Site Manager John', 'Daily progress report - Foundation work completed', 
 'Foundation excavation completed on schedule. All safety protocols followed. No incidents reported. Weather conditions favorable.', 'SUBMITTED', 1),
('2024-10-02', 'Site Manager John', 'Material delivery update', 
 'Steel beams delivered successfully. Quality inspection completed. Minor delay in concrete delivery due to supplier issue.', 'DRAFT', 1),
('2024-10-01', 'Site Manager Sarah', 'Safety inspection completed', 
 'Monthly safety inspection completed. All equipment functioning properly. Safety training scheduled for next week.', 'SUBMITTED', 2),
('2024-10-03', 'Site Manager Mike', 'Weather delay report', 
 'Work suspended due to heavy rain. Equipment secured. Resuming work tomorrow if weather permits.', 'SUBMITTED', 3);
GO

-- Sample Site Issues
INSERT INTO site_issues (title, description, severity, status, category, reported_by, assigned_to, project_id) VALUES
('Safety Equipment Missing', 'Several hard hats found damaged and need replacement', 'HIGH', 'OPEN', 'SAFETY', 'Site Manager John', 'Safety Officer', 1),
('Material Quality Issue', 'Delivered concrete does not meet specifications', 'CRITICAL', 'IN_PROGRESS', 'MATERIAL', 'Site Manager John', 'Quality Inspector', 1),
('Equipment Malfunction', 'Crane hydraulic system showing signs of wear', 'MEDIUM', 'RESOLVED', 'EQUIPMENT', 'Site Manager Sarah', 'Maintenance Team', 2),
('Worker Absence', 'Two workers did not report for duty without notice', 'LOW', 'CLOSED', 'PERSONNEL', 'Site Manager Mike', 'HR Manager', 3),
('Quality Control Issue', 'Steel beams measurements not matching specifications', 'HIGH', 'OPEN', 'QUALITY', 'Site Manager John', 'Quality Inspector', 1);
GO

-- Sample System Settings
INSERT INTO system_settings (setting_key, setting_value, description, category, updated_by) VALUES
('session_timeout', '30', 'User session timeout in minutes', 'SECURITY', 1),
('max_login_attempts', '5', 'Maximum login attempts before account lockout', 'SECURITY', 1),
('password_min_length', '8', 'Minimum password length requirement', 'SECURITY', 1),
('email_notifications', 'true', 'Enable email notifications for system events', 'NOTIFICATION', 1),
('backup_frequency', 'daily', 'Database backup frequency', 'SYSTEM', 1);
GO



select * from users
select * from tasks