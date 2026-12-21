package model;

public class MotionSensor extends SmartDevice {
    private boolean motionDetected;

    public MotionSensor(String deviceId, String name, int roomId, boolean isEnabled, boolean motionDetected) {
        super(deviceId, name, roomId, isEnabled);
        this.motionDetected = motionDetected;
    }

    public boolean isMotionDetected() {
        return motionDetected;
    }

    public void setMotionDetected(boolean motionDetected) {
        if (this.isOn) {
            this.motionDetected = motionDetected;
        } else {
            this.motionDetected = false;
        }
    }

    @Override
    public void turnOn() {
        this.isOn = true; // Bật cảm biến
    }

    @Override
    public void turnOff() {
        this.isOn = false; // Tắt cảm biến
        this.motionDetected = false;
    }

    @Override
    public String getStatus() {
        if (!isOn) {
            return "Cảm biến ĐANG TẮT";
        }
        return motionDetected ? "CẢNH BÁO: PHÁT HIỆN CHUYỂN ĐỘNG!" : "Đang quét (Bình thường)";
    }

    @Override
    public String getDeviceType() {
        return "SENSOR";
    }
}
