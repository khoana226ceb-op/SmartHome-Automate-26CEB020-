package model;

public class SmartLight extends SmartDevice {
    private int brightness; // Độ sáng từ 0 đến 100%

    public SmartLight(String deviceId, String name, int roomId, boolean isOn, int brightness) {
        super(deviceId, name, roomId, isOn);
        setBrightness(brightness);
    }

    public int getBrightness() {
        return brightness;
    }

    public void setBrightness(int brightness) {
        if (brightness < 0) {
            this.brightness = 0;
        } else if (brightness > 100) {
            this.brightness = 100;
        } else {
            this.brightness = brightness;
        }
        this.isOn = (this.brightness > 0);
    }

    @Override
    public void turnOn() {
        this.isOn = true;
        if (this.brightness == 0) {
            this.brightness = 50; // Mặc định sáng 50% khi bật
        }
    }

    @Override
    public void turnOff() {
        this.isOn = false;
        this.brightness = 0;
    }

    @Override
    public String getStatus() {
        return isOn ? "Đang BẬT (Độ sáng: " + brightness + "%)" : "Đang TẮT";
    }

    @Override
    public String getDeviceType() {
        return "LIGHT";
    }
}
