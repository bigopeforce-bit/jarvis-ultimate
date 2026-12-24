package com.jarvis.ultimate;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;

public class VoiceActivity extends Activity {
    private android.speech.tts.TextToSpeech tts;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16,16,16,16);
        root.setBackgroundColor(0xFF0A0E1A);

        TextView title = new TextView(this);
        title.setText("Voice Assistant");
        title.setTextColor(0xFF00E5FF);
        title.setTextSize(20);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        root.addView(title);

        Button btnTalk = new Button(this);
        btnTalk.setText("Tap to Talk");
        btnTalk.setTextColor(0xFF00E5FF);
        btnTalk.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                Intent i = new Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                i.putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "Speak to JARVIS");
                startActivityForResult(i, 100);
            }
        });
        root.addView(btnTalk);

        Button btnSpeak = new Button(this);
        btnSpeak.setText("Speak Test");
        btnSpeak.setTextColor(0xFF00E5FF);
        btnSpeak.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                if(tts != null) tts.speak("JARVIS voice system online. How may I assist you, Sir?", android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "jarvis");
            }
        });
        root.addView(btnSpeak);

        tts = new android.speech.tts.TextToSpeech(this, new android.speech.tts.TextToSpeech.OnInitListener(){
            public void onInit(int status){
                if(status == android.speech.tts.TextToSpeech.SUCCESS){
                        Toast.makeText(VoiceActivity.this, "TTS initialized successfully", Toast.LENGTH_SHORT).show();
                }
            }
        });

        setContentView(root);
    }
    @Override
    protected void onActivityResult(int req, int res, Intent data){
        super.onActivityResult(req, res, data);
        if(req == 100 && res == RESULT_OK && data != null){
            ArrayList<String> r = data.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS);
            if(r != null && !r.isEmpty()){
                String text = r.get(0);
                Toast.makeText(this, "Heard: " + text, Toast.LENGTH_LONG).show();
                if(tts != null) tts.speak("I heard: " + text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "jarvis");
            }
        }
    }
    @Override
    protected void onDestroy(){
        if(tts != null){ tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
