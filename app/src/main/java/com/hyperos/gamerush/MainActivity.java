package com.hyperos.gamerush;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hyperos.gamerush.ui.Backdrop;
import com.hyperos.gamerush.ui.PropView;
import com.hyperos.gamerush.ui.Ui;

public final class MainActivity extends Activity {
    private static final String KEY_SUPPORT = "debug.game.video.support";
    private static final String KEY_SPEED = "debug.game.video.speed";

    private PropView supportView;
    private PropView speedView;
    private TextView refreshButton;
    private LinearLayout moduleCard;
    private View moduleDot;
    private TextView moduleState;
    private TextView moduleDetail;
    private volatile int queryToken;
    private Thread queryThread;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Ui.BG_BOTTOM);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setNavigationBarContrastEnforced(false);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        Backdrop column = new Backdrop(this);
        column.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(column, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        applyInsets(column);
        build(column);
        setContentView(scroll);
        refresh();
    }

    @Override protected void onResume() {
        super.onResume();
        updateModuleStatus();
    }

    @Override protected void onDestroy() {
        ++queryToken;
        if (queryThread != null) {
            queryThread.interrupt();
            queryThread = null;
        }
        super.onDestroy();
    }

    /** Keeps content clear of the status and navigation bars while the backdrop draws edge-to-edge. */
    private void applyInsets(final View target) {
        final int base = Ui.dp(this, 20);
        final int baseTop = Ui.dp(this, 10);
        final int baseBottom = Ui.dp(this, 28);
        target.setOnApplyWindowInsetsListener((v, insets) -> {
            int left, top, right, bottom;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                left = bars.left;
                top = bars.top;
                right = bars.right;
                bottom = bars.bottom;
            } else {
                left = insets.getSystemWindowInsetLeft();
                top = insets.getSystemWindowInsetTop();
                right = insets.getSystemWindowInsetRight();
                bottom = insets.getSystemWindowInsetBottom();
            }
            v.setPadding(base + left, baseTop + top, base + right, baseBottom + bottom);
            return insets;
        });
    }

    private void build(LinearLayout column) {
        Ui.addBelow(column, hero(), 4);

        Ui.addBelow(column, moduleStatusCard(), 20);

        Ui.addBelow(column, section(R.string.section_state, 0), 28);
        supportView = new PropView(this, KEY_SUPPORT);
        Ui.addBelow(column, supportView, 14);
        speedView = new PropView(this, KEY_SPEED);
        Ui.addBelow(column, speedView, 12);
        refreshButton = refreshButton();
        Ui.addBelow(column, refreshButton, 14);

        Ui.addBelow(column, section(R.string.section_steps, 0), 32);
        Ui.addBelow(column, stepsCard(), 14);
    }

    private View hero() {
        LinearLayout hero = Ui.row(this);

        ImageView badge = new ImageView(this);
        badge.setImageResource(R.mipmap.ic_launcher_art);
        badge.setScaleType(ImageView.ScaleType.FIT_CENTER);
        hero.addView(badge, new LinearLayout.LayoutParams(Ui.dp(this, 60), Ui.dp(this, 60)));

        LinearLayout titles = Ui.column(this);
        TextView title = Ui.text(this, getString(R.string.app_name), 24, Ui.TEXT, Ui.BOLD);
        titles.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView subtitle = Ui.text(this, heroSubtitle(), 13, Ui.TEXT_SOFT, Typeface.DEFAULT);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = Ui.dp(this, 4);
        titles.addView(subtitle, subLp);

        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.leftMargin = Ui.dp(this, 14);
        hero.addView(titles, titleLp);
        return hero;
    }

    private String heroSubtitle() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            String version = info.versionName;
            if (version != null && !version.isEmpty()) {
                return getString(R.string.hero_subtitle, version);
            }
        } catch (Exception ignored) {
            // The application name remains usable even if package metadata is unavailable.
        }
        return getString(R.string.hero_subtitle_fallback);
    }

    private View section(int titleRes, int hintRes) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.BOTTOM);
        TextView title = Ui.text(this, getString(titleRes), 13, Ui.TEXT_SOFT, Ui.MEDIUM);
        title.setLetterSpacing(0.08f);
        row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (hintRes != 0) {
            TextView hint = Ui.text(this, getString(hintRes), 12, Ui.TEXT_DIM, Ui.MONO);
            row.addView(hint, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        return row;
    }

    private TextView refreshButton() {
        TextView button = Ui.text(this, getString(R.string.refresh), 16, Ui.ON_BRAND, Ui.MEDIUM);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(Ui.dp(this, 52));
        GradientDrawable fill = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[] {Ui.BRAND_LIGHT, Ui.BRAND});
        fill.setCornerRadius(Ui.dp(this, 16));
        RippleDrawable ripple = new RippleDrawable(ColorStateList.valueOf(0x40FFFFFF),
                fill, Ui.rounded(this, 16, Color.WHITE, Color.WHITE, 0));
        button.setBackground(ripple);
        button.setClickable(true);
        button.setFocusable(true);
        button.setOnClickListener(v -> refresh());
        return button;
    }

    private LinearLayout card() {
        LinearLayout card = Ui.column(this);
        int pad = Ui.dp(this, 20);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(Ui.rounded(this, 22, Ui.SURFACE, Ui.STROKE, 1));
        return card;
    }

    private View stepsCard() {
        LinearLayout card = card();
        Ui.addBelow(card, step(1, R.string.step1_title, R.string.step1_desc), 0);
        Ui.addBelow(card, step(2, R.string.step2_title, R.string.step2_desc), 18);
        Ui.addBelow(card, step(3, R.string.step3_title, R.string.step3_desc), 18);
        return card;
    }

    private View step(int number, int titleRes, int descRes) {
        LinearLayout row = Ui.row(this);

        TextView index = Ui.text(this, String.valueOf(number), 14, Ui.BRAND, Ui.BOLD);
        index.setGravity(Gravity.CENTER);
        index.setBackground(Ui.rounded(this, 14, Ui.BRAND_BG, Ui.BRAND_STROKE, 1));
        row.addView(index, new LinearLayout.LayoutParams(Ui.dp(this, 28), Ui.dp(this, 28)));

        LinearLayout texts = Ui.column(this);
        TextView title = Ui.text(this, getString(titleRes), 15, Ui.TEXT, Ui.MEDIUM);
        texts.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (descRes != 0) {
            TextView desc = Ui.text(this, getString(descRes), 13, Ui.TEXT_SOFT, Typeface.DEFAULT);
            desc.setLineSpacing(Ui.dp(this, 3), 1f);
            LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            descLp.topMargin = Ui.dp(this, 3);
            texts.addView(desc, descLp);
        }

        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textLp.leftMargin = Ui.dp(this, 14);
        row.addView(texts, textLp);
        return row;
    }

    private View moduleStatusCard() {
        moduleCard = card();
        LinearLayout row = Ui.row(this);
        TextView title = Ui.text(this, getString(R.string.module_status), 15, Ui.TEXT, Ui.MEDIUM);
        row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        moduleDot = new View(this);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(Ui.dp(this, 8), Ui.dp(this, 8));
        dotLp.rightMargin = Ui.dp(this, 7);
        row.addView(moduleDot, dotLp);

        moduleState = Ui.text(this, "", 14, Ui.AMBER, Ui.MEDIUM);
        moduleState.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        row.addView(moduleState, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        Ui.addBelow(moduleCard, row, 0);
        moduleDetail = Ui.text(this, "", 12, Ui.TEXT_SOFT, Typeface.DEFAULT);
        moduleDetail.setLineSpacing(Ui.dp(this, 2), 1f);
        Ui.addBelow(moduleCard, moduleDetail, 8);
        updateModuleStatus();
        return moduleCard;
    }

    private void updateModuleStatus() {
        if (moduleState == null) return;
        // This is a self-process load marker, not a read of the manager's private settings.
        boolean loaded = ModuleStatus.isActive();
        int color = loaded ? Ui.GREEN : Ui.AMBER;
        moduleState.setText(loaded ? R.string.module_enabled : R.string.module_not_detected);
        moduleState.setTextColor(color);
        moduleDot.setBackground(Ui.oval(color));
        moduleCard.setBackground(Ui.rounded(this, 22, loaded ? Ui.GREEN_CARD : Ui.SURFACE,
                loaded ? Ui.GREEN_STROKE : Ui.STROKE, 1));
        moduleDetail.setText(loaded ? R.string.module_loaded_detail : R.string.module_missing_detail);
    }

    private void refresh() {
        updateModuleStatus();
        final int token = ++queryToken;
        if (queryThread != null) queryThread.interrupt();
        refreshButton.setEnabled(false);
        refreshButton.setAlpha(0.55f);
        refreshButton.setText(R.string.refreshing);
        supportView.show(PropState.LOADING, getString(R.string.state_loading));
        speedView.show(PropState.LOADING, getString(R.string.state_loading));

        // Daemon thread: the process can die immediately if the user leaves, nothing keeps it alive.
        Thread thread = new Thread(() -> {
            PropState support = PropReader.read(KEY_SUPPORT);
            if (Thread.currentThread().isInterrupted()) return;
            PropState speed = PropReader.read(KEY_SPEED);
            if (Thread.currentThread().isInterrupted()) return;
            runOnUiThread(() -> {
                if (token != queryToken || isFinishing() || isDestroyed()) return;
                queryThread = null;
                supportView.show(support, label(support));
                speedView.show(speed, label(speed));
                refreshButton.setEnabled(true);
                refreshButton.setAlpha(1f);
                refreshButton.setText(R.string.refresh);
            });
        }, "prop-query");
        thread.setDaemon(true);
        queryThread = thread;
        thread.start();
    }

    private String label(PropState state) {
        switch (state.kind) {
            case TRUE: return getString(R.string.state_true);
            case FALSE: return getString(R.string.state_false);
            case EMPTY: return getString(R.string.state_empty);
            case TIMEOUT: return getString(R.string.state_timeout);
            case ERROR: return getString(R.string.state_error);
            default: return getString(R.string.state_loading);
        }
    }

}
