package com.jarvis.ultimate;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    private TextToSpeech tts;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tts = new TextToSpeech(this, this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16,16,16,16);
        root.setBackgroundColor(0xFF0A0E1A);

        TextView title = new TextView(this);
        title.setText("JARVIS ULTIMATE");
        title.setTextColor(0xFF00E5FF);
        title.setTextSize(28);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setGravity(android.view.Gravity.CENTER);
        root.addView(title);

        statusText = new TextView(this);
        statusText.setText("JARVIS online. How may I assist you, Sir?");
        statusText.setTextColor(0xFF00E5FF);
        statusText.setTextSize(16);
        statusText.setGravity(android.view.Gravity.CENTER);
        statusText.setPadding(0,8,0,16);
        root.addView(statusText);

        // Dashboard buttons
        addButton(root, "AI Conversation", new View.OnClickListener(){
            public void onClick(View v){ startActivity(new Intent(MainActivity.this, ConversationActivity.class)); }
        });
        addButton(root, "3D Avatar", new View.OnClickListener(){
            public void onClick(View v){ startActivity(new Intent(MainActivity.this, AvatarActivity.class)); }
        });
        addButton(root, "Voice Assistant", new View.OnClickListener(){
            public void onClick(View v){ startActivity(new Intent(MainActivity.this, VoiceActivity.class)); }
        });
        addButton(root, "Device Control", new View.OnClickListener(){
            public void onClick(View v){ startActivity(new Intent(MainActivity.this, DeviceActivity.class)); }
        });
        addButton(root, "Task Manager", new View.OnClickListener(){
            public void onClick(View v){ startActivity(new Intent(MainActivity.this, TaskActivity.class)); }
        });
        addButton(root, "Memory Centre", new View.OnClickListener(){
            public void onClick(View v){ startActivity(new Intent(MainActivity.this, MemoryActivity.class)); }
        });
        addButton(root, "Model Manager", new View.OnClickListener(){
            public void onClick(View v){ startActivity(new Intent(MainActivity.this, ModelManagerActivity.class)); }
        });
        addButton(root, "Security Centre", new View.OnClickListener(){
            public void onClick(View v){ startActivity(new Intent(MainActivity.this, SecurityActivity.class)); }
        });
        addButton(root, "Remote Connection", new View.OnClickListener(){
            public void onClick(View v){ startActivity(new Intent(MainActivity.this, RemoteActivity.class)); }
        });
        addButton(root, "Settings", new View.OnClickListener(){
            public void onClick(View v){ startActivity(new Intent(MainActivity.this, SettingsActivity.class)); }
        });

        Button voiceBtn = new Button(this);
        voiceBtn.setText("Tap to Talk");
        voiceBtn.setTextColor(0xFF00E5FF);
        voiceBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to JARVIS");
                startActivityForResult(i, 100);
            }
        });
        root.addView(voiceBtn);

        setContentView(root);
    }

    private void addButton(LinearLayout parent, String label, View.OnClickListener listener){
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(0xFFE0F7FA);
        b.setBackgroundColor(0xFF111827);
        b.setOnClickListener(listener);
        parent.addView(b);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 100 && res == RESULT_OK && data != null) {
            ArrayList<String> r = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (r != null && !r.isEmpty()) {
                statusText.setText("Heard: " + r.get(0));
                if (tts != null) tts.speak("I heard: " + r.get(0), TextToSpeech.QUEUE_FLUSH, null, "jarvis");
            }
        }
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(java.util.Locale.US);
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
