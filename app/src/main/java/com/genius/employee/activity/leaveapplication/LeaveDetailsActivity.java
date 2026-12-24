package com.genius.employee.activity.leaveapplication;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.adapter.LeaveApplicationAdapter;
import com.genius.employee.activity.leaveapplication.adapter.LeaveDetailsAdapter;
import com.genius.employee.activity.leaveapplication.model.LeaveApplicationModel;
import com.genius.employee.activity.leaveapplication.model.LeaveDetailsModel;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;

public class LeaveDetailsActivity extends AppCompatActivity {
    ArrayList<LeaveApplicationModel> leaveList;
    RecyclerView rvLeave;
    LeaveDetailsAdapter leaveDetailsAdapter;
    ArrayList<LeaveDetailsModel> leaveDetailsList;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leave_details);

        initView();
    }

    private void initView() {
        rvLeave = findViewById(R.id.rvLeave);
        rvLeave.setLayoutManager(new LinearLayoutManager(this));
        leaveList = new ArrayList<>();
        leaveList.add(new LeaveApplicationModel("17-Nov-2026 to 01-Dec-2026","18.0 days","test 0","PL","0"));
        leaveList.add(new LeaveApplicationModel("18-Nov-2026 to 24-Nov-2026","7.0 days","test 1","ML","1"));
        leaveList.add(new LeaveApplicationModel("19-Nov-2026 to 01-Dec-2026","5.0 days","test 2","CL","2"));
        leaveList.add(new LeaveApplicationModel("19-Nov-2026 to 01-Dec-2026","5.0 days","test 2","PL","0"));
        leaveList.add(new LeaveApplicationModel("19-Nov-2026 to 01-Dec-2026","5.0 days","test 2","ML","1"));
        leaveList.add(new LeaveApplicationModel("19-Nov-2026 to 01-Dec-2026","5.0 days","test 2","CL","2"));
        leaveList.add(new LeaveApplicationModel("19-Nov-2026 to 01-Dec-2026","5.0 days","test 2","PL","0"));
        leaveList.add(new LeaveApplicationModel("19-Nov-2026 to 01-Dec-2026","5.0 days","test 2","ML","1"));
        leaveList.add(new LeaveApplicationModel("19-Nov-2026 to 01-Dec-2026","5.0 days","test 2","CL","2"));
        leaveList.add(new LeaveApplicationModel("19-Nov-2026 to 01-Dec-2026","5.0 days","test 2","PL","2"));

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

        LeaveApplicationAdapter leaveApplicationAdapter = new LeaveApplicationAdapter(this, leaveList);
        rvLeave.setAdapter(leaveApplicationAdapter);


    }

    public void showWithdrawDialog() {
        Dialog dialog = new Dialog(this,R.style.CustomDialogNew2);
        dialog.setContentView(R.layout.dialog_confirm_withdrawal);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout((int) (getResources().getDisplayMetrics().widthPixels * 0.95), ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.dimAmount = 0.5f;
            dialog.getWindow().setAttributes(params);
        }
        TextView btnWithdraw = dialog.findViewById(R.id.btnWithdraw);
        TextView btnCancel = dialog.findViewById(R.id.btnCancel);
        btnWithdraw.setOnClickListener(v -> {
            dialog.dismiss();
            // TODO: Implement withdrawal API call
        });
        btnCancel.setOnClickListener(v -> {
            dialog.dismiss();
        });
        dialog.setCancelable(false);
        dialog.show();
        dialog.getWindow().setLayout((int) (getResources().getDisplayMetrics().widthPixels * 0.95), ViewGroup.LayoutParams.WRAP_CONTENT);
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
