package com.jarvis.ultimate;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.*;
import android.content.ContentValues;
import android.database.Cursor;
import android.os.Build;
import java.util.*;

public class TaskEngine {
    private SQLiteDatabase db;
    private Context ctx;
    public TaskEngine(Context c){
        ctx = c;
        db = c.openOrCreateDatabase("jarvis_tasks", Context.MODE_PRIVATE, null);
        db.execSQL("CREATE TABLE IF NOT EXISTS tasks(id INTEGER PRIMARY KEY AUTOINCREMENT, desc TEXT, type TEXT, state TEXT, created INTEGER, due INTEGER, result TEXT, steps TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS task_history(id INTEGER PRIMARY KEY AUTOINCREMENT, task_id INTEGER, action TEXT, timestamp INTEGER)");
    }
    public long addTask(String desc, String type, long due, String steps){
        ContentValues cv = new ContentValues();
        cv.put("desc", desc); cv.put("type", type); cv.put("state","pending");
        cv.put("created", System.currentTimeMillis()); cv.put("due", due);
        cv.put("result", ""); cv.put("steps", steps==null?"":steps);
        return db.insert("tasks", null, cv);
    }
    public List<TaskInfo> listTasks(){
        List<TaskInfo> out = new ArrayList<TaskInfo>();
        Cursor cur = db.rawQuery("SELECT id,desc,type,state,created,due,result,steps FROM tasks ORDER BY created DESC", null);
        while(cur.moveToNext()){
            TaskInfo t = new TaskInfo();
            t.id = cur.getLong(0); t.desc = cur.getString(1); t.type = cur.getString(2);
            t.state = cur.getString(3); t.created = cur.getLong(4); t.due = cur.getLong(5);
            t.result = cur.getString(6); t.steps = cur.getString(7);
            out.add(t);
        }
        cur.close();
        return out;
    }
    public void markDone(long id, String result){
        ContentValues cv = new ContentValues();
        cv.put("state","done"); cv.put("result", result==null?"":result);
        db.update("tasks", cv, "id=?", new String[]{String.valueOf(id)});
        logHistory(id, "completed: " + (result==null?"":result));
    }
    public void markFailed(long id, String reason){
        ContentValues cv = new ContentValues();
        cv.put("state","failed"); cv.put("result", reason==null?"":reason);
        db.update("tasks", cv, "id=?", new String[]{String.valueOf(id)});
        logHistory(id, "failed: " + (reason==null?"":reason));
    }
    public void deleteTask(long id){ db.delete("tasks", "id=?", new String[]{String.valueOf(id)}); }
    public void schedule(Context c, long taskId, long due){
        AlarmManager am = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(c, TaskReceiver.class);
        i.putExtra("taskId", taskId);
        PendingIntent pi = PendingIntent.getBroadcast(c, (int)taskId, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, due, pi);
    }
    public void cancelAlarm(Context c, long taskId){
        AlarmManager am = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(c, TaskReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(c, (int)taskId, i, PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
        if(pi != null) am.cancel(pi);
    }
    private void logHistory(long taskId, String action){
        ContentValues cv = new ContentValues();
        cv.put("task_id", taskId); cv.put("action", action); cv.put("timestamp", System.currentTimeMillis());
        db.insert("task_history", null, cv);
    }
    public List<String[]> getHistory(long taskId){
        List<String[]> out = new ArrayList<String[]>();
        Cursor cur = db.rawQuery("SELECT action,timestamp FROM task_history WHERE task_id=? ORDER BY timestamp", new String[]{String.valueOf(taskId)});
        while(cur.moveToNext()) out.add(new String[]{cur.getString(0), cur.getString(1)});
        cur.close();
        return out;
    }
    public static class TaskInfo {
        public long id; public String desc; public String type; public String state;
        public long created; public long due; public String result; public String steps;
    }
}
