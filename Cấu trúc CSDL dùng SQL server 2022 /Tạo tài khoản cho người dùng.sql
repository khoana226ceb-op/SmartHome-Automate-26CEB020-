USE smart_home_db;
GO

-- 1. Xóa login cũ nếu đã tồn tại để tạo lại cho chuẩn
IF EXISTS (SELECT * FROM sys.server_principals WHERE name = N'javauser')
    DROP LOGIN javauser;
GO

-- 2. Tạo tài khoản javauser với mật khẩu 12345 (Tắt bắt buộc đổi mật khẩu)
CREATE LOGIN javauser WITH PASSWORD = N'12345', CHECK_POLICY = OFF;
GO

-- 3. Cấp quyền truy cập và toàn quyền đọc/ghi trên database smart_home_db


IF EXISTS (SELECT * FROM sys.database_principals WHERE name = N'javauser')
    DROP USER javauser;
GO

CREATE USER javauser FOR LOGIN javauser;
ALTER ROLE db_owner ADD MEMBER javauser;
GO
