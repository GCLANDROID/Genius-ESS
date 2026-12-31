package com.genius.employee.activity.leaveapplication.model;

import android.widget.TextView;

import java.util.Date;

public class LeaveDayEntry {
    Date date;
    boolean isWeekend;
    DropDownListModel session;
    TextView leaveTypeLabel;
    TextView sessionLabel;

    public LeaveDayEntry(Date date, boolean isWeekend, DropDownListModel session, TextView leaveTypeLabel, TextView sessionLabel) {
        this.date = date;
        this.isWeekend = isWeekend;
        this.session = session;
        this.leaveTypeLabel = leaveTypeLabel;
        this.sessionLabel = sessionLabel;
    }
}
