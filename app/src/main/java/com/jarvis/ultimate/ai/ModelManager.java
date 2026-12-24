package com.jarvis.ultimate.ai;

import android.content.Context;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.*;

public class ModelManager {
    private File dir;
    private Context ctx;

    public ModelManager(Context c){
        ctx = c;
        dir = new File(c.getFilesDir(), "models");
        if(!dir.exists()) dir.mkdirs();
        // Also create lib dir for future native libs
        File libDir = new File(c.getFilesDir(), "lib");
        File archDir = new File(libDir, "arm64-v8a");
        if(!archDir.exists()) archDir.mkdirs();
    }

    public File getDir(){ return dir; }
    public File getLibDir(){ return new File(dir.getParentFile(), "lib"); }

    public List<ModelInfo> listModels(){
        List<ModelInfo> out = new ArrayList<ModelInfo>();
        File[] fs = dir.listFiles();
        if(fs != null){
            for(File f : fs){
                if(f.getName().toLowerCase().endsWith(".gguf")){
                    out.add(new ModelInfo(f));
                }
            }
        }
        return out;
    }

    public void deleteModel(File f){
        if(f != null && f.exists()) f.delete();
    }

    public boolean verifyModel(File f){
        return f != null && f.exists()
            && f.getName().toLowerCase().endsWith(".gguf")
            && f.length() > 1000000;
    }

    public String computeSHA256(File f) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        FileInputStream fis = new FileInputStream(f);
        byte[] buf = new byte[8192];
        int n;
        while((n = fis.read(buf)) > 0){
            digest.update(buf, 0, n);
        }
        fis.close();
        byte[] hash = digest.digest();
        StringBuilder sb = new StringBuilder();
        for(byte b : hash){
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public void download(String url, String name, Progress cb) throws Exception {
        URL u = new URL(url);
        HttpURLConnection conn = (HttpURLConnection) u.openConnection();
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(60000);
        conn.setRequestProperty("User-Agent", "JARVIS-Ultimate/1.0");

        long contentLength = conn.getContentLength();
        InputStream is = conn.getInputStream();

        File out = new File(dir, name);
        // Support resumption: check if partial file exists
        long alreadyDownloaded = 0;
        if(out.exists()){
            alreadyDownloaded = out.length();
            if(alreadyDownloaded >= contentLength && contentLength > 0){
                is.close();
                conn.disconnect();
                if(cb != null) cb.onProgress(contentLength, contentLength);
                return; // already complete
            }
        }

        FileOutputStream fos;
        if(alreadyDownloaded > 0){
            fos = new FileOutputStream(out, true); // append
            // Request remaining bytes
            conn = (HttpURLConnection) u.openConnection();
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(60000);
            conn.setRequestProperty("Range", "bytes=" + alreadyDownloaded + "-");
            conn.setRequestProperty("User-Agent", "JARVIS-Ultimate/1.0");
            is = conn.getInputStream();
        } else {
            fos = new FileOutputStream(out);
        }

        byte[] buf = new byte[8192];
        int n;
        long done = alreadyDownloaded;
        while((n = is.read(buf)) > 0){
            fos.write(buf, 0, n);
            done += n;
            if(cb != null) cb.onProgress(done, contentLength);
        }
        fos.close();
        is.close();
        conn.disconnect();
    }

    public interface Progress {
        void onProgress(long bytes, long total);
    }

    public static class ModelInfo {
        public File file;
        public String name;
        public long sizeBytes;
        public boolean verified;

        public ModelInfo(File f){
            file = f;
            name = f.getName();
            sizeBytes = f.length();
            verified = f.length() > 1000000;
        }

        public String sizeMB(){
            return String.format("%.1f MB", sizeBytes/1024.0/1024.0);
        }

        public String status(){
            return verified ? "Ready" : "Invalid";
        }
    }
}
