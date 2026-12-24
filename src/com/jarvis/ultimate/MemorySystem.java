package com.jarvis.ultimate;

import android.content.Context;
import android.database.sqlite.*;
import android.content.ContentValues;
import android.database.Cursor;
import java.util.*;

public class MemorySystem {
    private SQLiteDatabase db;
    public MemorySystem(Context c){
        db = c.openOrCreateDatabase("jarvis_memory", Context.MODE_PRIVATE, null);
        db.execSQL("CREATE TABLE IF NOT EXISTS conversations(id INTEGER PRIMARY KEY AUTOINCREMENT, role TEXT, message TEXT, timestamp INTEGER)");
        db.execSQL("CREATE TABLE IF NOT EXISTS memories(id INTEGER PRIMARY KEY AUTOINCREMENT, key TEXT, value TEXT, timestamp INTEGER)");
        db.execSQL("CREATE TABLE IF NOT EXISTS preferences(key TEXT PRIMARY KEY, value TEXT)");
    }
    public void addMessage(String role, String message){
        ContentValues cv = new ContentValues();
        cv.put("role", role); cv.put("message", message); cv.put("timestamp", System.currentTimeMillis());
        db.insert("conversations", null, cv);
    }
    public List<String[]> getHistory(int limit){
        List<String[]> out = new ArrayList<String[]>();
        Cursor cur = db.rawQuery("SELECT role,message,timestamp FROM conversations ORDER BY timestamp DESC LIMIT " + limit, null);
        while(cur.moveToNext()) out.add(new String[]{cur.getString(0), cur.getString(1), cur.getString(2)});
        cur.close();
        return out;
    }
    public void saveMemory(String key, String value){
        ContentValues cv = new ContentValues();
        cv.put("key", key); cv.put("value", value); cv.put("timestamp", System.currentTimeMillis());
        Cursor cur = db.rawQuery("SELECT 1 FROM memories WHERE key=?", new String[]{key});
        if(cur.moveToNext()){ db.update("memories", cv, "key=?", new String[]{key}); }
        else { db.insert("memories", null, cv); }
        cur.close();
    }
    public String getMemory(String key){
        Cursor cur = db.rawQuery("SELECT value FROM memories WHERE key=?", new String[]{key});
        String v = null;
        if(cur.moveToNext()) v = cur.getString(0);
        cur.close();
        return v;
    }
    public List<String[]> searchMemory(String query){
        List<String[]> out = new ArrayList<String[]>();
        Cursor cur = db.rawQuery("SELECT key,value,timestamp FROM memories WHERE value LIKE ? OR key LIKE ?", new String[]{"%"+query+"%","%"+query+"%"});
        while(cur.moveToNext()) out.add(new String[]{cur.getString(0), cur.getString(1), cur.getString(2)});
        cur.close();
        return out;
    }
    public void deleteMemory(String key){ db.delete("memories", "key=?", new String[]{key}); }
    public void setPreference(String key, String value){
        ContentValues cv = new ContentValues();
        cv.put("key", key); cv.put("value", value);
        Cursor cur = db.rawQuery("SELECT 1 FROM preferences WHERE key=?", new String[]{key});
        if(cur.moveToNext()){ db.update("preferences", cv, "key=?", new String[]{key}); }
        else { db.insert("preferences", null, cv); }
        cur.close();
    }
    public String getPreference(String key, String def){
        Cursor cur = db.rawQuery("SELECT value FROM preferences WHERE key=?", new String[]{key});
        String v = def;
        if(cur.moveToNext()) v = cur.getString(0);
        cur.close();
        return v;
    }
    public void clearHistory(){ db.delete("conversations", null, null); }
}
