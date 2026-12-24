package com.jarvis.ultimate;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

public class RemoteActivity extends Activity {
    private RemoteBackend backend;
    private SharedPreferences p;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        p = getSharedPreferences("jarvis_remote", MODE_PRIVATE);
        backend = new RemoteBackend();
        backend.setServerUrl(p.getString("server",""));
        backend.setDeviceId(p.getString("deviceId",""));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16,16,16,16);
        root.setBackgroundColor(0xFF0A0E1A);

        TextView title = new TextView(this);
        title.setText("Remote Connection Centre");
        title.setTextColor(0xFF00E5FF);
        title.setTextSize(20);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        root.addView(title);

        EditText server = new EditText(this);
        server.setHint("Backend URL (e.g. https://jarvis.example.com)");
        server.setText(p.getString("server",""));
        server.setTextColor(0xFFE0F7FA);
        server.setBackgroundColor(0xFF111827);
        root.addView(server);

        EditText device = new EditText(this);
        device.setHint("Device ID");
        device.setText(p.getString("deviceId",""));
        device.setTextColor(0xFFE0F7FA);
        device.setBackgroundColor(0xFF111827);
        root.addView(device);

        Button save = new Button(this);
        save.setText("Save Configuration");
        save.setTextColor(0xFF00E5FF);
        save.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                p.edit().putString("server", server.getText().toString().trim()).putString("deviceId", device.getText().toString().trim()).apply();
                backend.setServerUrl(server.getText().toString().trim());
                backend.setDeviceId(device.getText().toString().trim());
                Toast.makeText(RemoteActivity.this, "Configuration saved", Toast.LENGTH_SHORT).show();
            }
        });
        root.addView(save);

        Button reg = new Button(this);
        reg.setText("Register Device");
        reg.setTextColor(0xFF00E5FF);
        reg.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                new Thread(new Runnable(){
                    public void run(){
                        try {
                            String r = backend.register();
                            final String resp = r;
                            runOnUiThread(new Runnable(){
                                public void run(){ Toast.makeText(RemoteActivity.this, "Registered: " + resp, Toast.LENGTH_SHORT).show(); }
                            });
                        } catch (Exception e){
                            final String err = e.getMessage();
                            runOnUiThread(new Runnable(){
                                public void run(){ Toast.makeText(RemoteActivity.this, "Register failed: " + err, Toast.LENGTH_LONG).show(); }
                            });
                        }
                    }
                }).start();
            }
        });
        root.addView(reg);

        Button status = new Button(this);
        status.setText("Get Device Status");
        status.setTextColor(0xFF00E5FF);
        status.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                new Thread(new Runnable(){
                    public void run(){
                        try {
                            String r = backend.getStatus();
                            final String resp = r;
                            runOnUiThread(new Runnable(){
                                public void run(){ Toast.makeText(RemoteActivity.this, "Status: " + resp, Toast.LENGTH_SHORT).show(); }
                            });
                        } catch (Exception e){
                            final String err = e.getMessage();
                            runOnUiThread(new Runnable(){
                                public void run(){ Toast.makeText(RemoteActivity.this, "Status failed: " + err, Toast.LENGTH_LONG).show(); }
                            });
                        }
                    }
                }).start();
            }
        });
        root.addView(status);

        root.addView(new TextView(this){{setText("Note: Deploy your own backend server. See BACKEND.md for deployment instructions.");setTextColor(0xFF607D8B);setTextSize(12);}});

        setContentView(root);
    }
}
