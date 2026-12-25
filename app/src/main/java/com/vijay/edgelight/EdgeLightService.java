package com.vijay.edgelight;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class EdgeLightService extends Service {

    private WindowManager wm;
    private EdgeView edgeView;
    private Handler handler = new Handler();
    private WindowManager.LayoutParams params;
    private boolean added = false;

    private final Runnable animation = new Runnable() {
        @Override
        public void run() {
            if (edgeView != null) {
                edgeView.phase += 4;
                edgeView.invalidate();
                handler.postDelayed(this, 35);
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (!Settings.canDrawOverlays(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }

        startForeground(9701, createNotification());

        if (!added) {
            showEdgeLight();
        }

        return START_STICKY;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                "vijay97_edge_channel",
                "VIJAY97 Edge Light",
                NotificationManager.IMPORTANCE_LOW
            );

            NotificationManager nm =
                getSystemService(NotificationManager.class);

            nm.createNotificationChannel(channel);
        }
    }

    private Notification createNotification() {
        Notification.Builder builder;

        if (Build.VERSION.SDK_INT >= 26) {
            builder = new Notification.Builder(
                this, "vijay97_edge_channel"
            );
        } else {
            builder = new Notification.Builder(this);
        }

        return builder
            .setContentTitle("VIJAY97 EDGE LIGHT")
            .setContentText("Edge lighting is active")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build();
    }

    private void showEdgeLight() {
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        edgeView = new EdgeView();

        int type = Build.VERSION.SDK_INT >= 26
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;

        params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.TOP | Gravity.START;

        try {
            wm.addView(edgeView, params);
            added = true;
            handler.post(animation);
        } catch (Exception e) {
            stopSelf();
        }
    }

    private class EdgeView extends View {

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float phase = 0;

        int[] colors = {
            0xFFFF1744,
            0xFFFF00FF,
            0xFF00E5FF,
            0xFF00FF7A,
            0xFFFFD600,
            0xFFFF1744
        };

        public EdgeView() {
            super(EdgeLightService.this);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float w = getWidth();
            float h = getHeight();

            if (w <= 0 || h <= 0) return;

            float inset = 12;
            float radius = 42;

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(9);
            paint.setStrokeCap(Paint.Cap.ROUND);

            SweepGradient gradient = new SweepGradient(
                w / 2, h / 2, colors, null
            );

            Matrix matrix = new Matrix();
            matrix.setRotate(phase, w / 2, h / 2);
            gradient.setLocalMatrix(matrix);

            paint.setShader(gradient);
            paint.setShadowLayer(22, 0, 0, 0xFF00E5FF);

            RectF rect = new RectF(
                inset, inset, w - inset, h - inset
            );

            canvas.drawRoundRect(rect, radius, radius, paint);

            paint.clearShadowLayer();
            paint.setShader(null);
        }
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(animation);

        if (added && wm != null && edgeView != null) {
            try {
                wm.removeView(edgeView);
            } catch (Exception ignored) {}
        }

        added = false;
        edgeView = null;

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
