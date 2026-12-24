package com.genius.employee.activity.leaveapplication;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONArrayRequestListener;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.adapter.CCApplicationAdapter;
import com.genius.employee.activity.leaveapplication.adapter.DropDownListAdapter;
import com.genius.employee.activity.leaveapplication.model.DropDownListModel;
import com.genius.employee.activity.leaveapplication.model.MailCC_Model;
import com.genius.employee.utility.APi;
import com.genius.employee.utility.Pref;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class NewLeaveApplicationActivity extends AppCompatActivity {
    private static final String TAG = "NewLeaveApplicationActi";
    ArrayList<DropDownListModel> dropDownList = new ArrayList<>();
    ArrayList<DropDownListModel> sessionDropDownList = new ArrayList<>();
    TextView tvLeaveType,tvLeaveBalance,tvFromDate,tvToDate,tvEmployeeName;
    Spinner spLeaveType;
    ArrayList<MailCC_Model> ccMailList = new ArrayList<>();
    CCApplicationAdapter ccApplicationAdapter;
    Button btnCCMail;
    RecyclerView rvCCApplication;
    Pref pref;
    DropDownListAdapter dropDownListAdapter;
    ProgressDialog progressBar;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.new_leave_application_activity);
        initView();
        btnClick();
        getLeaveDropDown();
    }

    private void initView() {
        pref =  new Pref(NewLeaveApplicationActivity.this);
        progressBar = new ProgressDialog(this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        tvLeaveType = findViewById(R.id.tvLeaveType);
        tvLeaveBalance = findViewById(R.id.tvLeaveBalance);
        tvFromDate = findViewById(R.id.tvFromDate);
        tvToDate = findViewById(R.id.tvToDate);
        tvEmployeeName = findViewById(R.id.tvEmployeeName);
        spLeaveType = findViewById(R.id.spLeaveType);
        btnCCMail = findViewById(R.id.btnCCMail);
        rvCCApplication = findViewById(R.id.rvCCApplication);
        rvCCApplication.setLayoutManager(new LinearLayoutManager(this));
        tvEmployeeName.setText(pref.getEmpName()+" ("+pref.getEmpId()+")");
        ccMailList.add(new MailCC_Model(""));
        ccApplicationAdapter = new CCApplicationAdapter(this,"leave",ccMailList);
        rvCCApplication.setAdapter(ccApplicationAdapter);
    }

    private void btnClick() {
        spLeaveType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 1){
                    tvLeaveBalance.setText("12");
                } else if(position == 2){
                    tvLeaveBalance.setText("4");
                } else if(position == 3) {
                    tvLeaveBalance.setText("5");
                } else {
                    tvLeaveBalance.setText("");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        tvLeaveType.setOnClickListener(new View.OnClickListener() {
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
        btnCCMail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addCCMail();
            }
        });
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

    private void addCCMail() {
        ccMailList.add(new MailCC_Model(""));
        ccApplicationAdapter.notifyDataSetChanged();
    }

    public void removeCCMail(int position){
        ccMailList.remove(position);
        ccApplicationAdapter.notifyItemRangeRemoved(position,ccMailList.size());
    }

    private void getLeaveDropDown() {
        progressBar.show();
        AndroidNetworking.get(APi.LEAVE_TYPE_DROP_DOWN)
                .addQueryParameter("companyID",pref.getCompanyID())
                .addQueryParameter("EmployeeID",pref.getSecureEmpId())
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG, "LEAVE_DROP_DOWN: "+response.toString(4));
                            JSONObject jsonObject = response;
                            String responseText = jsonObject.optString("responseText");
                            boolean responseStatus = jsonObject.optBoolean("responseStatus");
                            String responseCode = jsonObject.optString("responseCode");
                            if (responseStatus && responseCode.equals("1")) {
                                JSONArray jsonArray = jsonObject.optJSONArray("responseData");
                                if (jsonArray != null && jsonArray.length() > 0) {
                                    dropDownList.add(new DropDownListModel("Leave Type",0));
                                    for (int i = 0; i < jsonArray.length(); i++) {
                                        JSONObject dropDownObject = jsonArray.optJSONObject(i);
                                        if (dropDownObject != null) {
                                            long ID = dropDownObject.optLong("ID");
                                            String Name = dropDownObject.optString("Name");
                                            dropDownList.add(new DropDownListModel(Name,ID));
                                        }
                                    }
                                    dropDownListAdapter = new DropDownListAdapter(NewLeaveApplicationActivity.this,dropDownList);
                                    spLeaveType.setAdapter(dropDownListAdapter);
                                    spLeaveType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                        @Override
                                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                                            if (position > 0){
                                                tvLeaveType.setText(dropDownList.get(position).getName());
                                                getLeaveBalanceCount(dropDownList.get(position).getID());
                                            }

                                        }

                                        @Override
                                        public void onNothingSelected(AdapterView<?> parent) {

                                        }
                                    });
                                    getSessionsList();
                                }
                            } else {
                                // Dropdown List
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "LEAVE_DROP_DOWN_error: "+anError.getErrorBody());
                    }
                });
    }

    private void getSessionsList() {
        AndroidNetworking.get(APi.GET_SESSIONS_LIST)
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            progressBar.dismiss();
                            Log.e(TAG, "GET_SESSIONS_LIST: "+response.toString(4));
                            JSONObject jsonObject = response;
                            if (jsonObject.optBoolean("responseStatus")) {
                                JSONArray responseData = jsonObject.optJSONArray("responseData");
                                if (responseData != null) {
                                    for (int i = 0; i < responseData.length(); i++) {
                                        JSONObject item = responseData.getJSONObject(i);
                                        int id = item.optInt("ID");
                                        String name = item.optString("Name");
                                        sessionDropDownList.add(new DropDownListModel(name,id));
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
                        Log.e(TAG, "GET_SESSIONS_LIST_error: "+anError.getErrorBody());
                    }
                });
    }

    private void getLeaveBalanceCount(long LeaveTypeID) {
        progressBar.show();
        AndroidNetworking.get(APi.LEAVE_BALANCE_COUNT)
                .addQueryParameter("companyID",pref.getCompanyID())
                .addQueryParameter("EmployeeID",pref.getSecureEmpId())
                .addQueryParameter("LeaveTypeID", String.valueOf(LeaveTypeID))
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            progressBar.dismiss();
                            Log.e(TAG, "LEAVE_BALANCE_COUNT: "+response.toString(4) );
                            JSONObject jsonObject = response;

                            if (jsonObject.optBoolean("responseStatus")) {

                                JSONObject responseData = jsonObject.optJSONObject("responseData");

                                if (responseData != null) {
                                    double openingBalance = responseData.optDouble("Opening", 0.0);
                                    double RemainingLeave = responseData.optDouble("RemainingLeave", 0.0);
                                    tvLeaveBalance.setText(String.valueOf(RemainingLeave));
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "LEAVE_BALANCE_COUNT_error: "+anError.getErrorBody());
                    }
                });
    }
}
