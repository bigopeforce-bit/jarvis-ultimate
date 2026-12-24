package com.jarvis.ultimate;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import com.jarvis.ultimate.ai.ModelManager;
import java.io.File;

public class ModelManagerActivity extends Activity {
    private ModelManager mm;
    private SharedPreferences p;
    private LinearLayout modelList;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        p = getSharedPreferences("jarvis", MODE_PRIVATE);
        mm = new ModelManager(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16,16,16,16);
        root.setBackgroundColor(0xFF0A0E1A);

        TextView title = new TextView(this);
        title.setText("Offline Model Manager");
        title.setTextColor(0xFF00E5FF);
        title.setTextSize(20);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        root.addView(title);

        EditText urlInput = new EditText(this);
        urlInput.setHint("GGUF model download URL");
        urlInput.setTextColor(0xFFE0F7FA);
        urlInput.setBackgroundColor(0xFF111827);
        root.addView(urlInput);

        EditText nameInput = new EditText(this);
        nameInput.setHint("Model filename (e.g. model.gguf)");
        nameInput.setTextColor(0xFFE0F7FA);
        nameInput.setBackgroundColor(0xFF111827);
        root.addView(nameInput);

        Button download = new Button(this);
        download.setText("Download Model");
        download.setTextColor(0xFF00E5FF);
        download.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                String url = urlInput.getText().toString().trim();
                String name = nameInput.getText().toString().trim();
                if(url.isEmpty() || name.isEmpty()){ Toast.makeText(ModelManagerActivity.this, "Enter URL and filename", Toast.LENGTH_SHORT).show(); return; }
                new Thread(new Runnable(){
                    public void run(){
                        try {
                            mm.download(url, name, new ModelManager.Progress(){
                                public void onProgress(long bytes, long total){
                                    // progress callback
                                }
                            });
                            runOnUiThread(new Runnable(){
                                public void run(){
                                    Toast.makeText(ModelManagerActivity.this, "Downloaded: " + name, Toast.LENGTH_SHORT).show();
                                    refreshList();
                                }
                            });
                        } catch (Exception e){
                            final String err = e.getMessage();
                            runOnUiThread(new Runnable(){
                                public void run(){ Toast.makeText(ModelManagerActivity.this, "Download failed: " + err, Toast.LENGTH_LONG).show(); }
                            });
                        }
                    }
                }).start();
            }
        });
        root.addView(download);

        Button refreshBtn = new Button(this);
        refreshBtn.setText("Refresh");
        refreshBtn.setTextColor(0xFF00E5FF);
        refreshBtn.setOnClickListener(new View.OnClickListener(){public void onClick(View v){refreshList();}});
        root.addView(refreshBtn);

        root.addView(new TextView(this){{setText("Installed Models:");setTextColor(0xFF607D8B);setTextSize(14);}});
        modelList = new LinearLayout(this);
        modelList.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(modelList);
        root.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        setContentView(root);
        refreshList();
    }
    private void refreshList(){
        modelList.removeAllViews();
        for(ModelManager.ModelInfo info : mm.listModels()){
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            TextView t = new TextView(this);
            t.setText(info.name + " (" + info.sizeMB() + ")");
            t.setTextColor(0xFFE0F7FA);
            t.setPadding(4,4,4,4);
            Button del = new Button(this);
            del.setText("Delete");
            del.setTextColor(0xFFFF5252);
            final File f = info.file;
            del.setOnClickListener(new View.OnClickListener(){
                public void onClick(View v){ mm.deleteModel(f); refreshList(); }
            });
            Button sel = new Button(this);
            sel.setText("Select");
            sel.setTextColor(0xFF00E5FF);
            final String path = f.getAbsolutePath();
            sel.setOnClickListener(new View.OnClickListener(){
                public void onClick(View v){
                    p.edit().putString("modelpath", path).apply();
                    Toast.makeText(ModelManagerActivity.this, "Model selected: " + info.name, Toast.LENGTH_SHORT).show();
                }
            });
            row.addView(t, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            row.addView(sel); row.addView(del);
            modelList.addView(row);
        }
    }
}
