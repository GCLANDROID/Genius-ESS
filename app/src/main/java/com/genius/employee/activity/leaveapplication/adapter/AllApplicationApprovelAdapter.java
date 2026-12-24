package com.genius.employee.activity.leaveapplication.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.model.AllApplicationModel;

import java.util.ArrayList;

public class AllApplicationApprovelAdapter extends RecyclerView.Adapter<AllApplicationApprovelAdapter.MyViewHolder>{
    Context context;
    ArrayList<AllApplicationModel> allApplicationList;

    public AllApplicationApprovelAdapter(Context context, ArrayList<AllApplicationModel> allApplicationList) {
        this.context = context;
        this.allApplicationList = allApplicationList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView= LayoutInflater.from(parent.getContext()).inflate(R.layout.item_approval_list,parent,false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.tvEmployeeName.setText(allApplicationList.get(position).getEmployeeName().toUpperCase());
        holder.tvEmployeeId.setText("EMP ID: "+allApplicationList.get(position).getEmpId());
        holder.tvApplicationType.setText(allApplicationList.get(position).getApplicationType());
        holder.tvFromDate.setText(allApplicationList.get(position).getFromDate());
        holder.tvToDate.setText(allApplicationList.get(position).getToDate());
        holder.tvStatue.setText(allApplicationList.get(position).getApplicationStatus());
        holder.tvAppliedDate.setText("Applied Date: "+allApplicationList.get(position).getTvAppliedDate());
        holder.llViewDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
    }

    @Override
    public int getItemCount() {
        return allApplicationList.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder{
        TextView tvEmployeeName,tvEmployeeId,tvApplicationType,tvFromDate,
                    tvToDate,tvStatue,tvAppliedDate;
        LinearLayout llViewDetails;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmployeeName = itemView.findViewById(R.id.tvEmployeeName);
            tvEmployeeId = itemView.findViewById(R.id.tvEmployeeId);
            tvApplicationType = itemView.findViewById(R.id.tvApplicationType);
            tvFromDate = itemView.findViewById(R.id.tvFromDate);
            tvToDate = itemView.findViewById(R.id.tvToDate);
            tvStatue = itemView.findViewById(R.id.tvStatue);
            tvAppliedDate = itemView.findViewById(R.id.tvAppliedDate);
            llViewDetails = itemView.findViewById(R.id.llViewDetails);
        }
    }
}
