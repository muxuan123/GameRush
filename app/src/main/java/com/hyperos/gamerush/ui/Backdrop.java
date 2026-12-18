package com.hyperos.gamerush.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.widget.LinearLayout;

/** Vertical container that paints the page background: deep gradient plus two soft glows. */
public final class Backdrop extends LinearLayout {
    private final Paint paint = new Paint();
    private LinearGradient base;
    private RadialGradient glowTop;
    private RadialGradient glowSide;

    public Backdrop(Context context) { super(context); }
    public Backdrop(Context context, AttributeSet attrs) { super(context, attrs); }

    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        if (w == 0 || h == 0) return;
        float r = Ui.dp(getContext(), 340);
        base = new LinearGradient(0, 0, 0, h, Ui.BG_TOP, Ui.BG_BOTTOM, Shader.TileMode.CLAMP);
        glowTop = new RadialGradient(w * 0.86f, -r * 0.25f, r, 0x3322D3EE, Color.TRANSPARENT, Shader.TileMode.CLAMP);
        glowSide = new RadialGradient(-r * 0.3f, h * 0.42f, r, 0x1F6366F1, Color.TRANSPARENT, Shader.TileMode.CLAMP);
    }

    @Override protected void dispatchDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        if (base != null) {
            paint.setShader(base);
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(glowTop);
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(glowSide);
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(null);
        } else {
            canvas.drawColor(Ui.BG_TOP);
        }
        super.dispatchDraw(canvas);
    }
}
