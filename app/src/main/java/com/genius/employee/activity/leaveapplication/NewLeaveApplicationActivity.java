package com.genius.employee.activity.leaveapplication;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.text.InputFilter;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.MimeTypeMap;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.genius.employee.BuildConfig;
import com.genius.employee.Loader.CustomLoader;
import com.genius.employee.R;
import com.genius.employee.activity.AndroidXCameraActivity;
import com.genius.employee.activity.leaveapplication.adapter.CCApplicationAdapter;
import com.genius.employee.activity.leaveapplication.adapter.DropDownListAdapter;
import com.genius.employee.activity.leaveapplication.model.DropDownListModel;
import com.genius.employee.activity.leaveapplication.model.MailCC_Model;
import com.genius.employee.utility.APi;
import com.genius.employee.utility.DayBreakdown;
import com.genius.employee.utility.Pref;
import com.genius.employee.utility.ShowDialog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class NewLeaveApplicationActivity extends AppCompatActivity {

    private static final String TAG = "NewLeaveApplicationActi";
    private static final int MAX_REASON_LENGTH = 500;
    private static final int MAX_BREAKDOWN_DAYS = 60;
    private static final Set<String> ALLOWED_EXTENSIONS =
            new HashSet<>(Arrays.asList("pdf", "jpg", "jpeg", "png"));

    // Leave dropdown data
    ArrayList<DropDownListModel> dropDownList = new ArrayList<>();

    // Session dropdown data
    ArrayList<DropDownListModel> sessionDropDownList = new ArrayList<>();

    // Existing views
    TextView tvLeaveBalanceValue;
    TextView tvLeaveBalance;
    TextView tvFromDate;
    TextView tvToDate;
    TextView tvEmployeeName;

    Spinner spLeaveType;

    // Existing CC functionality
    ArrayList<MailCC_Model> ccMailList = new ArrayList<>();
    CCApplicationAdapter ccApplicationAdapter;

    TextView btnAddCC;
    RecyclerView rvCCApplication;

    Pref pref;
    DropDownListAdapter dropDownListAdapter;
    ProgressDialog progressBar;

    LinearLayout btnLeaveTypeDropdown;

    // Day Breakdown views
    private TextView tvSelectedLeaveType, tvAttachedDocument;
    private TextView tvTotalDaysBadge;

    private LinearLayout llDailySessions;
    private View layoutDayBreakdown;

    // Day Breakdown helper
    private DayBreakdown dayBreakdown;

    // Date picker container views
    private View btnFromDate;
    private View btnToDate;
    private View btnBack;
    LinearLayout btnSubmit;
    String inputFromDate, inputToDate;
    String validationFromDate, validationToDate;
    Calendar selectedFromCalendar = null;
    Calendar selectedToCalendar = null;
    EditText etAlternatePhone, etReason;
    long selectedLeaveTypeID = 0;
    Double selectedRemainingLeave = null;
    private static final int REQUEST_GALLERY = 1001;
    private static final int REQUEST_CAMERA = 1002;
    private static final int REQUEST_PDF = 1003;
    private Uri cameraImageUri;

    private String selectedFileName = "";
    private LinearLayout btnAttachDocument;
    String base64File = "";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.new_leave_application_activity);

        initView();
        btnClick();
        getLeaveDropDown();
    }

    // --------------------------------------------------
    // INITIALIZE VIEWS
    // --------------------------------------------------

    private void initView() {
        pref = new Pref(NewLeaveApplicationActivity.this);

        progressBar = new ProgressDialog(this);
        progressBar.setCancelable(false);
        progressBar.setMessage("Loading...");

        // Existing views
        tvLeaveBalanceValue = findViewById(R.id.tvLeaveBalanceValue);
        tvAttachedDocument = findViewById(R.id.tvAttachedDocument);
        btnAttachDocument = findViewById(R.id.btnAttachDocument);

        // Keeping existing reference
        tvLeaveBalance = tvLeaveBalanceValue;
        tvFromDate = findViewById(R.id.tvFromDate);
        tvToDate = findViewById(R.id.tvToDate);
        tvEmployeeName = findViewById(R.id.tvEmployeeName);
        btnLeaveTypeDropdown = findViewById(R.id.btnLeaveTypeDropdown);
        spLeaveType = findViewById(R.id.spLeaveType);
        btnAddCC = findViewById(R.id.btnAddCC);
        btnSubmit = findViewById(R.id.btnSubmit);
        rvCCApplication = findViewById(R.id.rvCCApplication);
        // Additional existing XML views
        btnBack = findViewById(R.id.btnBack);
        btnFromDate = findViewById(R.id.btnFromDate);
        btnToDate = findViewById(R.id.btnToDate);
        // Day Breakdown views
        tvSelectedLeaveType = findViewById(R.id.tvSelectedLeaveType);
        tvTotalDaysBadge = findViewById(R.id.tvTotalDaysBadge);
        layoutDayBreakdown = findViewById(R.id.layoutDayBreakdown);
        llDailySessions = findViewById(R.id.llDailySessions);
        etAlternatePhone = findViewById(R.id.etAlternatePhone);
        etReason = findViewById(R.id.etReason);
        etReason.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_REASON_LENGTH)});
        // Initialize DayBreakdown helper
        dayBreakdown = new DayBreakdown(this, llDailySessions, layoutDayBreakdown, tvTotalDaysBadge);
        // Employee information
        tvEmployeeName.setText(pref.getEmpName() + " (" + pref.getEmpId() + ")");
        // Existing CC RecyclerView
        rvCCApplication.setLayoutManager(new LinearLayoutManager(this));
        ccMailList.clear();
        ccMailList.add(new MailCC_Model(""));
        ccApplicationAdapter = new CCApplicationAdapter(this, "leave", ccMailList);
        rvCCApplication.setAdapter(ccApplicationAdapter);

        // Disable form until a Leave Type is selected
        setFormEnabled(false);
    }

    private void setFormEnabled(boolean enabled) {
        float alpha = enabled ? 1.0f : 0.45f;
        View[] views = new View[]{
                tvFromDate, btnFromDate, tvToDate, btnToDate,
                layoutDayBreakdown, llDailySessions,
                etReason, btnAttachDocument,
                btnAddCC, rvCCApplication, etAlternatePhone, btnSubmit
        };
        for (View v : views) {
            if (v != null) {
                v.setEnabled(enabled);
                v.setAlpha(alpha);
            }
        }
    }

    // --------------------------------------------------
    // BUTTON CLICK LISTENERS
    // --------------------------------------------------

    private void btnClick() {

        // Back button
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Leave type dropdown
        btnLeaveTypeDropdown.setOnClickListener(v ->
                spLeaveType.performClick()
        );

        // From date
        tvFromDate.setOnClickListener(v ->
                pickFromDate()
        );

        if (btnFromDate != null) {
            btnFromDate.setOnClickListener(v ->
                    pickFromDate()
            );
        }

        // To date
        tvToDate.setOnClickListener(v ->
                pickToDate()
        );

        if (btnToDate != null) {
            btnToDate.setOnClickListener(v ->
                    pickToDate()
            );
        }

        // Add CC
        btnAddCC.setOnClickListener(v ->
                addCCMail()
        );
        btnAttachDocument.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSelectDocumentDialog();
            }
        });
        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateAndSubmitLeave();
            }
        });
    }

    private void validateAndSubmitLeave() {
        String empID = pref.getSecureEmpId() != null ? pref.getSecureEmpId().trim() : "";
        if (empID.isEmpty()) {
            showValidationAlert("Employee ID not found.");
            return;
        }

        String companyIdStr = pref.getCompanyID() != null ? pref.getCompanyID().trim() : "";
        int companyID;
        try {
            companyID = Integer.parseInt(companyIdStr);
            if (companyID <= 0) {
                showValidationAlert("Company ID not found.");
                return;
            }
        } catch (NumberFormatException e) {
            showValidationAlert("Company ID not found.");
            return;
        }

        if (selectedLeaveTypeID <= 0) {
            showValidationAlert("Please select Leave Type.");
            return;
        }

        if (selectedFromCalendar == null || selectedToCalendar == null
                || inputFromDate == null || inputToDate == null) {
            showValidationAlert("Please select From Date and To Date.");
            return;
        }

        if (compareDays(selectedFromCalendar, selectedToCalendar) > 0) {
            showValidationAlert("From Date cannot be after To Date.");
            return;
        }

        int rangeDays = daysBetweenInclusive(selectedFromCalendar, selectedToCalendar);
        if (rangeDays > MAX_BREAKDOWN_DAYS) {
            showValidationAlert("Please select a range of " + MAX_BREAKDOWN_DAYS + " days or fewer.");
            return;
        }

        JSONArray leaveSessionArray = new JSONArray(dayBreakdown.getDayItemIDs());
        if (leaveSessionArray.length() == 0) {
            showValidationAlert("Selected date range contains only weekends.");
            return;
        }
        for (int i = 0; i < leaveSessionArray.length(); i++) {
            if (leaveSessionArray.isNull(i) || leaveSessionArray.optInt(i, 0) <= 0) {
                showValidationAlert("Please select a session for each working day.");
                return;
            }
        }

        if (selectedRemainingLeave == null) {
            showValidationAlert("Leave balance is not available. Please wait or re-select Leave Type.");
            return;
        }

        double totalDays = computeTotalSelectedDays(leaveSessionArray);
        if (totalDays > selectedRemainingLeave + 0.0001) {
            showValidationAlert(String.format(
                    Locale.ENGLISH,
                    "You are applying for %.1f day(s), which exceeds your remaining leave balance of %.2f day(s).",
                    totalDays,
                    selectedRemainingLeave
            ));
            return;
        }

        String reason = etReason.getText().toString().trim();
        if (reason.isEmpty()) {
            showValidationAlert("Please enter a reason.");
            return;
        }
        if (reason.length() > MAX_REASON_LENGTH) {
            showValidationAlert("Reason cannot exceed " + MAX_REASON_LENGTH + " characters.");
            return;
        }

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("FKEmployeeID", empID);
            jsonObject.put("FKCompanyID", companyID);
            jsonObject.put("FKCreatedByEmployeeID", empID);
            jsonObject.put("StartDate", validationFromDate);
            jsonObject.put("EndDate", validationToDate);
            jsonObject.put("Reason", reason);
            jsonObject.put("AlterNateNumber", etAlternatePhone.getText().toString().trim());
            jsonObject.put("FKLeaveTypeID", selectedLeaveTypeID);
            validateLeaveSubmissionAPI(jsonObject, companyID, empID, reason, leaveSessionArray);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private double computeTotalSelectedDays(JSONArray leaveSessionArray) {
        double total = 0.0;
        for (int i = 0; i < leaveSessionArray.length(); i++) {
            int sessionId = leaveSessionArray.optInt(i, 1);
            if (sessionId == 2 || sessionId == 3) {
                total += 0.5;
            } else {
                total += 1.0;
            }
        }
        return total;
    }

    private int compareDays(Calendar a, Calendar b) {
        int ya = a.get(Calendar.YEAR), yb = b.get(Calendar.YEAR);
        if (ya != yb) return Integer.compare(ya, yb);
        return Integer.compare(a.get(Calendar.DAY_OF_YEAR), b.get(Calendar.DAY_OF_YEAR));
    }

    private int daysBetweenInclusive(Calendar start, Calendar end) {
        Calendar s = (Calendar) start.clone();
        s.set(Calendar.HOUR_OF_DAY, 0);
        s.set(Calendar.MINUTE, 0);
        s.set(Calendar.SECOND, 0);
        s.set(Calendar.MILLISECOND, 0);

        Calendar e = (Calendar) end.clone();
        e.set(Calendar.HOUR_OF_DAY, 0);
        e.set(Calendar.MINUTE, 0);
        e.set(Calendar.SECOND, 0);
        e.set(Calendar.MILLISECOND, 0);

        long diffMs = e.getTimeInMillis() - s.getTimeInMillis();
        return (int) (diffMs / (24L * 60L * 60L * 1000L)) + 1;
    }

    private void showValidationAlert(String message) {
        ShowDialog.showAlertDialog(NewLeaveApplicationActivity.this, message, new ShowDialog.ResultListener() {
            @Override
            public void onSuccess() {
            }
        });
    }

    private void pickFromDate() {
        Calendar calendar = selectedFromCalendar != null ? selectedFromCalendar : Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth, 0, 0, 0);
                    selectedDate.set(Calendar.MILLISECOND, 0);

                    if (selectedToCalendar != null && compareDays(selectedDate, selectedToCalendar) > 0) {
                        showValidationAlert("From Date cannot be after To Date.");
                        return;
                    }
                    if (selectedToCalendar != null && daysBetweenInclusive(selectedDate, selectedToCalendar) > MAX_BREAKDOWN_DAYS) {
                        showValidationAlert("Please select a range of " + MAX_BREAKDOWN_DAYS + " days or fewer.");
                        return;
                    }

                    selectedFromCalendar = selectedDate;
                    SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH);
                    SimpleDateFormat inputSDF = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ENGLISH);
                    SimpleDateFormat validSDF = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);

                    String date = sdf.format(selectedDate.getTime());
                    inputFromDate = inputSDF.format(selectedDate.getTime());
                    validationFromDate = validSDF.format(selectedDate.getTime());

                    tvFromDate.setText(date);

                    // Refresh Day Breakdown
                    dayBreakdown.rebuild();

                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        if (selectedToCalendar != null) {
            Calendar maxDate = (Calendar) selectedToCalendar.clone();
            maxDate.set(Calendar.HOUR_OF_DAY, 23);
            maxDate.set(Calendar.MINUTE, 59);
            maxDate.set(Calendar.SECOND, 59);
            datePicker.getDatePicker().setMaxDate(maxDate.getTimeInMillis());
        }

        datePicker.show();
    }


// --------------------------------------------------
// TO DATE PICKER
// --------------------------------------------------

    private void pickToDate() {

        Calendar calendar = selectedToCalendar != null
                ? selectedToCalendar
                : (selectedFromCalendar != null ? selectedFromCalendar : Calendar.getInstance());

        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {

                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth, 0, 0, 0);
                    selectedDate.set(Calendar.MILLISECOND, 0);

                    if (selectedFromCalendar != null && compareDays(selectedDate, selectedFromCalendar) < 0) {
                        showValidationAlert("To Date cannot be before From Date.");
                        return;
                    }
                    if (selectedFromCalendar != null && daysBetweenInclusive(selectedFromCalendar, selectedDate) > MAX_BREAKDOWN_DAYS) {
                        showValidationAlert("Please select a range of " + MAX_BREAKDOWN_DAYS + " days or fewer.");
                        return;
                    }

                    selectedToCalendar = selectedDate;
                    SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH);
                    SimpleDateFormat inputSDF = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ENGLISH);
                    SimpleDateFormat validSDF = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);

                    String date = sdf.format(selectedDate.getTime());
                    inputToDate = inputSDF.format(selectedDate.getTime());
                    validationToDate = validSDF.format(selectedDate.getTime());

                    tvToDate.setText(date);

                    // Refresh Day Breakdown
                    dayBreakdown.rebuild();

                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        if (selectedFromCalendar != null) {
            Calendar minDate = (Calendar) selectedFromCalendar.clone();
            minDate.set(Calendar.HOUR_OF_DAY, 0);
            minDate.set(Calendar.MINUTE, 0);
            minDate.set(Calendar.SECOND, 0);
            datePicker.getDatePicker().setMinDate(minDate.getTimeInMillis());
        }

        datePicker.show();
    }


    // --------------------------------------------------
    // CC MAIL FUNCTIONALITY
    // --------------------------------------------------

    private void addCCMail() {

        ccMailList.add(new MailCC_Model(""));

        ccApplicationAdapter.notifyItemInserted(
                ccMailList.size() - 1
        );
    }

    public void removeCCMail(int position) {
        if (position >= 0 && position < ccMailList.size()) {
            ccMailList.remove(position);
            ccApplicationAdapter.notifyItemRemoved(position);
        }
    }

    // --------------------------------------------------
    // GET LEAVE TYPE DROPDOWN API
    // --------------------------------------------------

    private void getLeaveDropDown() {
        CustomLoader.show(this, "Please wait...");
        AndroidNetworking.get(APi.LEAVE_TYPE_DROP_DOWN)
                .addQueryParameter("companyID", pref.getCompanyID())
                .addQueryParameter("EmployeeID", pref.getSecureEmpId())
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG, "LEAVE_DROP_DOWN: " + response.toString(4));
                            boolean responseStatus = response.optBoolean("responseStatus");
                            String responseCode = response.optString("responseCode");
                            if (responseStatus && responseCode.equals("1")) {
                                JSONArray jsonArray = response.optJSONArray("responseData");
                                if (jsonArray != null && jsonArray.length() > 0) {
                                    dropDownList.clear();
                                    dropDownList.add(new DropDownListModel("Leave Type", 0));
                                    for (int i = 0; i < jsonArray.length(); i++) {
                                        JSONObject dropDownObject = jsonArray.optJSONObject(i);
                                        if (dropDownObject != null) {
                                            long ID = dropDownObject.optLong("ID");
                                            String Name = dropDownObject.optString("Name");
                                            dropDownList.add(new DropDownListModel(Name, ID));
                                        }
                                    }

                                    dropDownListAdapter = new DropDownListAdapter(NewLeaveApplicationActivity.this, dropDownList);

                                    spLeaveType.setAdapter(dropDownListAdapter);
                                    spLeaveType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                        @Override
                                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                                            if (position > 0) {
                                                DropDownListModel selectedItem = dropDownList.get(position);
                                                selectedLeaveTypeID = selectedItem.getID();
                                                String leaveTypeName = selectedItem.getName();
                                                // Display selected leave type
                                                tvSelectedLeaveType.setText(leaveTypeName);
                                                // Enable form once leave type is chosen
                                                setFormEnabled(true);
                                                // Update Day Breakdown leave type
                                                dayBreakdown.setLeaveType(leaveTypeName);
                                                // Existing leave balance API
                                                getLeaveBalanceCount();

                                            } else {
                                                selectedLeaveTypeID = 0;
                                                selectedRemainingLeave = null;
                                                tvSelectedLeaveType.setText("Select Leave Type");
                                                tvLeaveBalance.setText("--");
                                                setFormEnabled(false);
                                                //dayBreakdown.setLeaveType("");
                                            }
                                        }

                                        @Override
                                        public void onNothingSelected(AdapterView<?> parent) {

                                        }
                                    });

                                    // Existing sessions API
                                    getSessionsList();

                                } else {

                                    CustomLoader.dismiss();

                                    Toast.makeText(
                                            NewLeaveApplicationActivity.this,
                                            "Leave types not available.",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }

                            } else {

                                CustomLoader.dismiss();

                                Log.e(
                                        TAG,
                                        "Leave dropdown API failed: " +
                                                response.optString("responseText")
                                );
                            }

                        } catch (Exception e) {

                            CustomLoader.dismiss();

                            Log.e(TAG, "LEAVE_DROP_DOWN_EXCEPTION", e);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {

                        CustomLoader.dismiss();

                        Log.e(
                                TAG,
                                "LEAVE_DROP_DOWN_error: " +
                                        anError.getErrorBody()
                        );
                    }
                });
    }

    // --------------------------------------------------
    // GET SESSION LIST API
    // --------------------------------------------------

    private void getSessionsList() {
        AndroidNetworking.get(APi.GET_SESSIONS_LIST)
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {

                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG, "GET_SESSIONS_LIST: " + response.toString(4));
                            sessionDropDownList.clear();
                            if (response.optBoolean("responseStatus")) {
                                JSONArray responseData = response.optJSONArray("responseData");

                                if (responseData != null) {
                                    for (int i = 0; i < responseData.length(); i++) {
                                        JSONObject item = responseData.getJSONObject(i);
                                        int id = item.optInt("ID");

                                        String name = item.optString("Name");
                                        sessionDropDownList.add(new DropDownListModel(name, id));
                                    }
                                }
                            }

                            Log.d(TAG, "Total Sessions: " + sessionDropDownList.size());

                            // Send API sessions to DayBreakdown
                            dayBreakdown.setSessions(sessionDropDownList);

                        } catch (Exception e) {
                            Log.e(TAG, "GET_SESSIONS_LIST_EXCEPTION", e);

                        } finally {
                            CustomLoader.dismiss();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        CustomLoader.dismiss();

                        Log.e(TAG,
                                "GET_SESSIONS_LIST_error: " +
                                        anError.getErrorBody()
                        );
                    }
                });
    }

    // --------------------------------------------------
    // GET LEAVE BALANCE API
    // --------------------------------------------------

    private void getLeaveBalanceCount() {
        final long requestedLeaveTypeID = selectedLeaveTypeID;
        selectedRemainingLeave = null;
        tvLeaveBalance.setText("--");

        CustomLoader.show(this, "Please wait...");
        AndroidNetworking.get(APi.LEAVE_BALANCE_COUNT)
                .addQueryParameter("companyID", pref.getCompanyID())
                .addQueryParameter("EmployeeID", pref.getSecureEmpId())
                .addQueryParameter("LeaveTypeID", String.valueOf(requestedLeaveTypeID))
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG, "LEAVE_BALANCE_COUNT: " + response.toString(4));

                            if (selectedLeaveTypeID != requestedLeaveTypeID) {
                                return;
                            }

                            if (response.optBoolean("responseStatus")) {
                                JSONObject responseData = response.optJSONObject("responseData");
                                if (responseData != null) {
                                    double openingBalance = responseData.optDouble("Opening", 0.0);
                                    double remainingLeave = responseData.optDouble("RemainingLeave", 0.0);
                                    selectedRemainingLeave = remainingLeave;
                                    tvLeaveBalance.setText(String.format(Locale.ENGLISH, "%.2f", remainingLeave));
                                    Log.d(TAG, "Opening Balance: " + openingBalance);
                                    Log.d(TAG, "Remaining Leave: " + remainingLeave);
                                } else {
                                    selectedRemainingLeave = null;
                                    tvLeaveBalance.setText("--");
                                }
                            } else {
                                selectedRemainingLeave = null;
                                tvLeaveBalance.setText("--");
                                String msg = response.optString("responseText", "Failed to load leave balance.");
                                showValidationAlert(msg.isEmpty() ? "Failed to load leave balance." : msg);
                            }

                        } catch (Exception e) {
                            selectedRemainingLeave = null;
                            tvLeaveBalance.setText("--");
                            Log.e(TAG, "LEAVE_BALANCE_EXCEPTION", e);
                        } finally {
                            CustomLoader.dismiss();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        CustomLoader.dismiss();
                        if (selectedLeaveTypeID == requestedLeaveTypeID) {
                            selectedRemainingLeave = null;
                            tvLeaveBalance.setText("--");
                        }
                        Log.e(TAG, "LEAVE_BALANCE_COUNT_error: " + anError.getErrorBody());
                    }
                });
    }


    void validateLeaveSubmissionAPI(JSONObject jsonObject, int companyID, String empID, String reason, JSONArray leaveSessionArray) {
        btnSubmit.setEnabled(false);
        progressBar.show();
        AndroidNetworking.post(APi.LEAVE_SUBMISSION_VALIDATION)
                .addJSONObjectBody(jsonObject)
                .setTag("uploadTest")
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            progressBar.dismiss();
                            Log.e(TAG, "LEAVE_SUBMISSION_VALIDATION: " + response.toString(4));
                            try {
                                boolean responseStatus = response.optBoolean("responseStatus", false);
                                JSONObject responseData = response.optJSONObject("responseData");
                                String errorMsg = responseData != null ? responseData.optString("ErrorMsg", "").trim() : "";
                                String responseText = response.optString("responseText", "").trim();
                                boolean hasValidationError = !errorMsg.isEmpty() && !errorMsg.equalsIgnoreCase("success");

                                if (responseStatus && !hasValidationError) {
                                    JSONObject saveLeaveObject = new JSONObject();
                                    try {
                                        saveLeaveObject.put("FKEmployeeID", empID);
                                        saveLeaveObject.put("FKCompanyID", companyID);
                                        saveLeaveObject.put("FKCreatedByEmployeeID", empID);
                                        saveLeaveObject.put("StartDate", inputFromDate);
                                        saveLeaveObject.put("EndDate", inputToDate);
                                        saveLeaveObject.put("Reason", reason);
                                        saveLeaveObject.put("DocumentFilePath", "");
                                        saveLeaveObject.put("DocumentFileName", selectedFileName);
                                        saveLeaveObject.put("DocumentFileContent", base64File);
                                        saveLeaveObject.put("LeaveSessionID", leaveSessionArray);
                                        saveLeaveObject.put("AlterNateNumber", etAlternatePhone.getText().toString().trim());
                                        saveLeaveObject.put("LeaveTypeID", selectedLeaveTypeID);
                                        submitLeaveApiCall(saveLeaveObject);
                                    } catch (JSONException e) {
                                        btnSubmit.setEnabled(true);
                                        e.printStackTrace();
                                    }
                                } else {
                                    btnSubmit.setEnabled(true);
                                    String msg = hasValidationError
                                            ? errorMsg
                                            : (!responseText.isEmpty() ? responseText : "Leave validation failed.");
                                    showValidationAlert(msg);
                                }
                            } catch (Exception e) {
                                btnSubmit.setEnabled(true);
                                e.printStackTrace();
                                Toast.makeText(NewLeaveApplicationActivity.this, "Invalid response format", Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            btnSubmit.setEnabled(true);
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        btnSubmit.setEnabled(true);
                        Log.e(TAG, "LEAVE_SUBMISSION_VALIDATION_error: " + anError.getErrorBody());
                        ShowDialog.showAlertDialog(NewLeaveApplicationActivity.this, APi.ERROR_MESSAGE, new ShowDialog.ResultListener() {
                            @Override
                            public void onSuccess() {

                            }
                        });
                    }
                });
    }

    private void submitLeaveApiCall(JSONObject saveLeaveObject) {
        AndroidNetworking.post(APi.SAVE_LEAVE_APPLICATION)
                .addJSONObjectBody(saveLeaveObject)
                .setTag("uploadTest")
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        btnSubmit.setEnabled(true);
                        try {
                            Log.e(TAG, "SAVE_LEAVE_APPLICATION: " + response.toString(4));
                            if (response.optBoolean("responseStatus")) {
                                ShowDialog.showSuccessDialog(NewLeaveApplicationActivity.this, response.optString("responseText"), new ShowDialog.ResultListener() {
                                    @Override
                                    public void onSuccess() {
                                        finish();
                                    }
                                });
                            } else {
                                ShowDialog.showAlertDialog(NewLeaveApplicationActivity.this, response.optString("responseText"), new ShowDialog.ResultListener() {
                                    @Override
                                    public void onSuccess() {

                                    }
                                });
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        btnSubmit.setEnabled(true);
                        Log.e(TAG, "SAVE_LEAVE_APPLICATION_error: " + anError.getErrorBody());
                        ShowDialog.showAlertDialog(NewLeaveApplicationActivity.this, APi.ERROR_MESSAGE, new ShowDialog.ResultListener() {
                            @Override
                            public void onSuccess() {

                            }
                        });
                    }
                });
    }


    private void showSelectDocumentDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_select_document, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).create();
        LinearLayout layoutGallery = dialogView.findViewById(R.id.layoutGallery);
        LinearLayout layoutCamera = dialogView.findViewById(R.id.layoutCamera);
        LinearLayout layoutPdf = dialogView.findViewById(R.id.layoutPdf);

        layoutGallery.setOnClickListener(v -> {
            dialog.dismiss();
            openGallery();
        });

        layoutCamera.setOnClickListener(v -> {
            dialog.dismiss();
            openCamera();
        });

        layoutPdf.setOnClickListener(v -> {
            dialog.dismiss();
            openPdfPicker();
        });

        dialog.setOnShowListener(d -> {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                dialog.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
        });

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setDimAmount(0.5f);
            dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select Image"), REQUEST_GALLERY);
    }


    private void openCamera() {
        AndroidXCameraActivity.launch(this, AndroidXCameraActivity.CAMERA_LENS_BACK);
    }

    private File createImageFile() throws IOException {
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (storageDir == null) {
            throw new IOException("Storage unavailable");
        }
        if (!storageDir.exists() && !storageDir.mkdirs()) {
            throw new IOException("Unable to create directory");
        }
        return File.createTempFile("LEAVE_DOCUMENT_" + System.currentTimeMillis(), ".jpg", storageDir);
    }

    private void openPdfPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/pdf");
        startActivityForResult(intent, REQUEST_PDF);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Uri selectedUri = null;
        // 1. Gallery
        if (requestCode == REQUEST_GALLERY && resultCode == RESULT_OK) {
            if (data != null) {
                selectedUri = data.getData();
            }
        }

        // 2. Custom CameraX Activity
        else if (requestCode == AndroidXCameraActivity.LONG_IMAGE_RESULT_CODE) {
            // Your CameraX Activity returns resultCode = 100
            if (resultCode == 100 && data != null) {
                String imagePath = data.getStringExtra("image");
                if (imagePath != null && !imagePath.isEmpty()) {
                    File imageFile = new File(imagePath);
                    if (imageFile.exists()) {
                        selectedUri = Uri.fromFile(imageFile);
                    }
                }
            }
        }

        // 3. PDF
        else if (requestCode == REQUEST_PDF && resultCode == RESULT_OK) {
            if (data != null) {
                selectedUri = data.getData();
                if (selectedUri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(selectedUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception e) {
                        Log.e("DOCUMENT", "Permission error", e);
                    }
                }
            }
        }

        // Process selected document
        if (selectedUri != null) {
            String candidateName = getFileName(selectedUri);
            String ext = getFileExtension(selectedUri, candidateName);
            if (!ALLOWED_EXTENSIONS.contains(ext)) {
                showValidationAlert("Only PDF and image files (.pdf, .jpg, .jpeg, .png) are allowed.");
                return;
            }
            try {
                // Get selected file name
                selectedFileName = candidateName;
                base64File = convertUriToBase64(selectedUri);

                // Show filename in TextView
                tvAttachedDocument.setText(selectedFileName);
                Log.e(TAG, "base64File: " + base64File);
            } catch (IOException e) {
                Log.e(TAG, "DOCUMENT_READ_ERROR", e);
                showValidationAlert("Unable to read the attached document. Please re-attach and try again.");
            }
        } else if (requestCode == REQUEST_GALLERY || requestCode == REQUEST_PDF || requestCode == AndroidXCameraActivity.LONG_IMAGE_RESULT_CODE) {
            if (resultCode == RESULT_OK) {
                Toast.makeText(this, "Unable to read selected document", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String getFileExtension(Uri uri, String fileName) {
        if (fileName != null) {
            int dot = fileName.lastIndexOf('.');
            if (dot >= 0 && dot < fileName.length() - 1) {
                return fileName.substring(dot + 1).toLowerCase(Locale.ENGLISH);
            }
        }
        String mime = getContentResolver().getType(uri);
        if (mime != null) {
            String ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime);
            if (ext != null) {
                return ext.toLowerCase(Locale.ENGLISH);
            }
        }
        return "";
    }

    private String convertUriToBase64(Uri uri) throws IOException {
        InputStream inputStream;
        if ("file".equalsIgnoreCase(uri.getScheme())) {
            inputStream = new FileInputStream(new File(uri.getPath()));
        } else {
            inputStream = getContentResolver().openInputStream(uri);
        }

        if (inputStream == null) {
            throw new IOException("Unable to read selected file");
        }

        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP);
        } finally {
            inputStream.close();
        }
    }


    private String getFileName(Uri uri) {
        if ("file".equalsIgnoreCase(uri.getScheme())) {
            return new File(uri.getPath()).getName();
        }
        String fileName = "Document";
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index != -1) {
                    fileName = cursor.getString(index);
                }
            }
        } catch (Exception e) {
            Log.e("DOCUMENT", "Filename error", e);
        }
        return fileName;
    }


    @Override
    protected void onDestroy() {
        if (progressBar != null && progressBar.isShowing()) {
            progressBar.dismiss();
        }
        super.onDestroy();
    }
}
