package com.jarvis.ultimate;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class TaskReceiver extends BroadcastReceiver {
    public void onReceive(Context context, Intent intent) {
        long id = intent.getLongExtra("taskId", -1);
        String ch = "jarvis_tasks";
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(ch, "JARVIS Tasks", NotificationManager.IMPORTANCE_HIGH));
        }
        android.app.Notification n = new android.app.Notification.Builder(context, ch)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("JARVIS Task Due")
            .setContentText("Task #" + id + " is due.")
            .build();
        nm.notify((int)id, n);
    }
}
