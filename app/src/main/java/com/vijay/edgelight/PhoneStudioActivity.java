package com.vijay.edgelight;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;
import android.view.View;
import java.io.InputStream;

public class PhoneStudioActivity extends Activity {

    private static final int PICK_WALLPAPER = 9702;
    private SharedPreferences prefs;
    private LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("VIJAY97_PHONE_STUDIO", MODE_PRIVATE);

        buildUI();
        restoreWallpaper();
    }

    private void buildUI() {
        ScrollView scroll = new ScrollView(this);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(22, 35, 22, 30);
        root.setBackgroundColor(0xCC050510);

        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("VIJAY97 PHONE STUDIO");
        title.setTextColor(0xFF00FF7A);
        title.setTextSize(23);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 10, 0, 25);
        root.addView(title);

        addButton("☎ MAKE A CALL", 0xFF00FF7A, v -> {
            Intent i = new Intent(Intent.ACTION_DIAL);
            startActivity(i);
        });

        addButton("✉ SEND MESSAGE", 0xFF00E5FF, v -> {
            Intent i = new Intent(Intent.ACTION_SENDTO);
            i.setData(Uri.parse("smsto:"));
            startActivity(i);
        });

        addButton("◷ CALL HISTORY", 0xFFFF5252, v -> {
            openContent("content://call_log/calls");
        });

        addButton("✉ RECENT MESSAGES", 0xFFFF80AB, v -> {
            openContent("content://sms/inbox");
        });

        addButton("▧ CUSTOM WALLPAPER", 0xFFB388FF, v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("image/*");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION |
                       Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(i, PICK_WALLPAPER);
        });

        addButton("✦ START FLOATING PHONE STUDIO", 0xFF00E5FF, v -> {
            if (Settings.canDrawOverlays(this)) {
                Intent i = new Intent(this, PhoneOverlayService.class);
                startService(i);
                Toast.makeText(this, "Floating Panel Started",
                    Toast.LENGTH_SHORT).show();
            } else {
                Intent i = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
                );
                startActivity(i);
            }
        });

        addButton("✕ CLOSE", 0xFFFF5252, v -> finish());

        TextView footer = new TextView(this);
        footer.setText("MANDALA VIJAY KUMAR");
        footer.setTextColor(Color.WHITE);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 30, 0, 10);
        root.addView(footer);
    }

    private void addButton(String text, int color,
                          View.OnClickListener listener) {
        TextView button = new TextView(this);
        button.setText(text);
        button.setTextColor(color);
        button.setTextSize(14);
        button.setGravity(Gravity.CENTER);
        button.setPadding(15, 20, 15, 20);

        android.graphics.drawable.GradientDrawable bg =
            new android.graphics.drawable.GradientDrawable();
        bg.setColor(0xCC101020);
        bg.setCornerRadius(24);
        bg.setStroke(2, color);
        button.setBackground(bg);

        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 9, 0, 9);
        root.addView(button, lp);

        button.setOnClickListener(listener);
    }

    private void openContent(String uri) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setData(Uri.parse(uri));
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this,
                "No supported app found or permission required",
                Toast.LENGTH_LONG).show();
        }
    }

    private void restoreWallpaper() {
        String saved = prefs.getString("wallpaper_uri", null);
        if (saved == null) return;

        try {
            Uri uri = Uri.parse(saved);
            InputStream stream = getContentResolver().openInputStream(uri);
            if (stream != null) {
                Drawable wallpaper = Drawable.createFromStream(stream, null);
                stream.close();
                root.setBackground(wallpaper);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Wallpaper restore failed",
                Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode,
                                    Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_WALLPAPER &&
            resultCode == RESULT_OK && data != null) {

            Uri uri = data.getData();
            if (uri == null) return;

            try {
                getContentResolver().takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                );

                prefs.edit()
                    .putString("wallpaper_uri", uri.toString())
                    .apply();

                restoreWallpaper();

            } catch (Exception e) {
                Toast.makeText(this, "Wallpaper selection failed",
                    Toast.LENGTH_SHORT).show();
            }
        }
    }
}
