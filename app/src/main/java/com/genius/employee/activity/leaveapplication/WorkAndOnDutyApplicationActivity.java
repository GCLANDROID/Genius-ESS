package com.genius.employee.activity.leaveapplication;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.adapter.CCApplicationAdapter;
import com.genius.employee.activity.leaveapplication.adapter.DropDownListAdapter;
import com.genius.employee.activity.leaveapplication.model.DropDownListModel;
import com.genius.employee.activity.leaveapplication.model.MailCC_Model;
import com.genius.employee.utility.APi;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class WorkAndOnDutyApplicationActivity extends AppCompatActivity {
    private static final String TAG = "WorkAndOnDuty";
    Spinner spLeaveType,spFromSession,spToSession;
    TextView tvApplicationType;
    TextView tvFromDate,tvToDate,tvFromTime,tvToTime;
    RecyclerView rvCCApplication;
    ArrayList<MailCC_Model> ccMailList = new ArrayList<>();
    CCApplicationAdapter ccApplicationAdapter;
    Button btnCCMail;
    TextView tvFromSession,tvToSession;
    LinearLayout llSession,llTimeSelection;
    ArrayList<DropDownListModel> dropDownList = new ArrayList<>();
    ProgressDialog progressBar;
    DropDownListAdapter dropDownListAdapter;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_work_and_duty_application);
        initView();
        btnClick();
        getDropDownList();
    }


    private void initView() {
        progressBar = new ProgressDialog(this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        spLeaveType = findViewById(R.id.spLeaveType);
        spFromSession = findViewById(R.id.spFromSession);
        spToSession = findViewById(R.id.spToSession);
        tvFromDate = findViewById(R.id.tvFromDate);
        tvToDate = findViewById(R.id.tvToDate);
        tvFromTime = findViewById(R.id.tvFromTime);
        tvToTime = findViewById(R.id.tvToTime);
        tvApplicationType = findViewById(R.id.tvApplicationType);
        tvFromSession = findViewById(R.id.tvFromSession);
        tvToSession = findViewById(R.id.tvToSession);
        rvCCApplication = findViewById(R.id.rvCCApplication);
        btnCCMail = findViewById(R.id.btnCCMail);
        llSession = findViewById(R.id.llSession);
        llTimeSelection = findViewById(R.id.llTimeSelection);
        rvCCApplication.setLayoutManager(new LinearLayoutManager(this));
        ccMailList.add(new MailCC_Model(""));
        ccApplicationAdapter = new CCApplicationAdapter(this,"work_onduty",ccMailList);
        rvCCApplication.setAdapter(ccApplicationAdapter);
        String[] applicationTypeList = {
                "Select Work and Duty type",
                "Tour",
                "On Duty",
                "Work From home",
        };

        String[] sessionTypeList = {
                "Select Session Type",
                "First Half",
                "Second Half",
                "Full Day",
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, applicationTypeList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLeaveType.setAdapter(adapter);

        ArrayAdapter<String> adapterSession = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sessionTypeList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFromSession.setAdapter(adapterSession);
        spToSession.setAdapter(adapterSession);

        spLeaveType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(position > 0){
                    tvApplicationType.setText(applicationTypeList[position]);
                }
                if(position == 1 || position == 3){
                    llSession.setVisibility(View.VISIBLE);
                    llTimeSelection.setVisibility(View.GONE);
                } else {
                    llSession.setVisibility(View.GONE);
                    llTimeSelection.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spFromSession.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(position > 0){
                    tvFromSession.setText(sessionTypeList[position]);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spToSession.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(position > 0){
                    tvToSession.setText(sessionTypeList[position]);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void btnClick() {
        tvApplicationType.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                spLeaveType.performClick();
            }
        });
        tvFromDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickFromDate();
            }
        });
        tvToDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickToDate();
            }
        });
        tvFromTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickFromTime();
            }
        });
        tvToTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickToTime();
            }
        });
        btnCCMail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addCCMail();
            }
        });
        tvFromSession.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                spFromSession.performClick();
            }
        });
        tvToSession.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                spToSession.performClick();
            }
        });
    }

    private void addCCMail() {
        ccMailList.add(new MailCC_Model(""));
        ccApplicationAdapter.notifyDataSetChanged();
    }

    public void removeCCMail(int position){
        ccMailList.remove(position);
        ccApplicationAdapter.notifyItemRangeRemoved(position,ccMailList.size());
    }


    private void pickFromTime() {
        Calendar calendar = Calendar.getInstance();

        TimePickerDialog timePicker = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {

                    Calendar selectedTime = Calendar.getInstance();

                    selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedTime.set(Calendar.MINUTE, minute);

                    SimpleDateFormat sdf = new SimpleDateFormat(
                            "hh:mm a",
                            Locale.getDefault()
                    );

                    tvFromTime.setText(sdf.format(selectedTime.getTime()));

                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
        );

        timePicker.show();
    }

    private void pickToTime() {
        Calendar calendar = Calendar.getInstance();

        TimePickerDialog timePicker = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {

                    Calendar selectedTime = Calendar.getInstance();

                    selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedTime.set(Calendar.MINUTE, minute);

                    SimpleDateFormat sdf = new SimpleDateFormat(
                            "hh:mm a",
                            Locale.getDefault()
                    );

                    tvToTime.setText(sdf.format(selectedTime.getTime()));

                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
        );

        timePicker.show();
    }

    private void pickFromDate() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {

                    String date = String.format(
                            Locale.getDefault(),
                            "%02d-%02d-%04d",
                            dayOfMonth,
                            month + 1,
                            year
                    );

                    tvFromDate.setText(date);

                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePicker.show();
    }

    private void getDropDownList() {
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
                                    dropDownListAdapter = new DropDownListAdapter(WorkAndOnDutyApplicationActivity.this,dropDownList);
                                    spLeaveType.setAdapter(dropDownListAdapter);
                                    spLeaveType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                        @Override
                                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                                            tvApplicationType.setText(dropDownList.get(position).getName());
                                            if (dropDownList.get(position).getID() == 17 || dropDownList.get(position).getID() == 20){
                                                llSession.setVisibility(View.GONE);
                                                llTimeSelection.setVisibility(View.VISIBLE);
                                            } else {
                                                llSession.setVisibility(View.VISIBLE);
                                                llTimeSelection.setVisibility(View.GONE);
                                            }

                                        }

                                        @Override
                                        public void onNothingSelected(AdapterView<?> parent) {

                                        }
                                    });
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "GET_ALL_LOOK_UP_TYPE_error: "+anError.getErrorBody());
                    }
                });
    }

    private void pickToDate() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {

                    String date = String.format(
                            Locale.getDefault(),
                            "%02d-%02d-%04d",
                            dayOfMonth,
                            month + 1,
                            year
                    );

                    tvToDate.setText(date);

                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePicker.show();
    }
}
