CREATE DATABASE IF NOT EXISTS  gym_management_system;
USE gym_management_system;

CREATE TABLE IF NOT EXISTS members (
    member_id VARCHAR(20) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    gender VARCHAR(20) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    address VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    fitness_goal VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS admins (
    username VARCHAR(50) PRIMARY KEY,
    password_hash CHAR(32) NOT NULL,
    access_code CHAR(6) NOT NULL,
    role ENUM('SUPER_ADMIN', 'STAFF_ADMIN') NOT NULL DEFAULT 'STAFF_ADMIN',
    login_attempts INT NOT NULL DEFAULT 0,
    locked_until DATETIME NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS admin_login_log (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL,
    attempted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (username) REFERENCES admins(username)
);

CREATE TABLE IF NOT EXISTS memberships (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id VARCHAR(20) NOT NULL,
    membership_type VARCHAR(20) NOT NULL,
    training_type VARCHAR(30) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    start_date DATE NOT NULL,
    expiry_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (member_id) REFERENCES members(member_id)
);

CREATE TABLE IF NOT EXISTS trainers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    availability VARCHAR(100) NOT NULL,
    experience_years INT NOT NULL,
    bio VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS member_trainers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id VARCHAR(20) NOT NULL,
    trainer_id INT NOT NULL,
    FOREIGN KEY (member_id) REFERENCES members(member_id),
    FOREIGN KEY (trainer_id) REFERENCES trainers(id)
);

CREATE TABLE IF NOT EXISTS diet_plans (
    id INT AUTO_INCREMENT PRIMARY KEY,
    goal VARCHAR(50) NOT NULL,
    meal_type VARCHAR(30) NOT NULL,
    meal_name VARCHAR(100) NOT NULL,
    calories INT NOT NULL,
    protein_g INT NOT NULL,
    carbs_g INT NOT NULL,
    fats_g INT NOT NULL,
    notes VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS workout_plans (
    id INT AUTO_INCREMENT PRIMARY KEY,
    day_name VARCHAR(20) NOT NULL,
    focus_area VARCHAR(50) NOT NULL,
    exercises TEXT NOT NULL,
    sets_reps VARCHAR(100) NOT NULL,
    rest_time VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS equipment (
    equipment_id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    quantity_available INT NOT NULL,
    condition_label VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS kitchen_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    calories_per_100g INT NOT NULL,
    protein_g INT NOT NULL,
    carbs_g INT NOT NULL,
    fats_g INT NOT NULL
);

CREATE TABLE IF NOT EXISTS progress (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id VARCHAR(20) NOT NULL,
    entry_date DATE NOT NULL,
    weight_kg DECIMAL(5,2) NOT NULL,
    bmi DECIMAL(4,2) NOT NULL,
    attendance_count INT NOT NULL,
    goal_progress_percent INT NOT NULL,
    FOREIGN KEY (member_id) REFERENCES members(member_id)
);

CREATE TABLE IF NOT EXISTS attendance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id VARCHAR(20) NOT NULL,
    attendance_date DATE NOT NULL,
    status ENUM('Present', 'Late', 'Absent') NOT NULL,
    check_in TIME NULL,
    check_out TIME NULL,
    FOREIGN KEY (member_id) REFERENCES members(member_id)
);

CREATE TABLE IF NOT EXISTS payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id VARCHAR(20) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_date DATE NOT NULL,
    payment_method VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (member_id) REFERENCES members(member_id)
);

CREATE TABLE IF NOT EXISTS generated_meals (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id VARCHAR(20) NOT NULL,
    meal_name VARCHAR(100) NOT NULL,
    goal VARCHAR(50) NOT NULL,
    ingredients TEXT NOT NULL,
    steps TEXT NOT NULL,
    calories INT NOT NULL,
    protein_g INT NOT NULL,
    carbs_g INT NOT NULL,
    fats_g INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (member_id) REFERENCES members(member_id)
);

INSERT INTO members (member_id, full_name, age, gender, phone, email, address, password_hash, fitness_goal) VALUES
('1001', 'Rahul Sharma', 25, 'Male', '9876543210', 'rahul@example.com', 'Mumbai', MD5('member123'), 'Muscle Gain'),
('1002', 'Aisha Khan', 28, 'Female', '9123456780', 'aisha@example.com', 'Pune', MD5('member123'), 'Fat Loss'),
('1003', 'Vikram Nair', 31, 'Male', '9988776655', 'vikram@example.com', 'Bengaluru', MD5('member123'), 'Strength');

INSERT INTO memberships (member_id, membership_type, training_type, amount, start_date, expiry_date, status) VALUES
('1001', 'Monthly', 'Personal Trainer', 3500, CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL 1 MONTH), 'Active'),
('1002', 'Yearly', 'Common Gym', 18000, DATE_SUB(CURRENT_DATE, INTERVAL 2 MONTH), DATE_ADD(DATE_SUB(CURRENT_DATE, INTERVAL 2 MONTH), INTERVAL 1 YEAR), 'Active'),
('1003', 'Monthly', 'Personal Trainer', 3500, DATE_SUB(CURRENT_DATE, INTERVAL 25 DAY), DATE_ADD(DATE_SUB(CURRENT_DATE, INTERVAL 25 DAY), INTERVAL 1 MONTH), 'Active');

INSERT INTO admins (username, password_hash, access_code, role, login_attempts, locked_until) VALUES
('ADMIN', MD5('admin123'), '999999', 'SUPER_ADMIN', 0, NULL);

INSERT INTO trainers (name, specialization, availability, experience_years, bio) VALUES
('Aarav Singh', 'Strength & Conditioning', 'Mon-Sat 6AM-2PM', 8, 'Focuses on athletic strength and barbell progression.'),
('Neha Patel', 'Fat Loss & Functional Training', 'Mon-Fri 2PM-9PM', 6, 'Helps members improve mobility and sustainable fat loss.'),
('Rohan Mehta', 'Bodybuilding', 'Mon-Sat 7AM-5PM', 10, 'Builds hypertrophy-focused plans for muscle gain.');

INSERT INTO member_trainers (member_id, trainer_id) VALUES
('1001', 1),
('1002', 2),
('1003', 3);

INSERT INTO equipment (equipment_id, name, category, quantity_available, condition_label) VALUES
('EQ-001', 'Treadmill', 'Cardio', 6, 'Excellent'),
('EQ-002', 'Bench Press', 'Strength', 3, 'Excellent'),
('EQ-003', 'Dumbbell Rack', 'Free Weights', 2, 'Good'),
('EQ-004', 'Lat Pulldown Machine', 'Strength', 2, 'Good'),
('EQ-005', 'Stationary Bike', 'Cardio', 4, 'Excellent'),
('EQ-006', 'Leg Press Machine', 'Strength', 2, 'Excellent'),
('EQ-007', 'Smith Machine', 'Strength', 2, 'Good'),
('EQ-008', 'Elliptical Trainer', 'Cardio', 3, 'Excellent'),
('EQ-009', 'Cable Crossover', 'Strength', 2, 'Good'),
('EQ-010', 'Seated Row Machine', 'Strength', 2, 'Good'),
('EQ-011', 'Chest Press Machine', 'Strength', 2, 'Excellent'),
('EQ-012', 'Shoulder Press Machine', 'Strength', 2, 'Good'),
('EQ-013', 'Leg Extension Machine', 'Strength', 2, 'Good'),
('EQ-014', 'Leg Curl Machine', 'Strength', 2, 'Good'),
('EQ-015', 'Adjustable Benches', 'Strength', 8, 'Excellent'),
('EQ-016', 'Barbell Set', 'Free Weights', 5, 'Excellent'),
('EQ-017', 'Kettlebell Set', 'Functional', 2, 'Good'),
('EQ-018', 'Battle Ropes', 'Functional', 2, 'Good'),
('EQ-019', 'Rowing Machine', 'Cardio', 2, 'Excellent'),
('EQ-020', 'Assault Bike', 'Cardio', 2, 'Excellent'),
('EQ-021', 'Pull-Up Assist Machine', 'Strength', 1, 'Good'),
('EQ-022', 'Hack Squat Machine', 'Strength', 1, 'Good'),
('EQ-023', 'Ab Crunch Machine', 'Core', 2, 'Good'),
('EQ-024', 'Foam Roller Station', 'Recovery', 6, 'Excellent');

INSERT INTO kitchen_items (name, category, calories_per_100g, protein_g, carbs_g, fats_g) VALUES
('Chicken Breast', 'Protein', 165, 31, 0, 4),
('Eggs', 'Protein', 155, 13, 1, 11),
('Oats', 'Carb', 389, 17, 66, 7),
('Rice', 'Carb', 130, 2, 28, 0),
('Paneer', 'Protein', 265, 18, 3, 20),
('Banana', 'Fruit', 89, 1, 23, 0),
('Spinach', 'Vegetable', 23, 3, 4, 0),
('Peanut Butter', 'Fat', 588, 25, 20, 50);

INSERT INTO diet_plans (goal, meal_type, meal_name, calories, protein_g, carbs_g, fats_g, notes) VALUES
('Muscle Gain', 'Breakfast', 'Oats Banana Protein Bowl', 520, 32, 58, 14, 'High-carb pre-workout breakfast.'),
('Muscle Gain', 'Lunch', 'Chicken Rice Power Plate', 680, 46, 62, 18, 'Lean protein with recovery carbs.'),
('Fat Loss', 'Breakfast', 'Egg White Oats Scramble', 320, 28, 26, 8, 'High protein and filling.'),
('Fat Loss', 'Dinner', 'Paneer Veg Lite Plate', 360, 24, 12, 20, 'Light but protein-forward.'),
('Maintenance', 'Lunch', 'Rice Paneer Combo', 510, 26, 48, 18, 'Moderate calories and protein.'),
('Strength', 'Breakfast', 'Egg Rice Strength Bowl', 540, 31, 49, 19, 'Balanced fuel for heavy compound sessions.'),
('Strength', 'Dinner', 'Chicken Paneer Recovery Plate', 610, 48, 18, 28, 'Higher protein recovery meal after intense training.');

INSERT INTO workout_plans (day_name, focus_area, exercises, sets_reps, rest_time) VALUES
('Monday', 'Chest', 'Bench Press, Incline DB Press, Cable Fly, Push-Ups', '4x8-12', '60-90 sec'),
('Tuesday', 'Back', 'Lat Pulldown, Seated Row, Deadlift, Face Pull', '4x8-12', '75-90 sec'),
('Wednesday', 'Legs', 'Squat, Leg Press, Romanian Deadlift, Calf Raise', '4x8-12', '90 sec'),
('Thursday', 'Shoulders', 'Overhead Press, Lateral Raise, Rear Delt Fly, Shrugs', '4x10-15', '60 sec'),
('Friday', 'Arms', 'Barbell Curl, Hammer Curl, Tricep Pushdown, Dips', '4x10-12', '45-60 sec'),
('Saturday', 'Cardio + Core', 'HIIT Intervals, Plank, Hanging Knee Raise, Russian Twist', '5 rounds', '30-45 sec');

INSERT INTO attendance (member_id, attendance_date, status, check_in, check_out) VALUES
('1001', CURRENT_DATE, 'Present', '07:45:00', '09:05:00'),
('1002', CURRENT_DATE, 'Late', '08:18:00', '09:34:00'),
('1003', CURRENT_DATE, 'Absent', NULL, NULL);

INSERT INTO progress (member_id, entry_date, weight_kg, bmi, attendance_count, goal_progress_percent) VALUES
('1001', CURRENT_DATE, 74.5, 23.1, 1, 67),
('1002', CURRENT_DATE, 64.2, 22.4, 0, 82),
('1003', CURRENT_DATE, 81.7, 25.0, 0, 43);

INSERT INTO payments (member_id, amount, payment_date, payment_method, status) VALUES
('1001', 3500, DATE_SUB(CURRENT_DATE, INTERVAL 5 MONTH), 'Card', 'Paid'),
('1001', 3500, DATE_SUB(CURRENT_DATE, INTERVAL 3 MONTH), 'UPI', 'Paid'),
('1002', 18000, DATE_SUB(CURRENT_DATE, INTERVAL 4 MONTH), 'Net Banking', 'Paid'),
('1003', 3500, DATE_SUB(CURRENT_DATE, INTERVAL 2 MONTH), 'Card', 'Paid'),
('1001', 3500, DATE_SUB(CURRENT_DATE, INTERVAL 1 MONTH), 'Cash', 'Paid'),
('1003', 3500, CURRENT_DATE, 'UPI', 'Paid');

INSERT INTO generated_meals (member_id, meal_name, goal, ingredients, steps, calories, protein_g, carbs_g, fats_g) VALUES
('1001', 'Power Breakfast Bowl', 'Muscle Gain', 'Oats\nBanana\nPeanut Butter', 'Blend oats.\nTop with fruit.\nServe after training.', 520, 26, 58, 14),
('1001', 'Lean Recovery Plate', 'Muscle Gain', 'Chicken Breast\nRice\nSpinach', 'Cook chicken.\nSteam rice.\nPlate with spinach.', 490, 38, 42, 10),
('1002', 'Fat Loss Skillet', 'Fat Loss', 'Eggs\nSpinach', 'Whisk eggs.\nSaute spinach.\nCombine and serve.', 240, 19, 5, 14);
