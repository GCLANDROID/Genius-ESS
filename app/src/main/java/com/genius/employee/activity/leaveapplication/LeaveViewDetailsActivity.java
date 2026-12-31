package com.genius.employee.activity.leaveapplication;

import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.adapter.LeaveViewDetailsAdapter;
import com.genius.employee.activity.leaveapplication.model.LeaveViewDetailsModel;
import com.genius.employee.utility.APi;
import com.genius.employee.utility.Pref;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

public class LeaveViewDetailsActivity extends AppCompatActivity {

    private static final String TAG = "LeaveDetailsActivity";

    public static final String EXTRA_EMPLOYEE_LEAVE_APPLY_ID = "employeeLeaveApplyID";
    public  static String EXTRA_START_DATE = "startDate";
    public  static String EXTRA_END_DATE= "EndDate";
    public  static String EXTRA_REASON= "Reason";

    private static final String BASE_URL = "http://171.16.3.28/GeniusEAM/api/";
    private static final String PREFS_NAME = "UserPrefs";
    private static final String KEY_ACCESS_TOKEN = "Key_AccessToken";

    private static final int COLOR_TEXT_DARK = Color.parseColor("#0F172A");
    private static final int COLOR_TEXT_MUTED = Color.parseColor("#64748B");
    private static final int COLOR_ROW_ALT = Color.parseColor("#F8FAFC");

    // Views
    private TextView tvHeaderSubtitle;
    private View btnHeaderClose;
    private TextView tvFromDate;
    private TextView tvToDate;
    private LinearLayout llDetailRows;
    private TextView tvReason;
    private View rowDocument;
    private TextView tvDocumentName;
    private View btnClose;

    // State
    private String employeeLeaveApplyId = "";
    private String startDate = "";
    private String EndDate = "";
    private String Reason = "";
    private String documentFilePath = "";

    // Concurrency & UI helpers
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private AlertDialog loadingDialog;
    ArrayList<LeaveViewDetailsModel> arrayList = new ArrayList<>();
    RecyclerView rvLeaveDetails;
    ProgressDialog progressBar;

    Pref pref;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leave_view_details);

        readExtras();
        bindViews();
        populateHeader();
        setupListeners();
        fetchLeaveDetails();

    }



    @Override
    protected void onDestroy() {
        super.onDestroy();
        hideLoading();
        executor.shutdownNow();
    }

    private void readExtras() {
        Intent intent = getIntent();
        if (intent != null) {
            employeeLeaveApplyId = safeTrim(intent.getStringExtra(EXTRA_EMPLOYEE_LEAVE_APPLY_ID));
            startDate = safeTrim(intent.getStringExtra(EXTRA_START_DATE));
            EndDate = safeTrim(intent.getStringExtra(EXTRA_END_DATE));
            Reason = safeTrim(intent.getStringExtra(EXTRA_REASON));
        }
    }

    private void bindViews() {
        progressBar = new ProgressDialog(this);
        progressBar.setCancelable(false);
        progressBar.setMessage("Loading...");
        pref = new Pref(LeaveViewDetailsActivity.this);
        tvHeaderSubtitle = findViewById(R.id.tvHeaderSubtitle);
        btnHeaderClose = findViewById(R.id.btnHeaderClose);
        tvFromDate = findViewById(R.id.tvFromDate);
        tvToDate = findViewById(R.id.tvToDate);
        tvReason = findViewById(R.id.tvReason);
        rowDocument = findViewById(R.id.rowDocument);
        tvDocumentName = findViewById(R.id.tvDocumentName);
        btnClose = findViewById(R.id.btnClose);
        rvLeaveDetails = findViewById(R.id.rvLeaveDetails);
        rvLeaveDetails.setLayoutManager(new LinearLayoutManager(this));
        rowDocument.setVisibility(View.GONE);

        tvFromDate.setText(startDate);
        tvToDate.setText(EndDate);
        tvReason.setText(Reason);
        tvHeaderSubtitle.setText(pref.getEmpName()+" ("+pref.getEmpId()+")");
    }

    private void populateHeader() {
        /*if (!employeeName.isEmpty() && !employeeId.isEmpty()) {
            tvHeaderSubtitle.setText(employeeName + " (" + employeeId + ")");
        } else if (!employeeName.isEmpty()) {
            tvHeaderSubtitle.setText(employeeName);
        } else if (!employeeId.isEmpty()) {
            tvHeaderSubtitle.setText("EMP ID: " + employeeId);
        } else {
            tvHeaderSubtitle.setText("Leave Application Summary");
        }*/
    }

    private void setupListeners() {
        btnHeaderClose.setOnClickListener(v -> finish());
        btnClose.setOnClickListener(v -> finish());
        rowDocument.setOnClickListener(v -> openAttachedDocument());
    }

    // -------------------------------------------------------------------------
    // API Calls (API 1 & 2 in parallel, then optional API 3)
    // -------------------------------------------------------------------------


    private void fetchLeaveDetails() {
        progressBar.show();
        AndroidNetworking.get(APi.VIEW_LEAVE_DETAILS)
                .addQueryParameter("EmployeeLeaveApplyID", employeeLeaveApplyId)
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {

                            Log.e(TAG, "VIEW_LEAVE_DETAILS: " + response.toString(4));
                            if (response.optBoolean("responseStatus")) {
                                JSONArray responseData = response.optJSONArray("responseData");
                                arrayList.clear();
                                if (responseData != null && responseData.length() > 0) {
                                    for (int i = 0; i < responseData.length(); i++) {
                                        JSONObject obj = responseData.optJSONObject(i);
                                        if (obj == null) continue;
                                        LeaveViewDetailsModel model =
                                                new LeaveViewDetailsModel(
                                                        obj.optString("LeaveDate", ""),
                                                        obj.optString("LookUpName", ""),
                                                        obj.optString("LeaveTypeName", ""),
                                                        obj.optString("Applystatus", ""),
                                                        obj.optString("frmTime", ""),
                                                        obj.optString("ToTime", ""),
                                                        obj.optString("Frmsession", ""),
                                                        obj.optString("ToSession", ""),
                                                        obj.optString("compoffrespectiveDate", "")
                                                );
                                        arrayList.add(model);
                                    }
                                }
                                Log.d(TAG, "Total Leave Details: " + arrayList.size());
                                LeaveViewDetailsAdapter adapter = new LeaveViewDetailsAdapter(LeaveViewDetailsActivity.this, arrayList);
                                rvLeaveDetails.setAdapter(adapter);
                                getLeaveDoc();
                            } else {
                                String message = response.optString("responseText", "Unable to load leave details");
                                Log.e(TAG, message);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Leave Details Parsing Error: ", e);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "VIEW_LEAVE_DETAILS_error: " + anError.getErrorBody());
                    }
                });
    }

    private void getLeaveDoc() {
        AndroidNetworking.get(APi.GET_LEAVE_DOCUMENT)
                .addQueryParameter("EmployeeLeaveApplyID", employeeLeaveApplyId)
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            progressBar.dismiss();
                            Log.e(TAG, "GET_LEAVE_DOCUMENT: "+response.toString(4));
                            if(response.optBoolean("responseStatus")){
                                JSONObject jsonObject = response.getJSONObject("responseData");
                                if(jsonObject.optString("DocumentFilePath").isEmpty()){
                                    rowDocument.setVisibility(View.GONE);

                                } else {
                                    String fileName = new File(jsonObject.optString("DocumentFilePath")).getName();
                                    tvDocumentName.setText(fileName);
                                    rowDocument.setVisibility(View.VISIBLE);
                                }
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "GET_LEAVE_DOCUMENT_error: "+anError.getErrorBody());
                    }
                });
    }


    // API 3: Optional — empty response, responseStatus=false, or network error is silently ignored
    private void fetchServiceDocsOptional(
            String applyId,
            String currentStartDate,
            String currentEndDate,
            String currentReason,
            String currentDocPath,
            List<String> priorErrors
    ) {
        executor.execute(() -> {
            String start = "";
            String end = "";
            String reason = "";
            String docPath = "";
            boolean ok = false;

            try {
                String urlStr = BASE_URL + "AndroidLeaveHistory/GetLeaveApplyNoteServiceDocs"
                        + "?EmployeeLeaveApplyID=" + urlEncode(applyId);
                JSONObject json = executeGet(urlStr);
                JSONObject data = json.optJSONObject("responseData");

                if (parseResponseStatus(json) && data != null) {
                    ok = true;
                    start = cleanOptString(data, "StartDate");
                    end = cleanOptString(data, "EndDate");
                    reason = cleanOptString(data, "Reason");
                    docPath = cleanOptString(data, "DocumentFilePath");
                } else {
                    Log.d(TAG, "GetLeaveApplyNoteServiceDocs empty/unavailable: "
                            + cleanOptString(json, "responseText"));
                }
            } catch (Exception e) {
                Log.d(TAG, "GetLeaveApplyNoteServiceDocs error (ignored as optional): " + e.getMessage());
            }

            final boolean hasData = ok;
            final String fStart = start;
            final String fEnd = end;
            final String fReason = reason;
            final String fDocPath = docPath;

            mainHandler.post(() -> {
                if (!isAlive()) return;
                hideLoading();

                if (hasData) {
                    if ("-".equals(currentStartDate) && !fStart.isEmpty()) {
                        tvFromDate.setText(fStart);
                    }
                    if ("-".equals(currentEndDate) && !fEnd.isEmpty()) {
                        tvToDate.setText(fEnd);
                    }
                    if ("-".equals(currentReason) && !fReason.isEmpty()) {
                        tvReason.setText(fReason);
                    }
                    if (!fDocPath.isEmpty()) {
                        updateDocumentRow(fDocPath);
                    } else if (currentDocPath.isEmpty()) {
                        updateDocumentRow("");
                    }
                } else if (currentDocPath.isEmpty()) {
                    updateDocumentRow("");
                }

                if (!priorErrors.isEmpty()) {
                    showAlert("Alert", priorErrors.get(0));
                }
            });
        });
    }

    // -------------------------------------------------------------------------
    // UI Binding Helpers
    // -------------------------------------------------------------------------

    private void renderRows(List<LeaveDetailRowItem> rows) {
        llDetailRows.removeAllViews();

        if (rows.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));
            empty.setGravity(Gravity.CENTER);
            empty.setText("No leave details available.");
            empty.setTextColor(COLOR_TEXT_MUTED);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            llDetailRows.addView(empty);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < rows.size(); i++) {
            LeaveDetailRowItem item = rows.get(i);
            View rowView = inflater.inflate(R.layout.item_leave_detail_row, llDetailRows, false);
            rowView.setBackgroundColor(i % 2 == 1 ? COLOR_ROW_ALT : Color.WHITE);

            TextView tvRowDate = rowView.findViewById(R.id.tvRowDate);
            TextView tvRowCompOff = rowView.findViewById(R.id.tvRowCompOff);
            TextView tvRowType = rowView.findViewById(R.id.tvRowType);
            TextView tvRowSession = rowView.findViewById(R.id.tvRowSession);
            TextView tvRowStatus = rowView.findViewById(R.id.tvRowStatus);
            View rowDivider = rowView.findViewById(R.id.rowDivider);

            tvRowDate.setText(item.leaveDate);
            if (!item.compOffDate.isEmpty()) {
                tvRowCompOff.setText("CO: " + item.compOffDate);
                tvRowCompOff.setVisibility(View.VISIBLE);
            } else {
                tvRowCompOff.setVisibility(View.GONE);
            }

            tvRowType.setText(item.leaveTypeName);
            tvRowSession.setText(item.sessionText);
            tvRowStatus.setText(item.applyStatus);
            applyStatusBadgeStyle(tvRowStatus, item.applyStatus);

            rowDivider.setVisibility(i < rows.size() - 1 ? View.VISIBLE : View.GONE);
            llDetailRows.addView(rowView);
        }
    }

    private void applyStatusBadgeStyle(TextView badge, String status) {
        String lower = safeTrim(status).toLowerCase(Locale.US);
        int bgColor;
        int borderColor;
        int textColor;

        if (lower.contains("approv")) {
            bgColor = Color.parseColor("#EFF6FF");
            borderColor = Color.parseColor("#BFDBFE");
            textColor = Color.parseColor("#1D4ED8");
        } else if (lower.contains("reject") || lower.contains("withdraw") || lower.contains("cancel")) {
            bgColor = Color.parseColor("#FEF2F2");
            borderColor = Color.parseColor("#FECACA");
            textColor = Color.parseColor("#B91C1C");
        } else {
            bgColor = Color.parseColor("#ECFDF5");
            borderColor = Color.parseColor("#A7F3D0");
            textColor = Color.parseColor("#047857");
        }

        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(dp(9));
        drawable.setColor(bgColor);
        drawable.setStroke(dp(1), borderColor);

        badge.setBackground(drawable);
        badge.setTextColor(textColor);
    }

    private void updateDocumentRow(String rawPath) {
        String trimmed = safeTrim(rawPath);
        if (trimmed.isEmpty()) {
            documentFilePath = "";
            rowDocument.setVisibility(View.GONE);
            return;
        }
        documentFilePath = trimmed;
        String normalized = normalizePath(trimmed);
        int lastSlash = normalized.lastIndexOf('/');
        String fileName = (lastSlash >= 0 && lastSlash < normalized.length() - 1)
                ? normalized.substring(lastSlash + 1)
                : trimmed;
        tvDocumentName.setText(fileName);
        rowDocument.setVisibility(View.VISIBLE);
    }

    private void openAttachedDocument() {
        String urlStr = resolveDocumentUrl(documentFilePath);
        if (urlStr == null || urlStr.isEmpty()) {
            showAlert("Alert", "Unable to open document.");
            return;
        }

        rowDocument.setAlpha(0.65f);
        rowDocument.animate().alpha(1.0f).setDuration(150).start();

        Log.d(TAG, "Opening document URL: " + urlStr);
        try {
            Intent viewIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(urlStr));
            startActivity(viewIntent);
        } catch (ActivityNotFoundException e) {
            showAlert("Alert", "No app found to open this document.");
        } catch (Exception e) {
            showAlert("Alert", "Unable to open document.");
        }
    }

    private String normalizePath(String rawPath) {
        // Unescape "\/" before converting Windows "\" to "/" to avoid creating "//"
        return safeTrim(rawPath)
                .replace("\\/", "/")
                .replace("\\", "/");
    }

    private String resolveDocumentUrl(String rawPath) {
        String cleaned = normalizePath(rawPath);
        if (cleaned.isEmpty()) return null;

        if (cleaned.startsWith("~/")) {
            cleaned = cleaned.substring(2);
        }

        String lower = cleaned.toLowerCase(Locale.US);
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return cleaned;
        }

        String relative = cleaned.startsWith("/") ? cleaned : "/" + cleaned;
        String baseRoot = getBaseRootWithoutApi();
        String origin = getOrigin(baseRoot);

        // Avoid duplicating "/GeniusEAM/" if the API path already starts with it
        if (relative.toLowerCase(Locale.US).startsWith("/geniuseam/")) {
            return origin + relative;
        }
        return baseRoot + relative;
    }

    private String getBaseRootWithoutApi() {
        String lower = BASE_URL.toLowerCase(Locale.US);
        int apiIdx = lower.lastIndexOf("/api/");
        if (apiIdx >= 0) {
            return BASE_URL.substring(0, apiIdx);
        }
        return BASE_URL.replaceAll("/+$", "");
    }

    private String getOrigin(String urlStr) {
        try {
            Uri uri = Uri.parse(urlStr);
            if (uri.getScheme() != null && uri.getAuthority() != null) {
                return uri.getScheme() + "://" + uri.getAuthority();
            }
        } catch (Exception ignored) {}
        return urlStr;
    }

    // -------------------------------------------------------------------------
    // Networking Helpers
    // -------------------------------------------------------------------------

    private JSONObject executeGet(String urlStr) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        try {
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(20000);
            conn.setReadTimeout(20000);

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String token = safeTrim(prefs.getString(KEY_ACCESS_TOKEN, ""));
            if (!token.isEmpty()) {
                conn.setRequestProperty("Authorization", "Bearer " + token);
            }

            int code = conn.getResponseCode();
            InputStream stream = (code >= 200 && code < 400)
                    ? conn.getInputStream()
                    : conn.getErrorStream();
            if (stream == null) {
                return new JSONObject();
            }

            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
            }
            return new JSONObject(sb.toString());
        } finally {
            conn.disconnect();
        }
    }

    private boolean parseResponseStatus(JSONObject json) {
        Object raw = json.opt("responseStatus");
        if (raw instanceof Boolean) return (Boolean) raw;
        if (raw instanceof String) return Boolean.parseBoolean(((String) raw).trim());
        return false;
    }

    private String cleanOptString(JSONObject json, String key) {
        if (json.isNull(key)) return "";
        String value = json.optString(key, "").trim();
        return "null".equalsIgnoreCase(value) ? "" : value;
    }

    private String urlEncode(String value) throws Exception {
        return URLEncoder.encode(value, "UTF-8");
    }

    private String joinNonEmpty(String separator, String first, String second) {
        if (!first.isEmpty() && !second.isEmpty()) return first + separator + second;
        return !first.isEmpty() ? first : second;
    }

    // -------------------------------------------------------------------------
    // Utility Helpers
    // -------------------------------------------------------------------------

    private String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    private void showLoading() {
        if (!isAlive()) return;
        if (loadingDialog == null) {
            LinearLayout container = new LinearLayout(this);
            container.setOrientation(LinearLayout.HORIZONTAL);
            container.setGravity(Gravity.CENTER_VERTICAL);
            container.setPadding(dp(20), dp(18), dp(20), dp(18));

            ProgressBar pb = new ProgressBar(this);
            container.addView(pb);

            TextView tv = new TextView(this);
            tv.setText("Please wait...");
            tv.setTextColor(COLOR_TEXT_DARK);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMarginStart(dp(16));
            tv.setLayoutParams(params);
            container.addView(tv);

            loadingDialog = new AlertDialog.Builder(this)
                    .setView(container)
                    .setCancelable(false)
                    .create();
        }
        if (!loadingDialog.isShowing()) {
            loadingDialog.show();
        }
    }

    private void hideLoading() {
        if (loadingDialog != null && loadingDialog.isShowing()) {
            try {
                loadingDialog.dismiss();
            } catch (Exception ignored) {}
        }
    }

    private void showAlert(String title, String message) {
        if (!isAlive()) return;
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private boolean isAlive() {
        return !isFinishing() && !isDestroyed();
    }

    // -------------------------------------------------------------------------
    // Model
    // -------------------------------------------------------------------------

    private static class LeaveDetailRowItem {
        final String leaveDate;
        final String leaveTypeName;
        final String sessionText;
        final String applyStatus;
        final String compOffDate;

        LeaveDetailRowItem(
                String leaveDate,
                String leaveTypeName,
                String sessionText,
                String applyStatus,
                String compOffDate
        ) {
            this.leaveDate = leaveDate;
            this.leaveTypeName = leaveTypeName;
            this.sessionText = sessionText;
            this.applyStatus = applyStatus;
            this.compOffDate = compOffDate;
        }
    }
}

