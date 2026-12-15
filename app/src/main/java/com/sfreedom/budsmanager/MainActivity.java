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
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int REQ_BT = 41;
    private final int bg=0xFF000000, panel=0xFF101014, cyan=0xFF00E5FF, white=0xFFF5F7FA, muted=0xFF9299A5;
    private TextView deviceStatus,batteryValue,batteryHint,scanStatus;
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    private GradientDrawable shape(int color,int radius,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER_VERTICAL);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
    private void gap(LinearLayout p,int h){p.addView(new View(this),lp(1,h));}
    private LinearLayout card(){LinearLayout c=col();c.setPadding(dp(18),dp(17),dp(18),dp(17));c.setBackground(shape(panel,20,0xFF292930));return c;}
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);if(Build.VERSION.SDK_INT>=29)getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR & 0);buildUi();}
    private void buildUi(){
        ScrollView sc=new ScrollView(this);sc.setBackgroundColor(bg);sc.setFillViewport(true);
        LinearLayout root=col();root.setPadding(dp(20),dp(22),dp(20),dp(26));sc.addView(root);
        LinearLayout head=row();Logo logo=new Logo();head.addView(logo,lp(58,58));
        LinearLayout brand=col();brand.setPadding(dp(13),0,0,0);brand.addView(text("SFREEDOM",21,white,true));brand.addView(text("NECKBAND CONTROL SYSTEM",9,cyan,true));
        head.addView(brand,new LinearLayout.LayoutParams(0,dp(58),1));TextView beta=text("BUILD 03",10,cyan,true);beta.setPadding(dp(10),dp(7),dp(10),dp(7));beta.setBackground(shape(0xFF06252A,30,0xFF005B66));head.addView(beta);root.addView(head);
        gap(root,dp(30));root.addView(text("OWN THE\nSOUND.",38,white,true));gap(root,dp(5));root.addView(text("A control deck for your realme neckband.",14,muted,false));gap(root,dp(24));
        LinearLayout dev=card();LinearLayout top=row();top.addView(text("DEVICE LINK",11,muted,true),new LinearLayout.LayoutParams(0,dp(22),1));top.addView(text("● BLUETOOTH",10,cyan,true));dev.addView(top);gap(dev,dp(13));
        dev.addView(text("realme Buds",21,white,true));dev.addView(text("Wireless 5 Lite",13,muted,false));gap(dev,dp(13));
        deviceStatus=text("Waiting for device scan",13,white,true);deviceStatus.setPadding(dp(12),dp(12),dp(12),dp(12));deviceStatus.setBackground(shape(0xFF08080A,12,0xFF25252C));dev.addView(deviceStatus);gap(dev,dp(12));
        Button scan=button("SCAN PAIRED DEVICES",true);dev.addView(scan,lp(-1,50));scan.setOnClickListener(v->checkBluetooth());root.addView(dev);gap(root,dp(14));
        LinearLayout bat=card();LinearLayout br=row();br.addView(text("BATTERY TELEMETRY",11,muted,true),new LinearLayout.LayoutParams(0,dp(22),1));br.addView(text("LIVE DATA",9,cyan,true));bat.addView(br);gap(bat,dp(8));
        batteryValue=text("--%",40,cyan,true);bat.addView(batteryValue);batteryHint=text("Waiting for Android battery report from the neckband.",12,muted,false);bat.addView(batteryHint);root.addView(bat);gap(root,dp(14));
        LinearLayout audio=card();audio.addView(text("CHANNEL LAB",11,muted,true));gap(audio,dp(9));audio.addView(text("LEFT   /   RIGHT   /   STEREO",17,white,true));gap(audio,dp(7));
        audio.addView(text("Android system balance changes sound level only. This build does not claim to switch off either driver. A true hardware-off command needs support from the neckband firmware.",12,muted,false));gap(audio,dp(13));
        Button sound=button("OPEN SOUND SETTINGS",false);audio.addView(sound,lp(-1,48));sound.setOnClickListener(v->{try{startActivity(new Intent(Settings.ACTION_SOUND_SETTINGS));}catch(Exception e){startActivity(new Intent(Settings.ACTION_SETTINGS));}});root.addView(audio);gap(root,dp(18));
        TextView note=text("NO FAKE NUMBERS. Battery appears only when the device reports it. Paired status does not necessarily mean connected.",11,0xFF737B87,false);root.addView(note);
        gap(root,dp(18));TextView foot=text("SFREEDOM  •  ENGINEERED FOR YOUR AUDIO",9,0xFF505761,true);foot.setGravity(Gravity.CENTER);root.addView(foot,lp(-1,28));setContentView(sc);
    }
    private Button button(String label,boolean primary){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(12);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setTextColor(primary?0xFF001014:cyan);b.setBackground(shape(primary?cyan:0xFF101A1D,14,primary?0:0xFF00616B));return b;}
    private void checkBluetooth(){
        if(Build.VERSION.SDK_INT>=31&&checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT},REQ_BT);return;}readDevices();
    }
    private void readDevices(){
        try{
            BluetoothAdapter a=BluetoothAdapter.getDefaultAdapter();
            if(a==null){deviceStatus.setText("Bluetooth is not available on this phone.");return;}
            if(!a.isEnabled()){deviceStatus.setText("Bluetooth is OFF. Turn it on and connect your neckband.");return;}
            Set<BluetoothDevice> list=a.getBondedDevices();boolean found=false;
            for(BluetoothDevice d:list){String n=d.getName();if(n!=null&&(n.toLowerCase().contains("realme")||n.toLowerCase().contains("buds wireless 5 lite"))){
                found=true;deviceStatus.setText("PAIRED DEVICE FOUND\n"+n+"\nPaired does not confirm an active connection.");
                if(Build.VERSION.SDK_INT>=28){int level=d.getBatteryLevel();if(level>=0){batteryValue.setText(level+"%");batteryHint.setText("Battery level reported by Android Bluetooth API.");}else{batteryValue.setText("--%");batteryHint.setText("This neckband has not exposed battery telemetry to Android.");}}
                else{batteryValue.setText("--%");batteryHint.setText("Battery API requires Android 9 or newer.");}break;
            }}
            if(!found){deviceStatus.setText("No matching paired device. Pair the neckband in Bluetooth settings first.");batteryValue.setText("--%");batteryHint.setText("No battery data available.");}
        }catch(SecurityException e){deviceStatus.setText("Bluetooth permission is needed to scan paired devices.");}
    }
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==REQ_BT){if(g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)readDevices();else deviceStatus.setText("Bluetooth permission denied.");}}
    private class Logo extends View{
        Paint p=new Paint(3);Logo(){super(MainActivity.this);}
        protected void onDraw(Canvas c){float w=getWidth(),h=getHeight(),x=w/2,y=h/2;p.setShader(new android.graphics.LinearGradient(0,0,w,h,0xFF00F0FF,0xFF006BFF,android.graphics.Shader.TileMode.CLAMP));c.drawRoundRect(0,0,w,h,dp(18),dp(18),p);p.setShader(null);p.setColor(0xFF001014);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(3));p.setStrokeCap(Paint.Cap.ROUND);c.drawArc(x-dp(15),y-dp(15),x+dp(15),y+dp(15),210,120,false,p);c.drawLine(x-dp(13),y-dp(2),x-dp(13),y+dp(10),p);c.drawLine(x+dp(13),y-dp(2),x+dp(13),y+dp(10),p);p.setStyle(Paint.Style.FILL);c.drawCircle(x-dp(13),y+dp(10),dp(3),p);c.drawCircle(x+dp(13),y+dp(10),dp(3),p);p.setStyle(Paint.Style.STROKE);c.drawLine(x-dp(6),y+dp(3),x+dp(6),y+dp(3),p);}
    }
}