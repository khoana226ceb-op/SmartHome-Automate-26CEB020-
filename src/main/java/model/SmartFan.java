package model;

public class SmartFan extends SmartDevice {
    private int speed; // Tốc độ từ mức 1 đến mức 3

    public SmartFan(String deviceId, String name, int roomId, boolean isOn, int speed) {
        super(deviceId, name, roomId, isOn);
        setSpeed(speed);
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        if (speed < 1) {
            this.speed = 1;
        } else if (speed > 3) {
            this.speed = 3;
        } else {
            this.speed = speed;
        }
    }

    @Override
    public void turnOn() {
        this.isOn = true;
        if (this.speed < 1 || this.speed > 3) {
            this.speed = 1;
        }
    }

    @Override
    public void turnOff() {
        this.isOn = false;
    }

    @Override
    public String getStatus() {
        return isOn ? "Đang QUAY (Tốc độ: Mức " + speed + ")" : "Đang TẮT";
    }

    @Override
    public String getDeviceType() {
        return "FAN";
    }
}
