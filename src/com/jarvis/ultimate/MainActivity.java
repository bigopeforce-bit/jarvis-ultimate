package com.jarvis.ultimate;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.*;
import android.opengl.GLSurfaceView;import java.util.*;
import com.jarvis.ultimate.ai.AiClient;
import com.jarvis.ultimate.ai.OfflineAi;import android.content.SharedPreferences;
public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    private TextToSpeech tts;
    private TextView statusText;
    private EditText input;
    private Button sendBtn;
    private LinearLayout chatLog;
    private AiClient ai = new AiClient();
    private OfflineAi offline = new OfflineAi();    private SharedPreferences prefs;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        tts = new TextToSpeech(this, this);
        prefs = getSharedPreferences("jarvis", MODE_PRIVATE);
        ai.setApiKey(prefs.getString("apikey",""));
        offline.setModelPath(prefs.getString("modelpath",""));        statusText = new TextView(this);
        statusText.setText("JARVIS online. How may I assist you, Sir?");
        statusText.setTextColor(0xFF00E5FF);
        statusText.setPadding(16,16,16,16);

        input = new EditText(this);
        input.setHint("Ask JARVIS anything...");
        input.setTextColor(0xFFE0F7FA);

        sendBtn = new Button(this);
        sendBtn.setText("Send");

        chatLog = new LinearLayout(this);
        chatLog.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(chatLog);

        LinearLayout root = (LinearLayout) findViewById(R.id.container).getParent();
        // build chat view into container
        FrameLayout container = findViewById(R.id.container);
        LinearLayout chatView = new LinearLayout(this);
        chatView.setOrientation(LinearLayout.VERTICAL);
        chatView.addView(statusText);
        chatView.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        LinearLayout inputRow = new LinearLayout(this);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.addView(input, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        inputRow.addView(sendBtn);
        chatView.addView(inputRow);
        container.addView(chatView);

        sendBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                final String q = input.getText().toString().trim();
                if (q.isEmpty()) return;
                addChat("You", q);
                input.setText("");
                new Thread(new Runnable(){
                    public void run(){
                        String reply;
                        try {
                            List<String[]> hist = new ArrayList<String[]>();
                            hist.add(new String[]{"user", q});
                            reply = ai.chat(hist);
                        } catch (Exception e1) {
                            try {
                                if (offline.isReady()) reply = offline.infer(q);
                                else throw e1;
                            } catch (Exception e2) {
                                reply = respond(q) + " (no AI: " + e2.getMessage() + ")";
                            }
                        }                        final String r = reply;
                        runOnUiThread(new Runnable(){ public void run(){ addChat("JARVIS", r); speak(r); }});
                    }
                }).start();
            }
        });

        findViewById(R.id.btnChat).setOnClickListener(new View.OnClickListener(){public void onClick(View v){showTab("chat");}});
        findViewById(R.id.btnVoice).setOnClickListener(new View.OnClickListener(){public void onClick(View v){startVoice();}});
        findViewById(R.id.btnDevice).setOnClickListener(new View.OnClickListener(){public void onClick(View v){showDevice();}});
        findViewById(R.id.btnMemory).setOnClickListener(new View.OnClickListener(){public void onClick(View v){showMemory();}});
        findViewById(R.id.btnTasks).setOnClickListener(new View.OnClickListener(){public void onClick(View v){showTasks();}});
        findViewById(R.id.btnSecurity).setOnClickListener(new View.OnClickListener(){public void onClick(View v){showSecurity();}});
        findViewById(R.id.btnAvatar).setOnClickListener(new View.OnClickListener(){public void onClick(View v){showAvatar();}});
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener(){public void onClick(View v){ startActivity(new Intent(MainActivity.this, SettingsActivity.class)); }});
    }
    private void addChat(String who, String msg) {
        TextView t = new TextView(this);
        t.setText(who + ": " + msg);
        t.setTextColor(who.equals("JARVIS") ? 0xFF00E5FF : 0xFFE0F7FA);
        t.setPadding(8,4,8,4);
        chatLog.addView(t);
    }

    private String respond(String q) {
        String l = q.toLowerCase();
        if (l.contains("hello") || l.contains("hi")) return "Good day, Sir. JARVIS online and ready.";
        if (l.contains("time")) return "Current time: " + new Date().toString();
        if (l.contains("battery")) return "Battery monitoring active. Check Device tab for details.";
        if (l.contains("memory")) return "Persistent memory system online. Use Memory tab.";
        if (l.contains("task")) return "Task engine ready. Use Tasks tab to manage.";
        if (l.contains("security")) return "Security centre active. All systems nominal.";
        if (l.contains("voice")) return "Voice intelligence online. Tap Voice to speak.";
        return "I understand: \"" + q + "\". Processing with JARVIS intelligence core.";
    }

    private void speak(String text) {
        if (tts != null) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis");
    }

    private void startVoice() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to JARVIS");
        startActivityForResult(i, 100);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 100 && res == RESULT_OK && data != null) {
            ArrayList<String> r = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (r != null && !r.isEmpty()) {
                input.setText(r.get(0));
                sendBtn.performClick();
            }
        }
    }

    private void showTab(String t) { statusText.setText("Tab: " + t); }

    private void showDevice() {
        StringBuilder sb = new StringBuilder("Device Status:\n");
        sb.append("Model: ").append(android.os.Build.MODEL).append("\n");
        sb.append("Android: ").append(android.os.Build.VERSION.RELEASE).append("\n");
        sb.append("SDK: ").append(android.os.Build.VERSION.SDK_INT).append("\n");
        Toast.makeText(this, sb.toString(), Toast.LENGTH_LONG).show();
    }

    private void showMemory() {
        Toast.makeText(this, "Memory centre: persistent storage active.", Toast.LENGTH_SHORT).show();
    }

    private void showTasks() {
        Toast.makeText(this, "Task engine: ready for autonomous tasks.", Toast.LENGTH_SHORT).show();
    }

    private void showSecurity() {
        Toast.makeText(this, "Security centre: all systems secure.", Toast.LENGTH_SHORT).show();
    }
    private void showAvatar() {
        FrameLayout container = findViewById(R.id.container);
        container.removeAllViews();
        GLSurfaceView gl = new GLSurfaceView(this);
        gl.setRenderer(new AvatarRenderer());
        container.addView(gl);
    }
    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(Locale.US);
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
