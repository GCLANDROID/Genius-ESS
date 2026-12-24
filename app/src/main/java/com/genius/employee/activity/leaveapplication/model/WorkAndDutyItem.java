package com.genius.employee.activity.leaveapplication.model;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;

public class WorkAndDutyItem {
    public final String type;

    public final String fromDate;

    public final String toDate;

    public final String durationText;

    public final String subtitleText;

    public final String status;

    @DrawableRes
    public final int iconRes;

    @ColorInt
    public final int accentColor;

    @ColorInt
    public final int softBgColor;

    @ColorInt
    public final int textColor;


    public WorkAndDutyItem(String type, String fromDate, String toDate, String durationText, String subtitleText, String status, @DrawableRes int iconRes, @ColorInt int accentColor, @ColorInt int softBgColor, @ColorInt int textColor) {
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

    }


}