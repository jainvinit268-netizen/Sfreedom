package com.sfreedom.budsmanager;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.*;
import android.bluetooth.le.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private final int BG=0xFF07090D, PANEL=0xFF111720, CYAN=0xFF39E7F5, WHITE=0xFFF4F7FB, MUTED=0xFF93A1B2, LINE=0xFF263341;
    private LinearLayout root, content, nav;
    private TextView connection, deviceName, battery, scanResult;
    private BluetoothAdapter adapter;
    private BluetoothProfile headsetProxy, a2dpProxy;
    private BluetoothLeScanner scanner;
    private ScanCallback scanCallback;
    private BluetoothGatt gatt;
    private boolean scanning=false;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Set<String> pairedTargetAddresses=new HashSet<>();
    private String currentPage="HOME";
    private int generation=0;
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable bg(int color,int radius,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private GradientDrawable glow(int top,int bottom,int radius,int stroke){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{top,bottom});d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER_VERTICAL);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
    private void space(LinearLayout p,int h){p.addView(new View(this),lp(1,h));}
    private LinearLayout card(){LinearLayout c=vertical();c.setPadding(dp(18),dp(17),dp(18),dp(17));c.setBackground(glow(0xFF172431,0xFF0D141D,20,0xFF29404F));c.setElevation(dp(3));return c;}
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);getWindow().getDecorView().setSystemUiVisibility(0);adapter=BluetoothAdapter.getDefaultAdapter();buildShell();showPage("HOME");}
    private void buildShell(){
        root=vertical();root.setBackgroundColor(BG);
        LinearLayout header=horizontal();header.setPadding(dp(20),dp(15),dp(20),dp(12));
        ImageView mark=new ImageView(this);mark.setImageResource(com.sfreedom.budsmanager.R.drawable.ic_sfreedom_logo);mark.setScaleType(ImageView.ScaleType.FIT_CENTER);header.addView(mark,lp(48,48));
        LinearLayout brand=vertical();brand.setPadding(dp(11),0,0,0);brand.addView(label("SFREEDOM",18,WHITE,true));brand.addView(label("AUDIO CONTROL SYSTEM",9,CYAN,true));
        header.addView(brand,new LinearLayout.LayoutParams(0,dp(48),1));
        TextView edition=label("NEON\nEDITION",8,0xFF6D8294,true);edition.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);header.addView(edition,lp(54,42));
        TextView live=label("●  LIVE",10,CYAN,true);header.addView(live);root.addView(header);
        View line=new View(this);line.setBackgroundColor(LINE);root.addView(line,lp(-1,1));
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);content=vertical();content.setPadding(dp(19),dp(20),dp(19),dp(24));scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        nav=horizontal();nav.setPadding(dp(7),dp(8),dp(7),dp(8));nav.setBackground(glow(0xFF111B25,0xFF080C12,18,0xFF263745));nav.setElevation(dp(12));
        String[] tabs={"HOME","AUDIO","DEVICE","SETTINGS"};
        for(String tab:tabs){TextView b=label(tab,10,MUTED,true);b.setGravity(Gravity.CENTER);b.setPadding(0,dp(12),0,dp(12));b.setOnClickListener(v->showPage(tab));nav.addView(b,new LinearLayout.LayoutParams(0,dp(45),1));}
        root.addView(nav);setContentView(root);
    }
    private void showPage(String page){
        currentPage=page;content.removeAllViews();
        if(page.equals("HOME"))homePage();else if(page.equals("AUDIO"))audioPage();else if(page.equals("DEVICE"))devicePage();else settingsPage();
        for(int i=0;i<nav.getChildCount();i++){TextView t=(TextView)nav.getChildAt(i);boolean selected=t.getText().toString().equals(page);t.setTextColor(selected?CYAN:MUTED);t.setBackground(selected?bg(0xFF14232B,12,0xFF1A6570):bg(0x00000000,12,0));}
    }
    private void heading(String eyebrow,String title,String subtitle){content.addView(label(eyebrow,10,CYAN,true));space(content,7);content.addView(label(title,29,WHITE,true));space(content,5);content.addView(label(subtitle,13,MUTED,false));space(content,20);}
    private void homePage(){
        heading("SFREEDOM  /  AUDIO OS","Own the sound.","A premium control deck for your Realme neckband.");
        LinearLayout d=card();d.setBackground(glow(0xFF12313B,0xFF101923,22,0xFF287987));LinearLayout top=horizontal();top.addView(label("MY DEVICE",10,MUTED,true),new LinearLayout.LayoutParams(0,dp(22),1));top.addView(label("BLUETOOTH",10,CYAN,true));d.addView(top);space(d,14);
        deviceName=label("realme Buds Wireless 5 Lite",19,WHITE,true);d.addView(deviceName);space(d,6);d.addView(label("WIRELESS AUDIO  •  PERSONAL DEVICE",9,0xFF7BDCE5,true));space(d,13);
        connection=label("Tap below to check the live connection.",12,MUTED,false);connection.setPadding(dp(12),dp(12),dp(12),dp(12));connection.setBackground(bg(0xFF090E14,12,LINE));d.addView(connection);space(d,12);
        Button check=button("CHECK CONNECTION",true);d.addView(check,lp(-1,48));check.setOnClickListener(v->checkConnection());content.addView(d);space(content,13);
        LinearLayout metrics=horizontal();LinearLayout b=card();b.addView(label("BATTERY",10,MUTED,true));space(b,8);battery=label("--%",27,CYAN,true);b.addView(battery);b.addView(label("Not exposed by device API",10,MUTED,false));metrics.addView(b,new LinearLayout.LayoutParams(0,-2,1));View gap=new View(this);metrics.addView(gap,lp(10,1));LinearLayout state=card();state.addView(label("APP STATUS",10,MUTED,true));space(state,8);state.addView(label("READY",22,0xFF62E6A6,true));state.addView(label("Tools available",10,MUTED,false));metrics.addView(state,new LinearLayout.LayoutParams(0,-2,1));content.addView(metrics);space(content,14);
        quickCard("AUDIO STUDIO","Open sound and accessibility controls","AUDIO", "audio-waveform");space(content,10);quickCard("DEVICE MANAGER","Bluetooth settings and protocol diagnostics","DEVICE","bluetooth");
        space(content,18);LinearLayout footer=horizontal();footer.addView(label("●  SYSTEM READY",9,0xFF62E6A6,true),new LinearLayout.LayoutParams(0,dp(24),1));footer.addView(label("SF / 01.2",9,MUTED,true));content.addView(footer);space(content,7);content.addView(label("REAL CONTROLS. ZERO FAKE TELEMETRY.",9,MUTED,true));
    }
    private void quickCard(String title,String desc,String page,String icon){LinearLayout c=card();c.addView(label(title,14,WHITE,true));space(c,5);c.addView(label(desc,11,MUTED,false));space(c,10);TextView go=label("EXPLORE  ↗",10,CYAN,true);c.addView(go);c.setOnClickListener(v->showPage(page));content.addView(c);}
    private void audioPage(){
        heading("PRECISION  /  OUTPUT","Audio Studio","Tune the listening experience with Android controls.");
        LinearLayout c=card();c.addView(label("AUDIO CHANNELS",11,MUTED,true));space(c,9);c.addView(label("Mono audio and left/right balance",16,WHITE,true));space(c,7);c.addView(label("These controls open Android's own audio accessibility settings. Changes apply according to your phone's Android support.",12,MUTED,false));space(c,14);
        Button a=button("OPEN AUDIO ACCESSIBILITY",true);c.addView(a,lp(-1,48));a.setOnClickListener(v->openSettings(Settings.ACTION_ACCESSIBILITY_SETTINGS));content.addView(c);space(content,12);
        LinearLayout s=card();s.addView(label("SOUND & MEDIA",11,MUTED,true));space(s,8);s.addView(label("Volume, output and sound effects",15,WHITE,true));space(s,12);Button sound=button("OPEN SOUND SETTINGS",false);s.addView(sound,lp(-1,46));sound.setOnClickListener(v->openSettings(Settings.ACTION_SOUND_SETTINGS));content.addView(s);space(content,12);
        LinearLayout note=card();note.addView(label("HARDWARE CHANNEL CONTROL",11,CYAN,true));space(note,8);note.addView(label("Independent physical left/right driver switching needs a command supported by the neckband firmware. Sfreedom will not pretend a phone-side balance slider powers off a driver.",12,MUTED,false));content.addView(note);
    }
    private void devicePage(){
        heading("LINK  /  DIAGNOSTICS","Device Manager","Inspect live Bluetooth profiles and available services.");
        LinearLayout c=card();c.addView(label("LIVE CONNECTION",11,MUTED,true));space(c,10);connection=label("Not checked yet.",13,WHITE,false);c.addView(connection);space(c,12);Button b=button("CHECK LIVE CONNECTION",true);c.addView(b,lp(-1,48));b.setOnClickListener(v->checkConnection());space(c,9);Button sys=button("OPEN BLUETOOTH SETTINGS",false);c.addView(sys,lp(-1,46));sys.setOnClickListener(v->openSettings(Settings.ACTION_BLUETOOTH_SETTINGS));content.addView(c);space(content,12);
        LinearLayout lab=card();lab.addView(label("READ-ONLY PROTOCOL DISCOVERY",11,CYAN,true));space(lab,7);lab.addView(label("Checks nearby BLE advertisements and lists GATT services if the neckband exposes them. No unknown commands are sent.",12,MUTED,false));space(lab,12);scanResult=label("Ready. Scan only when your neckband is nearby.",11,WHITE,false);lab.addView(scanResult);space(lab,10);Button scan=button("START BLE SERVICE SCAN",false);lab.addView(scan,lp(-1,46));scan.setOnClickListener(v->requestScan());content.addView(lab);
    }
    private void settingsPage(){
        heading("CONTROL CENTER","Settings","App access, system shortcuts and information.");
        settingsCard("APP PERMISSIONS","Nearby devices and Bluetooth access",()->openAppDetails());space(content,10);
        settingsCard("ANDROID BLUETOOTH","Pair, connect or forget devices",()->openSettings(Settings.ACTION_BLUETOOTH_SETTINGS));space(content,10);
        settingsCard("ANDROID SOUND","System audio configuration",()->openSettings(Settings.ACTION_SOUND_SETTINGS));space(content,10);
        settingsCard("ABOUT SFREEDOM","Version 1.1.0 • Neon Reactor",()->new AlertDialog.Builder(this).setTitle("Sfreedom 1.1.0").setMessage("Audio control companion. Hardware-specific functions are enabled only when supported by the device and Android.").setPositiveButton("OK",null).show());
    }
    private void settingsCard(String title,String sub,Runnable action){LinearLayout c=card();c.addView(label(title,13,WHITE,true));space(c,5);c.addView(label(sub,11,MUTED,false));c.setOnClickListener(v->action.run());content.addView(c);}
    private Button button(String s,boolean primary){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(12);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setTextColor(primary?0xFF001216:CYAN);b.setBackground(bg(primary?CYAN:0xFF13212A,13,primary?0:0xFF22616D));return b;}
    private void openSettings(String action){try{startActivity(new Intent(action));}catch(Exception e){startActivity(new Intent(Settings.ACTION_SETTINGS));}}
    private void openAppDetails(){Intent i=new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);i.setData(Uri.parse("package:"+getPackageName()));startActivity(i);}
    private boolean permitted(){return Build.VERSION.SDK_INT<31||checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)==PackageManager.PERMISSION_GRANTED;}
    private void checkConnection(){
        if(adapter==null){setConnection("Bluetooth is not available on this phone.");return;}
        if(Build.VERSION.SDK_INT>=31&&!permitted()){requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT},41);return;}
        try{
            if(!adapter.isEnabled()){setConnection("Bluetooth is OFF. Turn it on in Android settings.");return;}
            pairedTargetAddresses.clear();
            for(BluetoothDevice d:adapter.getBondedDevices())if(isTarget(d.getName()))pairedTargetAddresses.add(d.getAddress());
            setConnection("Checking active Android audio profiles…");
            int token=++generation;
            if(headsetProxy!=null)inspect(headsetProxy);
            if(a2dpProxy!=null)inspect(a2dpProxy);
            adapter.getProfileProxy(this,new BluetoothProfile.ServiceListener(){
                public void onServiceConnected(int profile,BluetoothProfile proxy){if(profile==BluetoothProfile.HEADSET)headsetProxy=proxy;else if(profile==BluetoothProfile.A2DP)a2dpProxy=proxy;inspect(proxy);}
                public void onServiceDisconnected(int profile){if(profile==BluetoothProfile.HEADSET)headsetProxy=null;else if(profile==BluetoothProfile.A2DP)a2dpProxy=null;}
            },BluetoothProfile.HEADSET);
            adapter.getProfileProxy(this,new BluetoothProfile.ServiceListener(){
                public void onServiceConnected(int profile,BluetoothProfile proxy){if(profile==BluetoothProfile.HEADSET)headsetProxy=proxy;else if(profile==BluetoothProfile.A2DP)a2dpProxy=proxy;inspect(proxy);}
                public void onServiceDisconnected(int profile){if(profile==BluetoothProfile.HEADSET)headsetProxy=null;else if(profile==BluetoothProfile.A2DP)a2dpProxy=null;}
            },BluetoothProfile.A2DP);
            handler.postDelayed(()->{if(token==generation&&!connection.getText().toString().startsWith("CONNECTED"))setConnection("No active audio profile reported yet. Check the Android Bluetooth screen; some devices expose a different profile.");},3500);
        }catch(SecurityException e){setConnection("Nearby devices permission is required.");}catch(Exception e){setConnection("Connection check error: "+e.getClass().getSimpleName());}
    }
    private void inspect(BluetoothProfile proxy){
        try{for(BluetoothDevice d:proxy.getConnectedDevices()){String n=d.getName();boolean target=isTarget(n)||pairedTargetAddresses.contains(d.getAddress());String shown=n==null?"Bluetooth audio device":n;setConnection((target?"CONNECTED • TARGET DEVICE\n":"CONNECTED AUDIO DEVICE\n")+shown+"\nReported by Android audio profile.");}}
        catch(SecurityException e){setConnection("Nearby devices permission is required.");}
    }
    private void setConnection(String s){runOnUiThread(()->{if(connection!=null)connection.setText(s);if(s.startsWith("CONNECTED")){if(battery!=null)battery.setText("--%");}});}
    private boolean isTarget(String n){if(n==null)return false;String s=n.toLowerCase(Locale.ROOT);return s.contains("realme")||s.contains("buds wireless 5 lite");}
    private void requestScan(){if(Build.VERSION.SDK_INT>=31){String[] p={Manifest.permission.BLUETOOTH_SCAN,Manifest.permission.BLUETOOTH_CONNECT};if(checkSelfPermission(p[0])!=0||checkSelfPermission(p[1])!=0){requestPermissions(p,42);return;}}else if(Build.VERSION.SDK_INT>=23&&checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=0){requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION},42);return;}startScan();}
    private void startScan(){
        try{if(adapter==null||!adapter.isEnabled()){scanResult.setText("Turn Bluetooth on first.");return;}scanner=adapter.getBluetoothLeScanner();if(scanner==null){scanResult.setText("BLE scanner unavailable.");return;}stopScan();scanResult.setText("Scanning for realme BLE advertisements…");scanCallback=new ScanCallback(){
            public void onScanResult(int type,ScanResult r){BluetoothDevice d=r.getDevice();String n=d.getName();if((n==null||n.isEmpty())&&r.getScanRecord()!=null)n=r.getScanRecord().getDeviceName();if(isTarget(n)){stopScan();scanResult.setText("Found "+n+". Opening read-only GATT discovery…");try{gatt=d.connectGatt(MainActivity.this,false,gattCallback,BluetoothDevice.TRANSPORT_LE);}catch(Exception e){scanResult.setText("GATT unavailable: "+e.getMessage());}}}
            public void onScanFailed(int error){scanResult.setText("BLE scan failed: "+error);}
        };scanner.startScan(scanCallback);scanning=true;handler.postDelayed(()->{stopScan();if(scanResult!=null&&scanResult.getText().toString().startsWith("Scanning"))scanResult.setText("No matching BLE advertisement. This neckband may use Bluetooth Classic only.");},12000);
        }catch(SecurityException e){scanResult.setText("Bluetooth scan permission denied.");}catch(Exception e){scanResult.setText("Scan error: "+e.getClass().getSimpleName());}
    }
    private final BluetoothGattCallback gattCallback=new BluetoothGattCallback(){
        public void onConnectionStateChange(BluetoothGatt g,int status,int state){runOnUiThread(()->{if(status!=BluetoothGatt.GATT_SUCCESS){scanResult.setText("GATT error: "+status);closeGatt();}else if(state==BluetoothProfile.STATE_CONNECTED){scanResult.setText("Connected. Reading available service list…");g.discoverServices();}else if(state==BluetoothProfile.STATE_DISCONNECTED){scanResult.setText("GATT disconnected.");closeGatt();}});}
        public void onServicesDiscovered(BluetoothGatt g,int status){runOnUiThread(()->{if(status!=BluetoothGatt.GATT_SUCCESS){scanResult.setText("Service discovery failed: "+status);return;}StringBuilder s=new StringBuilder("SERVICES FOUND: "+g.getServices().size()+"\n");for(BluetoothGattService service:g.getServices()){s.append("\n").append(service.getUuid()).append("\n");for(BluetoothGattCharacteristic c:service.getCharacteristics()){int p=c.getProperties();s.append("• ").append(c.getUuid()).append("  ");if((p&2)!=0)s.append("READ ");if((p&8)!=0)s.append("WRITE ");if((p&16)!=0)s.append("NOTIFY ");s.append("\n");}}scanResult.setText(s.toString());});}
    };
    private void stopScan(){try{if(scanning&&scanner!=null&&scanCallback!=null)scanner.stopScan(scanCallback);}catch(Exception ignored){}scanning=false;}
    private void closeGatt(){try{if(gatt!=null){gatt.disconnect();gatt.close();gatt=null;}}catch(Exception ignored){}}
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED){if(r==41)checkConnection();else if(r==42)requestScan();}else if(r==41)setConnection("Bluetooth permission denied. Enable Nearby devices permission in Settings.");else if(r==42&&scanResult!=null)scanResult.setText("Scan permission denied.");}
    @Override protected void onDestroy(){stopScan();closeGatt();if(adapter!=null){try{if(headsetProxy!=null)adapter.closeProfileProxy(BluetoothProfile.HEADSET,headsetProxy);if(a2dpProxy!=null)adapter.closeProfileProxy(BluetoothProfile.A2DP,a2dpProxy);}catch(Exception ignored){}}handler.removeCallbacksAndMessages(null);super.onDestroy();}
}