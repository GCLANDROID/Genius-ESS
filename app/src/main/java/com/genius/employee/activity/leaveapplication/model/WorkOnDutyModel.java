package com.genius.employee.activity.leaveapplication.model;

public class WorkOnDutyModel {
    String workType;
    String fromDate,toDate;
    String statusType;

    public WorkOnDutyModel(String workType, String fromDate, String toDate, String statusType) {
        this.workType = workType;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.statusType = statusType;
    }

    public String getWorkType() {
        return workType;
    }

    public void setWorkType(String workType) {
        this.workType = workType;
    }

    public String getFromDate() {
        return fromDate;
    }

    public void setFromDate(String fromDate) {
        this.fromDate = fromDate;
    }

    public String getToDate() {
        return toDate;
    }

    public void setToDate(String toDate) {
        this.toDate = toDate;
    }

    public String getStatusType() {
        return statusType;
    }

    public void setStatusType(String statusType) {
        this.statusType = statusType;
    }
}
