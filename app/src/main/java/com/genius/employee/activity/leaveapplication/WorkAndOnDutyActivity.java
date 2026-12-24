package com.genius.employee.activity.leaveapplication;

import static com.genius.employee.intentanim.CustomIntent.customType;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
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
import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.adapter.WorkAndDutyAdapter;
import com.genius.employee.activity.leaveapplication.model.DropDownListModel;
import com.genius.employee.activity.leaveapplication.model.WorkAndDutyItem;
import com.genius.employee.utility.APi;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;

public class WorkAndOnDutyActivity extends AppCompatActivity {
    private static final String TAG = "WorkAndOnDutyActivity";
    private static final String FILTER_ALL = "All Requests";

    private static final String TYPE_WFH = "Work From Home";

    private static final String TYPE_TOUR = "Tour";

    private static final String TYPE_ON_DUTY = "On Duty";


    private TextView tvTotalCount, tvCountWFH, tvCountTour, tvCountOnDuty, tvSelectedFilter;

    private LinearLayout statWFH, statTour, statOnDuty;

    private TextView activeChip;

    private TextView chipFromDate, chipToDate, chipType, chipStatus;



    private WorkAndDutyAdapter adapter;

    private ArrayList<WorkAndDutyItem> allItems;
    ArrayList<DropDownListModel> dropDownList = new ArrayList<>();
    private String selectedFilterType = FILTER_ALL;
    ProgressDialog progressBar;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#093C9B"));
        setContentView(R.layout.activity_work_duty);


        initViews();
        seedDummyData();
        updateSummaryCounts();
        applyFilter(FILTER_ALL, true);
        getDropDownList();
    }

    private void initViews() {
        progressBar = new ProgressDialog(this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvCountWFH = findViewById(R.id.tvCountWFH);
        tvCountTour = findViewById(R.id.tvCountTour);
        tvCountOnDuty = findViewById(R.id.tvCountOnDuty);
        tvSelectedFilter = findViewById(R.id.tvSelectedFilter);
        statWFH = findViewById(R.id.statWFH);
        statTour = findViewById(R.id.statTour);
        statOnDuty = findViewById(R.id.statOnDuty);
        chipFromDate = findViewById(R.id.chipFromDate);
        chipToDate = findViewById(R.id.chipToDate);
        chipType = findViewById(R.id.chipType);
        chipStatus = findViewById(R.id.chipStatus);

        RecyclerView rv = findViewById(R.id.rvWorkDuty);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new WorkAndDutyAdapter(/*item ->*/

                /*new AlertDialog.Builder(this)

                        .setTitle(item.type)

                        .setMessage(item.fromDate + " to " + item.toDate + "\nDuration: " + item.durationText + " · " + item.status)

                        .setPositiveButton("OK", null)

                        .show()*/

        );

        rv.setAdapter(adapter);



        findViewById(R.id.btnBack).setOnClickListener(v -> finish());



        statWFH.setOnClickListener(v -> toggleStatFilter(v, TYPE_WFH));

        statTour.setOnClickListener(v -> toggleStatFilter(v, TYPE_TOUR));

        statOnDuty.setOnClickListener(v -> toggleStatFilter(v, TYPE_ON_DUTY));



        findViewById(R.id.layoutDropdown).setOnClickListener(v -> showFilterDialog());



        View.OnClickListener chipListener = v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            TextView clicked = (TextView) v;
            activeChip = (activeChip == clicked) ? null : clicked;
            updateChipStyles();
            Toast.makeText(this, clicked.getText() + " filter selected.", Toast.LENGTH_SHORT).show();
        };

        chipFromDate.setOnClickListener(chipListener);
        chipToDate.setOnClickListener(chipListener);
        chipType.setOnClickListener(chipListener);
        chipStatus.setOnClickListener(chipListener);



        findViewById(R.id.btnApplyWorkDuty).setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            Intent intent = new Intent(WorkAndOnDutyActivity.this, WorkAndOnDutyApplicationActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            customType(WorkAndOnDutyActivity.this, "left-to-right");
        });
    }

    private void getDropDownList() {
        progressBar.show();
        AndroidNetworking.get(APi.GET_ALL_LOOK_UP_TYPE)
                .addQueryParameter("LookUpTypeID","6")
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            progressBar.dismiss();
                            Log.e(TAG, "GET_ALL_LOOK_UP_TYPE: "+response.toString(4));
                            if (response.optBoolean("responseStatus")) {

                                JSONArray responseData = response.optJSONArray("responseData");

                                if (responseData != null) {

                                    for (int i = 0; i < responseData.length(); i++) {

                                        JSONObject item = responseData.optJSONObject(i);

                                        if (item != null) {

                                            long id = item.optLong("ID");
                                            String name = item.optString("Name");

                                            dropDownList.add(new DropDownListModel(name, id));
                                        }
                                    }
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "GET_ALL_LOOK_UP_TYPE_error: "+anError.getErrorBody());
                    }
                });
    }


    private void seedDummyData() {
        allItems = new ArrayList<>();
        allItems.add(new WorkAndDutyItem(TYPE_WFH,

                "07 Dec 2026",

                "07 Dec 2026",

                "1 day",

                "Remote work · Dec 2026",

                "Applied",

                R.drawable.ic_home,

                Color.parseColor("#1D6FD6"),

                Color.parseColor("#EAF3FF"),

                Color.parseColor("#1D6FD6")));

        allItems.add(new WorkAndDutyItem(

                TYPE_TOUR,

                "08 Dec 2026",

                "08 Dec 2026",

                "1 day",

                "Official travel · Dec 2026",

                "Applied",

                R.drawable.airplane,

                Color.parseColor("#0D9488"),

                Color.parseColor("#E6FBF7"),

                Color.parseColor("#0A7A70")

        ));

        allItems.add(new WorkAndDutyItem(

                TYPE_ON_DUTY,

                "09 Dec 2026",

                "09 Dec 2026",

                "1 day",

                "Client / field visit · Dec 2026",

                "Applied",

                R.drawable.suitcase,

                Color.parseColor("#EB910C"),

                Color.parseColor("#FFF6E3"),

                Color.parseColor("#C86D00")

        ));
    }



    private void updateSummaryCounts() {

        int wfh = 0, tour = 0, onDuty = 0;

        for (WorkAndDutyItem item : allItems) {
            if (TYPE_WFH.equals(item.type)) wfh++;
            else if (TYPE_TOUR.equals(item.type)) tour++;
            else if (TYPE_ON_DUTY.equals(item.type)) onDuty++;
        }

        tvCountWFH.setText(String.valueOf(wfh));
        tvCountTour.setText(String.valueOf(tour));
        tvCountOnDuty.setText(String.valueOf(onDuty));
    }



    private void toggleStatFilter(View v, String type) {
        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        String next = selectedFilterType.equals(type) ? FILTER_ALL : type;
        applyFilter(next, false);
    }



    /*private void showFilterDialog() {

        final String[] options = {FILTER_ALL, TYPE_WFH, TYPE_TOUR, TYPE_ON_DUTY};

        new AlertDialog.Builder(this)

                .setTitle("Filter Requests")

                .setItems(options, (dialog, which) -> applyFilter(options[which], false))

                .show();

    }*/


    private void showFilterDialog() {

        View view = getLayoutInflater().inflate(
                R.layout.dialog_filter_requests, null);

        RadioGroup radioGroup = view.findViewById(R.id.radioGroupFilter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .create();

        for (DropDownListModel item : dropDownList) {

            RadioButton radioButton = new RadioButton(this);

            radioButton.setText(item.getName());
            radioButton.setTag(item.getID());

            radioButton.setTextSize(15);
            radioButton.setTextColor(Color.BLACK);
            radioButton.setButtonTintList(
                    ColorStateList.valueOf(Color.parseColor("#05A761")));

            radioButton.setPadding(8, 8, 8, 8);

            radioGroup.addView(radioButton);
        }

        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {

            RadioButton selectedButton =
                    view.findViewById(checkedId);

            if (selectedButton != null) {

                long selectedID = (long) selectedButton.getTag();
                String selectedName = selectedButton.getText().toString();

                applyFilter(selectedName, false);

                dialog.dismiss();
            }
        });

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent);
        }
    }




    private void applyFilter(String type, boolean animate) {
        selectedFilterType = type;

        tvSelectedFilter.setText(type);

        ArrayList<WorkAndDutyItem> filtered = new ArrayList<>();
        if (FILTER_ALL.equals(type)) {
            filtered.addAll(allItems);
        } else {
            for (WorkAndDutyItem item : allItems) {
                if (item.type.equals(type)) filtered.add(item);
            }
        }

        tvTotalCount.setText(filtered.size() + " Total");



        setStatHighlight(statWFH, TYPE_WFH.equals(type), "#EAF3FF");
        setStatHighlight(statTour, TYPE_TOUR.equals(type), "#E6FBF7");
        setStatHighlight(statOnDuty, TYPE_ON_DUTY.equals(type), "#FFF6E3");

        adapter.submitList(filtered, animate);
    }



    private void setStatHighlight(View view, boolean active, String hexColor) {
        if (!active) {
            view.setBackground(null);
            return;
        }
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(12 * getResources().getDisplayMetrics().density);
        view.setBackground(bg);
    }



    private void updateChipStyles() {
        TextView[] chips = {chipFromDate, chipToDate, chipType, chipStatus};
        for (TextView chip : chips) {
            boolean isActive = (chip == activeChip);
            chip.setBackgroundResource(isActive ? R.drawable.bg_chip_active : R.drawable.bg_chip_inactive);
            chip.setTextColor(Color.parseColor(isActive ? "#FFFFFF" : "#334155"));
            chip.setElevation(isActive ? 4f : 0f);
        }
    }
}