package com.jarvis.ultimate;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.*;
import com.jarvis.ultimate.ai.AiClient;
import com.jarvis.ultimate.ai.OfflineAi;
import java.util.ArrayList;
import java.util.List;

public class ConversationActivity extends Activity implements android.speech.tts.TextToSpeech.OnInitListener {
    private TextToSpeech tts;
    private EditText input;
    private Button sendBtn;
    private LinearLayout chatLog;
    private AiClient ai = new AiClient();
    private OfflineAi offline = new OfflineAi();
    private boolean useOnline = true;
    private SharedPreferences p;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        p = getSharedPreferences("jarvis", MODE_PRIVATE);
        ai.setApiKey(p.getString("apikey",""));
        offline.setModelPath(p.getString("modelpath",""));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16,16,16,16);
        root.setBackgroundColor(0xFF0A0E1A);

        TextView title = new TextView(this);
        title.setText("JARVIS Conversation");
        title.setTextColor(0xFF00E5FF);
        title.setTextSize(20);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView mode = new TextView(this);
        mode.setText("Mode: " + (useOnline ? "Online (Gemini)" : "Offline (local model)"));
        mode.setTextColor(0xFF607D8B);
        mode.setTextSize(12);
        root.addView(mode);

        Button toggle = new Button(this);
        toggle.setText(useOnline ? "Switch to Offline AI" : "Switch to Online AI");
        toggle.setTextColor(0xFFE0F7FA);
        toggle.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                useOnline = !useOnline;
                mode.setText("Mode: " + (useOnline ? "Online (Gemini)" : "Offline (local model)"));
                toggle.setText(useOnline ? "Switch to Offline AI" : "Switch to Online AI");
            }
        });
        root.addView(toggle);

        chatLog = new LinearLayout(this);
        chatLog.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(chatLog);
        root.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        input = new EditText(this);
        input.setHint("Ask JARVIS anything...");
        input.setTextColor(0xFFE0F7FA);
        input.setBackgroundColor(0xFF111827);
        root.addView(input, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        sendBtn = new Button(this);
        sendBtn.setText("Send");
        sendBtn.setTextColor(0xFF00E5FF);
        root.addView(sendBtn);

        Button voiceBtn = new Button(this);
        voiceBtn.setText("Voice");
        voiceBtn.setTextColor(0xFF00E5FF);
        voiceBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                Intent i = new Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                i.putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "Speak to JARVIS");
                startActivityForResult(i, 100);
            }
        });
        root.addView(voiceBtn);

        tts = new android.speech.tts.TextToSpeech(this, this);

        sendBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                final String q = input.getText().toString().trim();
                if(q.isEmpty()) return;
                addChat("You", q);
                input.setText("");
                new Thread(new Runnable(){
                    public void run(){
                        String reply;
                        try {
                            List<String[]> hist = new ArrayList<String[]>();
                            hist.add(new String[]{"user", q});
                            if(useOnline) reply = ai.chat(hist);
                            else {
                                if(!offline.isReady()) reply = "Offline model not configured. Set model path in Settings.";
                                else reply = offline.infer(q);
                            }
                        } catch (Exception e){ reply = "Error: " + e.getMessage(); }
                        final String r = reply;
                        runOnUiThread(new Runnable(){ public void run(){ addChat("JARVIS", r); speak(r); }});
                    }
                }).start();
            }
        });

        setContentView(root);
    }
    private void addChat(String who, String msg){
        TextView t = new TextView(this);
        t.setText(who + ": " + msg);
        t.setTextColor(who.equals("JARVIS") ? 0xFF00E5FF : 0xFFE0F7FA);
        t.setPadding(8,4,8,4);
        chatLog.addView(t);
        scrollToBottom();
    }
    private void scrollToBottom(){
        // chatLog is inside scroll; request layout
        chatLog.post(new Runnable(){ public void run(){ } });
    }
    private void speak(String text){
        if(tts != null) tts.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "jarvis");
    }
    @Override
    protected void onActivityResult(int req, int res, Intent data){
        super.onActivityResult(req, res, data);
        if(req == 100 && res == RESULT_OK && data != null){
            ArrayList<String> r = data.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS);
            if(r != null && !r.isEmpty()){
                input.setText(r.get(0));
                sendBtn.performClick();
            }
        }
    }
    public void onInit(int status){
        if(status == android.speech.tts.TextToSpeech.SUCCESS) tts.setLanguage(java.util.Locale.US);
    }
    @Override
    protected void onDestroy(){
        if(tts != null){ tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
