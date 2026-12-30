package com.contv.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;

public class MainActivity extends Activity {

    LinearLayout root;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(50, 35, 50, 30);
        root.setBackgroundColor(Color.rgb(12, 16, 28));

        TextView title = new TextView(this);
        title.setText("CON TV");
        title.setTextColor(Color.WHITE);
        title.setTextSize(34);
        title.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR ENTERTAINMENT");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(14);
        root.addView(subtitle);

        TextView appsTitle = new TextView(this);
        appsTitle.setText("MY APPS");
        appsTitle.setTextColor(Color.WHITE);
        appsTitle.setTextSize(20);
        appsTitle.setPadding(0, 35, 0, 15);
        root.addView(appsTitle);

        setContentView(root);
        showApps();
    }

    private void showApps() {
        PackageManager pm = getPackageManager();
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);

        for (ResolveInfo info : pm.queryIntentActivities(intent, 0)) {
            final Intent launch = pm.getLaunchIntentForPackage(
                info.activityInfo.packageName
            );

            if (launch == null) continue;

            TextView app = new TextView(this);
            app.setText("   " + info.loadLabel(pm).toString());
            app.setTextColor(Color.WHITE);
            app.setTextSize(22);
            app.setFocusable(true);
            app.setFocusableInTouchMode(true);
            app.setPadding(20, 18, 20, 18);
            app.setBackgroundColor(Color.rgb(30, 38, 58));

            app.setOnClickListener(v -> startActivity(launch));

            LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);
            params.setMargins(0, 6, 0, 6);
            root.addView(app, params);
        }
    }
}
