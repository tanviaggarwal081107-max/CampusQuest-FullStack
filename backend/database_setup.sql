CREATE DATABASE IF NOT EXISTS campusquest
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE campusquest;

-- Existing events, event_registrations, and students tables are intentionally
-- left unchanged by this script.

-- Application accounts for both STUDENT and TEACHER roles.
CREATE TABLE IF NOT EXISTS users (
    id INT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('STUDENT', 'TEACHER') NOT NULL,
    approval_status ENUM('APPROVED', 'PENDING') NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- One profile per user; year/semester are null for teachers.
CREATE TABLE IF NOT EXISTS user_profiles (
    user_id INT NOT NULL,
    department VARCHAR(100) NOT NULL,
    year_of_study INT NULL,
    skills TEXT NULL,
    semester INT NULL,
    designation VARCHAR(100) NULL,
    PRIMARY KEY (user_id),
    CONSTRAINT fk_user_profiles_user
        FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Subjects shown during registration and in student/teacher dashboards.
CREATE TABLE IF NOT EXISTS subjects (
    id INT NOT NULL AUTO_INCREMENT,
    subject_name VARCHAR(150) NOT NULL,
    subject_code VARCHAR(50) NOT NULL,
    semester INT NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Subjects assigned to teachers.
CREATE TABLE IF NOT EXISTS teacher_subjects (
    teacher_id INT NOT NULL,
    subject_id INT NOT NULL,
    PRIMARY KEY (teacher_id, subject_id),
    CONSTRAINT fk_teacher_subjects_teacher
        FOREIGN KEY (teacher_id) REFERENCES users (id),
    CONSTRAINT fk_teacher_subjects_subject
        FOREIGN KEY (subject_id) REFERENCES subjects (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Class schedule rows; teacher_id is nullable to match the LEFT JOIN query.
CREATE TABLE IF NOT EXISTS timetable (
    id INT NOT NULL AUTO_INCREMENT,
    subject_id INT NOT NULL,
    teacher_id INT NULL,
    day_of_week VARCHAR(10) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    room VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_timetable_subject
        FOREIGN KEY (subject_id) REFERENCES subjects (id),
    CONSTRAINT fk_timetable_teacher
        FOREIGN KEY (teacher_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Assignments displayed to students and filtered by teacher_id for teachers.
CREATE TABLE IF NOT EXISTS assignments (
    id INT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description TEXT NULL,
    subject_id INT NOT NULL,
    teacher_id INT NOT NULL,
    due_date DATE NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_assignments_subject
        FOREIGN KEY (subject_id) REFERENCES subjects (id),
    CONSTRAINT fk_assignments_teacher
        FOREIGN KEY (teacher_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Attendance records counted by student and subject.
CREATE TABLE IF NOT EXISTS attendance (
    id INT NOT NULL AUTO_INCREMENT,
    student_id INT NOT NULL,
    subject_id INT NOT NULL,
    status ENUM('Present', 'Absent') NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_attendance_student
        FOREIGN KEY (student_id) REFERENCES users (id),
    CONSTRAINT fk_attendance_subject
        FOREIGN KEY (subject_id) REFERENCES subjects (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Quest descriptions and rewards displayed in the student dashboard.
CREATE TABLE IF NOT EXISTS quests (
    id INT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description TEXT NULL,
    category VARCHAR(100) NOT NULL,
    xp_reward INT NOT NULL DEFAULT 0,
    karma_reward INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- A student's status for each quest; student_id uses users.id.
CREATE TABLE IF NOT EXISTS student_quests (
    student_id INT NOT NULL,
    quest_id INT NOT NULL,
    status ENUM('Pending', 'In Progress', 'Completed') NOT NULL DEFAULT 'Pending',
    completed_at TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (student_id, quest_id),
    CONSTRAINT fk_student_quests_student
        FOREIGN KEY (student_id) REFERENCES users (id),
    CONSTRAINT fk_student_quests_quest
        FOREIGN KEY (quest_id) REFERENCES quests (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- The DAO reads leaderboard rows; student_id is the corresponding users.id.
CREATE TABLE IF NOT EXISTS leaderboard (
    student_id INT NOT NULL,
    total_xp INT NOT NULL DEFAULT 0,
    total_karma INT NOT NULL DEFAULT 0,
    PRIMARY KEY (student_id),
    CONSTRAINT fk_leaderboard_student
        FOREIGN KEY (student_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Check existing triggers before creating either trigger below. In Workbench,
-- run the table setup first, inspect this result, then execute only trigger
-- definitions that are not already present and are not duplicated by another
-- trigger on student_quests. Do not execute duplicate CREATE TRIGGER statements.
SELECT TRIGGER_NAME, ACTION_TIMING, EVENT_MANIPULATION
FROM information_schema.TRIGGERS
WHERE TRIGGER_SCHEMA = DATABASE()
  AND EVENT_OBJECT_TABLE = 'student_quests';

DELIMITER $$

-- A completed quest is final; rejecting status changes prevents later
-- re-completion from awarding the same quest again.
CREATE TRIGGER trg_student_quests_prevent_reopening
BEFORE UPDATE ON student_quests
FOR EACH ROW
BEGIN
    IF OLD.status = 'Completed' AND NEW.status <> 'Completed' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'A completed quest cannot be reopened';
    END IF;
END$$

-- The DAO inserts Pending before completing a quest. Award only on the first
-- transition from a non-completed status to Completed.
CREATE TRIGGER trg_student_quests_award_rewards
AFTER UPDATE ON student_quests
FOR EACH ROW
BEGIN
    IF NEW.status = 'Completed' AND OLD.status <> 'Completed' THEN
        INSERT INTO leaderboard (student_id, total_xp, total_karma)
        SELECT NEW.student_id, q.xp_reward, q.karma_reward
        FROM quests q
        WHERE q.id = NEW.quest_id
        ON DUPLICATE KEY UPDATE
            total_xp = leaderboard.total_xp + VALUES(total_xp),
            total_karma = leaderboard.total_karma + VALUES(total_karma);
    END IF;
END$$

DELIMITER ;
