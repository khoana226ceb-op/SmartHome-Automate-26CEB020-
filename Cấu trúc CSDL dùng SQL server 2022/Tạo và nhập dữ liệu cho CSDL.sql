-- 1. Tạo Database (Kiểm tra nếu chưa tồn tại thì tạo mới)
/*IF NOT EXISTS (SELECT * FROM sys.databases WHERE name = 'smart_home_db')
BEGIN
    CREATE DATABASE smart_home_db;
END
GO

USE smart_home_db;
GO
*/
-- 2. Tạo bảng rooms (Quản lý phòng)
CREATE TABLE rooms (
    room_id INT IDENTITY(1,1) PRIMARY KEY,
    room_name NVARCHAR(100) NOT NULL,
    description NVARCHAR(255)
);
GO

-- 3. Tạo bảng devices (Quản lý 5 loại thiết bị)
CREATE TABLE devices (
    device_id VARCHAR(20) PRIMARY KEY,
    device_name NVARCHAR(100) NOT NULL,
    device_type VARCHAR(50) NOT NULL, -- 'LIGHT', 'FAN', 'AC', 'LOCK', 'SENSOR'
    room_id INT NOT NULL,
    is_active BIT DEFAULT 0,          -- 0: FALSE, 1: TRUE
    brightness INT DEFAULT NULL,      -- Riêng cho SmartLight (0 - 100)
    fan_speed INT DEFAULT NULL,       -- Riêng cho SmartFan (1 - 3)
    temperature INT DEFAULT NULL,     -- Riêng cho SmartAirConditioner (16 - 30)
    is_locked BIT DEFAULT NULL,       -- Riêng cho SmartDoorLock (1: Khóa, 0: Mở)
    motion_detected BIT DEFAULT NULL, -- Riêng cho MotionSensor (1: Có, 0: Không)
    CONSTRAINT FK_Devices_Rooms FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE
);
GO

-- 4. Tạo bảng activity_logs (Lịch sử hoạt động)
CREATE TABLE activity_logs (
    log_id INT IDENTITY(1,1) PRIMARY KEY,
    device_id VARCHAR(20) NOT NULL,
    action NVARCHAR(100) NOT NULL,
    details NVARCHAR(255),
    created_at DATETIME DEFAULT GETDATE(),
    CONSTRAINT FK_Logs_Devices FOREIGN KEY (device_id) REFERENCES devices(device_id) ON DELETE CASCADE
);
GO

-- 5. Thêm dữ liệu mẫu cho bảng rooms (Bắt buộc có chữ N trước chuỗi tiếng Việt)
INSERT INTO rooms (room_name, description) VALUES 
(N'Phòng Khách', N'Khu vực sinh hoạt chung tầng 1'),
(N'Phòng Ngủ Master', N'Phòng ngủ chính tầng 2'),
(N'Nhà Bếp', N'Khu vực nấu ăn và bàn ăn'),
(N'Cổng Chính', N'Khu vực cửa ra vào bên ngoài');
GO

-- 6. Thêm dữ liệu mẫu cho 5 loại thiết bị (Dùng 1 thay cho TRUE, 0 thay cho FALSE)
INSERT INTO devices (device_id, device_name, device_type, room_id, is_active, brightness, fan_speed, temperature, is_locked, motion_detected) VALUES
('DEV01', N'Đèn chùm phòng khách', 'LIGHT', 1, 1, 80, NULL, NULL, NULL, NULL),
('DEV02', N'Quạt trần Panasonic', 'FAN', 1, 1, NULL, 2, NULL, NULL, NULL),
('DEV03', N'Điều hòa Daikin Inverter', 'AC', 2, 0, NULL, NULL, 25, NULL, NULL),
('DEV04', N'Khóa vân tay cửa chính', 'LOCK', 4, 1, NULL, NULL, NULL, 1, NULL),
('DEV05', N'Cảm biến hành lang bếp', 'SENSOR', 3, 1, NULL, NULL, NULL, NULL, 0);
GO

-- 7. Thêm một vài lịch sử mẫu
INSERT INTO activity_logs (device_id, action, details) VALUES
('DEV01', N'BẬT THIẾT BỊ', N'Bật đèn chùm phòng khách, độ sáng 80%'),
('DEV04', N'KHÓA CỬA', N'Khóa cửa chính tự động');
GO

-- 8. Các câu lệnh kiểm tra dữ liệu
SELECT * FROM rooms;
SELECT d.*, r.room_name FROM devices d JOIN rooms r ON d.room_id = r.room_id;
SELECT * FROM activity_logs ORDER BY created_at DESC;
GO
