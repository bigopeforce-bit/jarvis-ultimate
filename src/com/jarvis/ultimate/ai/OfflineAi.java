package com.jarvis.ultimate.ai;

import java.io.*;
import java.util.*;

public class OfflineAi {
    private String modelPath = "";
    public void setModelPath(String p){ modelPath = p==null?"":p; }
    public String getModelPath(){ return modelPath; }
    public boolean isReady(){ return modelPath.length()>0 && new File(modelPath).exists(); }
    public String infer(String prompt) throws Exception {
        if(!isReady()) throw new IllegalStateException("No GGUF model configured");
        String[] cmd = {"/data/user/0/com.androidharness.app/files/linux/bin/llama-cli",
            "-m", modelPath, "-p", prompt, "-n", "128", "--no-display-prompt", "-t", "4"};
        Process p = Runtime.getRuntime().exec(cmd);
        BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()));
        StringBuilder out = new StringBuilder();
        String line;
        while((line=br.readLine())!=null) out.append(line).append("\n");
        p.waitFor();
        return out.toString().trim();
    }
}
