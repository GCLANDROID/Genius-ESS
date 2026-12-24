package com.genius.employee.activity.leaveapplication.model;

public class AllApplicationModel {
    String employeeName,empId,applicationType,fromDate,toDate,applicationStatus,appliedDate;

    public AllApplicationModel(String employeeName, String empId, String applicationType, String fromDate, String toDate, String applicationStatus, String appliedDate) {
        this.employeeName = employeeName;
        this.empId = empId;
        this.applicationType = applicationType;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.applicationStatus = applicationStatus;
        this.appliedDate = appliedDate;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getEmpId() {
        return empId;
    }

    public void setEmpId(String empId) {
        this.empId = empId;
    }

    public String getApplicationType() {
        return applicationType;
    }

    public void setApplicationType(String applicationType) {
        this.applicationType = applicationType;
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

    public String getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(String applicationStatus) {
        this.applicationStatus = applicationStatus;
    }

    public String getTvAppliedDate() {
        return appliedDate;
    }

    public void setTvAppliedDate(String appliedDate) {
        this.appliedDate = appliedDate;
    }
}
