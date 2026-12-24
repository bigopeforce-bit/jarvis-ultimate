package com.jarvis.ultimate;

import android.app.Activity;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

public class AvatarActivity extends Activity {
    private AvatarRenderer renderer;
    private boolean speaking = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16,16,16,16);
        root.setBackgroundColor(0xFF0A0E1A);

        TextView title = new TextView(this);
        title.setText("JARVIS 3D Avatar");
        title.setTextColor(0xFF00E5FF);
        title.setTextSize(20);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        root.addView(title);

        GLSurfaceView gl = new GLSurfaceView(this);
        renderer = new AvatarRenderer();
        gl.setRenderer(renderer);
        gl.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        root.addView(gl);

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        Button btnIdle = new Button(this); btnIdle.setText("Idle"); btnIdle.setTextColor(0xFF00E5FF);
        Button btnSpeak = new Button(this); btnSpeak.setText("Speaking"); btnSpeak.setTextColor(0xFF00E5FF);
        Button btnListen = new Button(this); btnListen.setText("Listening"); btnListen.setTextColor(0xFF00E5FF);
        btnIdle.setOnClickListener(new View.OnClickListener(){public void onClick(View v){renderer.setSpeaking(false); speaking=false;}});
        btnSpeak.setOnClickListener(new View.OnClickListener(){public void onClick(View v){renderer.setSpeaking(true); speaking=true;}});
        btnListen.setOnClickListener(new View.OnClickListener(){public void onClick(View v){renderer.setSpeaking(false); speaking=false;}});
        controls.addView(btnIdle); controls.addView(btnSpeak); controls.addView(btnListen);
        root.addView(controls);

        setContentView(root);
    }
    @Override
    protected void onPause(){ super.onPause(); }
    @Override
    protected void onResume(){ super.onResume(); }
}
