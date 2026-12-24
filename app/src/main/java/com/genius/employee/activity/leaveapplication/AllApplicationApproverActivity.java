package com.genius.employee.activity.leaveapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.adapter.AllApplicationApprovelAdapter;
import com.genius.employee.activity.leaveapplication.model.AllApplicationModel;

import java.util.ArrayList;

public class AllApplicationApproverActivity extends AppCompatActivity {
    RecyclerView rvAllAppApproval;
    AllApplicationApprovelAdapter allApplicationApprovelAdapter;
    ArrayList<AllApplicationModel> allApplicationList;
    Spinner spLeaveType;
    TextView tvApplicationType;
    LinearLayout llSelectAllOption;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_application_approver);
        initView();
        btnClick();
    }



    private void initView() {
        String[] applicationTypeList = {
                "All Application",
                "Leave Application",
                "Tour",
                "On Duty",
                "Work From home",
        };
        allApplicationList = new ArrayList<>();
        allApplicationList.add(new AllApplicationModel("Prabir Kumar Kundu","2070003986","Work From Home","10-Dec-2026","11-Dec-2026","Approve","12-Dec-2026"));
        allApplicationList.add(new AllApplicationModel("Sagnik Chakraborty","2070002274","Casual Leave","01-Jan-2026","01-Jan-2026","Approve","12-Dec-2026"));
        allApplicationList.add(new AllApplicationModel("Amrit Shaw","2070002857","On Duty","01-Jan-2026","01-Jan-2026","Reject","12-Dec-2026"));
        allApplicationList.add(new AllApplicationModel("Arpan Saha","2070002241","Tour","01-Jan-2026","01-Jan-2026","Applied","12-Dec-2026"));

        rvAllAppApproval = findViewById(R.id.rvAllAppApprovel);
        spLeaveType = findViewById(R.id.spLeaveType);
        tvApplicationType = findViewById(R.id.tvApplicationType);
        llSelectAllOption = findViewById(R.id.llSelectAllOption);
        rvAllAppApproval.setLayoutManager(new LinearLayoutManager(this));
        allApplicationApprovelAdapter = new AllApplicationApprovelAdapter(this, allApplicationList);
        rvAllAppApproval.setAdapter(allApplicationApprovelAdapter);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, applicationTypeList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLeaveType.setAdapter(adapter);
        spLeaveType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                tvApplicationType.setText(applicationTypeList[position]);
                if(position != 0){
                    llSelectAllOption.setVisibility(View.VISIBLE);
                } else {
                    llSelectAllOption.setVisibility(View.GONE);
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
    }
}
