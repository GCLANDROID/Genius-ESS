package com.genius.employee.activity.leaveapplication.model;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;

public class BalanceItemModel {

    long leaveID;
    public String title, subtitle;
    public double accumulated, taken, remaining;
    @DrawableRes
    public int iconRes;
    @ColorInt
    public int accentColor;
    @ColorInt
    public int softBg;
    @ColorInt
    public int borderColor;
    @ColorInt
    public int pillTextColor;


    public BalanceItemModel(long leaveID,String title, String subtitle, double accumulated, double taken, double remaining, int iconRes, int accentColor, int softBg, int borderColor, int pillTextColor) {
        this.title = title;
        this.subtitle = subtitle;
        this.accumulated = accumulated;
        this.taken = taken;
        this.remaining = remaining;
        this.iconRes = iconRes;
        this.accentColor = accentColor;
        this.softBg = softBg;
        this.borderColor = borderColor;
        this.pillTextColor = pillTextColor;
        this.leaveID = leaveID;
    }
}
