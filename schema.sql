CREATE DATABASE IF NOT EXISTS sms_db;
USE sms_db;

CREATE TABLE admin (
  admin_id INT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL
);

CREATE TABLE courses (
  course_id INT PRIMARY KEY AUTO_INCREMENT,
  course_name VARCHAR(100) NOT NULL,
  department VARCHAR(100),
  duration_years INT
);

CREATE TABLE students (
  student_id INT PRIMARY KEY AUTO_INCREMENT,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(100) UNIQUE,
  phone VARCHAR(15),
  dob DATE,
  course_id INT,
  enrolled_at TIMESTAMP DEFAULT NOW(),
  FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE SET NULL
);

CREATE TABLE grades (
  grade_id INT PRIMARY KEY AUTO_INCREMENT,
  student_id INT NOT NULL,
  subject VARCHAR(80) NOT NULL,
  marks DECIMAL(5,2) CHECK (marks BETWEEN 0 AND 100),
  semester INT DEFAULT 1,
  FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

CREATE TABLE attendance (
  att_id INT PRIMARY KEY AUTO_INCREMENT,
  student_id INT NOT NULL,
  date DATE NOT NULL,
  status ENUM('present','absent','late') NOT NULL,
  UNIQUE KEY uq_att (student_id, date),
  FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- Seed data
INSERT INTO admin (username, password) VALUES ('John Doe', 'admin1234');
INSERT INTO courses (course_name, department, duration_years) VALUES
  ('B.Sc Computer Science', 'Science', 3),
  ('B.Tech Information Technology', 'Engineering', 4),
  ('BCA', 'Computer Applications', 3);
