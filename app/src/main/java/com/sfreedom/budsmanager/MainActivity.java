package com.sfreedom.budsmanager;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.*;
import android.bluetooth.le.*;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Set;
import java.util.UUID;

public class MainActivity extends Activity {
    private static final int REQ_BT = 41;
    private static final int REQ_SCAN = 42;
    private final int bg=0xFF000000, panel=0xFF101014, cyan=0xFF00E5FF, white=0xFFF5F7FA, muted=0xFF9299A5;
    private TextView deviceStatus,batteryValue,batteryHint,protocolStatus;
    private BluetoothLeScanner bleScanner;
    private BluetoothGatt activeGatt;
    private ScanCallback scanCallback;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private boolean scanRunning=false, gattAttempted=false;
    private BluetoothProfile headsetProxy,a2dpProxy;
    private int profileReplies=0, checkGeneration=0;
    private final java.util.Set<String> targetAddresses=new java.util.HashSet<>();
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
        head.addView(brand,new LinearLayout.LayoutParams(0,dp(58),1));TextView beta=text("BUILD 04",10,cyan,true);beta.setPadding(dp(10),dp(7),dp(10),dp(7));beta.setBackground(shape(0xFF06252A,30,0xFF005B66));head.addView(beta);root.addView(head);
        gap(root,dp(30));root.addView(text("OWN THE\nSOUND.",38,white,true));gap(root,dp(5));root.addView(text("A control deck for your realme neckband.",14,muted,false));gap(root,dp(24));
        LinearLayout dev=card();LinearLayout top=row();top.addView(text("DEVICE LINK",11,muted,true),new LinearLayout.LayoutParams(0,dp(22),1));top.addView(text("● BLUETOOTH",10,cyan,true));dev.addView(top);gap(dev,dp(13));
        dev.addView(text("realme Buds",21,white,true));dev.addView(text("Wireless 5 Lite",13,muted,false));gap(dev,dp(13));
        deviceStatus=text("Waiting for device scan",13,white,true);deviceStatus.setPadding(dp(12),dp(12),dp(12),dp(12));deviceStatus.setBackground(shape(0xFF08080A,12,0xFF25252C));dev.addView(deviceStatus);gap(dev,dp(12));
        Button scan=button("CHECK LIVE CONNECTION",true);dev.addView(scan,lp(-1,50));scan.setOnClickListener(v->checkBluetooth());root.addView(dev);gap(root,dp(14));
        LinearLayout bat=card();LinearLayout br=row();br.addView(text("BATTERY TELEMETRY",11,muted,true),new LinearLayout.LayoutParams(0,dp(22),1));br.addView(text("LIVE DATA",9,cyan,true));bat.addView(br);gap(bat,dp(8));
        batteryValue=text("--%",40,cyan,true);bat.addView(batteryValue);batteryHint=text("Waiting for Android battery report from the neckband.",12,muted,false);bat.addView(batteryHint);root.addView(bat);gap(root,dp(14));
        LinearLayout audio=card();audio.addView(text("CHANNEL LAB",11,muted,true));gap(audio,dp(9));audio.addView(text("LEFT   /   RIGHT   /   STEREO",17,white,true));gap(audio,dp(7));
        audio.addView(text("Hardware channel switching will be enabled only if the neckband exposes a documented control command. No unsupported commands are sent.",12,muted,false));gap(audio,dp(13));
        Button sound=button("OPEN SOUND SETTINGS",false);audio.addView(sound,lp(-1,48));sound.setOnClickListener(v->{try{startActivity(new Intent(Settings.ACTION_SOUND_SETTINGS));}catch(Exception e){startActivity(new Intent(Settings.ACTION_SETTINGS));}});root.addView(audio);gap(root,dp(14));
        LinearLayout lab=card();lab.addView(text("BLUETOOTH PROTOCOL LAB",11,muted,true));gap(lab,dp(8));
        lab.addView(text("READ-ONLY SERVICE DISCOVERY",16,white,true));gap(lab,dp(7));
        lab.addView(text("Scans nearby BLE advertisements and lists GATT services exposed by a matching realme device. It does not write to the neckband or change firmware.",12,muted,false));gap(lab,dp(12));
        protocolStatus=text("READY • No scan running",12,cyan,true);protocolStatus.setPadding(dp(11),dp(11),dp(11),dp(11));protocolStatus.setBackground(shape(0xFF08080A,12,0xFF25252C));lab.addView(protocolStatus);gap(lab,dp(12));
        Button proto=button("START PROTOCOL SCAN",true);lab.addView(proto,lp(-1,50));proto.setOnClickListener(v->requestScanPermissions());root.addView(lab);gap(root,dp(18));
        TextView note=text("NO FAKE NUMBERS. A paired device is not necessarily connected. GATT results appear only if the neckband advertises a BLE interface.",11,0xFF737B87,false);root.addView(note);
        gap(root,dp(18));TextView foot=text("SFREEDOM  •  ENGINEERED FOR YOUR AUDIO",9,0xFF505761,true);foot.setGravity(Gravity.CENTER);root.addView(foot,lp(-1,28));setContentView(sc);
    }
    private Button button(String label,boolean primary){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(12);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setTextColor(primary?0xFF001014:cyan);b.setBackground(shape(primary?cyan:0xFF101A1D,14,primary?0:0xFF00616B));return b;}
    private void checkBluetooth(){
        if(Build.VERSION.SDK_INT>=31&&checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT},REQ_BT);return;}readDevices();
    }
    private void readDevices(){
        try{
            BluetoothAdapter adapter=BluetoothAdapter.getDefaultAdapter();
            if(adapter==null){deviceStatus.setText("Bluetooth is not available on this phone.");return;}
            if(!adapter.isEnabled()){deviceStatus.setText("BLUETOOTH OFF\\nTurn Bluetooth on and connect your neckband.");return;}
            int generation=++checkGeneration;
            profileReplies=0;
            targetAddresses.clear();
            if(Build.VERSION.SDK_INT>=31&&checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED){
                deviceStatus.setText("Allow Nearby devices permission, then check again.");return;
            }
            for(BluetoothDevice d:adapter.getBondedDevices()){
                if(isTarget(d.getName()))targetAddresses.add(d.getAddress());
            }
            deviceStatus.setText("CHECKING ANDROID AUDIO PROFILES...\\nWaiting for Bluetooth system response.");
            boolean headsetRequested=adapter.getProfileProxy(this,profileListener,BluetoothProfile.HEADSET);
            boolean a2dpRequested=adapter.getProfileProxy(this,profileListener,BluetoothProfile.A2DP);
            if(!headsetRequested&&!a2dpRequested){
                showPairedFallback("Android could not open audio profile connection.");return;
            }
            handler.postDelayed(()->{
                if(generation==checkGeneration&&profileReplies<2)finishProfileCheck(generation,"Timed out waiting for Android Bluetooth profile response.");
            },3000);
        }catch(SecurityException e){deviceStatus.setText("Nearby devices permission required. Allow it and tap again.");}
        catch(Exception e){deviceStatus.setText("Connection check failed: "+e.getClass().getSimpleName());}
    }
    private final BluetoothProfile.ServiceListener profileListener=new BluetoothProfile.ServiceListener(){
        @Override public void onServiceConnected(int profile,BluetoothProfile proxy){
            if(profile==BluetoothProfile.HEADSET)headsetProxy=proxy;
            else if(profile==BluetoothProfile.A2DP)a2dpProxy=proxy;
            inspectProfile(proxy);
            profileReplies++;
            if(profileReplies>=2)finishProfileCheck(checkGeneration,null);
        }
        @Override public void onServiceDisconnected(int profile){
            if(profile==BluetoothProfile.HEADSET)headsetProxy=null;
            else if(profile==BluetoothProfile.A2DP)a2dpProxy=null;
        }
    };
    private void inspectProfile(BluetoothProfile proxy){
        try{
            for(BluetoothDevice d:proxy.getConnectedDevices()){
                String name=d.getName();
                if(isTarget(name)||targetAddresses.contains(d.getAddress())){
                    deviceStatus.setText("● CONNECTED NOW\\n"+(name==null?"Paired realme neckband":name)+"\\nConfirmed by Android Bluetooth audio profile.");
                    batteryValue.setText("--%");
                    batteryHint.setText("Connected. Battery percentage is not exposed by the standard Android API for this device.");
                    return;
                }
            }
        }catch(SecurityException e){deviceStatus.setText("Nearby devices permission required.");}
    }
    private void finishProfileCheck(int generation,String note){
        if(generation!=checkGeneration)return;
        if(deviceStatus.getText().toString().startsWith("● CONNECTED NOW"))return;
        boolean targetFound=false;
        try{
            if(headsetProxy!=null)for(BluetoothDevice d:headsetProxy.getConnectedDevices())if(isTarget(d.getName())||targetAddresses.contains(d.getAddress()))targetFound=true;
            if(a2dpProxy!=null)for(BluetoothDevice d:a2dpProxy.getConnectedDevices())if(isTarget(d.getName())||targetAddresses.contains(d.getAddress()))targetFound=true;
        }catch(SecurityException ignored){}
        if(targetFound){deviceStatus.setText("● CONNECTED NOW\\nRealme neckband\\nConfirmed by Android Bluetooth audio profile.");}
        else showPairedFallback(note);
    }
    private void showPairedFallback(String note){
        try{
            BluetoothAdapter adapter=BluetoothAdapter.getDefaultAdapter();
            String pairedName=null;
            for(BluetoothDevice d:adapter.getBondedDevices())if(isTarget(d.getName())){pairedName=d.getName();break;}
            if(pairedName!=null)deviceStatus.setText("PAIRED, NOT CONFIRMED CONNECTED\\n"+pairedName+"\\n"+(note==null?"Android reports no active HEADSET/A2DP connection.":note));
            else deviceStatus.setText("REALME DEVICE NOT FOUND\\nNo matching paired device was found.");
            batteryValue.setText("--%");
            batteryHint.setText("Battery telemetry unavailable.");
        }catch(SecurityException e){deviceStatus.setText("Nearby devices permission required.");}
    }
    private boolean isTarget(String n){if(n==null)return false;String s=n.toLowerCase();return s.contains("realme")||s.contains("buds wireless 5 lite");}
    private void requestScanPermissions(){
        if(Build.VERSION.SDK_INT>=31){
            String[] p={Manifest.permission.BLUETOOTH_SCAN,Manifest.permission.BLUETOOTH_CONNECT};
            boolean a=checkSelfPermission(p[0])==PackageManager.PERMISSION_GRANTED;
            boolean b=checkSelfPermission(p[1])==PackageManager.PERMISSION_GRANTED;
            if(!a||!b){requestPermissions(p,REQ_SCAN);return;}
        }else if(Build.VERSION.SDK_INT>=23&&checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION},REQ_SCAN);return;
        }
        startProtocolScan();
    }
    private void startProtocolScan(){
        try{
            BluetoothAdapter adapter=BluetoothAdapter.getDefaultAdapter();
            if(adapter==null||!adapter.isEnabled()){protocolStatus.setText("Bluetooth is OFF. Turn it on first.");return;}
            bleScanner=adapter.getBluetoothLeScanner();
            if(bleScanner==null){protocolStatus.setText("BLE scanner unavailable on this phone.");return;}
            if(scanRunning)stopProtocolScan();
            gattAttempted=false;
            protocolStatus.setText("SCANNING • Looking for realme BLE advertisements...");
            scanCallback=new ScanCallback(){
                @Override public void onScanResult(int type,ScanResult result){handleScanResult(result);}
                @Override public void onScanFailed(int error){scanRunning=false;protocolStatus.setText("Scan failed. Android BLE error: "+error);}
            };
            bleScanner.startScan(scanCallback);scanRunning=true;
            handler.postDelayed(()->{stopProtocolScan();if(!gattAttempted)protocolStatus.setText("Scan finished. No matching realme BLE advertisement found. The neckband may use Bluetooth Classic only.");},12000);
        }catch(SecurityException e){protocolStatus.setText("Bluetooth scan permission is required.");}
        catch(Exception e){protocolStatus.setText("Could not start BLE scan: "+e.getClass().getSimpleName());}
    }
    private void handleScanResult(ScanResult result){
        try{
            BluetoothDevice d=result.getDevice();
            String name=d.getName();
            if((name==null||name.isEmpty())&&result.getScanRecord()!=null)name=result.getScanRecord().getDeviceName();
            if(isTarget(name)&&!gattAttempted){
                gattAttempted=true;
                String foundName=name;
                protocolStatus.setText("FOUND: "+foundName+"\nConnecting for read-only GATT discovery...");
                stopProtocolScan();
                activeGatt=d.connectGatt(this,false,gattCallback,BluetoothDevice.TRANSPORT_LE);
            }
        }catch(SecurityException e){protocolStatus.setText("Bluetooth connect permission is required.");}
        catch(Exception e){protocolStatus.setText("Device found, but GATT connection failed: "+e.getClass().getSimpleName());}
    }
    private final BluetoothGattCallback gattCallback=new BluetoothGattCallback(){
        @Override public void onConnectionStateChange(BluetoothGatt g,int status,int newState){
            runOnUiThread(()->{
                if(status!=BluetoothGatt.GATT_SUCCESS){protocolStatus.setText("GATT connection error: "+status);closeGatt();return;}
                if(newState==BluetoothProfile.STATE_CONNECTED){
                    protocolStatus.setText("CONNECTED • Requesting service list...");
                    try{g.discoverServices();}catch(SecurityException e){protocolStatus.setText("Connect permission required.");}
                }else if(newState==BluetoothProfile.STATE_DISCONNECTED){
                    if(protocolStatus!=null)protocolStatus.setText("GATT disconnected. Scan again if needed.");
                    closeGatt();
                }
            });
        }
        @Override public void onServicesDiscovered(BluetoothGatt g,int status){
            runOnUiThread(()->{
                if(status!=BluetoothGatt.GATT_SUCCESS){protocolStatus.setText("Service discovery failed: "+status);return;}
                StringBuilder out=new StringBuilder("GATT SERVICES FOUND: "+g.getServices().size()+"\n");
                for(BluetoothGattService service:g.getServices()){
                    out.append("\nSERVICE ").append(service.getUuid()).append("\n");
                    for(BluetoothGattCharacteristic c:service.getCharacteristics()){
                        int p=c.getProperties();
                        out.append("  CHARACTERISTIC ").append(c.getUuid()).append(" [");
                        boolean comma=false;
                        if((p&BluetoothGattCharacteristic.PROPERTY_READ)!=0){out.append("READ");comma=true;}
                        if((p&BluetoothGattCharacteristic.PROPERTY_WRITE)!=0){if(comma)out.append(",");out.append("WRITE");comma=true;}
                        if((p&BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE)!=0){if(comma)out.append(",");out.append("WRITE_NO_RESPONSE");comma=true;}
                        if((p&BluetoothGattCharacteristic.PROPERTY_NOTIFY)!=0){if(comma)out.append(",");out.append("NOTIFY");comma=true;}
                        if((p&BluetoothGattCharacteristic.PROPERTY_INDICATE)!=0){if(comma)out.append(",");out.append("INDICATE");}
                        out.append("]\n");
                    }
                }
                protocolStatus.setText(out.toString());
            });
        }
    };
    private void stopProtocolScan(){try{if(scanRunning&&bleScanner!=null&&scanCallback!=null)bleScanner.stopScan(scanCallback);}catch(SecurityException ignored){}scanRunning=false;}
    private void closeGatt(){try{if(activeGatt!=null){activeGatt.disconnect();activeGatt.close();activeGatt=null;}}catch(Exception ignored){}}
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED){if(r==REQ_BT)readDevices();else if(r==REQ_SCAN)requestScanPermissions();}else if(r==REQ_BT)deviceStatus.setText("Bluetooth permission denied.");else if(r==REQ_SCAN)protocolStatus.setText("Scan permission denied.");}
    @Override protected void onDestroy(){stopProtocolScan();closeGatt();BluetoothAdapter a=BluetoothAdapter.getDefaultAdapter();if(a!=null){try{if(headsetProxy!=null)a.closeProfileProxy(BluetoothProfile.HEADSET,headsetProxy);if(a2dpProxy!=null)a.closeProfileProxy(BluetoothProfile.A2DP,a2dpProxy);}catch(Exception ignored){}}handler.removeCallbacksAndMessages(null);super.onDestroy();}
    private class Logo extends View{
        Paint p=new Paint(3);Logo(){super(MainActivity.this);}
        protected void onDraw(Canvas c){float w=getWidth(),h=getHeight(),x=w/2,y=h/2;p.setShader(new android.graphics.LinearGradient(0,0,w,h,0xFF00F0FF,0xFF006BFF,android.graphics.Shader.TileMode.CLAMP));c.drawRoundRect(0,0,w,h,dp(18),dp(18),p);p.setShader(null);p.setColor(0xFF001014);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(3));p.setStrokeCap(Paint.Cap.ROUND);c.drawArc(x-dp(15),y-dp(15),x+dp(15),y+dp(15),210,120,false,p);c.drawLine(x-dp(13),y-dp(2),x-dp(13),y+dp(10),p);c.drawLine(x+dp(13),y-dp(2),x+dp(13),y+dp(10),p);c.drawCircle(x-dp(13),y+dp(10),dp(3),p);c.drawCircle(x+dp(13),y+dp(10),dp(3),p);p.setStyle(Paint.Style.STROKE);c.drawLine(x-dp(6),y+dp(3),x+dp(6),y+dp(3),p);}
    }
}
