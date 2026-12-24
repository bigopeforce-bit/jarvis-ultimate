package com.jarvis.ultimate;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import java.util.*;

public class DeviceActivity extends Activity {
    private DeviceControl dc;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dc = new DeviceControl(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16,16,16,16);
        root.setBackgroundColor(0xFF0A0E1A);

        TextView title = new TextView(this);
        title.setText("Device Control Centre");
        title.setTextColor(0xFF00E5FF);
        title.setTextSize(20);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        root.addView(title);

        Button btnInfo = new Button(this);
        btnInfo.setText("Device Information");
        btnInfo.setTextColor(0xFF00E5FF);
        btnInfo.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                Toast.makeText(DeviceActivity.this, dc.getDeviceInfo(), Toast.LENGTH_LONG).show();
            }
        });
        root.addView(btnInfo);

        Button btnBattery = new Button(this);
        btnBattery.setText("Battery Status");
        btnBattery.setTextColor(0xFF00E5FF);
        btnBattery.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                Toast.makeText(DeviceActivity.this, dc.getBatteryInfo(), Toast.LENGTH_LONG).show();
            }
        });
        root.addView(btnBattery);

        Button btnStorage = new Button(this);
        btnStorage.setText("Storage Status");
        btnStorage.setTextColor(0xFF00E5FF);
        btnStorage.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                Toast.makeText(DeviceActivity.this, dc.getStorageInfo(), Toast.LENGTH_LONG).show();
            }
        });
        root.addView(btnStorage);

        Button btnApps = new Button(this);
        btnApps.setText("List Applications");
        btnApps.setTextColor(0xFF00E5FF);
        btnApps.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                List<DeviceControl.AppInfo> apps = dc.listApps();
                StringBuilder sb = new StringBuilder();
                for(int i=0;i<Math.min(apps.size(), 15);i++){
                    sb.append(apps.get(i).label).append("\n");
                }
                Toast.makeText(DeviceActivity.this, sb.toString(), Toast.LENGTH_LONG).show();
            }
        });
        root.addView(btnApps);

        Button btnLaunch = new Button(this);
        btnLaunch.setText("Launch Settings");
        btnLaunch.setTextColor(0xFF00E5FF);
        btnLaunch.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ dc.openSettings(); }
        });
        root.addView(btnLaunch);

        Button btnWifi = new Button(this);
        btnWifi.setText("Wi-Fi Settings");
        btnWifi.setTextColor(0xFF00E5FF);
        btnWifi.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ dc.openWifiSettings(); }
        });
        root.addView(btnWifi);

        Button btnBt = new Button(this);
        btnBt.setText("Bluetooth Settings");
        btnBt.setTextColor(0xFF00E5FF);
        btnBt.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ dc.openBluetoothSettings(); }
        });
        root.addView(btnBt);

        setContentView(root);
    }
}
