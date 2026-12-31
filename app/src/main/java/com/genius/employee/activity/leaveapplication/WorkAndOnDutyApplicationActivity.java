package com.genius.employee.activity.leaveapplication;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.MimeTypeMap;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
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
import com.genius.employee.activity.AndroidXCameraActivity;
import com.genius.employee.activity.leaveapplication.adapter.CCApplicationAdapter;
import com.genius.employee.activity.leaveapplication.adapter.DropDownListAdapter;
import com.genius.employee.activity.leaveapplication.model.DropDownListModel;
import com.genius.employee.activity.leaveapplication.model.MailCC_Model;
import com.genius.employee.utility.APi;
import com.genius.employee.utility.Pref;
import com.genius.employee.utility.ShowDialog;

import org.json.JSONArray;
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
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class WorkAndOnDutyApplicationActivity extends AppCompatActivity {

    private static final String TAG = "WorkAndOnDuty";

    private static final int REQUEST_GALLERY = 1001;
    private static final int REQUEST_PDF = 1003;

    private static final int COLOR_PLACEHOLDER = 0xFF8E95A0;
    private static final int COLOR_VALUE = 0xFF0F172A;

    private static final Set<String> ALLOWED_EXTENSIONS =
            new HashSet<>(Arrays.asList("pdf", "jpg", "jpeg", "png"));

    // Views
    private ImageButton btnBack;
    private TextView tvEmployeeInfo;

    private LinearLayout layoutTypeDropdown;
    private TextView tvSelectedType;
    private Spinner spLeaveType, spFromSession, spToSession;

    private LinearLayout cardSchedule, cardReason, cardContact, btnSubmitContainer;
    private LinearLayout layoutCompOffDate, layoutFromDate, layoutToDate, layoutFromTime, layoutToTime;
    private TextView tvCompOffDate, tvFromDate, tvToDate, tvFromTime, tvToTime;
    private ImageView ivFromTimeIcon, ivToTimeIcon;

    private EditText etReason, etAlternatePhone;
    private LinearLayout layoutAttachDocument;
    private TextView tvAttachedDocument;

    private RecyclerView rvCCApplication;
    private Button btnAddCc;

    // Data & Helpers
    private Pref pref;
    private final ArrayList<DropDownListModel> dropDownList = new ArrayList<>();
    private final ArrayList<DropDownListModel> sessionDropDownList = new ArrayList<>();
    private final ArrayList<MailCC_Model> ccMailList = new ArrayList<>();

    private DropDownListAdapter dropDownListAdapter;
    private DropDownListAdapter sessionAdapter;
    private CCApplicationAdapter ccApplicationAdapter;

    // Selected State
    private long selectedLookUpTypeID = 0;
    private Calendar selectedCompOffDate = null;
    private Calendar selectedFromDate = null;
    private Calendar selectedToDate = null;
    private Calendar selectedFromTime = null;
    private Calendar selectedToTime = null;
    private DropDownListModel selectedFromSession = null;
    private DropDownListModel selectedToSession = null;

    // Single Attachment (PDF or Image)
    private String selectedFileName = "";
    private String base64File = "";

    private boolean isSubmitting = false;

    private final SimpleDateFormat displayDateFmt = new SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH);
    private final SimpleDateFormat displayTimeFmt = new SimpleDateFormat("hh:mm a", Locale.ENGLISH);
    private final SimpleDateFormat apiDateFmt = new SimpleDateFormat("yyyy-MM-dd'T'00:00:00", Locale.ENGLISH);
    private final SimpleDateFormat apiDateTimeFmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ENGLISH);

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_work_and_duty_application);

        initView();
        btnClick();
        getDropDownList();
    }

    // --------------------------------------------------
    // INITIALIZE VIEWS
    // --------------------------------------------------

    private void initView() {
        pref = new Pref(WorkAndOnDutyApplicationActivity.this);

        btnBack = findViewById(R.id.btnBack);
        tvEmployeeInfo = findViewById(R.id.tvEmployeeInfo);

        layoutTypeDropdown = findViewById(R.id.layoutTypeDropdown);
        tvSelectedType = findViewById(R.id.tvSelectedType);
        spLeaveType = findViewById(R.id.spLeaveType);
        //spFromSession = findViewById(R.id.spFromSession);
        //spToSession = findViewById(R.id.spToSession);

        cardSchedule = findViewById(R.id.cardSchedule);
        cardReason = findViewById(R.id.cardReason);
        cardContact = findViewById(R.id.cardContact);
        btnSubmitContainer = findViewById(R.id.btnSubmitContainer);

        layoutCompOffDate = findViewById(R.id.layoutCompOffDate);
        layoutFromDate = findViewById(R.id.layoutFromDate);
        layoutToDate = findViewById(R.id.layoutToDate);
        layoutFromTime = findViewById(R.id.layoutFromTime);
        layoutToTime = findViewById(R.id.layoutToTime);

        tvCompOffDate = findViewById(R.id.tvCompOffDate);
        tvFromDate = findViewById(R.id.tvFromDate);
        tvToDate = findViewById(R.id.tvToDate);
        tvFromTime = findViewById(R.id.tvFromTime);
        tvToTime = findViewById(R.id.tvToTime);
        ivFromTimeIcon = findViewById(R.id.ivFromTimeIcon);
        ivToTimeIcon = findViewById(R.id.ivToTimeIcon);

        etReason = findViewById(R.id.etReason);
        layoutAttachDocument = findViewById(R.id.layoutAttachDocument);
        tvAttachedDocument = findViewById(R.id.tvAttachedDocument);

        rvCCApplication = findViewById(R.id.rvCCApplication);
        btnAddCc = findViewById(R.id.btnAddCc);
        etAlternatePhone = findViewById(R.id.etAlternatePhone);

        // Employee info
        String empName = pref.getEmpName() != null ? pref.getEmpName().trim() : "";
        String empId = pref.getEmpId() != null ? pref.getEmpId().trim() : "";
        if (empName.isEmpty()) empName = "Employee Name";
        if (empId.isEmpty()) empId = "20000154";
        tvEmployeeInfo.setText(empName + " (" + empId + ")");

        // CC RecyclerView (matches your existing adapter)
        rvCCApplication.setLayoutManager(new LinearLayoutManager(this));
        ccMailList.clear();
        ccMailList.add(new MailCC_Model(""));
        ccApplicationAdapter = new CCApplicationAdapter(this, "work_onduty", ccMailList);
        rvCCApplication.setAdapter(ccApplicationAdapter);

        // Disable form until Work & Duty type is selected
        layoutCompOffDate.setVisibility(View.GONE);
        setFormEnabled(false);
    }

    // --------------------------------------------------
    // CLICK LISTENERS
    // --------------------------------------------------

    private void btnClick() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        layoutTypeDropdown.setOnClickListener(v -> {
            if (dropDownList.isEmpty()) {
                getDropDownList();
            } else {
                spLeaveType.performClick();
            }
        });

        layoutCompOffDate.setOnClickListener(v -> pickCompOffDate());
        layoutFromDate.setOnClickListener(v -> pickFromDate());
        layoutToDate.setOnClickListener(v -> pickToDate());

        layoutFromTime.setOnClickListener(v -> {
            if (usesSessionDropdown()) {
                if (sessionDropDownList.isEmpty()) {
                    getSessionsList(true);
                } else {
                    showSessionSelectionPopup(true);
                }
            } else {
                pickFromTime();
            }
        });

        layoutToTime.setOnClickListener(v -> {
            if (usesSessionDropdown()) {
                if (sessionDropDownList.isEmpty()) {
                    getSessionsList(false);
                } else {
                    showSessionSelectionPopup(false);
                }
            } else {
                pickToTime();
            }
        });

        layoutAttachDocument.setOnClickListener(v -> showSelectDocumentDialog());
        btnAddCc.setOnClickListener(v -> addCCMail());
        btnSubmitContainer.setOnClickListener(v -> validateAndSubmit());
    }

    // --------------------------------------------------
    // MODE HELPERS & FORM GATING
    // --------------------------------------------------

    private boolean usesSessionDropdown() {
        // 18 = Tour, 19 = Work From Home, 20 = Compensatory Off
        return selectedLookUpTypeID == 18
                || selectedLookUpTypeID == 19
                || selectedLookUpTypeID == 20;
    }

    private boolean isCompensatoryOff() {
        // 20 = Compensatory Off
        return selectedLookUpTypeID == 20;
    }

    private void setFormEnabled(boolean enabled) {
        float alpha = enabled ? 1.0f : 0.45f;
        setSectionEnabled(cardSchedule, enabled, alpha);
        setSectionEnabled(cardReason, enabled, alpha);
        setSectionEnabled(cardContact, enabled, alpha);

        btnSubmitContainer.setAlpha(alpha);
        btnSubmitContainer.setEnabled(enabled);
        btnSubmitContainer.setClickable(enabled);
    }

    private void setSectionEnabled(View section, boolean enabled, float alpha) {
        if (section == null) return;
        section.setAlpha(alpha);
        setViewTreeEnabled(section, enabled);
    }

    private void setViewTreeEnabled(View view, boolean enabled) {
        view.setEnabled(enabled);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                setViewTreeEnabled(group.getChildAt(i), enabled);
            }
        }
    }

    private void updateSecondaryFieldsMode() {
        selectedCompOffDate = null;
        tvCompOffDate.setText("Comp Off Date");
        tvCompOffDate.setTextColor(COLOR_PLACEHOLDER);
        layoutCompOffDate.setVisibility(isCompensatoryOff() ? View.VISIBLE : View.GONE);

        selectedFromTime = null;
        selectedToTime = null;
        selectedFromSession = null;
        selectedToSession = null;
        tvFromTime.setTextColor(COLOR_PLACEHOLDER);
        tvToTime.setTextColor(COLOR_PLACEHOLDER);

        if (usesSessionDropdown()) {
            tvFromTime.setText("From Session");
            tvToTime.setText("To Session");
            ivFromTimeIcon.setImageResource(android.R.drawable.arrow_down_float);
            ivToTimeIcon.setImageResource(android.R.drawable.arrow_down_float);
            if (sessionDropDownList.isEmpty()) {
                getSessionsList(null);
            }
        } else {
            tvFromTime.setText("From Time");
            tvToTime.setText("To Time");
            ivFromTimeIcon.setImageResource(android.R.drawable.ic_menu_recent_history);
            ivToTimeIcon.setImageResource(android.R.drawable.ic_menu_recent_history);
            Calendar anchor = selectedFromDate != null ? selectedFromDate : selectedToDate;
            if (anchor != null) {
                applySyncedDate(anchor);
            }
        }
    }

    private void applySyncedDate(Calendar date) {
        selectedFromDate = (Calendar) date.clone();
        selectedToDate = (Calendar) date.clone();
        String formatted = displayDateFmt.format(date.getTime());
        tvFromDate.setText(formatted);
        tvFromDate.setTextColor(COLOR_VALUE);
        tvToDate.setText(formatted);
        tvToDate.setTextColor(COLOR_VALUE);
    }

    private int compareDays(Calendar a, Calendar b) {
        int ya = a.get(Calendar.YEAR), yb = b.get(Calendar.YEAR);
        if (ya != yb) return Integer.compare(ya, yb);
        return Integer.compare(a.get(Calendar.DAY_OF_YEAR), b.get(Calendar.DAY_OF_YEAR));
    }

    private int minutesOfDay(Calendar c) {
        return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
    }

    private Date combineDateAndTime(Calendar date, Calendar time) {
        Calendar merged = Calendar.getInstance();
        merged.set(
                date.get(Calendar.YEAR),
                date.get(Calendar.MONTH),
                date.get(Calendar.DAY_OF_MONTH),
                time.get(Calendar.HOUR_OF_DAY),
                time.get(Calendar.MINUTE),
                0
        );
        return merged.getTime();
    }

    // --------------------------------------------------
    // CC MAIL FUNCTIONALITY
    // --------------------------------------------------

    private void addCCMail() {
        ccMailList.add(new MailCC_Model(""));
        ccApplicationAdapter.notifyItemInserted(ccMailList.size() - 1);
    }

    public void removeCCMail(int position) {
        if (ccMailList.size() <= 1) {
            ccMailList.set(0, new MailCC_Model(""));
            ccApplicationAdapter.notifyItemChanged(0);
            return;
        }
        if (position >= 0 && position < ccMailList.size()) {
            ccMailList.remove(position);
            ccApplicationAdapter.notifyItemRemoved(position);
        }
    }

    // --------------------------------------------------
    // DATE & TIME PICKERS WITH VALIDATIONS
    // --------------------------------------------------

    private void pickCompOffDate() {
        Calendar initial = selectedCompOffDate != null ? selectedCompOffDate : Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(year, month, dayOfMonth, 0, 0, 0);
                    chosen.set(Calendar.MILLISECOND, 0);
                    selectedCompOffDate = chosen;
                    tvCompOffDate.setText(displayDateFmt.format(chosen.getTime()));
                    tvCompOffDate.setTextColor(COLOR_VALUE);
                },
                initial.get(Calendar.YEAR),
                initial.get(Calendar.MONTH),
                initial.get(Calendar.DAY_OF_MONTH)
        );
        datePicker.show();
    }

    private void pickFromDate() {
        Calendar initial = selectedFromDate != null
                ? selectedFromDate
                : (selectedToDate != null ? selectedToDate : Calendar.getInstance());

        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(year, month, dayOfMonth, 0, 0, 0);
                    chosen.set(Calendar.MILLISECOND, 0);

                    if (usesSessionDropdown()) {
                        if (selectedToDate != null && compareDays(chosen, selectedToDate) > 0) {
                            showAlert("From Date cannot be after To Date.");
                            return;
                        }
                        selectedFromDate = chosen;
                        tvFromDate.setText(displayDateFmt.format(chosen.getTime()));
                        tvFromDate.setTextColor(COLOR_VALUE);
                    } else {
                        applySyncedDate(chosen);
                    }
                },
                initial.get(Calendar.YEAR),
                initial.get(Calendar.MONTH),
                initial.get(Calendar.DAY_OF_MONTH)
        );

        if (usesSessionDropdown() && selectedToDate != null) {
            Calendar maxDate = (Calendar) selectedToDate.clone();
            maxDate.set(Calendar.HOUR_OF_DAY, 23);
            maxDate.set(Calendar.MINUTE, 59);
            maxDate.set(Calendar.SECOND, 59);
            datePicker.getDatePicker().setMaxDate(maxDate.getTimeInMillis());
        }
        datePicker.show();
    }

    private void pickToDate() {
        Calendar initial = selectedToDate != null
                ? selectedToDate
                : (selectedFromDate != null ? selectedFromDate : Calendar.getInstance());

        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(year, month, dayOfMonth, 0, 0, 0);
                    chosen.set(Calendar.MILLISECOND, 0);

                    if (usesSessionDropdown()) {
                        if (selectedFromDate != null && compareDays(chosen, selectedFromDate) < 0) {
                            showAlert("To Date cannot be before From Date.");
                            return;
                        }
                        selectedToDate = chosen;
                        tvToDate.setText(displayDateFmt.format(chosen.getTime()));
                        tvToDate.setTextColor(COLOR_VALUE);
                    } else {
                        applySyncedDate(chosen);
                    }
                },
                initial.get(Calendar.YEAR),
                initial.get(Calendar.MONTH),
                initial.get(Calendar.DAY_OF_MONTH)
        );

        if (usesSessionDropdown() && selectedFromDate != null) {
            Calendar minDate = (Calendar) selectedFromDate.clone();
            minDate.set(Calendar.HOUR_OF_DAY, 0);
            minDate.set(Calendar.MINUTE, 0);
            minDate.set(Calendar.SECOND, 0);
            datePicker.getDatePicker().setMinDate(minDate.getTimeInMillis());
        }
        datePicker.show();
    }

    private void pickFromTime() {
        Calendar initial = selectedFromTime != null ? selectedFromTime : Calendar.getInstance();
        TimePickerDialog timePicker = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    chosen.set(Calendar.MINUTE, minute);
                    chosen.set(Calendar.SECOND, 0);

                    if (selectedToTime != null && minutesOfDay(chosen) > minutesOfDay(selectedToTime)) {
                        showAlert("From Time cannot be after To Time.");
                        return;
                    }
                    selectedFromTime = chosen;
                    tvFromTime.setText(displayTimeFmt.format(chosen.getTime()));
                    tvFromTime.setTextColor(COLOR_VALUE);
                },
                initial.get(Calendar.HOUR_OF_DAY),
                initial.get(Calendar.MINUTE),
                false
        );
        timePicker.show();
    }

    private void pickToTime() {
        Calendar initial = selectedToTime != null
                ? selectedToTime
                : (selectedFromTime != null ? selectedFromTime : Calendar.getInstance());
        TimePickerDialog timePicker = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    chosen.set(Calendar.MINUTE, minute);
                    chosen.set(Calendar.SECOND, 0);

                    if (selectedFromTime != null && minutesOfDay(chosen) < minutesOfDay(selectedFromTime)) {
                        showAlert("To Time cannot be before From Time.");
                        return;
                    }
                    selectedToTime = chosen;
                    tvToTime.setText(displayTimeFmt.format(chosen.getTime()));
                    tvToTime.setTextColor(COLOR_VALUE);
                },
                initial.get(Calendar.HOUR_OF_DAY),
                initial.get(Calendar.MINUTE),
                false
        );
        timePicker.show();
    }

    // --------------------------------------------------
    // API: GET WORK & DUTY LOOKUP TYPES
    // --------------------------------------------------

    private void getDropDownList() {
        CustomLoader.show(this, "Please wait...");
        AndroidNetworking.get(APi.GET_ALL_LOOK_UP_TYPE)
                .addQueryParameter("LookUpTypeID", "6")
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        CustomLoader.dismiss();
                        try {
                            Log.e(TAG, "GET_ALL_LOOK_UP_TYPE: " + response.toString(4));
                            if (response.optBoolean("responseStatus")) {
                                JSONArray responseData = response.optJSONArray("responseData");
                                if (responseData != null) {
                                    dropDownList.clear();
                                    dropDownList.add(new DropDownListModel("Select Work and Duty type", 0));
                                    for (int i = 0; i < responseData.length(); i++) {
                                        JSONObject item = responseData.optJSONObject(i);
                                        if (item != null) {
                                            long id = item.optLong("ID");
                                            String name = item.optString("Name", "").trim();
                                            if (!name.isEmpty()) {
                                                dropDownList.add(new DropDownListModel(name, id));
                                            }
                                        }
                                    }

                                    dropDownListAdapter = new DropDownListAdapter(WorkAndOnDutyApplicationActivity.this, dropDownList);
                                    spLeaveType.setAdapter(dropDownListAdapter);
                                    spLeaveType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                        @Override
                                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                                            if (position > 0) {
                                                DropDownListModel chosen = dropDownList.get(position);
                                                boolean didChange = selectedLookUpTypeID != chosen.getID();
                                                selectedLookUpTypeID = chosen.getID();
                                                tvSelectedType.setText(chosen.getName());
                                                tvSelectedType.setTextColor(COLOR_VALUE);
                                                setFormEnabled(true);
                                                if (didChange) {
                                                    updateSecondaryFieldsMode();
                                                }
                                            } else {
                                                selectedLookUpTypeID = 0;
                                                tvSelectedType.setText("Select Work and Duty type");
                                                tvSelectedType.setTextColor(COLOR_PLACEHOLDER);
                                                layoutCompOffDate.setVisibility(View.GONE);
                                                setFormEnabled(false);
                                            }
                                        }

                                        @Override
                                        public void onNothingSelected(AdapterView<?> parent) {
                                        }
                                    });
                                }
                            } else {
                                String msg = response.optString("responseText", "Failed to load work & duty types.");
                                showAlert(msg.isEmpty() ? "Failed to load work & duty types." : msg);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "GET_ALL_LOOK_UP_TYPE_EXCEPTION", e);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        CustomLoader.dismiss();
                        Log.e(TAG, "GET_ALL_LOOK_UP_TYPE_error: " + anError.getErrorBody());
                        showAlert(APi.ERROR_MESSAGE);
                    }
                });
    }

    // --------------------------------------------------
    // API: GET SESSIONS LIST
    // --------------------------------------------------

    private void getSessionsList(@Nullable Boolean openForIsFrom) {
        CustomLoader.show(this, "Please wait...");
        AndroidNetworking.get(APi.GET_SESSIONS_LIST)
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        CustomLoader.dismiss();
                        try {
                            Log.e(TAG, "GET_SESSIONS_LIST: " + response.toString(4));
                            sessionDropDownList.clear();
                            if (response.optBoolean("responseStatus")) {
                                JSONArray responseData = response.optJSONArray("responseData");
                                if (responseData != null) {
                                    sessionDropDownList.add(new DropDownListModel("Select Session", 0));
                                    for (int i = 0; i < responseData.length(); i++) {
                                        JSONObject item = responseData.optJSONObject(i);
                                        if (item != null) {
                                            long id = item.optLong("ID");
                                            String name = item.optString("Name", "").trim();
                                            if (!name.isEmpty()) {
                                                sessionDropDownList.add(new DropDownListModel(name, id));
                                            }
                                        }
                                    }
                                }

                                if (openForIsFrom != null && sessionDropDownList.size() > 1) {
                                    showSessionSelectionPopup(openForIsFrom);
                                }
                            } else {
                                String msg = response.optString("responseText", "Failed to load sessions.");
                                showAlert(msg.isEmpty() ? "Failed to load sessions." : msg);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "GET_SESSIONS_LIST_EXCEPTION", e);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        CustomLoader.dismiss();
                        Log.e(TAG, "GET_SESSIONS_LIST_error: " + anError.getErrorBody());
                        showAlert(APi.ERROR_MESSAGE);
                    }
                });
    }

    private void showSessionSelectionPopup(boolean isFrom) {

        if (sessionDropDownList.isEmpty()) {
            return;
        }

        String[] sessionNames = new String[sessionDropDownList.size() - 1];

        for (int i = 1; i < sessionDropDownList.size(); i++) {
            sessionNames[i - 1] = sessionDropDownList.get(i).getName();
        }

        new AlertDialog.Builder(this)
                .setTitle(isFrom ? "Select From Session" : "Select To Session")
                .setItems(sessionNames, (dialog, which) -> {

                    DropDownListModel selectedSession =
                            sessionDropDownList.get(which + 1);

                    if (isFrom) {
                        selectedFromSession = selectedSession;
                        tvFromTime.setText(selectedSession.getName());
                        tvFromTime.setTextColor(COLOR_VALUE);
                    } else {
                        selectedToSession = selectedSession;
                        tvToTime.setText(selectedSession.getName());
                        tvToTime.setTextColor(COLOR_VALUE);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // --------------------------------------------------
    // VALIDATE & SUBMIT CREATE WORK AND DUTY REQUEST
    // --------------------------------------------------

    private void validateAndSubmit() {
        if (isSubmitting) return;

        String empId = pref.getSecureEmpId() != null ? pref.getSecureEmpId().trim() : "";
        if (empId.isEmpty()) {
            showAlert("Employee ID not found.");
            return;
        }
        if (selectedLookUpTypeID <= 0) {
            showAlert("Please select Work and Duty type.");
            return;
        }
        if (isCompensatoryOff() && selectedCompOffDate == null) {
            showAlert("Please select Comp Off Date.");
            return;
        }
        if (selectedFromDate == null || selectedToDate == null) {
            showAlert("Please select From Date and To Date.");
            return;
        }

        int dateOrder = compareDays(selectedFromDate, selectedToDate);
        if (dateOrder > 0) {
            showAlert("From Date cannot be after To Date.");
            return;
        }
        if (!usesSessionDropdown() && dateOrder != 0) {
            showAlert("From Date and To Date must be the same.");
            return;
        }

        String fromDateStr;
        String toDateStr;
        Object fromSessionValue;
        Object toSessionValue;

        if (usesSessionDropdown()) {
            if (selectedFromSession == null || selectedFromSession.getID() <= 0
                    || selectedToSession == null || selectedToSession.getID() <= 0) {
                showAlert("Please select From Session and To Session.");
                return;
            }
            fromDateStr = apiDateFmt.format(selectedFromDate.getTime());
            toDateStr = apiDateFmt.format(selectedToDate.getTime());
            fromSessionValue = selectedFromSession.getID();
            toSessionValue = selectedToSession.getID();
        } else {
            if (selectedFromTime == null || selectedToTime == null) {
                showAlert("Please select From Time and To Time.");
                return;
            }
            if (minutesOfDay(selectedFromTime) > minutesOfDay(selectedToTime)) {
                showAlert("From Time cannot be after To Time.");
                return;
            }
            fromDateStr = apiDateTimeFmt.format(combineDateAndTime(selectedFromDate, selectedFromTime));
            toDateStr = apiDateTimeFmt.format(combineDateAndTime(selectedToDate, selectedToTime));
            fromSessionValue = JSONObject.NULL;
            toSessionValue = JSONObject.NULL;
        }

        String reason = etReason.getText().toString().trim();
        if (reason.isEmpty()) {
            showAlert("Please enter a reason.");
            return;
        }

        ArrayList<String> emails = new ArrayList<>();
        for (MailCC_Model model : ccMailList) {
            if (model != null && model.getCc_mail() != null) {
                String trimmed = model.getCc_mail().trim();
                if (!trimmed.isEmpty()) {
                    emails.add(trimmed);
                }
            }
        }
        String ccEmails = TextUtils.join(",", emails);
        String alternatePhone = etAlternatePhone.getText().toString().trim();

        long companyId;
        try {
            long parsed = Long.parseLong(pref.getCompanyID().trim());
            companyId = parsed > 0 ? parsed : 1090000001L;
        } catch (Exception e) {
            companyId = 1090000001L;
        }

        JSONObject payload = new JSONObject();
        try {
            payload.put("WorkAndDutyRequestID", 0);
            payload.put("FKEmployeeID", empId);
            payload.put("FKCompanyID", companyId);
            payload.put("FKCreatedByEmployeeID", empId);
            payload.put("FKLastUpdatedByEmployeeID", empId);
            payload.put("FKWorkAndDutyTypeLookUpID", selectedLookUpTypeID);
            payload.put("CCApplicationToEmailID", ccEmails);
            payload.put("FromDate", fromDateStr);
            payload.put("FromSession", fromSessionValue);
            payload.put("ToDate", toDateStr);
            payload.put("ToSession", toSessionValue);
            payload.put("Reason", reason);
            payload.put("AlternatePhone", alternatePhone);
            payload.put("Document", JSONObject.NULL);
            payload.put("DocumentFileName", selectedFileName.isEmpty() ? JSONObject.NULL : selectedFileName);
            payload.put("DocumentFileContent", base64File.isEmpty() ? JSONObject.NULL : base64File);
            payload.put("WorkAndDutyRequestStatusID", 1);
            payload.put("CompoffDate", isCompensatoryOff() && selectedCompOffDate != null
                    ? apiDateFmt.format(selectedCompOffDate.getTime())
                    : JSONObject.NULL);

            createWorkAndDutyRequestAPI(payload);
        } catch (Exception e) {
            Log.e(TAG, "BUILD_PAYLOAD_EXCEPTION", e);
            showAlert("Unable to build request payload.");
        }
    }

    private void createWorkAndDutyRequestAPI(JSONObject payload) {
        isSubmitting = true;
        btnSubmitContainer.setEnabled(false);
        CustomLoader.show(this, "Submitting...");

        AndroidNetworking.post(APi.CREATE_WORK_AND_DUTY_REQUEST)
                .addJSONObjectBody(payload)
                .setTag("createWorkDuty")
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        CustomLoader.dismiss();
                        isSubmitting = false;
                        btnSubmitContainer.setEnabled(true);
                        try {
                            Log.e(TAG, "CREATE_WORK_AND_DUTY_REQUEST: " + response.toString(4));
                            boolean responseStatus = response.optBoolean("responseStatus", false);
                            String responseText = response.optString("responseText", "").trim();

                            if (responseStatus) {
                                ShowDialog.showSuccessDialog(WorkAndOnDutyApplicationActivity.this, responseText.isEmpty() ? "Work & Duty request submitted successfully." : responseText, () -> finish());
                            } else {
                                showAlert(responseText.isEmpty() ? "Failed to submit Work & Duty request." : responseText);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "CREATE_WORK_AND_DUTY_EXCEPTION", e);
                            showAlert("Invalid response from server.");
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        CustomLoader.dismiss();
                        isSubmitting = false;
                        btnSubmitContainer.setEnabled(true);
                        Log.e(TAG, "CREATE_WORK_AND_DUTY_error: " + anError.getErrorBody());
                        showAlert(APi.ERROR_MESSAGE);
                    }
                });
    }

    // --------------------------------------------------
    // ATTACHMENT (SINGLE PDF OR IMAGE: CAMERA / GALLERY / PDF)
    // --------------------------------------------------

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

        if (requestCode == REQUEST_GALLERY && resultCode == RESULT_OK && data != null) {
            selectedUri = data.getData();
        } else if (requestCode == AndroidXCameraActivity.LONG_IMAGE_RESULT_CODE && resultCode == 100 && data != null) {
            String imagePath = data.getStringExtra("image");
            if (imagePath != null && !imagePath.isEmpty()) {
                File imageFile = new File(imagePath);
                if (imageFile.exists()) {
                    selectedUri = Uri.fromFile(imageFile);
                }
            }
        } else if (requestCode == REQUEST_PDF && resultCode == RESULT_OK && data != null) {
            selectedUri = data.getData();
            if (selectedUri != null) {
                try {
                    getContentResolver().takePersistableUriPermission(
                            selectedUri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                    );
                } catch (Exception e) {
                    Log.e(TAG, "Persistable URI permission error", e);
                }
            }
        }

        if (selectedUri != null) {
            String candidateName = getFileName(selectedUri);
            String ext = getFileExtension(selectedUri, candidateName);
            if (!ALLOWED_EXTENSIONS.contains(ext)) {
                showAlert("Only PDF and image files (.pdf, .jpg, .jpeg, .png) are allowed.");
                return;
            }
            try {
                selectedFileName = candidateName;
                base64File = convertUriToBase64(selectedUri);
                tvAttachedDocument.setText(selectedFileName);
                tvAttachedDocument.setTextColor(COLOR_VALUE);
            } catch (IOException e) {
                Log.e(TAG, "DOCUMENT_READ_ERROR", e);
                showAlert("Unable to read the attached document. Please re-attach and try again.");
            }
        } else if ((requestCode == REQUEST_GALLERY
                || requestCode == REQUEST_PDF
                || requestCode == AndroidXCameraActivity.LONG_IMAGE_RESULT_CODE)
                && resultCode == RESULT_OK) {
            Toast.makeText(this, "Unable to read selected document", Toast.LENGTH_SHORT).show();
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
            if (ext != null) return ext.toLowerCase(Locale.ENGLISH);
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
            Log.e(TAG, "Filename error", e);
        }
        return fileName;
    }

    // --------------------------------------------------
    // HELPERS
    // --------------------------------------------------

    private void showAlert(String message) {
        ShowDialog.showAlertDialog(WorkAndOnDutyApplicationActivity.this, message, () -> {});
    }

    @Override
    protected void onDestroy() {
        CustomLoader.dismiss();
        super.onDestroy();
    }
}
