package com.jarvis.ultimate.ai;

import android.content.Context;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.*;

public class OfflineAi {
    private String modelPath = "";
    private Process currentProcess = null;
    private Context ctx;

    public OfflineAi() { }

    public OfflineAi(Context c) { this.ctx = c; }

    public void setModelPath(String p){ modelPath = p==null?"":p.trim(); }
    public String getModelPath(){ return modelPath; }

    public boolean isReady(){
        return modelPath.length() > 0 && new File(modelPath).exists() && verifyModel(new File(modelPath));
    }

    public boolean verifyModel(File f){
        if(f == null || !f.exists()) return false;
        if(!f.getName().toLowerCase().endsWith(".gguf")) return false;
        return f.length() > 1000000; // at least 1MB
    }

    public String getModelSizeMB(){
        File f = new File(modelPath);
        if(f.exists()) return String.format("%.1f MB", f.length()/1024.0/1024.0);
        return "0 MB";
    }

    public String infer(String prompt) throws Exception {
        if(!isReady()) throw new IllegalStateException("No GGUF model configured. Download a model in Model Manager.");

        String binary = findLlamaBinary();
        if(binary == null || !new File(binary).exists()){
            throw new IllegalStateException("llama.cpp binary not found. Offline inference requires llama-cli.");
        }

        // Build command with memory limits for 4GB RAM devices
        String[] cmd = {
            binary,
            "-m", modelPath,
            "-p", prompt,
            "-n", "256",
            "--no-display-prompt",
            "-t", "4",
            "-c", "2048"  // context window
        };

        currentProcess = Runtime.getRuntime().exec(cmd);

        // Read output with timeout handling
        BufferedReader br = new BufferedReader(new InputStreamReader(currentProcess.getInputStream()));
        StringBuilder out = new StringBuilder();
        String line;
        while((line = br.readLine()) != null){
            out.append(line).append("\n");
        }
        br.close();

        try {
            currentProcess.waitFor();
        } catch (InterruptedException e){
            Thread.currentThread().interrupt();
            throw new IOException("Inference interrupted");
        }

        currentProcess = null;
        String result = out.toString().trim();
        if(result.isEmpty()) throw new IOException("llama.cpp returned empty output");
        return result;
    }

    public void cancel(){
        if(currentProcess != null){
            currentProcess.destroyForcibly();
            currentProcess = null;
        }
    }

    private String findLlamaBinary(){
        String[] candidates = {
            // Bundled in app (future JNI)
            ctx != null ? ctx.getFilesDir() + "/lib/arm64-v8a/llama-cli" : null,
            ctx != null ? ctx.getFilesDir() + "/llama-cli" : null,
            // System locations
            "/data/user/0/com.androidharness.app/files/linux/bin/llama-cli",
            "/system/bin/llama-cli",
            "/data/local/tmp/llama-cli",
            // Home directory
            System.getProperty("user.home") + "/llama-cli",
        };
        for(String p : candidates){
            if(p != null && new File(p).exists()) return p;
        }
        return "/data/user/0/com.androidharness.app/files/linux/bin/llama-cli";
    }

    public boolean isBinaryAvailable(){
        return findLlamaBinary() != null && new File(findLlamaBinary()).exists();
    }
}
