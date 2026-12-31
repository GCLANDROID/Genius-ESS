package com.genius.employee.activity.leaveapplication.adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.model.LeaveViewDetailsModel;

import java.util.ArrayList;
import java.util.List;

public class LeaveViewDetailsAdapter extends RecyclerView.Adapter<LeaveViewDetailsAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<LeaveViewDetailsModel> leaveList;

    public LeaveViewDetailsAdapter(Context context, ArrayList<LeaveViewDetailsModel> leaveList) {
        this.context = context;
        this.leaveList = leaveList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_leave_detail_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LeaveViewDetailsModel model = leaveList.get(position);
        // Leave Date
        holder.tvRowDate.setText(getValue(model.LeaveDate));

        // Comp Off Respective Date
        if (model.compoffrespectiveDate != null
                && !model.compoffrespectiveDate.trim().isEmpty()
                && !model.compoffrespectiveDate.equalsIgnoreCase("null")) {

            holder.tvRowCompOff.setVisibility(View.VISIBLE);
            holder.tvRowCompOff.setText("CO: " + model.compoffrespectiveDate);

        } else {
            holder.tvRowCompOff.setVisibility(View.GONE);
        }

        // Leave Type
        holder.tvRowType.setText(getValue(model.LeaveTypeName));

// Session
        holder.tvRowSession.setText(getValue(model.LookUpName));

        // Application Status
        String status = getValue(model.Applystatus);
        holder.tvRowStatus.setText(status);

        setStatusBackground(holder.tvRowStatus, status);

        // Hide divider on last item
        if (position == leaveList.size() - 1) {
            holder.rowDivider.setVisibility(View.GONE);
        } else {
            holder.rowDivider.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public int getItemCount() {
        return leaveList.size();
    }

    private String getValue(String value) {
        if (value == null || value.trim().isEmpty()
                || value.equalsIgnoreCase("null")) {
            return "-";
        }
        return value.trim();
    }

    private String getSessionText(LeaveViewDetailsModel model) {

        String fromSession = getValue(model.FromSession);
        String toSession = getValue(model.ToSession);

        // Use session values when available
        if (!fromSession.equals("-") && !toSession.equals("-")) {
            if (fromSession.equalsIgnoreCase(toSession)) {
                return fromSession;
            }
            return fromSession + " - " + toSession;
        }

        if (!fromSession.equals("-")) {
            return fromSession;
        }

        if (!toSession.equals("-")) {
            return toSession;
        }

        // Fallback to time values
        String fromTime = getValue(model.FromTime);
        String toTime = getValue(model.ToTime);

        if (!fromTime.equals("-") && !toTime.equals("-")) {
            return fromTime + " - " + toTime;
        }

        return getValue(model.LeaveTypeName);
    }

    private void setStatusBackground(TextView textView, String status) {

        int backgroundColor;
        int strokeColor;
        int textColor;

        if (status.equalsIgnoreCase("Approve")) {

            // Approved
            backgroundColor = Color.parseColor("#EFF6FF");
            strokeColor = Color.parseColor("#BFDBFE");
            textColor = Color.parseColor("#1D4ED8");

        } else if (status.equalsIgnoreCase("Applied")) {

            // Applied
            backgroundColor = Color.parseColor("#ECFDF5");
            strokeColor = Color.parseColor("#A7F3D0");
            textColor = Color.parseColor("#047857");

        } else if (status.equalsIgnoreCase("Reject")
                || status.equalsIgnoreCase("Rejected")
                || status.equalsIgnoreCase("Withdraw")
                || status.equalsIgnoreCase("Withdrawal")
                || status.equalsIgnoreCase("Cancel")
                || status.equalsIgnoreCase("Cancelled")
                || status.equalsIgnoreCase("Canceled")) {

            // Reject / Withdraw / Cancel
            backgroundColor = Color.parseColor("#FEF2F2");
            strokeColor = Color.parseColor("#FECACA");
            textColor = Color.parseColor("#B91C1C");

        } else {

            // Default
            backgroundColor = Color.parseColor("#F1F5F9");
            strokeColor = Color.parseColor("#CBD5E1");
            textColor = Color.parseColor("#475569");
        }

        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(backgroundColor);
        drawable.setCornerRadius(dpToPx(6));
        drawable.setStroke(dpToPx(1), strokeColor);

        textView.setBackground(drawable);
        textView.setTextColor(textColor);
    }

    private int dpToPx(float dp) {
        return (int) (dp * context.getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvRowDate, tvRowCompOff, tvRowType,
                tvRowSession, tvRowStatus;

        View rowDivider;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvRowDate = itemView.findViewById(R.id.tvRowDate);
            tvRowCompOff = itemView.findViewById(R.id.tvRowCompOff);
            tvRowType = itemView.findViewById(R.id.tvRowType);
            tvRowSession = itemView.findViewById(R.id.tvRowSession);
            tvRowStatus = itemView.findViewById(R.id.tvRowStatus);
            rowDivider = itemView.findViewById(R.id.rowDivider);
        }
    }
}