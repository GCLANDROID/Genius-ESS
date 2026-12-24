package com.genius.employee.activity.leaveapplication;

import android.animation.ObjectAnimator;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.drawable.DrawableCompat;

import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.model.BalanceItemModel;
import com.genius.employee.utility.Pref;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class LeaveHistoryActivity extends AppCompatActivity {
    TextView tvHeaderBadge,tvEmployeeInfo,tvTotalLeft;
    LinearLayout containerCards;
    ArrayList<BalanceItemModel> items;
    Pref pref;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#093C9B"));
        setContentView(R.layout.activity_leave_history);
        initView();
        getLeaveDetailsApiCall();
        bindLeaveDetailsData();
    }

    private void bindLeaveDetailsData() {
        double totalLeft = 0;
        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < items.size(); i++) {
            BalanceItemModel item = items.get(i);
            totalLeft += item.remaining;

            View cardView = inflater.inflate(R.layout.item_leave_balance, containerCards, false);
            MaterialCardView cardRoot = cardView.findViewById(R.id.cardRoot);
            View viewAccentBar = cardView.findViewById(R.id.viewAccentBar);
            FrameLayout viewIconBox = cardView.findViewById(R.id.viewIconBox);
            ImageView ivIcon = cardView.findViewById(R.id.ivIcon);
            TextView tvTitle = cardView.findViewById(R.id.tvTitle);
            TextView tvSubtitle = cardView.findViewById(R.id.tvSubtitle);
            TextView tvRemainingPill = cardView.findViewById(R.id.tvRemainingPill);
            ProgressBar progressUsed = cardView.findViewById(R.id.progressUsed);
            TextView tvAccumulated = cardView.findViewById(R.id.tvAccumulated);
            TextView tvTaken = cardView.findViewById(R.id.tvTaken);
            TextView tvRemaining = cardView.findViewById(R.id.tvRemaining);

            cardRoot.setStrokeColor(item.borderColor);
            viewAccentBar.setBackgroundColor(item.accentColor);
            tintMutatedBackground(viewIconBox, item.softBg);
            tintMutatedBackground(tvRemainingPill, item.softBg);

            ivIcon.setImageResource(item.iconRes);
            ivIcon.setColorFilter(item.accentColor);

            tvTitle.setText(item.title);
            tvSubtitle.setText(item.subtitle);
            tvRemainingPill.setText(String.format(Locale.US, "%.2f Left", item.remaining));
            tvRemainingPill.setTextColor(item.pillTextColor);

            tvAccumulated.setText(String.format(Locale.US, "%.2f", item.accumulated));
            tvTaken.setText(String.format(Locale.US, "%.2f", item.taken));
            tvRemaining.setText(String.format(Locale.US, "%.2f", item.remaining));

            // Tint progress fill per leave type
            Drawable progressDrawable = progressUsed.getProgressDrawable().mutate();
            if (progressDrawable instanceof LayerDrawable) {
                Drawable fill = ((LayerDrawable) progressDrawable).findDrawableByLayerId(android.R.id.progress);
                if (fill != null) {
                    DrawableCompat.setTint(DrawableCompat.wrap(fill.mutate()), item.accentColor);
                }
            }
            progressUsed.setProgressDrawable(progressDrawable);

            int targetPercent = (int) Math.round(Math.min(1.0, Math.max(0.0, item.taken / Math.max(1.0, item.accumulated))) * 100);
            ObjectAnimator anim = ObjectAnimator.ofInt(progressUsed, "progress", 0, targetPercent);
            anim.setDuration(650);
            anim.setStartDelay(150L + i * 80L);
            anim.setInterpolator(new DecelerateInterpolator());
            anim.start();

            // Staggered card entrance animation
            cardView.setAlpha(0f);
            cardView.setTranslationY(36f);
            cardView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(400)
                    .setStartDelay(i * 70L)
                    .start();

            containerCards.addView(cardView);
        }

        tvTotalLeft.setText(String.format(Locale.US, "%.2f", totalLeft));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnViewLeaveApplication).setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            // startActivity(new Intent(this, ViewLeaveActivity.class));
            Toast.makeText(this, "Open View Leave screen", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnApplyLeave).setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            // startActivity(new Intent(this, ApplyLeaveActivity.class));
            Toast.makeText(this, "Open Apply Leave screen", Toast.LENGTH_SHORT).show();
        });
    }

    private void initView() {
        pref = new Pref(LeaveHistoryActivity.this);
        tvHeaderBadge = findViewById(R.id.tvHeaderBadge);
        tvEmployeeInfo = findViewById(R.id.tvEmployeeInfo);
        tvTotalLeft = findViewById(R.id.tvTotalLeft);
        containerCards = findViewById(R.id.containerCards);

        int year = Calendar.getInstance().get(Calendar.YEAR);
        tvHeaderBadge.setText("FY " + year);

        String empName = pref.getEmpName();
        String empId = pref.getEmpId();
        tvEmployeeInfo.setText(empName + " (" + empId + ")");
    }
    private void getLeaveDetailsApiCall() {
        items = new ArrayList<>();
        items.add(new BalanceItemModel(
                "Casual Leave",
                "Short personal leave",
                4.00, 3.50, 0.50,
                R.drawable.ic_calendar,
                Color.parseColor("#F04E23"),
                Color.parseColor("#FFF1EC"),
                Color.parseColor("#F3E4DE"),
                Color.parseColor("#C2410C")
        ));
        items.add(new BalanceItemModel(
                "Medical Leave",
                "Health & recovery",
                4.00, 3.50, 0.50,
                R.drawable.ic_calendar, // swap with ic_calendar_plus if added
                Color.parseColor("#8B2FC9"),
                Color.parseColor("#F5EEFF"),
                Color.parseColor("#E7DFF6"),
                Color.parseColor("#6B21A8")
        ));
        items.add(new BalanceItemModel(
                "Privilege Leave",
                "Planned annual leave",
                12.00, 12.00, 0.00,
                R.drawable.ic_calendar, // swap with ic_calendar_check if added
                Color.parseColor("#059669"),
                Color.parseColor("#E9FAF3"),
                Color.parseColor("#D8F0E5"),
                Color.parseColor("#047857")
        ));
    }

    private void tintMutatedBackground(View view, int color) {
        Drawable bg = view.getBackground();
        if (bg != null) {
            Drawable wrapped = DrawableCompat.wrap(bg.mutate());
            DrawableCompat.setTint(wrapped, color);
            view.setBackground(wrapped);
        }
    }
}
