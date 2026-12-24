package com.jarvis.ultimate;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

public class MemoryActivity extends Activity {
    private MemorySystem mem;
    private LinearLayout list;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mem = new MemorySystem(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16,16,16,16);
        root.setBackgroundColor(0xFF0A0E1A);

        TextView title = new TextView(this);
        title.setText("Memory Centre");
        title.setTextColor(0xFF00E5FF);
        title.setTextSize(20);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        root.addView(title);

        EditText key = new EditText(this);
        key.setHint("Memory key");
        key.setTextColor(0xFFE0F7FA);
        key.setBackgroundColor(0xFF111827);
        root.addView(key);

        EditText value = new EditText(this);
        value.setHint("Memory value");
        value.setTextColor(0xFFE0F7FA);
        value.setBackgroundColor(0xFF111827);
        root.addView(value);

        Button save = new Button(this);
        save.setText("Save Memory");
        save.setTextColor(0xFF00E5FF);
        save.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                String k = key.getText().toString().trim();
                String val = value.getText().toString().trim();
                if(k.isEmpty() || val.isEmpty()) return;
                mem.saveMemory(k, val);
                Toast.makeText(MemoryActivity.this, "Saved: " + k, Toast.LENGTH_SHORT).show();
                key.setText(""); value.setText("");
                refreshList();
            }
        });
        root.addView(save);

        root.addView(new TextView(this){{setText("Stored Memories:");setTextColor(0xFF607D8B);setTextSize(14);}});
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
        for(String[] m : mem.searchMemory("")){
            if(m.length < 2) continue;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            TextView tv = new TextView(this);
            tv.setText(m[0] + " = " + m[1]);
            tv.setTextColor(0xFFE0F7FA);
            tv.setPadding(4,4,4,4);
            Button del = new Button(this);
            del.setText("Delete");
            del.setTextColor(0xFFFF5252);
            final String k = m[0];
            del.setOnClickListener(new View.OnClickListener(){
                public void onClick(View v){ mem.deleteMemory(k); refreshList(); }
            });
            row.addView(tv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            row.addView(del);
            list.addView(row);
        }
    }
}
