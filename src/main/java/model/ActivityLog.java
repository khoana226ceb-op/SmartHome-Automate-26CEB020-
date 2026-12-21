package model;

import java.sql.Timestamp;

public class ActivityLog {
    private int logId;
    private String deviceId;
    private String action;
    private String details;
    private Timestamp createdAt;

    public ActivityLog() {
    }

    public ActivityLog(String deviceId, String action, String details) {
        this.deviceId = deviceId;
        this.action = action;
        this.details = details;
    }

    public int getLogId() {
        return logId;
    }

    public void setLogId(int logId) {
        this.logId = logId;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
