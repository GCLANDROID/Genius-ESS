
package com.genius.employee.activity.leaveapplication;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.genius.employee.Loader.CustomLoader;
import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.adapter.WorkAndDutyAdapter;

import com.genius.employee.activity.leaveapplication.model.DropDownListModel;
import com.genius.employee.activity.leaveapplication.model.WorkAndDutyItem;
import com.genius.employee.utility.APi;
import com.genius.employee.utility.Pref;
import com.genius.employee.utility.ShowDialog;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class WorkAndOnDutyActivity extends AppCompatActivity {

    private static final String TAG = "WorkAndOnDutyActivity";

    private static final String FILTER_ALL = "All Requests";
    private static final String TYPE_WFH = "Work From Home";
    private static final String TYPE_TOUR = "Tour";
    private static final String TYPE_ON_DUTY = "On Duty";

    // Existing layout views
    private TextView tvTotalCount;
    private TextView tvCountWFH;
    private TextView tvCountTour;
    private TextView tvCountOnDuty;
    private TextView tvSelectedFilter;

    private LinearLayout statWFH;
    private LinearLayout statTour;
    private LinearLayout statOnDuty;

    private TextView chipFromDate;
    private TextView chipToDate;
    private TextView chipType;
    private TextView chipStatus;

    private TextView activeChip;

    private RecyclerView rvWorkDuty;
    private View btnBack;
    private View layoutDropdown;
    private View btnApplyWorkDuty;

    // Helpers
    private Pref pref;
    private WorkAndDutyAdapter adapter;

    private final ArrayList<WorkAndDutyItem> allItems = new ArrayList<>();
    private final ArrayList<WorkAndDutyItem> filteredItems = new ArrayList<>();
    private final ArrayList<DropDownListModel> dropDownList = new ArrayList<>();

    private String selectedFilterType = FILTER_ALL;
    private long selectedLookUpTypeID = 0;

    private boolean hasLoadedOnce = false;

    private final SimpleDateFormat apiDateFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);

    private final SimpleDateFormat displayDateFmt = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);

    private final SimpleDateFormat monthYearFmt = new SimpleDateFormat("MMM yyyy", Locale.ENGLISH);

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.parseColor("#093C9B"));
        setContentView(R.layout.activity_work_duty);

        apiDateFmt.setLenient(false);

        pref = new Pref(this);

        initViews();
        setClickListeners();

        // Load lookup types first, then load the request list.
        getDropDownList(true);
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Refresh only after the initial API load.
        if (hasLoadedOnce) {
            getAllListWorkAndDuty(false);
        }
    }

    // --------------------------------------------------
    // INITIALIZE VIEWS
    // --------------------------------------------------

    private void initViews() {

        btnBack = findViewById(R.id.btnBack);

        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvCountWFH = findViewById(R.id.tvCountWFH);
        tvCountTour = findViewById(R.id.tvCountTour);
        tvCountOnDuty = findViewById(R.id.tvCountOnDuty);
        tvSelectedFilter = findViewById(R.id.tvSelectedFilter);

        statWFH = findViewById(R.id.statWFH);
        statTour = findViewById(R.id.statTour);
        statOnDuty = findViewById(R.id.statOnDuty);

        layoutDropdown = findViewById(R.id.layoutDropdown);

        chipFromDate = findViewById(R.id.chipFromDate);
        chipToDate = findViewById(R.id.chipToDate);
        chipType = findViewById(R.id.chipType);
        chipStatus = findViewById(R.id.chipStatus);

        rvWorkDuty = findViewById(R.id.rvWorkDuty);
        btnApplyWorkDuty = findViewById(R.id.btnApplyWorkDuty);

        rvWorkDuty.setLayoutManager(new LinearLayoutManager(this));

        adapter = new WorkAndDutyAdapter(filteredItems, item -> {

            String employeeLine = "";

            if (item.employeeName != null && !item.employeeName.trim().isEmpty()) {

                employeeLine = item.employeeName + "\n";
            }

            String message = item.type + " (#" + item.requestID + ")\n" + employeeLine + item.fromDate + " to " + item.toDate + "\n" + "Duration: " + item.durationText + "\n" + "Status: " + item.status;

            showAlert(message);
        });

        rvWorkDuty.setAdapter(adapter);

        updateSummaryCounts();
        applyFilter(FILTER_ALL, 0, false);
    }

    // --------------------------------------------------
    // CLICK LISTENERS
    // --------------------------------------------------

    private void setClickListeners() {

        btnBack.setOnClickListener(v -> finish());

        statWFH.setOnClickListener(v -> toggleStatFilter(v, TYPE_WFH));

        statTour.setOnClickListener(v -> toggleStatFilter(v, TYPE_TOUR));

        statOnDuty.setOnClickListener(v -> toggleStatFilter(v, TYPE_ON_DUTY));

        layoutDropdown.setOnClickListener(v -> showFilterDialog());

        View.OnClickListener chipListener = v -> {

            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);

            TextView clicked = (TextView) v;

            activeChip = activeChip == clicked ? null : clicked;

            updateChipStyles();

            Toast.makeText(this, clicked.getText() + " filter selected.", Toast.LENGTH_SHORT).show();
        };

        chipFromDate.setOnClickListener(chipListener);
        chipToDate.setOnClickListener(chipListener);
        chipType.setOnClickListener(chipListener);
        chipStatus.setOnClickListener(chipListener);

        btnApplyWorkDuty.setOnClickListener(v -> {

            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);

            Intent intent = new Intent(WorkAndOnDutyActivity.this, WorkAndOnDutyApplicationActivity.class);

            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

            startActivity(intent);
        });
    }

    // --------------------------------------------------
    // API: LOOKUP TYPES
    // --------------------------------------------------

    private void getDropDownList(boolean fetchListAfter) {

        CustomLoader.show(this, "Please wait...");

        AndroidNetworking.get(APi.GET_ALL_LOOK_UP_TYPE).addQueryParameter("LookUpTypeID", "6").setPriority(Priority.HIGH).build().getAsJSONObject(new JSONObjectRequestListener() {

            @Override
            public void onResponse(JSONObject response) {
                try {
                    Log.e(TAG, "GET_ALL_LOOK_UP_TYPE: " + response.toString(4));
                    if (!response.optBoolean("responseStatus", false)) {
                        CustomLoader.dismiss();
                        String message = response.optString("responseText", "Failed to load work and duty types.");
                        showAlert(message);
                        return;
                    }

                    dropDownList.clear();

                    dropDownList.add(new DropDownListModel(FILTER_ALL, 0));

                    JSONArray responseData = response.optJSONArray("responseData");

                    if (responseData != null) {

                        for (int i = 0; i < responseData.length(); i++) {
                            JSONObject item = responseData.optJSONObject(i);
                            if (item == null) continue;
                            long id = item.optLong("ID");
                            String name = item.optString("Name", "").trim();
                            if (!name.isEmpty()) {
                                dropDownList.add(new DropDownListModel(name, id));
                            }
                        }
                    }

                    if (fetchListAfter) {
                        getAllListWorkAndDuty(true);
                    } else {
                        CustomLoader.dismiss();
                    }

                } catch (Exception e) {
                    CustomLoader.dismiss();
                    Log.e(TAG, "GET_ALL_LOOK_UP_TYPE_EXCEPTION", e);
                    showAlert("Unable to load request types.");
                }
            }

            @Override
            public void onError(ANError error) {
                CustomLoader.dismiss();
                Log.e(TAG, "GET_ALL_LOOK_UP_TYPE_ERROR: " + error.getErrorBody());
                showAlert(APi.ERROR_MESSAGE);
            }
        });
    }

    // --------------------------------------------------
    // API: WORK AND DUTY REQUEST LIST
    // --------------------------------------------------

    private void getAllListWorkAndDuty(boolean loaderAlreadyShowing) {

        String employeeID = pref.getSecureEmpId();

        if (employeeID == null || employeeID.trim().isEmpty()) {

            CustomLoader.dismiss();
            showAlert("Employee ID not found.");
            return;
        }

        if (!loaderAlreadyShowing) {
            CustomLoader.show(this, "Loading...");
        }

        AndroidNetworking.get(APi.GET_ALL_LIST_WORK_AND_DUTY)
                .addQueryParameter("EmployeeID", employeeID.trim())
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {

            @Override
            public void onResponse(JSONObject response) {

                CustomLoader.dismiss();

                try {

                    Log.e(TAG, "GET_ALL_LIST_WORK_AND_DUTY: " + response.toString(4));

                    if (!response.optBoolean("responseStatus", false)) {

                        String message = response.optString("responseText", "Failed to load work and duty list.");

                        showAlert(message);
                        return;
                    }

                    allItems.clear();

                    JSONArray responseData = response.optJSONArray("responseData");

                    if (responseData != null) {

                        for (int i = 0; i < responseData.length(); i++) {

                            JSONObject row = responseData.optJSONObject(i);

                            if (row == null) continue;

                            int requestID = row.optInt("WorkAndDutyRequestID", 0);

                            String employeeName = row.optString("EmployeeName", "").trim();

                            String rawFrom = row.optString("frmDate", "").trim();

                            String rawTo = row.optString("ToDate", "").trim();

                            String typeName = row.optString("TypeName", "").trim();

                            String status = row.optString("LeaveStatus", "").trim();

                            Date fromDate = parseAPIDate(rawFrom);
                            Date toDate = parseAPIDate(rawTo);

                            String displayFrom = fromDate != null ? displayDateFmt.format(fromDate) : (rawFrom.isEmpty() ? "—" : rawFrom);

                            String displayTo = toDate != null ? displayDateFmt.format(toDate) : (rawTo.isEmpty() ? "—" : rawTo);

                            String duration = formatDuration(fromDate, toDate);

                            String monthLabel = fromDate != null ? monthYearFmt.format(fromDate) : "";

                            String subtitle;

                            if (!employeeName.isEmpty() && !monthLabel.isEmpty()) {

                                subtitle = employeeName + " · " + monthLabel;

                            } else if (!employeeName.isEmpty()) {

                                subtitle = employeeName;

                            } else {

                                subtitle = monthLabel;
                            }

                            int[] typeStyle = styleForType(typeName);

                            int[] statusStyle = styleForStatus(status);

                            allItems.add(new WorkAndDutyItem(requestID, employeeName, typeName.isEmpty() ? "Request" : typeName, displayFrom, displayTo, duration, subtitle, status.isEmpty() ? "Pending" : status,

                                    // Type icon and colors
                                    typeStyle[0], typeStyle[1], typeStyle[2], typeStyle[3],

                                    // Status colors
                                    statusStyle[0], statusStyle[1], statusStyle[2], statusStyle[3]));
                        }
                    }

                    hasLoadedOnce = true;

                    adapter.resetEntranceAnimation();

                    updateSummaryCounts();

                    applyFilter(selectedFilterType, selectedLookUpTypeID, false);

                } catch (Exception e) {

                    Log.e(TAG, "GET_ALL_LIST_WORK_AND_DUTY_EXCEPTION", e);

                    showAlert("Unable to process work and duty data.");
                }
            }

            @Override
            public void onError(ANError error) {

                CustomLoader.dismiss();

                Log.e(TAG, "GET_ALL_LIST_WORK_AND_DUTY_ERROR: " + error.getErrorBody());

                showAlert(APi.ERROR_MESSAGE);
            }
        });
    }

    // --------------------------------------------------
    // SUMMARY COUNTS
    // --------------------------------------------------

    private void updateSummaryCounts() {

        int wfh = 0;
        int tour = 0;
        int onDuty = 0;

        for (WorkAndDutyItem item : allItems) {

            if (TYPE_WFH.equalsIgnoreCase(item.type)) {
                wfh++;

            } else if (TYPE_TOUR.equalsIgnoreCase(item.type)) {
                tour++;

            } else if (TYPE_ON_DUTY.equalsIgnoreCase(item.type)) {
                onDuty++;
            }
        }

        tvCountWFH.setText(String.valueOf(wfh));
        tvCountTour.setText(String.valueOf(tour));
        tvCountOnDuty.setText(String.valueOf(onDuty));
    }

    // --------------------------------------------------
    // STAT FILTER
    // --------------------------------------------------

    private void toggleStatFilter(View view, String type) {

        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);

        String nextType = selectedFilterType.equalsIgnoreCase(type) ? FILTER_ALL : type;

        applyFilter(nextType, findLookUpIDByName(nextType), false);
    }

    private long findLookUpIDByName(String name) {

        if (FILTER_ALL.equalsIgnoreCase(name)) {
            return 0;
        }

        for (DropDownListModel item : dropDownList) {

            if (name.equalsIgnoreCase(item.getName())) {
                return item.getID();
            }
        }

        return 0;
    }

    // --------------------------------------------------
    // FILTER DIALOG
    // --------------------------------------------------

    private void showFilterDialog() {

        if (dropDownList.isEmpty()) {
            getDropDownList(false);
            return;
        }

        LinearLayout container = new LinearLayout(this);

        container.setOrientation(LinearLayout.VERTICAL);

        int padding = dp(20);

        container.setPadding(padding, dp(16), padding, dp(12));

        TextView title = new TextView(this);

        title.setText("Filter Requests");
        title.setTextSize(18);
        title.setTextColor(Color.parseColor("#1E293B"));
        title.setTypeface(null, android.graphics.Typeface.BOLD);

        container.addView(title);

        RadioGroup radioGroup = new RadioGroup(this);

        radioGroup.setOrientation(RadioGroup.VERTICAL);

        LinearLayout.LayoutParams groupParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);

        groupParams.topMargin = dp(12);

        container.addView(radioGroup, groupParams);

        AlertDialog dialog = new AlertDialog.Builder(this).setView(container).setNegativeButton("Close", null).create();

        for (DropDownListModel item : dropDownList) {

            RadioButton radioButton = new RadioButton(this);

            radioButton.setId(View.generateViewId());
            radioButton.setText(item.getName());
            radioButton.setTag(item);
            radioButton.setTextSize(15);
            radioButton.setTextColor(Color.parseColor("#334155"));

            radioButton.setButtonTintList(ColorStateList.valueOf(Color.parseColor("#05A761")));

            radioButton.setPadding(dp(4), dp(8), dp(4), dp(8));

            if (item.getName().equalsIgnoreCase(selectedFilterType)) {
                radioButton.setChecked(true);
            }

            radioGroup.addView(radioButton);
        }

        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {

            RadioButton selected = group.findViewById(checkedId);

            if (selected == null) return;

            DropDownListModel selectedItem = (DropDownListModel) selected.getTag();

            applyFilter(selectedItem.getName(), selectedItem.getID(), false);

            dialog.dismiss();
        });

        dialog.show();
    }

    // --------------------------------------------------
    // APPLY FILTER
    // --------------------------------------------------

    private void applyFilter(String type, long lookUpID, boolean animate) {

        selectedFilterType = type;
        selectedLookUpTypeID = lookUpID;

        tvSelectedFilter.setText(type);

        filteredItems.clear();

        if (FILTER_ALL.equalsIgnoreCase(type)) {

            filteredItems.addAll(allItems);

        } else {

            for (WorkAndDutyItem item : allItems) {

                if (type.equalsIgnoreCase(item.type)) {
                    filteredItems.add(item);
                }
            }
        }

        tvTotalCount.setText(filteredItems.size() + " Total");

        setStatHighlight(statWFH, TYPE_WFH.equalsIgnoreCase(type), "#EAF3FF");

        setStatHighlight(statTour, TYPE_TOUR.equalsIgnoreCase(type), "#E6FBF7");

        setStatHighlight(statOnDuty, TYPE_ON_DUTY.equalsIgnoreCase(type), "#FFF6E3");

        adapter.submitList(filteredItems, animate);
    }

    private void setStatHighlight(View view, boolean active, String hexColor) {

        if (!active) {
            view.setBackground(null);
            return;
        }

        GradientDrawable background = new GradientDrawable();

        background.setColor(Color.parseColor(hexColor));
        background.setCornerRadius(dp(12));

        view.setBackground(background);
    }

    // --------------------------------------------------
    // ORIGINAL TYPE ICONS AND COLORS
    // --------------------------------------------------

    // Returns:
    // {iconRes, accentColor, softBgColor, iconTextColor}

    private int[] styleForType(String typeName) {

        String lower = typeName == null ? "" : typeName.toLowerCase(Locale.ENGLISH);

        // Work From Home
        if (lower.contains("work from home") || lower.contains("wfh")) {

            return new int[]{R.drawable.ic_home, Color.parseColor("#1D6FD6"), Color.parseColor("#EAF3FF"), Color.parseColor("#1D6FD6")};
        }

        // Tour
        else if (lower.contains("tour")) {

            return new int[]{R.drawable.airplane, Color.parseColor("#0D9488"), Color.parseColor("#E6FBF7"), Color.parseColor("#0A7A70")};
        }

        // On Duty
        else if (lower.contains("on duty")) {

            return new int[]{R.drawable.suitcase, Color.parseColor("#EB910C"), Color.parseColor("#FFF6E3"), Color.parseColor("#C86D00")};
        }

        // Compensatory Off
        else if (lower.contains("compensatory") || lower.contains("comp off") || lower.contains("compoff")) {

            return new int[]{android.R.drawable.ic_menu_recent_history, Color.parseColor("#4F46E5"), Color.parseColor("#EEF2FF"), Color.parseColor("#4338CA")};
        }

        // Leave
        else if (lower.contains("leave")) {

            return new int[]{android.R.drawable.ic_menu_my_calendar, Color.parseColor("#7E22CE"), Color.parseColor("#F2E9FE"), Color.parseColor("#6D28D9")};
        }

        // Default
        return new int[]{android.R.drawable.ic_menu_agenda, Color.parseColor("#0B50B4"), Color.parseColor("#EBF2FF"), Color.parseColor("#0B50B4")};
    }

    // --------------------------------------------------
    // STATUS STYLING
    // --------------------------------------------------

    // Returns:
    // {backgroundColor, borderColor, dotColor, textColor}

    private int[] styleForStatus(String status) {

        String lower = status == null ? "" : status.toLowerCase(Locale.ENGLISH);

        if (lower.contains("approv") || lower.contains("appl")) {

            return new int[]{Color.parseColor("#ECFDF5"), Color.parseColor("#A7F3D0"), Color.parseColor("#10B981"), Color.parseColor("#047857")};
        }

        if (lower.contains("pend")) {

            return new int[]{Color.parseColor("#FFFBEB"), Color.parseColor("#FDE68A"), Color.parseColor("#F59E0B"), Color.parseColor("#B45309")};
        }

        if (lower.contains("reject") || lower.contains("cancel")) {

            return new int[]{Color.parseColor("#FEF2F2"), Color.parseColor("#FECACA"), Color.parseColor("#EF4444"), Color.parseColor("#B91C1C")};
        }

        return new int[]{Color.parseColor("#F1F5F9"), Color.parseColor("#CBD5E1"), Color.parseColor("#64748B"), Color.parseColor("#334155")};
    }

    // --------------------------------------------------
    // CHIP STYLING
    // --------------------------------------------------

    private void updateChipStyles() {

        TextView[] chips = {chipFromDate, chipToDate, chipType, chipStatus};

        for (TextView chip : chips) {

            boolean active = chip == activeChip;

            chip.setBackgroundResource(active ? R.drawable.bg_chip_active : R.drawable.bg_chip_inactive);

            chip.setTextColor(Color.parseColor(active ? "#FFFFFF" : "#334155"));

            chip.setElevation(active ? dp(4) : 0);
        }
    }

    // --------------------------------------------------
    // DATE HELPERS
    // --------------------------------------------------

    private Date parseAPIDate(String raw) {

        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }

        String value = raw.trim();

        try {
            return apiDateFmt.parse(value);
        } catch (ParseException ignored) {
        }

        if (value.length() >= 10) {

            try {
                return apiDateFmt.parse(value.substring(0, 10));
            } catch (ParseException ignored) {
            }
        }

        return null;
    }

    private String formatDuration(Date startDate, Date endDate) {

        if (startDate == null || endDate == null) {
            return "—";
        }

        Calendar start = Calendar.getInstance();
        start.setTime(startDate);
        clearTime(start);

        Calendar end = Calendar.getInstance();
        end.setTime(endDate);
        clearTime(end);

        long difference = (end.getTimeInMillis() - start.getTimeInMillis()) / (24L * 60L * 60L * 1000L);

        long totalDays = Math.max(1L, difference + 1L);

        return totalDays == 1 ? "1 day" : totalDays + " days";
    }

    private void clearTime(Calendar calendar) {

        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }

    // --------------------------------------------------
    // COMMON HELPERS
    // --------------------------------------------------

    private int dp(float value) {

        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }

    private void showAlert(String message) {

        ShowDialog.showAlertDialog(WorkAndOnDutyActivity.this, message, () -> {
        });
    }

    @Override
    protected void onDestroy() {

        CustomLoader.dismiss();

        super.onDestroy();
    }
}
