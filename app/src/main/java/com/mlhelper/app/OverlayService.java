package com.mlhelper.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {
    private WindowManager windowManager;
    private Button floatingButton;
    private TextView tips;
    private WindowManager.LayoutParams buttonParams;
    private WindowManager.LayoutParams tipsParams;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotification();

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        floatingButton = new Button(this);
        floatingButton.setText("⚔");
        floatingButton.setTextSize(22);
        floatingButton.setTextColor(Color.WHITE);
        floatingButton.setBackgroundColor(Color.rgb(30, 120, 220));

        buttonParams = new WindowManager.LayoutParams(
                150, 150,
                Build.VERSION.SDK_INT >= 26
                        ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                        : WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        buttonParams.gravity = Gravity.TOP | Gravity.START;
        buttonParams.x = 30;
        buttonParams.y = 250;

        floatingButton.setOnClickListener(v -> showTips());
        windowManager.addView(floatingButton, buttonParams);
    }

    private void showTips() {
        if (tips != null) {
            windowManager.removeView(tips);
            tips = null;
            return;
        }

        tips = new TextView(this);
        tips.setText(
                "ПОДСКАЗКИ\\n\\n" +
                "Танк: держись рядом с командой\\n" +
                "Стрелок: атакуй с безопасной дистанции\\n" +
                "Маг: используй контроль первым\\n" +
                "Ассасин: атакуй одиночные цели"
        );
        tips.setTextColor(Color.WHITE);
        tips.setTextSize(16);
        tips.setPadding(30, 25, 30, 25);
        tips.setBackgroundColor(Color.rgb(25, 30, 45));

        tipsParams = new WindowManager.LayoutParams(
                700, 500,
                Build.VERSION.SDK_INT >= 26
                        ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                        : WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        tipsParams.gravity = Gravity.CENTER;
        windowManager.addView(tips, tipsParams);
    }

    private void createNotification() {
        String channelId = "ml_helper";

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "ML Helper",
                    NotificationManager.IMPORTANCE_LOW
            );
            getSystemService(NotificationManager.class)
                    .createNotificationChannel(channel);
        }

        Notification notification = new Notification.Builder(this, channelId)
                .setContentTitle("ML Helper работает")
                .setContentText("Плавающая кнопка активна")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .build();

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                    1,
                    notification,
                    android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            );
        } else {
            startForeground(1, notification);
        }
    }

    @Override
    public void onDestroy() {
        if (floatingButton != null) {
            windowManager.removeView(floatingButton);
        }
        if (tips != null) {
            windowManager.removeView(tips);
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
