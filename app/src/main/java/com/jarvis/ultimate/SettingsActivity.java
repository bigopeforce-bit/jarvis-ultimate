package com.jarvis.ultimate;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import android.view.View;import com.jarvis.ultimate.ai.ModelManager;
import java.io.File;

public class SettingsActivity extends Activity {
    public void onCreate(Bundle b){
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16,16,16,16);
        SharedPreferences p = getSharedPreferences("jarvis", MODE_PRIVATE);

        EditText api = new EditText(this); api.setHint("Gemini API key"); api.setText(p.getString("apikey",""));
        EditText model = new EditText(this); model.setHint("GGUF model path"); model.setText(p.getString("modelpath",""));
        Button save = new Button(this); save.setText("Save");
        save.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                p.edit().putString("apikey", api.getText().toString()).putString("modelpath", model.getText().toString()).apply();
                Toast.makeText(SettingsActivity.this,"Saved",Toast.LENGTH_SHORT).show();
            }
        });
        // model list
        ModelManager mm = new ModelManager(this);
        LinearLayout models = new LinearLayout(this); models.setOrientation(LinearLayout.VERTICAL);
        for(ModelManager.ModelInfo info : mm.listModels()){
            TextView t = new TextView(this); t.setText(info.name + " (" + info.sizeMB() + ")");
            models.addView(t);
        }

        root.addView(new TextView(this){{setText("JARVIS Settings");setTextSize(20);}});
        root.addView(api); root.addView(model); root.addView(save);
        root.addView(new TextView(this){{setText("Installed models:");}});
        root.addView(models);
        setContentView(root);
    }
}
