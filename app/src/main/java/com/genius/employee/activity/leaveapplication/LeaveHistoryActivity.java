package com.genius.employee.activity.leaveapplication;

import android.animation.ObjectAnimator;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.AdapterView;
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

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.genius.employee.Loader.CustomLoader;
import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.adapter.DropDownListAdapter;
import com.genius.employee.activity.leaveapplication.model.BalanceItemModel;
import com.genius.employee.activity.leaveapplication.model.DropDownListModel;
import com.genius.employee.utility.APi;
import com.genius.employee.utility.Pref;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class LeaveHistoryActivity extends AppCompatActivity {
    private static final String TAG = "LeaveHistoryActivity";
    TextView tvHeaderBadge,tvEmployeeInfo,tvTotalLeft;
    LinearLayout containerCards;
    ArrayList<BalanceItemModel> items;
    Pref pref;
    ProgressDialog progressBar;
    ArrayList<DropDownListModel> dropDownList = new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#093C9B"));
        setContentView(R.layout.activity_leave_history);
        initView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        getLeaveDetailsApiCall();
    }

    private void initView() {
        pref = new Pref(LeaveHistoryActivity.this);
        progressBar = new ProgressDialog(this);
        progressBar.setCancelable(false);
        progressBar.setMessage("Loading...");
        tvHeaderBadge = findViewById(R.id.tvHeaderBadge);
        tvEmployeeInfo = findViewById(R.id.tvEmployeeInfo);
        tvTotalLeft = findViewById(R.id.tvTotalLeft);
        containerCards = findViewById(R.id.containerCards);



        int year = Calendar.getInstance().get(Calendar.YEAR);
        tvHeaderBadge.setText("FY " + year);

        String empName = pref.getEmpName();
        String empId = pref.getEmpId();
        tvEmployeeInfo.setText(empName + " (" + empId + ")");

        findViewById(R.id.btnViewLeaveApplication).setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            startActivity(new Intent(this, LeaveDetailsActivity.class));
        });

        findViewById(R.id.btnApplyLeave).setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            startActivity(new Intent(this, NewLeaveApplicationActivity.class));
        });
    }



    private void getLeaveDetailsApiCall() {
        AndroidNetworking.get(APi.GET_ALL_LEAVE_DETAILS)
                .addQueryParameter("CompanyID",pref.getCompanyID())
                .addQueryParameter("EmployeeID",pref.getSecureEmpId())
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG, "GET_ALL_LEAVE_DETAILS: "+response.toString(4));
                            if (response.optBoolean("responseStatus")) {
                                JSONArray jsonArray = response.optJSONArray("responseData");
                                items = new ArrayList<>();
                                for (int i = 0; i < jsonArray.length(); i++) {
                                    JSONObject jsonObject = jsonArray.optJSONObject(i);
                                    if (jsonObject != null) {
                                        long leaveID = jsonObject.optLong("LeaveTypeID");
                                        String LeaveTypeName = jsonObject.optString("LeaveTypeName");
                                        double openingLeave = jsonObject.optDouble("OpeningLeave");
                                        double alliedLeave = jsonObject.optDouble("AlliedLeave");
                                        double availableLeave = jsonObject.optDouble("AvalibleLeave");
                                        if(LeaveTypeName.equals("CL")){
                                            items.add(new BalanceItemModel(
                                                    leaveID,
                                                    "Casual Leave ("+LeaveTypeName+")",
                                                    "Short personal leave",
                                                    openingLeave, alliedLeave, availableLeave,
                                                    R.drawable.ic_calendar,
                                                    Color.parseColor("#F04E23"),
                                                    Color.parseColor("#FFF1EC"),
                                                    Color.parseColor("#F3E4DE"),
                                                    Color.parseColor("#C2410C")
                                            ));
                                        } else if(LeaveTypeName.equals("ML")){
                                            items.add(new BalanceItemModel(
                                                    leaveID,
                                                    "Medical Leave ("+LeaveTypeName+")",
                                                    "Health & recovery",
                                                    openingLeave, alliedLeave, availableLeave,
                                                    R.drawable.ic_calendar, // swap with ic_calendar_plus if added
                                                    Color.parseColor("#8B2FC9"),
                                                    Color.parseColor("#F5EEFF"),
                                                    Color.parseColor("#E7DFF6"),
                                                    Color.parseColor("#6B21A8")
                                            ));
                                        } else if(LeaveTypeName.equals("PL")){
                                            items.add(new BalanceItemModel(
                                                    leaveID,
                                                    "Privilege Leave ("+LeaveTypeName+")",
                                                    "Planned annual leave",
                                                    openingLeave, alliedLeave, availableLeave,
                                                    R.drawable.ic_calendar, // swap with ic_calendar_check if added
                                                    Color.parseColor("#059669"),
                                                    Color.parseColor("#E9FAF3"),
                                                    Color.parseColor("#D8F0E5"),
                                                    Color.parseColor("#047857")
                                            ));
                                        } else {
                                            items.add(new BalanceItemModel(
                                                    leaveID,
                                                    LeaveTypeName,
                                                    "Some other leave",
                                                    openingLeave, alliedLeave, availableLeave,
                                                    R.drawable.ic_calendar, // swap with ic_calendar_check if added
                                                    Color.parseColor("#059669"),
                                                    Color.parseColor("#E9FAF3"),
                                                    Color.parseColor("#D8F0E5"),
                                                    Color.parseColor("#047857")
                                            ));
                                        }
                                    }
                                }
                                bindLeaveDetailsData();
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "GET_ALL_LEAVE_DETAILS_error: "+anError.getErrorBody());
                    }
                });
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
