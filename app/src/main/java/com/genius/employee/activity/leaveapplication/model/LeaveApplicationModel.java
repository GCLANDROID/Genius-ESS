package com.genius.employee.activity.leaveapplication.model;

public class LeaveApplicationModel {
    String leaveDate;
    String dayCount;
    String reason;
    String leaveType;
    String leaveApproveStatus;

    public LeaveApplicationModel(String leaveDate, String dayCount, String reason, String leaveType, String leaveApproveStatus) {
        this.leaveDate = leaveDate;
        this.dayCount = dayCount;
        this.reason = reason;
        this.leaveType = leaveType;
        this.leaveApproveStatus = leaveApproveStatus;
    }

    public String getLeaveDate() {
        return leaveDate;
    }

    public void setLeaveDate(String leaveDate) {
        this.leaveDate = leaveDate;
    }

    public String getDayCount() {
        return dayCount;
    }

    public void setDayCount(String dayCount) {
        this.dayCount = dayCount;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getLeaveType() {
        return leaveType;
    }

    public void setLeaveType(String leaveType) {
        this.leaveType = leaveType;
    }

    public String getLeaveApproveStatus() {
        return leaveApproveStatus;
    }

    public void setLeaveApproveStatus(String leaveApproveStatus) {
        this.leaveApproveStatus = leaveApproveStatus;
    }
}
