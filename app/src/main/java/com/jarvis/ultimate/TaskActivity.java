package com.jarvis.ultimate;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

public class TaskActivity extends Activity {
    private TaskEngine te;
    private LinearLayout list;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        te = new TaskEngine(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16,16,16,16);
        root.setBackgroundColor(0xFF0A0E1A);

        TextView title = new TextView(this);
        title.setText("Task Manager");
        title.setTextColor(0xFF00E5FF);
        title.setTextSize(20);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        root.addView(title);

        EditText desc = new EditText(this);
        desc.setHint("Task description");
        desc.setTextColor(0xFFE0F7FA);
        desc.setBackgroundColor(0xFF111827);
        root.addView(desc);

        EditText due = new EditText(this);
        due.setHint("Due in seconds (e.g. 60)");
        due.setTextColor(0xFFE0F7FA);
        due.setBackgroundColor(0xFF111827);
        root.addView(due);

        Button add = new Button(this);
        add.setText("Add Task");
        add.setTextColor(0xFF00E5FF);
        add.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                String d = desc.getText().toString().trim();
                String du = due.getText().toString().trim();
                if(d.isEmpty()) return;
                long dueMs = 0;
                if(!du.isEmpty()){ try { dueMs = System.currentTimeMillis() + Long.parseLong(du)*1000; } catch(Exception e){} }
                long id = te.addTask(d, "manual", dueMs, "");
                te.schedule(TaskActivity.this, id, dueMs);
                Toast.makeText(TaskActivity.this, "Task scheduled (id=" + id + ")", Toast.LENGTH_SHORT).show();
                desc.setText("");
                refreshList();
            }
        });
        root.addView(add);

        root.addView(new TextView(this){{setText("Tasks:");setTextColor(0xFF607D8B);setTextSize(14);}});
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        Button refresh = new Button(this);
        refresh.setText("Refresh");
        refresh.setTextColor(0xFF00E5FF);
        refresh.setOnClickListener(new View.OnClickListener(){public void onClick(View v){refreshList();}});
        root.addView(refresh);

        setContentView(root);
        refreshList();
    }
    private void refreshList(){
        list.removeAllViews();
        for(TaskEngine.TaskInfo t : te.listTasks()){
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            TextView tv = new TextView(this);
            tv.setText("#" + t.id + " " + t.desc + " [" + t.state + "]");
            tv.setTextColor(0xFFE0F7FA);
            tv.setPadding(4,4,4,4);
            Button done = new Button(this);
            done.setText("Done");
            done.setTextColor(0xFF00E676);
            final long id = t.id;
            done.setOnClickListener(new View.OnClickListener(){
                public void onClick(View v){ te.markDone(id, "Completed by user"); refreshList(); }
            });
            Button del = new Button(this);
            del.setText("Delete");
            del.setTextColor(0xFFFF5252);
            final long did = t.id;
            del.setOnClickListener(new View.OnClickListener(){
                public void onClick(View v){ te.deleteTask(did); refreshList(); }
            });
            row.addView(tv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            row.addView(done); row.addView(del);
            list.addView(row);
        }
    }
}
