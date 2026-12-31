package com.genius.employee.activity.leaveapplication.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.LeaveDetailsActivity;
import com.genius.employee.activity.leaveapplication.LeaveViewDetailsActivity;
import com.genius.employee.activity.leaveapplication.model.ViewLeaveItemModel;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class ViewLeaveAdapter extends RecyclerView.Adapter<ViewLeaveAdapter.Holder> {
    Context context;
    private  ArrayList<ViewLeaveItemModel> items;
    private boolean hasAnimatedInitialRows = false;

    public ViewLeaveAdapter(Context context, ArrayList<ViewLeaveItemModel> items) {
        this.context = context;
        this.items = items;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_leave, parent, false);
        return new Holder(view);
    }


    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        ViewLeaveItemModel item = items.get(position);

        h.viewAccentBar.setBackgroundColor(item.accentColor);
        h.viewCodeBox.setBackground(roundedRect(item.pastelBackgroundColor, null, 13));
        h.tvCode.setText(item.LeaveTypeID);
        h.tvCode.setTextColor(item.textColor);

        h.tvType.setText(item.LeaveTypeFullName);
        h.tvDays.setText(item.NofoDays);
        h.tvFromDate.setText(item.startDate);
        h.tvToDate.setText(item.EndDate);
        h.tvDuration.setText(item.NofoDays);

        h.dotTimelineStart.setBackground(circle(item.accentColor));
        h.dotTimelineEnd.setBackground(circle(item.accentColor));

        h.tvStatus.setText(item.LeaveSts);
        String statusLower = item.LeaveSts.toLowerCase();
        if (statusLower.equals("approved")) {
            h.viewStatusBadge.setBackground(roundedRect(
                    Color.parseColor("#EFF6FF"),
                    Color.parseColor("#BFDBFE"),
                    13
            ));
            h.viewStatusDot.setBackground(circle(Color.parseColor("#2563EB")));
            h.tvStatus.setTextColor(Color.parseColor("#1D4ED8"));
        } else if (statusLower.startsWith("reject")) {
            h.viewStatusBadge.setBackground(roundedRect(
                    Color.parseColor("#FEF2F2"),
                    Color.parseColor("#FECACA"),
                    13
            ));
            h.viewStatusDot.setBackground(circle(Color.parseColor("#EF4444")));
            h.tvStatus.setTextColor(Color.parseColor("#B91C1C"));
        } else {
            h.viewStatusBadge.setBackground(roundedRect(
                    Color.parseColor("#ECFDF5"),
                    Color.parseColor("#A7F3D0"),
                    13
            ));
            h.viewStatusDot.setBackground(circle(Color.parseColor("#10B981")));
            h.tvStatus.setTextColor(Color.parseColor("#047857"));
        }



        h.btnWithdraw.setVisibility("Applied".equals(item.LeaveSts) ? View.VISIBLE : View.GONE);



        // Subtle press-scale feedback matching iOS cell highlight
        h.cardLeave.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.985f).scaleY(0.985f).setDuration(120).start();
            } else if (event.getAction() == MotionEvent.ACTION_UP
                    || event.getAction() == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(160).start();
            }
            return false;
        });



        h.btnViewDetails.setOnClickListener(v -> {
            int pos = h.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            ViewLeaveItemModel current = items.get(pos);
            Intent intent = new Intent(context, LeaveViewDetailsActivity.class);
            intent.putExtra(LeaveDetailsActivity.EXTRA_EMPLOYEE_LEAVE_APPLY_ID, items.get(pos).EmployeeLeaveApplyID);
            intent.putExtra(LeaveDetailsActivity.EXTRA_START_DATE, items.get(pos).startDate);
            intent.putExtra(LeaveDetailsActivity.EXTRA_END_DATE, items.get(pos).EndDate);
            intent.putExtra(LeaveDetailsActivity.EXTRA_REASON, items.get(pos).Reason);
            context.startActivity(intent);

        });



        h.btnWithdraw.setOnClickListener(v -> {
            int pos = h.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            ViewLeaveItemModel target = items.get(pos);
            JSONObject object = new JSONObject();
            try {
                object.put("EmployeeLeaveApplyID", items.get(pos).EmployeeLeaveApplyID);
                ((LeaveDetailsActivity)context).leaveWithdrawalApiCall(object);
            } catch (JSONException e) {
                e.printStackTrace();
            }

        });



        // Staggered entrance animation on initial load
        if (!hasAnimatedInitialRows) {
            h.itemView.setAlpha(0f);
            h.itemView.setTranslationY(dp(18));
            h.itemView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(420)
                    .setStartDelay(50L * position)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
            if (position == items.size() - 1) {
                hasAnimatedInitialRows = true;
            }
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private GradientDrawable roundedRect(int fillColor, Integer strokeColor, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(dp(radiusDp));
        drawable.setColor(fillColor);
        if (strokeColor != null) {
            drawable.setStroke(dp(1), strokeColor);
        }
        return drawable;
    }



    private GradientDrawable circle(int fillColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(fillColor);
        return drawable;
    }

    private int dp(float value) {
        return (int) (value * context
                .getResources().getDisplayMetrics().density + 0.5f);
    }

    class Holder extends RecyclerView.ViewHolder {
        final MaterialCardView cardLeave;
        final View viewAccentBar;
        final View viewCodeBox;
        final View viewStatusBadge;
        final View viewStatusDot;
        final View dotTimelineStart;
        final View dotTimelineEnd;
        final TextView tvCode;
        final TextView tvType;
        final TextView tvDays;
        final TextView tvStatus;
        final TextView tvFromDate;
        final TextView tvToDate;
        final TextView tvDuration;
        final TextView btnViewDetails;
        final TextView btnWithdraw;



        Holder(@NonNull View v) {
            super(v);
            cardLeave = v.findViewById(R.id.cardLeave);
            viewAccentBar = v.findViewById(R.id.viewAccentBar);
            viewCodeBox = v.findViewById(R.id.viewCodeBox);
            viewStatusBadge = v.findViewById(R.id.viewStatusBadge);
            viewStatusDot = v.findViewById(R.id.viewStatusDot);
            dotTimelineStart = v.findViewById(R.id.dotTimelineStart);
            dotTimelineEnd = v.findViewById(R.id.dotTimelineEnd);
            tvCode = v.findViewById(R.id.tvCode);
            tvType = v.findViewById(R.id.tvType);
            tvDays = v.findViewById(R.id.tvDays);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvFromDate = v.findViewById(R.id.tvFromDate);
            tvToDate = v.findViewById(R.id.tvToDate);
            tvDuration = v.findViewById(R.id.tvDuration);
            btnViewDetails = v.findViewById(R.id.btnViewDetails);
            btnWithdraw = v.findViewById(R.id.btnWithdraw);
        }
    }
}



