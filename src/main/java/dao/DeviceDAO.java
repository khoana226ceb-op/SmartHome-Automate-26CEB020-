package dao;

import model.*;
import java.sql.*;
import java.util.ArrayList;

public class DeviceDAO {

    public ArrayList<SmartDevice> getDevices(int filterRoomId, String keyword) {
        ArrayList<SmartDevice> list = new ArrayList<>();
        String sql = "SELECT d.*, r.room_name FROM devices d JOIN rooms r ON d.room_id = r.room_id WHERE 1=1";

        if (filterRoomId > 0) {
            sql += " AND d.room_id = ?";
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql += " AND (d.device_name LIKE ? OR d.device_id LIKE ?)";
        }

        Connection conn = DBConnection.getConnection();
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            int paramIndex = 1;
            if (filterRoomId > 0) {
                ps.setInt(paramIndex++, filterRoomId);
            }
            if (keyword != null && !keyword.trim().isEmpty()) {
                ps.setString(paramIndex++, "%" + keyword.trim() + "%");
                ps.setString(paramIndex++, "%" + keyword.trim() + "%");
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String id = rs.getString("device_id");
                String name = rs.getString("device_name");
                String type = rs.getString("device_type");
                int roomId = rs.getInt("room_id");
                String roomName = rs.getString("room_name");
                boolean isActive = rs.getBoolean("is_active");

                SmartDevice device = null;
                switch (type) {
                    case "LIGHT":
                        device = new SmartLight(id, name, roomId, isActive, rs.getInt("brightness"));
                        break;
                    case "FAN":
                        device = new SmartFan(id, name, roomId, isActive, rs.getInt("fan_speed"));
                        break;
                    case "AC":
                        device = new SmartAirConditioner(id, name, roomId, isActive, rs.getInt("temperature"));
                        break;
                    case "LOCK":
                        device = new SmartDoorLock(id, name, roomId, rs.getBoolean("is_locked"));
                        break;
                    case "SENSOR":
                        device = new MotionSensor(id, name, roomId, isActive, rs.getBoolean("motion_detected"));
                        break;
                }

                if (device != null) {
                    device.setRoomName(roomName);
                    list.add(device);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return list;
    }

    public boolean insertDevice(SmartDevice d) {
        String sql = "INSERT INTO devices (device_id, device_name, device_type, room_id, is_active, brightness, fan_speed, temperature, is_locked, motion_detected) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, d.getDeviceId());
            ps.setString(2, d.getName());
            ps.setString(3, d.getDeviceType());
            ps.setInt(4, d.getRoomId());
            ps.setBoolean(5, d.isOn());

            ps.setNull(6, Types.INTEGER);
            ps.setNull(7, Types.INTEGER);
            ps.setNull(8, Types.INTEGER);
            ps.setNull(9, Types.BOOLEAN);
            ps.setNull(10, Types.BOOLEAN);

            if (d instanceof SmartLight) {
                ps.setInt(6, ((SmartLight) d).getBrightness());
            } else if (d instanceof SmartFan) {
                ps.setInt(7, ((SmartFan) d).getSpeed());
            } else if (d instanceof SmartAirConditioner) {
                ps.setInt(8, ((SmartAirConditioner) d).getTemperature());
            } else if (d instanceof SmartDoorLock) {
                ps.setBoolean(9, ((SmartDoorLock) d).isLocked());
            } else if (d instanceof MotionSensor) {
                ps.setBoolean(10, ((MotionSensor) d).isMotionDetected());
            }

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    public boolean updateDevice(SmartDevice d) {
        String sql = "UPDATE devices SET device_name=?, room_id=?, is_active=?, brightness=?, fan_speed=?, temperature=?, is_locked=?, motion_detected=? " +
                "WHERE device_id=?";
        Connection conn = DBConnection.getConnection();
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, d.getName());
            ps.setInt(2, d.getRoomId());
            ps.setBoolean(3, d.isOn());

            if (d instanceof SmartLight) {
                ps.setInt(4, ((SmartLight) d).getBrightness());
                ps.setNull(5, Types.INTEGER);
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.BOOLEAN);
                ps.setNull(8, Types.BOOLEAN);
            } else if (d instanceof SmartFan) {
                ps.setNull(4, Types.INTEGER);
                ps.setInt(5, ((SmartFan) d).getSpeed());
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.BOOLEAN);
                ps.setNull(8, Types.BOOLEAN);
            } else if (d instanceof SmartAirConditioner) {
                ps.setNull(4, Types.INTEGER);
                ps.setNull(5, Types.INTEGER);
                ps.setInt(6, ((SmartAirConditioner) d).getTemperature());
                ps.setNull(7, Types.BOOLEAN);
                ps.setNull(8, Types.BOOLEAN);
            } else if (d instanceof SmartDoorLock) {
                ps.setNull(4, Types.INTEGER);
                ps.setNull(5, Types.INTEGER);
                ps.setNull(6, Types.INTEGER);
                ps.setBoolean(7, ((SmartDoorLock) d).isLocked());
                ps.setNull(8, Types.BOOLEAN);
            } else if (d instanceof MotionSensor) {
                ps.setNull(4, Types.INTEGER);
                ps.setNull(5, Types.INTEGER);
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.BOOLEAN);
                ps.setBoolean(8, ((MotionSensor) d).isMotionDetected());
            }

            ps.setString(9, d.getDeviceId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    public boolean deleteDevice(String deviceId) {
        String sql = "DELETE FROM devices WHERE device_id = ?";
        Connection conn = DBConnection.getConnection();
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, deviceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }
}
