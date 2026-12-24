package com.genius.employee.activity.leaveapplication.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Space;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.genius.employee.R;
import com.genius.employee.activity.clientcall.adapter.AddPhySPOCAdapter;
import com.genius.employee.activity.leaveapplication.LeaveDetailsActivity;
import com.genius.employee.activity.leaveapplication.NewLeaveManageActivity;
import com.genius.employee.activity.leaveapplication.model.LeaveApplicationModel;

import org.w3c.dom.Text;

import java.util.ArrayList;

public class LeaveApplicationAdapter extends RecyclerView.Adapter<LeaveApplicationAdapter.MyViewHolder> {
    Context context;
    ArrayList<LeaveApplicationModel> leaveList;

    public LeaveApplicationAdapter(Context context, ArrayList<LeaveApplicationModel> leaveList) {
        this.context = context;
        this.leaveList = leaveList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int viewType) {
        View itemView= LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_leave,viewGroup,false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.tvLeaveDate.setText(leaveList.get(position).getLeaveDate());
        holder.tvLeaveDays.setText(leaveList.get(position).getDayCount());
        holder.tvLeaveInitial.setText(leaveList.get(position).getLeaveType());
        if (leaveList.get(position).getLeaveApproveStatus().equals("0")){
            holder.tvLeaveStatus.setText("Applied");
            holder.tvWithdraw.setVisibility(View.VISIBLE);
        } else if(leaveList.get(position).getLeaveApproveStatus().equals("1")){
            holder.tvLeaveStatus.setText("Approved");
            holder.tvWithdraw.setVisibility(View.GONE);
            holder.tvLeaveStatus.setBackgroundResource(R.drawable.lldesign29);
            holder.tvLeaveStatus.setTextColor(Color.parseColor("#006314"));
            holder.space.setVisibility(View.GONE);
        } else if(leaveList.get(position).getLeaveApproveStatus().equals("2")){
            holder.tvLeaveStatus.setText("Reject");
            holder.tvWithdraw.setVisibility(View.GONE);
            holder.tvLeaveStatus.setBackgroundResource(R.drawable.lldesign30);
            holder.tvLeaveStatus.setTextColor(Color.parseColor("#e41d37"));
            holder.space.setVisibility(View.GONE);
        }
        if (leaveList.get(position).getLeaveType().equals("CL")){
            holder.clConsLayout.setBackgroundResource(R.drawable.lldesign31);
            holder.tvLeaveInitial.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F8EAE4")));
            holder.tvLeaveType.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F8EAE4")));
            holder.tvLeaveType.setTextColor(Color.parseColor("#f5511b"));
            holder.tvLeaveInitial.setTextColor(Color.parseColor("#f5511b"));
            holder.tvLeaveType.setText("Casual Leave");
        } else if(leaveList.get(position).getLeaveType().equals("ML")){
            holder.clConsLayout.setBackgroundResource(R.drawable.lldesign32);
            holder.tvLeaveInitial.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E8DCFB")));
            holder.tvLeaveType.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E8DCFB")));
            holder.tvLeaveType.setTextColor(Color.parseColor("#7039d5"));
            holder.tvLeaveInitial.setTextColor(Color.parseColor("#7039d5"));
            holder.tvLeaveType.setText("Medical Leave");
        } else if(leaveList.get(position).getLeaveType().equals("PL")){
            holder.clConsLayout.setBackgroundResource(R.drawable.lldesign33);
            holder.tvLeaveType.setText("Privilege leave");
        }
        holder.clConsLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //((NewLeaveManageActivity)context).openDrawerMenu();
                //((NewLeaveManageActivity)context).showBottomSheet();

            }
        });
        holder.tvWithdraw.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((LeaveDetailsActivity) context).showWithdrawDialog();
            }
        });
        holder.tvDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((LeaveDetailsActivity) context).showBottomSheet();
            }
        });
    }

    @Override
    public int getItemCount() {
        return leaveList.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder{
        TextView tvLeaveDate,tvLeaveDays,tvLeaveReason,tvLeaveInitial,tvLeaveStatus,tvWithdraw,tvLeaveType,tvDetails;
        ConstraintLayout clConsLayout;
        Space space;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLeaveDate = itemView.findViewById(R.id.tvLeaveDate);
            tvLeaveDays = itemView.findViewById(R.id.tvLeaveDays);
            tvLeaveInitial = itemView.findViewById(R.id.tvLeaveInitial);
            tvLeaveStatus = itemView.findViewById(R.id.tvLeaveStatus);
            tvWithdraw = itemView.findViewById(R.id.tvWithdraw);
            tvLeaveType = itemView.findViewById(R.id.tvLeaveType);
            tvDetails = itemView.findViewById(R.id.tvDetails);
            clConsLayout = itemView.findViewById(R.id.clConsLayout);
            space = itemView.findViewById(R.id.space);
        }
    }
}
