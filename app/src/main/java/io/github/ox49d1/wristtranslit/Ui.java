package io.github.ox49d1.wristtranslit;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/** The few building blocks of the screens, in light and dark. */
final class Ui {
    final Context c;
    final boolean dark;
    final int background, card, text, muted, accent, onAccent, ok;

    Ui(Context c) {
        this.c = c;
        dark = (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        background = dark ? 0xFF0E1413 : 0xFFF3F6F5;
        card = dark ? 0xFF1A2221 : 0xFFFFFFFF;
        text = dark ? 0xFFE6EDEB : 0xFF14201E;
        muted = dark ? 0xFF9AAEAA : 0xFF566864;
        accent = dark ? 0xFF4FD1C5 : 0xFF0F766E;
        onAccent = dark ? 0xFF042F2C : 0xFFFFFFFF;
        ok = dark ? 0xFF6EE7A0 : 0xFF15803D;
    }

    int dp(int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    LinearLayout column() {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    /** A rounded panel added to parent, with the usual gap below. */
    LinearLayout card(ViewGroup parent) {
        LinearLayout l = column();
        l.setBackground(round(card, 20));
        l.setPadding(dp(18), dp(14), dp(18), dp(14));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(14);
        parent.addView(l, p);
        return l;
    }

    GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    TextView text(ViewGroup parent, CharSequence s, int sp, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setPadding(0, dp(4), 0, dp(4));
        parent.addView(t);
        return t;
    }

    TextView title(ViewGroup parent, CharSequence s) {
        TextView t = text(parent, s, 18, text);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setAccessibilityHeading(true);
        return t;
    }

    /** filled: the main action; otherwise a quiet text button. */
    TextView button(ViewGroup parent, CharSequence label, boolean filled, View.OnClickListener l) {
        TextView b = new TextView(c);
        b.setText(label);
        b.setTextSize(15);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(48));
        b.setPadding(dp(16), dp(8), dp(16), dp(8));
        b.setTextColor(filled ? onAccent : accent);
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33888888),
                round(filled ? accent : 0, 24), round(0xFFFFFFFF, 24)));
        b.setOnClickListener(l);
        b.setFocusable(true);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(6);
        parent.addView(b, p);
        return b;
    }
}
