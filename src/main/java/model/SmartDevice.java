package model;

public abstract class SmartDevice {
    // Tính đóng gói (Encapsulation)
    private String deviceId;
    private String name;
    private int roomId;
    private String roomName;
    protected boolean isOn;

    public SmartDevice(String deviceId, String name, int roomId, boolean isOn) {
        this.deviceId = deviceId;
        this.name = name;
        this.roomId = roomId;
        this.isOn = isOn;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public boolean isOn() {
        return isOn;
    }

    public void setOn(boolean on) {
        isOn = on;
    }

    // Tính trừu tượng (Abstraction): 4 phương thức abstract bắt buộc lớp con phải cài đặt
    public abstract void turnOn();
    public abstract void turnOff();
    public abstract String getStatus();
    public abstract String getDeviceType();
}
