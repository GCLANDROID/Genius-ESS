package com.genius.employee.activity.leaveapplication.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.model.WorkOnDutyModel;

import java.util.ArrayList;

public class WorkOnDutyDetailsAdapter extends RecyclerView.Adapter<WorkOnDutyDetailsAdapter.MyViewHolder>{

    Context context;
    ArrayList<WorkOnDutyModel> worKOnDutyList;

    public WorkOnDutyDetailsAdapter(Context context, ArrayList<WorkOnDutyModel> worKOnDutyList) {
        this.context = context;
        this.worKOnDutyList = worKOnDutyList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView= LayoutInflater.from(parent.getContext()).inflate(R.layout.item_work_duty_layout,parent,false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.tvApplicationType.setText(worKOnDutyList.get(position).getWorkType());
        holder.tvFromDate.setText(worKOnDutyList.get(position).getFromDate());
        holder.tvToDate.setText(worKOnDutyList.get(position).getToDate());
        if (worKOnDutyList.get(position).getWorkType().equals("Work From Home")){
            holder.clConsLayout.setBackgroundResource(R.drawable.lldesign34);
            holder.tvApplicationType.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#C7E4FB")));
            holder.tvApplicationType.setTextColor(Color.parseColor("#2196F3"));
        } else if(worKOnDutyList.get(position).getWorkType().equals("Tour")){
            holder.clConsLayout.setBackgroundResource(R.drawable.lldesign35);
            holder.tvApplicationType.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#BEF3EE")));
            holder.tvApplicationType.setTextColor(Color.parseColor("#009688"));
        } else {
            holder.clConsLayout.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF9800")));

        }
    }

    @Override
    public int getItemCount() {
        return worKOnDutyList.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder{
        TextView tvApplicationType,tvFromDate,tvToDate;
        ConstraintLayout clConsLayout;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvApplicationType = itemView.findViewById(R.id.tvApplicationType);
            tvFromDate = itemView.findViewById(R.id.tvFromDate);
            tvToDate = itemView.findViewById(R.id.tvToDate);
            clConsLayout = itemView.findViewById(R.id.clConsLayout);
        }
    }
}
