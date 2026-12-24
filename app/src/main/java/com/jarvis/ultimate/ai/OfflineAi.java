package com.jarvis.ultimate.ai;

import java.io.*;
import java.util.*;

public class OfflineAi {
    private String modelPath = "";
    private Process currentProcess = null;
    public void setModelPath(String p){ modelPath = p==null?"":p; }
    public String getModelPath(){ return modelPath; }
    public boolean isReady(){ return modelPath.length()>0 && new File(modelPath).exists(); }
    public String infer(String prompt) throws Exception {
        if(!isReady()) throw new IllegalStateException("No GGUF model configured. Download a model in Settings.");
        String[] cmd = {getLlamaBinary(), "-m", modelPath, "-p", prompt, "-n", "128", "--no-display-prompt", "-t", "4"};
        currentProcess = Runtime.getRuntime().exec(cmd);
        BufferedReader br = new BufferedReader(new InputStreamReader(currentProcess.getInputStream()));
        StringBuilder out = new StringBuilder();
        String line;
        while((line=br.readLine())!=null) out.append(line).append("\n");
        br.close();
        try { currentProcess.waitFor(); } catch (InterruptedException e){ Thread.currentThread().interrupt(); }
        currentProcess = null;
        return out.toString().trim();
    }
    public void cancel(){ if(currentProcess!=null){ currentProcess.destroy(); currentProcess=null; } }
    private String getLlamaBinary(){
        String[] paths = {
            "/data/user/0/com.androidharness.app/files/linux/bin/llama-cli",
            "/system/bin/llama-cli",
            "/data/local/tmp/llama-cli",
            getAppFilesDir() + "/llama-cli"
        };
        for(String p : paths){ if(new File(p).exists()) return p; }
        return "/data/user/0/com.androidharness.app/files/linux/bin/llama-cli";
    }
    private String getAppFilesDir(){
        try { return new File(".").getCanonicalPath(); } catch(Exception e){ return ""; }
    }
}
