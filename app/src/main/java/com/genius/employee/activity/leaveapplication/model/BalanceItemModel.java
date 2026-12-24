package com.genius.employee.activity.leaveapplication.model;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;

public class BalanceItemModel {

    public final String title, subtitle;
    public final double accumulated, taken, remaining;
    @DrawableRes
    public final int iconRes;
    @ColorInt
    public final int accentColor, softBg, borderColor, pillTextColor;

    public BalanceItemModel(String title, String subtitle, double accumulated, double taken, double remaining, int iconRes, int accentColor, int softBg, int borderColor, int pillTextColor) {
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
    }
}
