package com.jarvis.ultimate;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.*;

public class SecurityCentre {
    public static final int LEVEL_ASSISTED = 1;
    public static final int LEVEL_SUPERVISED = 2;
    public static final int LEVEL_ADVANCED = 3;
    public static final int LEVEL_AUTONOMOUS = 4;
    private SharedPreferences p;
    public SecurityCentre(Context c){ p = c.getSharedPreferences("jarvis_security", Context.MODE_PRIVATE); }
    public int getAutonomyLevel(){ return p.getInt("autonomy", LEVEL_ASSISTED); }
    public void setAutonomyLevel(int l){ p.edit().putInt("autonomy", l).apply(); }
    public boolean isEmergencyStopped(){ return p.getBoolean("emergency_stop", false); }
    public void setEmergencyStop(boolean v){ p.edit().putBoolean("emergency_stop", v).apply(); }
    public boolean isTrustedDevice(String id){ return p.getBoolean("trusted_" + id, false); }
    public void setTrustedDevice(String id, boolean v){ p.edit().putBoolean("trusted_" + id, v).apply(); }
    public List<String> getTrustedDevices(){
        List<String> out = new ArrayList<String>();
        // simple scan of known keys
        for(String k : new String[]{"device_a","device_b","device_c"}){ if(isTrustedDevice(k)) out.add(k); }
        return out;
    }
    public boolean requiresConfirmation(String op){
        int l = getAutonomyLevel();
        if(isEmergencyStopped()) return true;
        if(l <= LEVEL_SUPERVISED) return true;
        if(l == LEVEL_ADVANCED && (op.equals("call") || op.equals("delete") || op.equals("install"))) return true;
        return false;
    }
    public void logActivity(String action){
        SharedPreferences.Editor e = p.edit();
        String log = p.getString("activity_log","");
        log += System.currentTimeMillis() + ": " + action + "\n";
        if(log.length() > 10000) log = log.substring(log.length() - 10000);
        e.putString("activity_log", log).apply();
    }
    public String getActivityLog(){ return p.getString("activity_log","No activity logged."); }
}
