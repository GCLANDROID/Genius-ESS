package com.genius.employee.activity.leaveapplication.model;


import android.graphics.Color;

public class ViewLeaveItemModel {
    public String LeaveTypeID;
    public String LeaveTypeFullName;
    public String ApplyDate;
    public String startDate;
    public String EndDate;
    public String NofoDays;
    public String Reason;
    public String LeaveSts;
    public String EmployeeLeaveApplyID;

    public int accentColor;
    public int pastelBackgroundColor;
    public int textColor;

    public ViewLeaveItemModel(String LeaveTypeID, String LeaveTypeFullName,String ApplyDate, String startDate, String EndDate, String NofoDays, String Reason, String LeaveSts, String EmployeeLeaveApplyID, int accentColor, int pastelBackgroundColor, int textColor) {
        this.LeaveTypeID = LeaveTypeID;
        this.LeaveTypeFullName = LeaveTypeFullName;
        this.ApplyDate = ApplyDate;
        this.startDate = startDate;
        this.EndDate = EndDate;
        this.NofoDays = NofoDays;
        this.Reason = Reason;
        this.LeaveSts = LeaveSts;
        this.EmployeeLeaveApplyID = EmployeeLeaveApplyID;
        this.accentColor = accentColor;
        this.pastelBackgroundColor = pastelBackgroundColor;
        this.textColor = textColor;
    }
}