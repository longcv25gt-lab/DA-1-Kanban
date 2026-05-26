-- Smart Kanban Planner Database Schema
-- SQL Server script for database initialization

-- Tự động tạo cơ sở dữ liệu nếu chưa tồn tại (chạy trên master hoặc chạy an toàn)
-- Lưu ý: Lệnh CREATE DATABASE sẽ được Controller xử lý động bằng kết nối Master trước.
-- File schema.sql này sẽ được chạy sau khi đã chọn kết nối đến SmartKanbanDB.

-- 1. Xóa bảng nếu đã tồn tại để tránh xung đột (Theo thứ tự khóa ngoại)
IF OBJECT_ID('dbo.PomodoroSessions', 'U') IS NOT NULL DROP TABLE dbo.PomodoroSessions;
IF OBJECT_ID('dbo.SubTasks', 'U') IS NOT NULL DROP TABLE dbo.SubTasks;
IF OBJECT_ID('dbo.Tasks', 'U') IS NOT NULL DROP TABLE dbo.Tasks;
IF OBJECT_ID('dbo.Categories', 'U') IS NOT NULL DROP TABLE dbo.Categories;

-- 2. Tạo bảng Categories (Danh mục)
CREATE TABLE Categories (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(100) NOT NULL UNIQUE,
    color VARCHAR(7) NOT NULL -- Lưu mã màu HEX, ví dụ: #4F46E5
);

-- 3. Tạo bảng Tasks (Công việc)
CREATE TABLE Tasks (
    id INT IDENTITY(1,1) PRIMARY KEY,
    title NVARCHAR(200) NOT NULL,
    description NVARCHAR(MAX),
    category_id INT FOREIGN KEY REFERENCES Categories(id) ON DELETE SET NULL,
    priority VARCHAR(20) NOT NULL, -- LOW, MEDIUM, HIGH, CRITICAL
    status VARCHAR(50) NOT NULL,   -- TODO, IN_PROGRESS, REVIEW, DONE
    due_date DATETIME,
    created_at DATETIME DEFAULT GETDATE(),
    updated_at DATETIME DEFAULT GETDATE()
);

-- 4. Tạo bảng SubTasks (Công việc phụ/Checklist)
CREATE TABLE SubTasks (
    id INT IDENTITY(1,1) PRIMARY KEY,
    task_id INT FOREIGN KEY REFERENCES Tasks(id) ON DELETE CASCADE,
    title NVARCHAR(200) NOT NULL,
    is_done BIT DEFAULT 0
);

-- 5. Tạo bảng PomodoroSessions (Lịch sử Pomodoro để tính điểm hiệu suất)
CREATE TABLE PomodoroSessions (
    id INT IDENTITY(1,1) PRIMARY KEY,
    completed_at DATETIME DEFAULT GETDATE(),
    duration_minutes INT DEFAULT 25
);

-- 6. Chèn dữ liệu mẫu cho Categories (Preset Categories)
INSERT INTO Categories (name, color) VALUES 
(N'Học tập', '#4F46E5'),  -- Indigo
(N'Công việc', '#10B981'), -- Emerald
(N'Cá nhân', '#F59E0B'),  -- Amber
(N'Dự án', '#F43F5E');   -- Rose

-- 7. Chèn một số công việc mẫu (Sample Tasks)
DECLARE @HocTapId INT, @CongViecId INT, @CaNhanId INT, @DuAnId INT;
SELECT @HocTapId = id FROM Categories WHERE name = N'Học tập';
SELECT @CongViecId = id FROM Categories WHERE name = N'Công việc';
SELECT @CaNhanId = id FROM Categories WHERE name = N'Cá nhân';
SELECT @DuAnId = id FROM Categories WHERE name = N'Dự án';

-- Thêm công việc
INSERT INTO Tasks (title, description, category_id, priority, status, due_date) VALUES
(N'Thiết lập khung ứng dụng Smart Kanban', N'Tạo khung giao diện chính với Swing và FlatLaf, thiết lập Sidebar điều hướng.', @DuAnId, 'HIGH', 'IN_PROGRESS', DATEADD(day, 2, GETDATE())),
(N'Tìm hiểu về Java Swing & FlatLaf', N'Đọc tài liệu FlatLaf để thiết kế giao diện bo góc tròn, màu sắc gradient rực rỡ.', @HocTapId, 'MEDIUM', 'DONE', DATEADD(day, -1, GETDATE())),
(N'Cài đặt và cấu hình SQL Server', N'Đảm bảo SQL Server đang chạy và bật kết nối TCP/IP qua cổng 1433 mặc định.', @CongViecId, 'CRITICAL', 'TODO', DATEADD(day, 1, GETDATE())),
(N'Mua quà sinh nhật cho mẹ', N'Nghĩ quà ý nghĩa và đi mua vào cuối tuần này.', @CaNhanId, 'LOW', 'TODO', DATEADD(day, 4, GETDATE())),
(N'Viết tài liệu hướng dẫn sử dụng', N'Viết file hướng dẫn người dùng kết nối database và sử dụng bảng Kanban.', @DuAnId, 'LOW', 'REVIEW', DATEADD(day, 5, GETDATE()));

-- Thêm Checklist (Subtasks) cho Task "Thiết lập khung ứng dụng Smart Kanban"
DECLARE @TaskId INT;
SELECT @TaskId = id FROM Tasks WHERE title = N'Thiết lập khung ứng dụng Smart Kanban';

INSERT INTO SubTasks (task_id, title, is_done) VALUES
(@TaskId, N'Tạo lớp MainFrame chính', 1),
(@TaskId, N'Tích hợp thư viện giao diện FlatLaf', 1),
(@TaskId, N'Thiết kế Sidebar điều hướng', 0),
(@TaskId, N'Tạo các panel hiển thị', 0);
