package com.hyperos.gamerush.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Minimal design system: palette, spacing helpers and drawable/text factories. */
public final class Ui {
    private Ui() {}

    // Background
    public static final int BG_TOP = 0xFF0D1117;
    public static final int BG_BOTTOM = 0xFF0A0D12;

    // Surfaces
    public static final int SURFACE = 0xFF151B24;
    public static final int SURFACE_ALT = 0xFF1C2330;
    public static final int STROKE = 0xFF273040;

    // Text
    public static final int TEXT = 0xFFEEF3F8;
    public static final int TEXT_SOFT = 0xFFA7B2C2;
    public static final int TEXT_DIM = 0xFF7C8797;

    // Brand (cyan / deep navy, matches the GameRush icon)
    public static final int BRAND = 0xFF22D3EE;
    public static final int BRAND_LIGHT = 0xFF67E8F9;
    public static final int ON_BRAND = 0xFF052531;
    public static final int BRAND_BG = 0xFF0B2440;
    public static final int BRAND_STROKE = 0xFF1E5A8C;

    // State
    public static final int GREEN = 0xFF4ADE80;
    public static final int GREEN_CARD = 0xFF0F1D18;
    public static final int GREEN_STROKE = 0xFF24503A;
    public static final int RED = 0xFFFB7185;
    public static final int RED_CARD = 0xFF1F1519;
    public static final int RED_STROKE = 0xFF5A2A36;
    public static final int AMBER = 0xFFFBBF24;
    public static final int NEUTRAL_CARD = 0xFF232A35;

    public static final Typeface MONO = Typeface.MONOSPACE;
    public static final Typeface MONO_BOLD = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD);
    public static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    public static final Typeface BOLD = Typeface.DEFAULT_BOLD;

    public static int dp(Context c, float dp) {
        return Math.round(dp * c.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable rounded(Context c, float radiusDp, int fill, int stroke, float strokeDp) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(dp(c, radiusDp));
        d.setColor(fill);
        if (strokeDp > 0) d.setStroke(dp(c, strokeDp), stroke);
        return d;
    }

    public static GradientDrawable oval(int fill) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(fill);
        return d;
    }

    public static TextView text(Context c, CharSequence value, float sp, int color, Typeface typeface) {
        TextView t = new TextView(c);
        t.setText(value);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(typeface);
        return t;
    }

    public static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(android.view.Gravity.CENTER_VERTICAL);
        return l;
    }

    /** Adds a child to a vertical parent with a top margin given in dp. */
    public static void addBelow(LinearLayout parent, View child, float topMarginDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(parent.getContext(), topMarginDp);
        parent.addView(child, lp);
    }
}
