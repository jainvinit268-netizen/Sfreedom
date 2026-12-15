package com.sfreedom.budsmanager;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int REQ_BT = 41;
    private int bg = 0xFF0A101B, panel = 0xFF141F30, muted = 0xFF9BAAC0;
    private TextView deviceStatus, batteryValue, batteryHint;

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private GradientDrawable shape(int color, int radius, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius));
        if (strokeColor != 0) d.setStroke(dp(1), strokeColor);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l;
    }

    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL); return l;
    }

    private LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h)); }

    private void gap(LinearLayout parent, int height) { View v = new View(this); parent.addView(v, lp(1,height)); }

    private LinearLayout card() {
        LinearLayout c = column(); c.setPadding(dp(18),dp(17),dp(18),dp(17));
        c.setBackground(shape(panel,22,0xFF26364D)); return c;
    }

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildUi();
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(bg);
        LinearLayout root = column(); root.setPadding(dp(22),dp(22),dp(22),dp(26));
        scroll.addView(root);

        LinearLayout header = row();
        LogoView logo = new LogoView(); header.addView(logo, lp(54,54));
        LinearLayout brand = column(); brand.setPadding(dp(13),0,0,0);
        brand.addView(text("SFREEDOM",19,0xFFF4F8FF,true));
        TextView sub = text("BUDS MANAGER",10,0xFF7E91AB,true); brand.addView(sub);
        header.addView(brand,new LinearLayout.LayoutParams(0,dp(54),1));
        TextView version = text("BETA 0.2",10,0xFF78D9FF,true);
        version.setPadding(dp(10),dp(7),dp(10),dp(7)); version.setBackground(shape(0xFF17344A,30,0));
        header.addView(version); root.addView(header);
        gap(root,dp(28));

        root.addView(text("Your audio,\nyour control.",30,0xFFF4F7FC,true));
        gap(root,dp(7));
        root.addView(text("A companion for your realme neckband.",14,muted,false));
        gap(root,dp(22));

        LinearLayout device = card();
        LinearLayout top = row();
        TextView eyebrow = text("YOUR DEVICE",11,0xFF8FA5C2,true);
        top.addView(eyebrow,new LinearLayout.LayoutParams(0,dp(22),1));
        TextView dot = text("● READY TO CHECK",10,0xFF70E0B0,true); top.addView(dot);
        device.addView(top); gap(device,dp(12));
        device.addView(text("realme Buds",20,0xFFF4F7FC,true));
        device.addView(text("Wireless 5 Lite",14,muted,false));
        gap(device,dp(16));
        deviceStatus = text("Not checked yet",14,0xFFDFE9F6,true);
        deviceStatus.setPadding(dp(12),dp(11),dp(12),dp(11));
        deviceStatus.setBackground(shape(0xFF0E1928,12,0));
        device.addView(deviceStatus);
        gap(device,dp(12));
        Button check = new Button(this); check.setText("CHECK PAIRED DEVICE");
        check.setAllCaps(false); check.setTextSize(13); check.setTextColor(0xFF07111C);
        check.setBackground(shape(0xFF75D7FF,14,0));
        device.addView(check,lp(-1,50)); check.setOnClickListener(v -> checkBluetooth());
        root.addView(device); gap(root,dp(15));

        LinearLayout battery = card();
        battery.addView(text("BATTERY STATUS",11,0xFF8FA5C2,true));
        gap(battery,dp(9));
        batteryValue = text("--%",34,0xFF75D7FF,true); battery.addView(batteryValue);
        batteryHint = text("Your neckband has not exposed a battery reading yet.",13,muted,false);
        batteryHint.setPadding(0,dp(4),0,0); battery.addView(batteryHint);
        root.addView(battery); gap(root,dp(15));

        LinearLayout audio = card();
        audio.addView(text("AUDIO CONTROL",11,0xFF8FA5C2,true));
        gap(audio,dp(8));
        audio.addView(text("Left / Right / Both",19,0xFFF4F7FC,true));
        gap(audio,dp(5));
        audio.addView(text("Independent driver power control is not exposed by standard Android APIs. These modes are shown as a future feature, not working switches.",13,muted,false));
        gap(audio,dp(14));
        Button settings = new Button(this); settings.setText("OPEN AUDIO SETTINGS");
        settings.setAllCaps(false); settings.setTextColor(0xFFEAF5FF); settings.setTextSize(13);
        settings.setBackground(shape(0xFF263A53,14,0xFF3A5575));
        audio.addView(settings,lp(-1,48));
        settings.setOnClickListener(v -> {
            try { startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); }
            catch (Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
        });
        root.addView(audio); gap(root,dp(18));

        TextView disclaimer = text("HONEST STATUS  •  Battery readings depend on what the neckband reports. Audio balance only changes sound levels; it does not prove a driver is powered off or save battery.",11,0xFF8293AA,false);
        disclaimer.setPadding(dp(2),0,dp(2),0); root.addView(disclaimer);
        gap(root,dp(18));
        TextView footer = text("MADE FOR REALME BUDS WIRELESS 5 LITE",9,0xFF52647B,true);
        footer.setGravity(Gravity.CENTER); root.addView(footer,lp(-1,28));
        setContentView(scroll);
    }

    private void checkBluetooth() {
        if (Build.VERSION.SDK_INT >= 31 && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT}, REQ_BT); return;
        }
        readPairedDevices();
    }

    private void readPairedDevices() {
        try {
            BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
            if (adapter == null) { deviceStatus.setText("This phone does not report a Bluetooth adapter."); return; }
            if (!adapter.isEnabled()) { deviceStatus.setText("Bluetooth is OFF. Turn it on, connect your neckband, then check again."); return; }
            Set<BluetoothDevice> devices = adapter.getBondedDevices();
            for (BluetoothDevice d : devices) {
                String name = d.getName();
                if (name != null && (name.toLowerCase().contains("realme") || name.toLowerCase().contains("buds wireless 5 lite"))) {
                    deviceStatus.setText("Paired: " + name + "\nBasic check only; live connection is not confirmed.");
                    batteryValue.setText("--%");
                    batteryHint.setText("Android has not provided a battery percentage through this check.");
                    return;
                }
            }
            deviceStatus.setText("No paired realme neckband found. Pair it in Bluetooth settings, then check again.");
        } catch (SecurityException e) {
            deviceStatus.setText("Bluetooth permission is needed to check paired devices.");
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQ_BT) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) readPairedDevices();
            else deviceStatus.setText("Bluetooth permission not granted. You can still use the audio settings shortcut.");
        }
    }

    private class LogoView extends View {
        private final Paint p = new Paint(3);
        LogoView() { super(MainActivity.this); }
        @Override protected void onDraw(Canvas c) {
            float w=getWidth(), h=getHeight(), cx=w/2, cy=h/2;
            p.setShader(new android.graphics.LinearGradient(0,0,w,h,0xFF4ACBFF,0xFF4569D8,android.graphics.Shader.TileMode.CLAMP));
            c.drawRoundRect(0,0,w,h,dp(18),dp(18),p); p.setShader(null);
            p.setColor(0xFF081523); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(2.5f)); p.setStrokeCap(Paint.Cap.ROUND);
            c.drawArc(cx-dp(13),cy-dp(13),cx+dp(13),cy+dp(13),205,130,false,p);
            c.drawLine(cx-dp(13),cy-dp(2),cx-dp(13),cy+dp(8),p);
            c.drawLine(cx+dp(13),cy-dp(2),cx+dp(13),cy+dp(8),p);
            p.setStyle(Paint.Style.FILL); c.drawCircle(cx-dp(13),cy+dp(8),dp(3),p); c.drawCircle(cx+dp(13),cy+dp(8),dp(3),p);
            p.setStrokeWidth(dp(2)); c.drawLine(cx-dp(5),cy+dp(3),cx+dp(5),cy+dp(3),p);
        }
    }
}