package com.genius.employee.activity.leaveapplication.model;

public class LeaveViewDetailsModel {
    public String LeaveDate;
    public String LookUpName;
    public String LeaveTypeName;
    public String Applystatus;
    public String FromTime;
    public String ToTime;
    public String FromSession;
    public String ToSession;
    public String compoffrespectiveDate;

    public LeaveViewDetailsModel(String LeaveDate, String LookUpName, String LeaveTypeName, String Applystatus, String FromTime, String ToTime, String FromSession, String ToSession, String compoffrespectiveDate) {
        this.LeaveDate = LeaveDate;
        this.LookUpName = LookUpName;
        this.LeaveTypeName = LeaveTypeName;
        this.Applystatus = Applystatus;
        this.FromTime = FromTime;
        this.ToTime = ToTime;
        this.FromSession = FromSession;
        this.ToSession = ToSession;
        this.compoffrespectiveDate = compoffrespectiveDate;
    }
}
