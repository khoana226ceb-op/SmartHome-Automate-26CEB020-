
package dao;

import model.Room;
import java.sql.*;
import java.util.ArrayList;

public class RoomDAO {

    // 1. Lấy danh sách tất cả phòng
    public ArrayList<Room> getAllRooms() {

        ArrayList<Room> list = new ArrayList<>();

        String sql = "SELECT * FROM rooms ORDER BY room_id ASC";

        Connection conn = DBConnection.getConnection();

        if (conn == null) {
            return list;
        }

        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Room r = new Room(
                        rs.getInt("room_id"),
                        rs.getString("room_name"),
                        rs.getString("description")
                );

                list.add(r);
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {
            e.printStackTrace();

        } finally {
            DBConnection.closeConnection(conn);
        }

        return list;
    }


    // 2. Thêm phòng mới
    public boolean insertRoom(String roomName, String description) {

        String sql = "INSERT INTO rooms (room_name, description) VALUES (?, ?)";

        Connection conn = DBConnection.getConnection();

        if (conn == null) {
            return false;
        }

        try {
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, roomName);
            ps.setString(2, description);

            int result = ps.executeUpdate();

            ps.close();

            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;

        } finally {
            DBConnection.closeConnection(conn);
        }
    }


    // 3. Cập nhật thông tin phòng
    public boolean updateRoom(int roomId, String roomName, String description) {

        String sql = "UPDATE rooms SET room_name = ?, description = ? WHERE room_id = ?";

        Connection conn = DBConnection.getConnection();

        if (conn == null) {
            return false;
        }

        try {
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, roomName);
            ps.setString(2, description);
            ps.setInt(3, roomId);

            int result = ps.executeUpdate();

            ps.close();

            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;

        } finally {
            DBConnection.closeConnection(conn);
        }
    }


    // 4. Kiểm tra phòng có thiết bị hay không
    public boolean hasDevices(int roomId) {

        String sql = "SELECT COUNT(*) FROM devices WHERE room_id = ?";

        Connection conn = DBConnection.getConnection();

        if (conn == null) {
            return true;
        }

        try {
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, roomId);

            ResultSet rs = ps.executeQuery();

            boolean hasDevice = false;

            if (rs.next()) {
                hasDevice = rs.getInt(1) > 0;
            }

            rs.close();
            ps.close();

            return hasDevice;

        } catch (SQLException e) {
            e.printStackTrace();

            // Không xóa phòng nếu chưa kiểm tra được database
            return true;

        } finally {
            DBConnection.closeConnection(conn);
        }
    }


    // 5. Xóa phòng
    public boolean deleteRoom(int roomId) {

        String sql = "DELETE FROM rooms WHERE room_id = ?";

        Connection conn = DBConnection.getConnection();

        if (conn == null) {
            return false;
        }

        try {
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, roomId);

            int result = ps.executeUpdate();

            ps.close();

            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;

        } finally {
            DBConnection.closeConnection(conn);
        }
    }
}
