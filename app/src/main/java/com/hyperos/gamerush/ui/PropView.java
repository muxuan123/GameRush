package com.hyperos.gamerush.ui;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hyperos.gamerush.PropState;

/** Card that shows the real value of one system property. */
public final class PropView extends LinearLayout {
    private final View dot;
    private final TextView value;

    public PropView(Context context, String key) {
        super(context);
        setOrientation(VERTICAL);
        int pad = Ui.dp(context, 20);
        setPadding(pad, Ui.dp(context, 18), pad, pad);

        LinearLayout row = Ui.row(context);
        dot = new View(context);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(Ui.dp(context, 10), Ui.dp(context, 10));
        dotLp.rightMargin = Ui.dp(context, 12);
        row.addView(dot, dotLp);

        value = Ui.text(context, "", 28, Ui.TEXT, Ui.MONO_BOLD);
        row.addView(value, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        addView(row, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        TextView keyView = Ui.text(context, key, 12, Ui.TEXT_SOFT, Ui.MONO);
        keyView.setLetterSpacing(0.03f);
        LayoutParams keyLp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        keyLp.topMargin = Ui.dp(context, 10);
        addView(keyView, keyLp);

        show(PropState.LOADING, "...");
    }

    public void show(PropState state, CharSequence label) {
        int foreground, card, stroke;
        switch (state.kind) {
            case TRUE:
                foreground = Ui.GREEN; card = Ui.GREEN_CARD; stroke = Ui.GREEN_STROKE; break;
            case FALSE:
                foreground = Ui.RED; card = Ui.RED_CARD; stroke = Ui.RED_STROKE; break;
            case EMPTY:
                foreground = Ui.TEXT_SOFT; card = Ui.SURFACE; stroke = Ui.STROKE; break;
            case TIMEOUT:
            case ERROR:
                foreground = Ui.AMBER; card = Ui.SURFACE; stroke = Ui.STROKE; break;
            default:
                foreground = Ui.TEXT_SOFT; card = Ui.SURFACE; stroke = Ui.STROKE; break;
        }
        setBackground(Ui.rounded(getContext(), 22, card, stroke, 1));
        value.setText(label);
        value.setTextColor(foreground);
        dot.setBackground(Ui.oval(foreground));
    }
}
