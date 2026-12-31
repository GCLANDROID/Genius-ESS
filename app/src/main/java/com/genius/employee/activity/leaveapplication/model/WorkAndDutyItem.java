package com.genius.employee.activity.leaveapplication.model;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;

public class WorkAndDutyItem {

    public final int requestID;
    public final String employeeName;
    public final String type;
    public final String fromDate;
    public final String toDate;
    public final String durationText;
    public final String subtitleText;
    public final String status;

    @DrawableRes
    public int iconRes;

    @ColorInt
    public int accentColor;

    @ColorInt
    public int softBgColor;

    @ColorInt
    public  int textColor;

    @ColorInt
    public  int statusBgColor;

    @ColorInt
    public  int statusBorderColor;

    @ColorInt
    public  int statusDotColor;

    @ColorInt
    public int statusTextColor;

    // Original constructor - retained for compatibility
    public WorkAndDutyItem(
            String type,
            String fromDate,
            String toDate,
            String durationText,
            String subtitleText,
            String status,
            @DrawableRes int iconRes,
            @ColorInt int accentColor,
            @ColorInt int softBgColor,
            @ColorInt int textColor) {

        this(
                0,
                "",
                type,
                fromDate,
                toDate,
                durationText,
                subtitleText,
                status,
                iconRes,
                accentColor,
                softBgColor,
                textColor,
                0,
                0,
                0,
                0
        );
    }

    // New constructor - API-based data
    public WorkAndDutyItem(
            int requestID,
            String employeeName,
            String type,
            String fromDate,
            String toDate,
            String durationText,
            String subtitleText,
            String status,
            @DrawableRes int iconRes,
            @ColorInt int accentColor,
            @ColorInt int softBgColor,
            @ColorInt int textColor,
            @ColorInt int statusBgColor,
            @ColorInt int statusBorderColor,
            @ColorInt int statusDotColor,
            @ColorInt int statusTextColor) {

        this.requestID = requestID;
        this.employeeName = employeeName;
        this.type = type;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.durationText = durationText;
        this.subtitleText = subtitleText;
        this.status = status;
        this.iconRes = iconRes;
        this.accentColor = accentColor;
        this.softBgColor = softBgColor;
        this.textColor = textColor;
        this.statusBgColor = statusBgColor;
        this.statusBorderColor = statusBorderColor;
        this.statusDotColor = statusDotColor;
        this.statusTextColor = statusTextColor;
    }
}