package com.vijay.edgelight;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildDashboard();
    }

    private GradientDrawable shape(int color, int stroke) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(28);
        bg.setStroke(2, stroke);
        return bg;
    }

    private void buildDashboard() {
        ScrollView scroll = new ScrollView(this);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 30, 22, 30);
        root.setBackgroundColor(0xFF050510);

        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("VIJAY97");
        title.setTextColor(0xFF00FF7A);
        title.setTextSize(34);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("EDGE LIGHT • PHONE STUDIO");
        subtitle.setTextColor(Color.WHITE);
        subtitle.setTextSize(13);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 8, 0, 30);
        root.addView(subtitle);

        addButton("✦ START EDGE LIGHT ✦", 0xFF00FF7A, v -> {
            if (!Settings.canDrawOverlays(this)) {
                openOverlayPermission();
            } else {
                Intent i = new Intent(this, EdgeLightService.class);
                if (android.os.Build.VERSION.SDK_INT >= 26) {
                    startForegroundService(i);
                } else {
                    startService(i);
                }
                toast("Edge Light requested");
            }
        });

        addButton("■ STOP EDGE LIGHT", 0xFFFF5252, v -> {
            stopService(new Intent(this, EdgeLightService.class));
            toast("Edge Light stopped");
        });

        addButton("☎ PHONE STUDIO", 0xFF00E5FF, v -> {
            startActivity(new Intent(this, PhoneStudioActivity.class));
        });

        addButton("⚙ OVERLAY PERMISSION", 0xFFB388FF, v -> {
            openOverlayPermission();
        });

        TextView footer = new TextView(this);
        footer.setText("MANDALA VIJAY KUMAR\nVIJAY97 EDGE LIGHT");
        footer.setTextColor(0xFF00E5FF);
        footer.setTextSize(12);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 35, 0, 10);
        root.addView(footer);
    }

    private void addButton(String text, int color,
                           View.OnClickListener listener) {
        TextView button = new TextView(this);
        button.setText(text);
        button.setTextColor(color);
        button.setTextSize(15);
        button.setTypeface(null, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setPadding(16, 22, 16, 22);
        button.setBackground(shape(0xFF101020, color));

        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(
                -1, -2
            );
        lp.setMargins(0, 10, 0, 10);
        root.addView(button, lp);
        button.setOnClickListener(listener);
    }

    private void openOverlayPermission() {
        Intent intent = new Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:" + getPackageName())
        );
        startActivity(intent);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
