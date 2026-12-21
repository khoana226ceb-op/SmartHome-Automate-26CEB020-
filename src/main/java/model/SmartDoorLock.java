package model;

public class SmartDoorLock extends SmartDevice {
    private boolean isLocked; // true: Đã khóa, false: Đang mở

    public SmartDoorLock(String deviceId, String name, int roomId, boolean isLocked) {
        super(deviceId, name, roomId, true);
        this.isLocked = isLocked;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void setLocked(boolean locked) {
        isLocked = locked;
    }

    @Override
    public void turnOn() {
        this.isLocked = true; // Khóa cửa
    }

    @Override
    public void turnOff() {
        this.isLocked = false; // Mở khóa cửa
    }

    @Override
    public String getStatus() {
        return isLocked ? "ĐÃ KHÓA (An toàn)" : "CẢNH BÁO: CỬA ĐANG MỞ!";
    }

    @Override
    public String getDeviceType() {
        return "LOCK";
    }
}
