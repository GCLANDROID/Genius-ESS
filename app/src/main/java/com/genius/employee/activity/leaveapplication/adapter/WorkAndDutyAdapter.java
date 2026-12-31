package com.genius.employee.activity.leaveapplication.adapter;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.model.WorkAndDutyItem;

import java.util.ArrayList;

public class WorkAndDutyAdapter
        extends RecyclerView.Adapter<WorkAndDutyAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(WorkAndDutyItem item);
    }

    private final ArrayList<WorkAndDutyItem> items = new ArrayList<>();

    private OnItemClickListener listener;

    private boolean animateInitial = true;

    public WorkAndDutyAdapter() {
    }

    public WorkAndDutyAdapter(
            ArrayList<WorkAndDutyItem> items,
            OnItemClickListener listener) {

        if (items != null) {
            this.items.addAll(items);
        }

        this.listener = listener;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_work_and_duty, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WorkAndDutyItem item = items.get(position);

        holder.viewAccentBar.setBackgroundColor(item.accentColor);

        holder.ivTypeIcon.setImageResource(item.iconRes);
        holder.ivTypeIcon.setColorFilter(item.textColor);

        tintMutatedBackground(holder.viewIconBox, item.softBgColor);
        tintMutatedBackground(holder.dotStart, item.accentColor);
        tintMutatedBackground(holder.dotEnd, item.accentColor);

        holder.tvType.setText(item.type);
        holder.tvSubtitle.setText(item.subtitleText);
        holder.tvStatus.setText(item.status);
        holder.tvFromDate.setText(item.fromDate);
        holder.tvToDate.setText(item.toDate);
        holder.tvDuration.setText(item.durationText);

        // Status styling
        if (item.statusBgColor != 0) {

            GradientDrawable statusBackground = new GradientDrawable();
            statusBackground.setShape(GradientDrawable.RECTANGLE);
            statusBackground.setColor(item.statusBgColor);
            statusBackground.setCornerRadius(
                    30 * holder.itemView.getResources()
                            .getDisplayMetrics().density
            );

            if (item.statusBorderColor != 0) {
                statusBackground.setStroke(
                        1,
                        item.statusBorderColor
                );
            }

            holder.tvStatus.setBackground(statusBackground);

            if (item.statusTextColor != 0) {
                holder.tvStatus.setTextColor(item.statusTextColor);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private void tintMutatedBackground(View view, int color) {

        Drawable bg = view.getBackground();

        if (bg != null) {
            Drawable wrapped = DrawableCompat.wrap(bg.mutate());
            DrawableCompat.setTint(wrapped, color);
            view.setBackground(wrapped);
        }
    }

    public void submitList(
            ArrayList<WorkAndDutyItem> newItems,
            boolean animate) {

        items.clear();

        if (newItems != null) {
            items.addAll(newItems);
        }

        animateInitial = animate;

        notifyDataSetChanged();
    }

    public void resetEntranceAnimation() {
        animateInitial = true;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        final View viewAccentBar;
        final View dotStart;
        final View dotEnd;

        final FrameLayout viewIconBox;

        final ImageView ivTypeIcon;

        final TextView tvType;
        final TextView tvSubtitle;
        final TextView tvStatus;
        final TextView tvFromDate;
        final TextView tvToDate;
        final TextView tvDuration;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            viewAccentBar = itemView.findViewById(R.id.viewAccentBar);
            viewIconBox = itemView.findViewById(R.id.viewIconBox);
            ivTypeIcon = itemView.findViewById(R.id.ivTypeIcon);

            tvType = itemView.findViewById(R.id.tvType);
            tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvFromDate = itemView.findViewById(R.id.tvFromDate);
            tvToDate = itemView.findViewById(R.id.tvToDate);
            tvDuration = itemView.findViewById(R.id.tvDuration);

            dotStart = itemView.findViewById(R.id.dotStart);
            dotEnd = itemView.findViewById(R.id.dotEnd);
        }
    }
}