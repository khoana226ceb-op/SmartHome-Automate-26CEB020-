package model;

public class SmartAirConditioner extends SmartDevice {
    private int temperature; // Nhiệt độ từ 16 đến 30 độ C

    public SmartAirConditioner(String deviceId, String name, int roomId, boolean isOn, int temperature) {
        super(deviceId, name, roomId, isOn);
        setTemperature(temperature);
    }

    public int getTemperature() {
        return temperature;
    }

    public void setTemperature(int temperature) {
        if (temperature < 16) {
            this.temperature = 16;
        } else if (temperature > 30) {
            this.temperature = 30;
        } else {
            this.temperature = temperature;
        }
    }

    @Override
    public void turnOn() {
        this.isOn = true;
    }

    @Override
    public void turnOff() {
        this.isOn = false;
    }

    @Override
    public String getStatus() {
        return isOn ? "Đang LÀM LẠNH (" + temperature + "°C)" : "Đang TẮT (Cài đặt: " + temperature + "°C)";
    }

    @Override
    public String getDeviceType() {
        return "AC";
    }
}
