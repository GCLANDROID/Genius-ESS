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
import com.genius.employee.activity.leaveapplication.model.LeaveDetailsModel;

import java.util.ArrayList;

public class LeaveDetailsAdapter extends RecyclerView.Adapter<LeaveDetailsAdapter.MyViewHolder>{
    Context context;
    ArrayList<LeaveDetailsModel> leaveDetailsList;

    public LeaveDetailsAdapter(Context context, ArrayList<LeaveDetailsModel> leaveDetailsList) {
        this.context = context;
        this.leaveDetailsList = leaveDetailsList;
    }


    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int viewType) {
        View itemView= LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_leave_details,viewGroup,false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.tvDate.setText(leaveDetailsList.get(position).getDate());
        holder.tvLeaveType.setText(leaveDetailsList.get(position).getLeaveType());
        holder.tvSession.setText(leaveDetailsList.get(position).getSession());
        holder.tvStatus.setText(leaveDetailsList.get(position).getStatus());
    }

    @Override
    public int getItemCount() {
        return leaveDetailsList.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder{
        TextView tvDate,tvLeaveType,tvSession,tvStatus;
        LinearLayout llLeaveDetails;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate =  itemView.findViewById(R.id.tvDate);
            tvLeaveType =  itemView.findViewById(R.id.tvLeaveType);
            tvSession =  itemView.findViewById(R.id.tvSession);
            tvStatus =  itemView.findViewById(R.id.tvStatus);
            llLeaveDetails =  itemView.findViewById(R.id.llLeaveDetails);

        }
    }
}
