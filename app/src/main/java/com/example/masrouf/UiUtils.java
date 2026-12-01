package com.example.masrouf;

import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Small helpers shared by the 4 screens (written together by the team). */
public final class UiUtils {

    private UiUtils() {
    }

    /** Edge-to-edge with white status bar icons (every screen starts with Esprit red). Call before setContentView(). */
    public static void enableEdgeToEdge(AppCompatActivity activity) {
        EdgeToEdge.enable(activity, SystemBarStyle.dark(Color.TRANSPARENT));
    }

    /**
     * Keeps the content away from the system bars and the keyboard.
     * The red header (when there is one) grows under the status bar so the top of the screen stays red.
     */
    public static void applySystemBarInsets(View root, View header) {
        final int headerTop = header != null ? header.getPaddingTop() : 0;
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            if (header != null) {
                header.setPadding(header.getPaddingLeft(), headerTop + bars.top,
                        header.getPaddingRight(), header.getPaddingBottom());
            }
            return insets;
        });
    }

    /** Millimes -> "12.500 DT" (or "12.500 د.ت" in Arabic). */
    public static String dt(Context context, long millimes) {
        return context.getString(R.string.amount_dt, Money.format(millimes));
    }

    /** Red when the amount is negative, dark text otherwise. */
    public static void colorAmount(TextView view, long millimes) {
        view.setTextColor(ContextCompat.getColor(view.getContext(),
                millimes < 0 ? R.color.coral : R.color.brand_navy));
    }
}
