package com.genius.employee.utility;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.model.DropDownListModel;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DayBreakdown {

    private static final int MAX_BREAKDOWN_DAYS = 60;

    private final Activity activity;
    private final LinearLayout llDailySessions;
    private final View layoutDayBreakdown;
    private final TextView tvTotalDaysBadge;

    private final List<DropDownListModel> sessionList = new ArrayList<>();
    private final List<DayItem> dayItems = new ArrayList<>();

    private String leaveTypeName = "";

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH);

    public DayBreakdown(
            Activity activity,
            LinearLayout llDailySessions,
            View layoutDayBreakdown,
            TextView tvTotalDaysBadge
    ) {
        this.activity = activity;
        this.llDailySessions = llDailySessions;
        this.layoutDayBreakdown = layoutDayBreakdown;
        this.tvTotalDaysBadge = tvTotalDaysBadge;

        dateFormat.setLenient(false);

        layoutDayBreakdown.setVisibility(View.GONE);
    }

    /**
     * Set session dropdown data received from API.
     */
    public void setSessions(List<DropDownListModel> sessions) {

        sessionList.clear();

        if (sessions != null) {
            sessionList.addAll(sessions);
        }

        rebuild();
    }

    /**
     * Set selected leave type.
     */
    public void setLeaveType(String leaveType) {

        leaveTypeName = leaveType == null ? "" : leaveType;

        rebuild();
    }

    /**
     * Rebuild the complete date breakdown.
     */
    public void rebuild() {

        llDailySessions.removeAllViews();
        dayItems.clear();

        String fromDateValue = getText(R.id.tvFromDate);
        String toDateValue = getText(R.id.tvToDate);

        if (fromDateValue.isEmpty() || toDateValue.isEmpty()) {
            layoutDayBreakdown.setVisibility(View.GONE);
            updateTotalDays(0);
            return;
        }

        Calendar fromDate = parseDate(fromDateValue);
        Calendar toDate = parseDate(toDateValue);

        if (fromDate == null || toDate == null) {
            layoutDayBreakdown.setVisibility(View.GONE);
            updateTotalDays(0);
           /* Toast.makeText(activity,
                    "Invalid date format.",
                    Toast.LENGTH_SHORT).show();*/
            return;
        }

        if (fromDate.after(toDate)) {
            layoutDayBreakdown.setVisibility(View.GONE);
            updateTotalDays(0);
            Toast.makeText(activity,
                    "From Date cannot be greater than To Date.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        long difference = (toDate.getTimeInMillis()
                - fromDate.getTimeInMillis())
                / (24L * 60L * 60L * 1000L);

        if (difference + 1 > MAX_BREAKDOWN_DAYS) {
            layoutDayBreakdown.setVisibility(View.GONE);
            updateTotalDays(0);
            Toast.makeText(activity,
                    "Maximum 60 days can be selected.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        layoutDayBreakdown.setVisibility(View.VISIBLE);

        Calendar currentDate = (Calendar) fromDate.clone();

        while (!currentDate.after(toDate)) {

            int dayOfWeek = currentDate.get(Calendar.DAY_OF_WEEK);

            String formattedDate = dateFormat.format(currentDate.getTime());

            boolean isWeekend = dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY;

            if (isWeekend) {
                addWeekendRow(formattedDate);
            } else {
                addWorkingDayRow(formattedDate);
            }

            currentDate.add(Calendar.DAY_OF_MONTH, 1);
        }

        calculateTotalDays();
    }

    /**
     * Add weekend row.
     */
    private void addWeekendRow(String formattedDate) {

        View row = LayoutInflater.from(activity).inflate(
                R.layout.item_leave_day_weekend,
                llDailySessions,
                false
        );

        TextView tvWeekendDate =
                row.findViewById(R.id.tvWeekendDate);

        tvWeekendDate.setText(formattedDate);

        llDailySessions.addView(row);
    }

    /**
     * Add working day row.
     */
    private void addWorkingDayRow(String formattedDate) {

        View row = LayoutInflater.from(activity).inflate(
                R.layout.item_leave_day_session,
                llDailySessions,
                false
        );

        TextView tvDayDate =
                row.findViewById(R.id.tvDayDate);

        TextView tvDayLeaveType =
                row.findViewById(R.id.tvDayLeaveType);

        LinearLayout btnDaySession =
                row.findViewById(R.id.btnDaySession);

        TextView tvDaySession =
                row.findViewById(R.id.tvDaySession);

        tvDayDate.setText(formattedDate);

        tvDayLeaveType.setText(
                leaveTypeName.isEmpty()
                        ? "Leave"
                        : leaveTypeName
        );

        DayItem dayItem = new DayItem();
        dayItem.date = formattedDate;

        DropDownListModel defaultSession = getDefaultSession();

        if (defaultSession != null) {

            dayItem.sessionId = defaultSession.getID();
            dayItem.sessionName = defaultSession.getName();

            tvDaySession.setText(defaultSession.getName());

        } else {

            tvDaySession.setText("Select Session");
        }

        dayItems.add(dayItem);

        btnDaySession.setOnClickListener(v -> {

            if (sessionList.isEmpty()) {
                Toast.makeText(activity,
                        "Session list is not available.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            showSessionDialog(
                    dayItem,
                    tvDaySession
            );
        });

        llDailySessions.addView(row);
    }

    /**
     * Show session selection dialog.
     */
    private void showSessionDialog(
            DayItem dayItem,
            TextView tvDaySession
    ) {

        String[] sessionNames = new String[sessionList.size()];

        for (int i = 0; i < sessionList.size(); i++) {
            sessionNames[i] = sessionList.get(i).getName();
        }

        new AlertDialog.Builder(activity)
                .setTitle("Select Session")
                .setItems(sessionNames, (dialog, position) -> {

                    DropDownListModel selectedSession =
                            sessionList.get(position);

                    dayItem.sessionId = selectedSession.getID();
                    dayItem.sessionName = selectedSession.getName();

                    tvDaySession.setText(
                            selectedSession.getName()
                    );

                    calculateTotalDays();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Get default session.
     *
     * Priority:
     * 1. Full Day (ID 1)
     * 2. Session name containing Full
     * 3. First available session
     */
    private DropDownListModel getDefaultSession() {

        if (sessionList.isEmpty()) {
            return null;
        }

        for (DropDownListModel session : sessionList) {
            if (session.getID() == 1) {
                return session;
            }
        }

        for (DropDownListModel session : sessionList) {

            String name = session.getName();

            if (name != null
                    && name.toLowerCase(Locale.ROOT).contains("full")) {
                return session;
            }
        }

        return sessionList.get(0);
    }

    /**
     * Calculate total leave days.
     *
     * Full Day = 1
     * First Half = 0.5
     * Second Half = 0.5
     * Weekend = 0
     */
    private void calculateTotalDays() {

        double totalDays = 0;

        for (DayItem item : dayItems) {

            if (item.sessionName == null
                    || item.sessionName.isEmpty()) {
                continue;
            }

            if (item.sessionId == 2
                    || item.sessionId == 3) {

                totalDays += 0.5;

            } else {

                String sessionName = item.sessionName.toLowerCase(
                        Locale.ROOT
                );

                if (sessionName.contains("half")) {
                    totalDays += 0.5;
                } else {
                    totalDays += 1;
                }
            }
        }

        updateTotalDays(totalDays);
    }

    /**
     * Update total days badge.
     */
    private void updateTotalDays(double totalDays) {

        String value;

        if (totalDays == (long) totalDays) {
            value = String.valueOf((long) totalDays);
        } else {
            value = String.format(
                    Locale.getDefault(),
                    "%.1f",
                    totalDays
            );
        }

        tvTotalDaysBadge.setText(value + " Days");
    }

    /**
     * Get TextView value from Activity.
     */
    private String getText(int viewId) {

        TextView textView = activity.findViewById(viewId);

        if (textView == null || textView.getText() == null) {
            return "";
        }

        return textView.getText().toString().trim();
    }

    /**
     * Parse dd-MM-yyyy date.
     */
    private Calendar parseDate(String value) {

        try {

            Date date = dateFormat.parse(value);

            if (date == null) {
                return null;
            }

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);

            normalizeDate(calendar);

            return calendar;

        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * Remove time information from Calendar.
     */
    private void normalizeDate(Calendar calendar) {

        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }

    /**
     * Get selected day details.
     * Can be used later when submitting the leave application.
     */
    public List<DayItem> getDayItems() {
        return new ArrayList<>(dayItems);
    }

    public List<Long> getDayItemIDs() {
        ArrayList<Long> arrayIDs = new ArrayList<>();
        for (DayItem d: getDayItems()) {
            arrayIDs.add(d.sessionId);
        }
        return arrayIDs;
    }

    /**
     * Individual day details.
     */
    public static class DayItem {

        public String date;
        public long sessionId;
        public String sessionName;

        public String getDate() {
            return date;
        }

        public long getSessionId() {
            return sessionId;
        }

        public String getSessionName() {
            return sessionName;
        }
    }
}
