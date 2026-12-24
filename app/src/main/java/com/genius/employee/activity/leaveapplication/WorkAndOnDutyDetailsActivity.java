package com.genius.employee.activity.leaveapplication;

import static com.genius.employee.intentanim.CustomIntent.customType;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.genius.employee.R;
import com.genius.employee.activity.EDashBoardActivity;
import com.genius.employee.activity.leaveapplication.adapter.WorkOnDutyDetailsAdapter;
import com.genius.employee.activity.leaveapplication.model.WorkOnDutyModel;

import java.util.ArrayList;

public class WorkAndOnDutyDetailsActivity extends AppCompatActivity {
    Button btnApplyWorkDuty;
    RecyclerView rvWorkDutyDetails;
    ArrayList<WorkOnDutyModel> workOnDutyModelList;
    WorkOnDutyDetailsAdapter workOnDutyDetailsAdapter;
    Spinner spWorkDuty;
    TextView tvApplicationType;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_work_on_duty_details);
        initView();
    }

    private void initView() {
        btnApplyWorkDuty = findViewById(R.id.btnApplyWorkDuty);
        rvWorkDutyDetails = findViewById(R.id.rvWorkDutyDetails);
        spWorkDuty = findViewById(R.id.spWorkDuty);
        tvApplicationType = findViewById(R.id.tvApplicationType);
        rvWorkDutyDetails.setLayoutManager(new LinearLayoutManager(this));
        workOnDutyModelList = new ArrayList<>();
        workOnDutyModelList.add(new WorkOnDutyModel("Work From Home","07-Dec-2026","07-Dec-2026","1"));
        workOnDutyModelList.add(new WorkOnDutyModel("Tour","08-Dec-2026","08-Dec-2026","0"));
        workOnDutyModelList.add(new WorkOnDutyModel("On Duty","09-Dec-2026","09-Dec-2026","2"));
        workOnDutyDetailsAdapter = new WorkOnDutyDetailsAdapter(this,workOnDutyModelList);
        rvWorkDutyDetails.setAdapter(workOnDutyDetailsAdapter);

        String[] applicationTypeList = {
                "Select Work and Duty type",
                "Tour",
                "On Duty",
                "Work From home",
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, applicationTypeList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spWorkDuty.setAdapter(adapter);

        spWorkDuty.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(position > 0){
                    tvApplicationType.setText(applicationTypeList[position]);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        btnApplyWorkDuty.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(WorkAndOnDutyDetailsActivity.this, WorkAndOnDutyApplicationActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                customType(WorkAndOnDutyDetailsActivity.this, "left-to-right");
            }
        });
        tvApplicationType.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                spWorkDuty.performClick();
            }
        });
    }
}
