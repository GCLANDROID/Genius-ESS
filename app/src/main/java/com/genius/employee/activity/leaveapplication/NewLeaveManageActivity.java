package com.genius.employee.activity.leaveapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.genius.employee.activity.leaveapplication.adapter.LeaveDetailsAdapter;
import com.genius.employee.activity.leaveapplication.model.LeaveDetailsModel;
//import com.genius.employee.databinding.ActivityNewLeaveManageBinding;
import com.genius.employee.utility.Pref;
import com.google.android.material.appbar.AppBarLayout;
import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.adapter.LeaveApplicationAdapter;
import com.genius.employee.activity.leaveapplication.model.LeaveApplicationModel;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;

public class NewLeaveManageActivity extends AppCompatActivity {
    //ActivityNewLeaveManageBinding binding;
    ArrayList<LeaveApplicationModel> leaveList;
    ArrayList<LeaveDetailsModel> leaveDetailsList;
    RecyclerView rvLeave,rvLeaveDetails;
    DrawerLayout drawerMenu;
    LeaveDetailsAdapter leaveDetailsAdapter;
    TextView tvViewLeaveApplication,tvEmployeeName;
    Button btnApplyLeave;
    Pref pref;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        //binding =  ActivityNewLeaveManageBinding.inflate(getLayoutInflater());
        setContentView(R.layout.activity_new_leave_manage_copy);
        initView();
    }

    private void initView() {
        pref = new Pref(NewLeaveManageActivity.this);
        rvLeave = findViewById(R.id.rvLeave);
        rvLeaveDetails = findViewById(R.id.rvLeaveDetails);
        //drawerMenu = findViewById(R.id.drawerMenu);
        tvViewLeaveApplication = findViewById(R.id.tvViewLeaveApplication);
        btnApplyLeave = findViewById(R.id.btnApplyLeave);
        tvEmployeeName = findViewById(R.id.tvEmployeeName);
        tvEmployeeName.setText(pref.getEmpName()+" ("+pref.getEmpId()+")");
        //rvLeave.setLayoutManager(new LinearLayoutManager(this));
        //rvLeaveDetails.setLayoutManager(new LinearLayoutManager(this));
        AppBarLayout appBarLayout = findViewById(R.id.appBarLayout);

        /*appBarLayout.addOnOffsetChangedListener(
                (appBar, verticalOffset) -> {

                    Log.d("APPBAR_SCROLL",
                            "Offset: " + verticalOffset);

                    Log.d("APPBAR_SCROLL",
                            "Total Scroll Range: "
                                    + appBar.getTotalScrollRange());
                }
        );*/

       /* rvLeave.addOnScrollListener(
                new RecyclerView.OnScrollListener() {

                    @Override
                    public void onScrolled(
                            RecyclerView recyclerView,
                            int dx,
                            int dy) {

                        Log.d("RECYCLER_SCROLL",
                                "dy: " + dy);
                    }
                }
        );*/

        // Leave Application


        //Leave Details
        leaveDetailsList = new ArrayList<>();
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","CL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","PL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","CL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","PL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","CL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","PL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","PL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","PL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","PL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","PL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","PL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","PL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","PL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","PL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","PL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","PL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","PL","Full Day","Withdrawal"));
        leaveDetailsList.add(new LeaveDetailsModel("18-Nov-2026","PL","Full Day","Withdrawal"));

        /*LeaveApplicationAdapter leaveApplicationAdapter = new LeaveApplicationAdapter(this, leaveList);
        rvLeave.setAdapter(leaveApplicationAdapter);

        LeaveDetailsAdapter leaveDetailsAdapter = new LeaveDetailsAdapter(this,leaveDetailsList);
        rvLeaveDetails.setAdapter(leaveDetailsAdapter);*/

        /*rvLeave.setNestedScrollingEnabled(true);
        rvLeave.post(() -> {

            boolean canScroll = rvLeave.canScrollVertically(1);

            Log.d("SCROLL_TEST", "Can Scroll: " + canScroll);

        });*/

        tvViewLeaveApplication.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(NewLeaveManageActivity.this,LeaveDetailsActivity.class);
                startActivity(intent);
            }
        });

        btnApplyLeave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(NewLeaveManageActivity.this,NewLeaveApplicationActivity.class);
                startActivity(intent);
            }
        });
    }

    public void openDrawerMenu(){
        drawerMenu.openDrawer(GravityCompat.END);
    }

    public void showBottomSheet() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.leave_details_drawer_layout, null);
        bottomSheetDialog.setContentView(view);

        // Configure BottomSheet
        bottomSheetDialog.setOnShowListener(dialog -> {

            BottomSheetDialog sheetDialog =
                    (BottomSheetDialog) dialog;

            FrameLayout bottomSheet =
                    sheetDialog.findViewById(
                            com.google.android.material.R.id.design_bottom_sheet
                    );

            if (bottomSheet != null) {

                // Full screen height
                bottomSheet.getLayoutParams().height =
                        ViewGroup.LayoutParams.MATCH_PARENT;

                bottomSheet.requestLayout();

                BottomSheetBehavior<FrameLayout> behavior =
                        BottomSheetBehavior.from(bottomSheet);

                behavior.setFitToContents(true);
                behavior.setSkipCollapsed(true);

                // Expand completely
                behavior.setState(
                        BottomSheetBehavior.STATE_EXPANDED
                );
            }
        });

        // Apply Leave
        /*view.findViewById(R.id.btnApplyLeave).setOnClickListener(v -> {
                    bottomSheetDialog.dismiss();
                    // Apply leave functionality
                });

        // Leave History
        view.findViewById(R.id.btnLeaveHistory)
                .setOnClickListener(v -> {
                    bottomSheetDialog.dismiss();
                    // Leave history functionality
                });*/

        RecyclerView rvLeaveDetails = view.findViewById(R.id.rvLeaveDetails);
        rvLeaveDetails.setLayoutManager(new LinearLayoutManager(this));
        leaveDetailsAdapter = new LeaveDetailsAdapter(this,leaveDetailsList);
        rvLeaveDetails.setAdapter(leaveDetailsAdapter);
        bottomSheetDialog.show();
    }
}