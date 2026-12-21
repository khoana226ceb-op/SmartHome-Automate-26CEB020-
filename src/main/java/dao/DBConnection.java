package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=smart_home_db;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "javauser"; // Tên tài khoản của bản thân
    private static final String PASSWORD = "12345"; // Mật khẩu của tài khoản SQL Server của bản thân

    //phục vụ cho mục đích chỉnh sửa và giải thích
    public static String getUSER()
    {
        return USER;
    }
    public static String getPASSWORD()
    {
        return PASSWORD;
    }

    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.err.println("Không tìm thấy Driver SQL Server! Hãy kiểm tra lại pom.xml.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Lỗi kết nối SQL Server! Kiểm tra lại cổng 1433, TCP/IP và tài khoản "+getUSER()+" .");
            e.printStackTrace();
        }
        return conn;
    }

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
