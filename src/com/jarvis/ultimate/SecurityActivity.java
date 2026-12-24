package com.jarvis.ultimate;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

public class SecurityActivity extends Activity {
    private SecurityCentre sec;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sec = new SecurityCentre(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16,16,16,16);
        root.setBackgroundColor(0xFF0A0E1A);

        TextView title = new TextView(this);
        title.setText("Security Centre");
        title.setTextColor(0xFF00E5FF);
        title.setTextSize(20);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        root.addView(title);

        String[] levels = {"Level 1: Assisted", "Level 2: Supervised", "Level 3: Advanced", "Level 4: Autonomous"};
        for(int i=0;i<levels.length;i++){
            final int lvl = i+1;
            Button b = new Button(this);
            b.setText(levels[i] + (sec.getAutonomyLevel()==lvl ? " (active)" : ""));
            b.setTextColor(0xFFE0F7FA);
            b.setOnClickListener(new View.OnClickListener(){
                public void onClick(View v){
                    sec.setAutonomyLevel(lvl);
                    sec.logActivity("Autonomy set to Level " + lvl);
                    finish();
                    startActivity(getIntent());
                }
            });
            root.addView(b);
        }

        Button estop = new Button(this);
        estop.setText(sec.isEmergencyStopped() ? "Clear Emergency Stop" : "EMERGENCY STOP");
        estop.setTextColor(0xFFFF5252);
        estop.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                sec.setEmergencyStop(!sec.isEmergencyStopped());
                sec.logActivity(sec.isEmergencyStopped() ? "Emergency stop activated" : "Emergency stop cleared");
                estop.setText(sec.isEmergencyStopped() ? "Clear Emergency Stop" : "EMERGENCY STOP");
            }
        });
        root.addView(estop);

        root.addView(new TextView(this){{setText("Trusted Devices:");setTextColor(0xFF607D8B);setTextSize(14);}});
        for(String d : sec.getTrustedDevices()){
            TextView t = new TextView(this);
            t.setText(d + " [trusted]");
            t.setTextColor(0xFF00E676);
            root.addView(t);
        }

        root.addView(new TextView(this){{setText("Activity Log:");setTextColor(0xFF607D8B);setTextSize(14);}});
        TextView log = new TextView(this);
        log.setText(sec.getActivityLog());
        log.setTextColor(0xFFE0F7FA);
        log.setPadding(4,4,4,4);
        root.addView(log);

        setContentView(root);
    }
}
