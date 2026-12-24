package com.jarvis.ultimate;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Environment;
import android.telephony.TelephonyManager;
import java.io.File;
import java.util.*;

public class DeviceControl {
    private Context ctx;
    public DeviceControl(Context c){ ctx = c; }
    public List<AppInfo> listApps(){
        List<AppInfo> out = new ArrayList<AppInfo>();
        PackageManager pm = ctx.getPackageManager();
        Intent main = new Intent(Intent.ACTION_MAIN, null);
        main.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = pm.queryIntentActivities(main, 0);
        for(ResolveInfo ri : apps){
            out.add(new AppInfo(ri.loadLabel(pm).toString(), ri.activityInfo.packageName, ri.activityInfo.name));
        }
        return out;
    }
    public boolean launchApp(String packageName){
        try {
            PackageManager pm = ctx.getPackageManager();
            Intent i = pm.getLaunchIntentForPackage(packageName);
            if(i != null){ i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); ctx.startActivity(i); return true; }
        } catch(Exception e){}
        return false;
    }
    public String getBatteryInfo(){
        IntentFilter ifilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent batteryStatus = ctx.registerReceiver(null, ifilter);
        int level = -1, scale = -1;
        if(batteryStatus != null){
            level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        }
        float pct = (level >= 0 && scale > 0) ? (level * 100f / scale) : -1f;
        return String.format("Battery: %.0f%%", pct);
    }
    public String getDeviceInfo(){
        StringBuilder sb = new StringBuilder();
        sb.append("Model: ").append(android.os.Build.MODEL).append("\n");
        sb.append("Manufacturer: ").append(android.os.Build.MANUFACTURER).append("\n");
        sb.append("Android: ").append(android.os.Build.VERSION.RELEASE).append(" (SDK ").append(android.os.Build.VERSION.SDK_INT).append(")\n");
        sb.append("ABI: ").append(android.os.Build.CPU_ABI).append("\n");
        try {
            Runtime r = Runtime.getRuntime();
            sb.append("Memory: ").append((r.totalMemory()-r.freeMemory())/1024/1024).append("MB / ").append(r.totalMemory()/1024/1024).append("MB\n");
        } catch(Exception e){}
        return sb.toString();
    }
    public String getStorageInfo(){
        try {
            File sys = Environment.getDataDirectory();
            long total = sys.getTotalSpace();
            long free = sys.getFreeSpace();
            return String.format("Storage: %dMB free of %dMB total", free/1024/1024, total/1024/1024);
        } catch(Exception e){ return "Storage info unavailable"; }
    }
    public void openSettings(){
        Intent i = new Intent(android.provider.Settings.ACTION_SETTINGS);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(i);
    }
    public void openWifiSettings(){
        Intent i = new Intent(android.provider.Settings.ACTION_WIFI_SETTINGS);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(i);
    }
    public void openBluetoothSettings(){
        Intent i = new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(i);
    }
    public static class AppInfo {
        public String label; public String packageName; public String className;
        public AppInfo(String l, String p, String c){ label=l; packageName=p; className=c; }
    }
}
