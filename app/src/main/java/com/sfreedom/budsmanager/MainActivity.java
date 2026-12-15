package com.sfreedom.budsmanager;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(32), dp(24), dp(24));
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(0xFF10131A);

        TextView title = new TextView(this);
        title.setText("Buds Battery Manager");
        title.setTextSize(25);
        title.setTextColor(0xFFFFFFFF);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(60)));

        TextView device = new TextView(this);
        device.setText("Target: realme Buds Wireless 5 Lite");
        device.setTextSize(16);
        device.setTextColor(0xFFCFD5E2);
        device.setGravity(Gravity.CENTER);
        root.addView(device, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));

        TextView status = new TextView(this);
        status.setText("Battery status: not available yet\nWe first need to check what battery data Android receives from your neckband.");
        status.setTextSize(15);
        status.setTextColor(0xFFFFD38A);
        status.setGravity(Gravity.CENTER);
        status.setPadding(dp(8), dp(18), dp(8), dp(18));
        root.addView(status, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(120)));

        TextView note = new TextView(this);
        note.setText("Audio channel test\nAndroid may offer a left/right audio balance control in Accessibility settings. This changes audio balance; it does not guarantee that one speaker's electronics will switch off or save battery.");
        note.setTextSize(14);
        note.setTextColor(0xFFE4E8F0);
        note.setPadding(dp(8), dp(12), dp(8), dp(18));
        root.addView(note, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(150)));

        Button settingsButton = new Button(this);
        settingsButton.setText("Open Accessibility Settings");
        settingsButton.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            } catch (Exception ignored) {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
        });
        root.addView(settingsButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));

        TextView footer = new TextView(this);
        footer.setText("Sfreedom • Experimental build 0.1");
        footer.setTextSize(12);
        footer.setTextColor(0xFF9AA4B5);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        footerParams.topMargin = dp(16);
        root.addView(footer, footerParams);

        setContentView(root);
    }
}
