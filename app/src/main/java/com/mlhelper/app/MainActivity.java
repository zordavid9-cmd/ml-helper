package com.mlhelper.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.view.Gravity;
import android.graphics.Color;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(40, 40, 40, 40);
        layout.setBackgroundColor(Color.rgb(15, 20, 35));

        TextView title = new TextView(this);
        title.setText("⚔ ML HELPER");
        title.setTextSize(30);
        title.setTextColor(Color.CYAN);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        Button permission = new Button(this);
        permission.setText("Разрешить поверх приложений");
        permission.setOnClickListener(v -> {
            Intent intent = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            );
            startActivity(intent);
        });
        layout.addView(permission);

        Button start = new Button(this);
        start.setText("▶ Запустить помощника");
        start.setOnClickListener(v -> {
            if (Settings.canDrawOverlays(this)) {
                startForegroundService(
                    new Intent(this, OverlayService.class)
                );
            } else {
                Toast.makeText(
                    this,
                    "Сначала разреши показ поверх приложений",
                    Toast.LENGTH_LONG
                ).show();
            }
        });
        layout.addView(start);

        Button stop = new Button(this);
        stop.setText("Остановить помощника");
        stop.setOnClickListener(v -> {
            stopService(new Intent(this, OverlayService.class));
        });
        layout.addView(stop);

        setContentView(layout);
    }
}
