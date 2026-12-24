package com.jarvis.ultimate;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.*;
import android.content.ContentValues;
import android.database.Cursor;
import java.util.*;

public class TaskEngine {
    private SQLiteDatabase db;
    public TaskEngine(Context c){
        db = c.openOrCreateDatabase("jarvis_tasks", Context.MODE_PRIVATE, null);
        db.execSQL("CREATE TABLE IF NOT EXISTS tasks(id INTEGER PRIMARY KEY AUTOINCREMENT, desc TEXT, state TEXT, created INTEGER, due INTEGER)");
    }
    public long addTask(String desc, long due){
        ContentValues cv = new ContentValues();
        cv.put("desc", desc); cv.put("state","pending"); cv.put("created", System.currentTimeMillis()); cv.put("due", due);
        return db.insert("tasks", null, cv);
    }
    public List<String[]> listTasks(){
        List<String[]> out = new ArrayList<String[]>();
        Cursor cur = db.rawQuery("SELECT id,desc,state,due FROM tasks", null);
        while(cur.moveToNext()) out.add(new String[]{cur.getString(0),cur.getString(1),cur.getString(2),cur.getString(3)});
        cur.close();
        return out;
    }
    public void markDone(long id){ ContentValues cv=new ContentValues(); cv.put("state","done"); db.update("tasks",cv,"id=?",new String[]{String.valueOf(id)}); }
    public void schedule(Context c, long taskId, long due){
        AlarmManager am = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(c, TaskReceiver.class);
        i.putExtra("taskId", taskId);
        PendingIntent pi = PendingIntent.getBroadcast(c, (int)taskId, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, due, pi);
    }
}
