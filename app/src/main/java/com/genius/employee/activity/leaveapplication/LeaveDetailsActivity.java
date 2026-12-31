
package com.genius.employee.activity.leaveapplication;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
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
import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.adapter.ViewLeaveAdapter;
import com.genius.employee.activity.leaveapplication.model.DropDownListModel;
import com.genius.employee.activity.leaveapplication.model.ViewLeaveItemModel;
import com.genius.employee.utility.APi;
import com.genius.employee.utility.Pref;
import com.genius.employee.utility.ShowDialog;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class LeaveDetailsActivity extends AppCompatActivity {

    private static final String TAG = "LeaveDetailsActivity";

    private TextView tvTotalCount;
    private TextView tvCountApplied;
    private TextView tvCountApproved;
    private TextView tvCountRejected;
    private TextView tvSelectedLeaveType;

    private LinearLayout tileApplied;
    private LinearLayout tileApproved;
    private LinearLayout tileRejected;

    private ArrayList<TextView> chips;

    private RecyclerView rvLeaves;
    private ViewLeaveAdapter adapter;

    // Original API data
    private final ArrayList<ViewLeaveItemModel> allItems = new ArrayList<>();

    // Data displayed in RecyclerView
    private final ArrayList<ViewLeaveItemModel> filteredItems = new ArrayList<>();

    private String selectedLeaveType = "All Leaves";
    private String selectedStatusFilter = null;

    private TextView activeChip = null;

    private Pref pref;
    ProgressDialog progressBar;
    ArrayList<DropDownListModel> dropDownList = new ArrayList<>();
    LinearLayout btnDropdown;
    public  static String EXTRA_EMPLOYEE_LEAVE_APPLY_ID = "employeeLeaveApplyID";
    public  static String EXTRA_START_DATE = "startDate";
    public  static String EXTRA_END_DATE= "EndDate";
    public  static String EXTRA_REASON= "Reason";
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leave_details);

        initView();
        setupListeners();
        styleChips();
        getLeaveDropDown();

    }
    private void getLeaveDropDown() {
        progressBar.show();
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
                                } else {
                                    progressBar.dismiss();
                                    Toast.makeText(LeaveDetailsActivity.this, "Leave types not available.", Toast.LENGTH_SHORT).show();
                                }
                                getLeaveHistory();
                            } else {
                                progressBar.dismiss();
                                Log.e(TAG, "Leave dropdown API failed: " + response.optString("responseText"));
                            }
                        } catch (Exception e) {
                            progressBar.dismiss();
                            Log.e(TAG, "LEAVE_DROP_DOWN_EXCEPTION", e);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "LEAVE_DROP_DOWN_error: " + anError.getErrorBody());
                    }
                });
    }

    // ----------------------------------------------------
    // INITIALIZATION
    // ----------------------------------------------------

    private void initView() {

        pref = new Pref(LeaveDetailsActivity.this);
        progressBar = new ProgressDialog(this);
        progressBar.setCancelable(false);
        progressBar.setMessage("Loading...");
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvCountApplied = findViewById(R.id.tvCountApplied);
        tvCountApproved = findViewById(R.id.tvCountApproved);
        tvCountRejected = findViewById(R.id.tvCountRejected);
        tvSelectedLeaveType = findViewById(R.id.tvSelectedLeaveType);
        btnDropdown = findViewById(R.id.btnDropdown);
        tileApplied = findViewById(R.id.tileApplied);
        tileApproved = findViewById(R.id.tileApproved);
        tileRejected = findViewById(R.id.tileRejected);

        TextView chipLeaveType = findViewById(R.id.chipLeaveType);
        TextView chipApplyDate = findViewById(R.id.chipApplyDate);
        TextView chipFromDate = findViewById(R.id.chipFromDate);
        TextView chipToDate = findViewById(R.id.chipToDate);
        TextView chipStatus = findViewById(R.id.chipStatus);

        chips = new ArrayList<>();
        chips.add(chipLeaveType);
        chips.add(chipApplyDate);
        chips.add(chipFromDate);
        chips.add(chipToDate);
        chips.add(chipStatus);

        rvLeaves = findViewById(R.id.rvLeaves);
        rvLeaves.setLayoutManager(new LinearLayoutManager(this));

        // Initialize adapter only once.
        // Adapter displays filteredItems.
        adapter = new ViewLeaveAdapter(this, filteredItems);
        rvLeaves.setAdapter(adapter);
        btnDropdown.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLeaveTypeDropdown();
            }
        });

    }

    // ----------------------------------------------------
    // GET LEAVE HISTORY API
    // ----------------------------------------------------

    private void getLeaveHistory() {
        progressBar.show();
        AndroidNetworking.get(APi.GET_EMPLOYEE_DETAILS)
                .addQueryParameter("CompanyID", pref.getCompanyID())
                .addQueryParameter("EmployeeID", pref.getSecureEmpId())
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressBar.dismiss();
                        if (response == null) {
                            Toast.makeText(LeaveDetailsActivity.this, "Empty server response", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Log.e(TAG, "GET_EMPLOYEE_LEAVE_APP: " + response.toString());

                        boolean responseStatus = response.optBoolean("responseStatus");
                        String responseCode = response.optString("responseCode");
                        String message = response.optString("responseText", "Something went wrong");

                        if (responseStatus && responseCode.equals("1")) {

                            JSONArray jsonArray = response.optJSONArray("responseData");// Clear previous records before parsing.
                            allItems.clear();
                            filteredItems.clear();
                            if (jsonArray != null) {
                                for (int i = 0; i < jsonArray.length(); i++) {
                                    JSONObject obj = jsonArray.optJSONObject(i);
                                    ViewLeaveItemModel item = parseLeaveItem(obj);

                                    allItems.add(item);
                                }
                            }

                            Log.e(TAG, "Total API records: " + allItems.size());

                            // Apply filters and update RecyclerView.
                            applyFilters();

                        } else {
                            allItems.clear();
                            filteredItems.clear();
                            adapter.notifyDataSetChanged();
                            updateSummaryCounts();
                            tvTotalCount.setText("0 Total");
                            Toast.makeText(LeaveDetailsActivity.this, message, Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "GET_EMPLOYEE_DETAILS_error: " + anError.getErrorDetail());
                        Toast.makeText(LeaveDetailsActivity.this, "Unable to load leave history. Please try again.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ----------------------------------------------------
    // JSON OBJECT TO MODEL
    // ----------------------------------------------------

    @Nullable
    private ViewLeaveItemModel parseLeaveItem(JSONObject obj) {

        String leaveTypeID = obj.optString("LeaveTypeID", "");

        String leaveTypeName;

        int accentColor;
        int backgroundColor;
        int textColor;

        switch (leaveTypeID) {

            case "CL":

                leaveTypeName = "Casual Leave";

                accentColor = Color.parseColor("#F04E23");
                backgroundColor = Color.parseColor("#FFF1EC");
                textColor = Color.parseColor("#C2410C");

                break;

            case "ML":

                leaveTypeName = "Medical Leave";

                accentColor = Color.parseColor("#8B2FC9");
                backgroundColor = Color.parseColor("#F5EEFF");
                textColor = Color.parseColor("#6B21A8");

                break;

            case "PL":

                leaveTypeName = "Privilege Leave";

                accentColor = Color.parseColor("#059669");
                backgroundColor = Color.parseColor("#E9FAF3");
                textColor = Color.parseColor("#047857");

                break;

            default:
                leaveTypeName = "Other Leave";

                accentColor = Color.parseColor("#059669");
                backgroundColor = Color.parseColor("#E9FAF3");
                textColor = Color.parseColor("#047857");
                // Ignore unsupported leave types.
                return null;
        }

        return new ViewLeaveItemModel(
                obj.optString("LeaveTypeID"),
                leaveTypeName,
                obj.optString("ApplyDate"),
                obj.optString("startDate"),
                obj.optString("EndDate"),
                obj.optString("NofoDays"),
                obj.optString("Reason"),
                obj.optString("LeaveSts"),
                obj.optString("EmployeeLeaveApplyID"),
                accentColor,
                backgroundColor,
                textColor
        );
    }

    // ----------------------------------------------------
    // FILTER DATA
    // ----------------------------------------------------


    private void applyFilters() {

        filteredItems.clear();

        for (ViewLeaveItemModel item : allItems) {

            if (item == null) {
                continue;
            }

            String status = item.LeaveSts == null
                    ? ""
                    : item.LeaveSts.trim();

            String leaveType = item.LeaveTypeID == null
                    ? ""
                    : item.LeaveTypeID.trim();

            String leaveTypeFullName = item.LeaveTypeFullName == null
                    ? ""
                    : item.LeaveTypeFullName.trim();

            // Leave Type Filter
            boolean matchesLeaveType =
                    selectedLeaveType == null
                            || selectedLeaveType.equalsIgnoreCase("All Leaves")
                            || leaveType.equalsIgnoreCase(selectedLeaveType)
                            || leaveTypeFullName.equalsIgnoreCase(selectedLeaveType)
                            || leaveType.isEmpty();

            // Status Filter
            boolean matchesStatus =
                    selectedStatusFilter == null
                            || status.equalsIgnoreCase(selectedStatusFilter)
                            || (selectedStatusFilter.equalsIgnoreCase("Reject")
                            && status.toLowerCase().startsWith("reject"));

            if (matchesLeaveType && matchesStatus) {
                filteredItems.add(item);
            }
        }

        if (tvSelectedLeaveType != null) {
            tvSelectedLeaveType.setText(selectedLeaveType);
        }

        if (tvTotalCount != null) {
            tvTotalCount.setText(filteredItems.size() + " Total");
        }

        updateSummaryCounts();

        updateStatusTileBackgrounds();

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }


    // ----------------------------------------------------
    // UPDATE SUMMARY COUNTS
    // ----------------------------------------------------


    private void updateSummaryCounts() {

        int applied = 0;
        int approved = 0;
        int rejected = 0;

        if (allItems != null) {

            for (ViewLeaveItemModel item : allItems) {

                // Skip null objects
                if (item == null) {
                    continue;
                }

                String status = item.LeaveSts == null
                        ? ""
                        : item.LeaveSts.trim().toLowerCase();

                if (status.equals("applied")) {

                    applied++;

                } else if (status.equals("approved")) {

                    approved++;

                } else if (status.startsWith("reject")) {

                    rejected++;
                }
            }
        }

        if (tvCountApplied != null) {
            tvCountApplied.setText(String.valueOf(applied));
        }

        if (tvCountApproved != null) {
            tvCountApproved.setText(String.valueOf(approved));
        }

        if (tvCountRejected != null) {
            tvCountRejected.setText(String.valueOf(rejected));
        }
    }


    // ----------------------------------------------------
    // STATUS FILTER
    // ----------------------------------------------------

    private void toggleStatusFilter(View view, String status) {

        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);

        if (status.equalsIgnoreCase(selectedStatusFilter)) {
            selectedStatusFilter = null;
        } else {
            selectedStatusFilter = status;
        }

        applyFilters();
    }

    private void updateStatusTileBackgrounds() {

        tileApplied.setBackground(
                "Applied".equals(selectedStatusFilter)
                        ? roundedRect(Color.parseColor("#ECFDF5"), null, 12)
                        : null
        );

        tileApproved.setBackground(
                "Approved".equals(selectedStatusFilter)
                        ? roundedRect(Color.parseColor("#EFF6FF"), null, 12)
                        : null
        );

        tileRejected.setBackground(
                "Reject".equals(selectedStatusFilter)
                        ? roundedRect(Color.parseColor("#FEF2F2"), null, 12)
                        : null
        );
    }

    // ----------------------------------------------------
    // CLICK LISTENERS
    // ----------------------------------------------------

    private void setupListeners() {

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        tileApplied.setOnClickListener(v ->
                toggleStatusFilter(v, "Applied"));

        tileApproved.setOnClickListener(v ->
                toggleStatusFilter(v, "Approved"));

        tileRejected.setOnClickListener(v ->
                toggleStatusFilter(v, "Reject"));

        for (TextView chip : chips) {

            chip.setOnClickListener(v -> {

                v.performHapticFeedback(
                        HapticFeedbackConstants.KEYBOARD_TAP
                );

                activeChip = (activeChip == chip) ? null : chip;

                styleChips();

                showAlert(
                        "Filter",
                        chip.getText() + " filter selected."
                );
            });
        }
    }

    // ----------------------------------------------------
    // CHIP DESIGN
    // ----------------------------------------------------

    private void styleChips() {

        for (TextView chip : chips) {

            boolean isActive = (chip == activeChip);

            if (isActive) {

                chip.setBackgroundResource(R.drawable.bg_chip_active);
                chip.setTextColor(Color.WHITE);
                chip.setElevation(dp(3));

            } else {

                chip.setBackgroundResource(R.drawable.bg_chip_inactive);
                chip.setTextColor(Color.parseColor("#334155"));
                chip.setElevation(0f);
            }
        }
    }

    // ----------------------------------------------------
    // ALERT DIALOG
    // ----------------------------------------------------

    private void showAlert(String title, String message) {

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    // ----------------------------------------------------
    // WITHDRAW DIALOG
    // ----------------------------------------------------

    public void showWithdrawDialog() {

        Dialog dialog = new Dialog(
                this,
                R.style.CustomDialogNew2
        );

        dialog.setContentView(R.layout.dialog_confirm_withdrawal);

        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent
            );

            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.95),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );

            dialog.getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_DIM_BEHIND
            );

            WindowManager.LayoutParams params =
                    dialog.getWindow().getAttributes();

            params.dimAmount = 0.5f;

            dialog.getWindow().setAttributes(params);
        }

        TextView btnWithdraw = dialog.findViewById(R.id.btnWithdraw);
        TextView btnCancel = dialog.findViewById(R.id.btnCancel);

        btnWithdraw.setOnClickListener(v -> {

            dialog.dismiss();

            // TODO: Implement withdrawal API call.
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.setCancelable(false);

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.95),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }

    // ----------------------------------------------------
    // BOTTOM SHEET
    // ----------------------------------------------------

    public void showBottomSheet() {

        BottomSheetDialog bottomSheetDialog =
                new BottomSheetDialog(this);

        View view = getLayoutInflater().inflate(
                R.layout.leave_details_drawer_layout,
                null
        );

        bottomSheetDialog.setContentView(view);

        bottomSheetDialog.setOnShowListener(dialog -> {

            BottomSheetDialog sheetDialog =
                    (BottomSheetDialog) dialog;

            FrameLayout bottomSheet =
                    sheetDialog.findViewById(
                            com.google.android.material.R.id.design_bottom_sheet
                    );

            if (bottomSheet != null) {

                bottomSheet.getLayoutParams().height =
                        ViewGroup.LayoutParams.MATCH_PARENT;

                bottomSheet.requestLayout();

                BottomSheetBehavior<FrameLayout> behavior =
                        BottomSheetBehavior.from(bottomSheet);

                behavior.setFitToContents(true);
                behavior.setSkipCollapsed(true);
                behavior.setState(
                        BottomSheetBehavior.STATE_EXPANDED
                );
            }
        });

        bottomSheetDialog.show();
    }

    // ----------------------------------------------------
    // DRAWABLE HELPERS
    // ----------------------------------------------------

    private int dp(float value) {

        return (int) (
                value * getResources().getDisplayMetrics().density + 0.5f
        );
    }

    private GradientDrawable roundedRect(
            int fillColor,
            Integer strokeColor,
            int radiusDp
    ) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(dp(radiusDp));
        drawable.setColor(fillColor);

        if (strokeColor != null) {
            drawable.setStroke(dp(1), strokeColor);
        }

        return drawable;
    }


    private void showLeaveTypeDropdown() {

        if (dropDownList == null || dropDownList.isEmpty()) {
            Toast.makeText(this, "Leave types not available.", Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayList<String> leaveTypeNames = new ArrayList<>();

        // Default option
        leaveTypeNames.add("All Leaves");

        // Add API dropdown values
        for (DropDownListModel item : dropDownList) {

            if (item == null || item.ID == 0) {
                continue;
            }

            leaveTypeNames.add(item.Name);
        }

        String[] options = leaveTypeNames.toArray(new String[0]);

        // Find currently selected position
        int selectedPosition = leaveTypeNames.indexOf(selectedLeaveType);

        if (selectedPosition < 0) {
            selectedPosition = 0;
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Select Leave Type")
                .setSingleChoiceItems(
                        options,
                        selectedPosition,
                        (dialogInterface, which) -> {

                            String selected = options[which];

                            // Update selected leave type
                            selectedLeaveType = selected;

                            // Update dropdown text
                            tvSelectedLeaveType.setText(selected);

                            // Apply existing filters
                            applyFilters();

                            dialogInterface.dismiss();
                        }
                )
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();
    }

    public void leaveWithdrawalApiCall(JSONObject jsonObject){
        progressBar.show();
        AndroidNetworking.put(APi.LEAVE_WITHDRAWAL)
                .addJSONObjectBody(jsonObject)
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            progressBar.dismiss();
                            Log.e(TAG, "LEAVE_WITHDRAWAL: "+response.toString(4));
                            if (response.optBoolean("responseStatus")){
                                ShowDialog.showSuccessDialog(LeaveDetailsActivity.this, response.optString("responseText"), new ShowDialog.ResultListener() {
                                    @Override
                                    public void onSuccess() {
                                        getLeaveHistory();
                                    }
                                });
                            } else {
                                ShowDialog.showAlertDialog(LeaveDetailsActivity.this, response.optString("responseText"), new ShowDialog.ResultListener() {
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
                        progressBar.dismiss();
                        Log.e(TAG, "LEAVE_WITHDRAWAL_error: "+anError.getErrorBody());
                    }
                });
    }

}
