package com.genius.employee.activity.leaveapplication.model;

public class LeaveDetailsModel {
    String Date;
    String LeaveType;
    String Session;
    String Status;

    public LeaveDetailsModel(String date, String leaveType, String session, String status) {
        Date = date;
        LeaveType = leaveType;
        Session = session;
        Status = status;
    }

    public String getDate() {
        return Date;
    }

    public void setDate(String date) {
        Date = date;
    }

    public String getLeaveType() {
        return LeaveType;
    }

    public void setLeaveType(String leaveType) {
        LeaveType = leaveType;
    }

    public String getSession() {
        return Session;
    }

    public void setSession(String session) {
        Session = session;
    }

    public String getStatus() {
        return Status;
    }

    public void setStatus(String status) {
        Status = status;
    }
}
