package com.jarvis.ultimate.ai;

import android.content.Context;
import java.io.*;
import java.net.*;
import java.util.*;

public class ModelManager {
    private File dir;
    private Context ctx;
    public ModelManager(Context c){ ctx = c; dir = new File(c.getFilesDir(),"models"); if(!dir.exists()) dir.mkdirs(); }
    public File getDir(){ return dir; }
    public List<ModelInfo> listModels(){ List<ModelInfo> out=new ArrayList<ModelInfo>(); File[] fs=dir.listFiles(); if(fs!=null) for(File f:fs) if(f.getName().endsWith(".gguf")) out.add(new ModelInfo(f)); return out; }
    public void deleteModel(File f){ if(f!=null && f.exists()) f.delete(); }
    public void download(String url, String name, Progress cb) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(15000); conn.setReadTimeout(60000);
        long total = conn.getContentLength();
        InputStream is = conn.getInputStream();
        File out = new File(dir, name);
        FileOutputStream fos = new FileOutputStream(out);
        byte[] buf = new byte[8192];
        int n; long done=0;
        while((n=is.read(buf))>0){ fos.write(buf,0,n); done+=n; if(cb!=null) cb.onProgress(done, total); }
        fos.close(); is.close();
    }
    public boolean verifyModel(File f){ return f!=null && f.exists() && f.getName().endsWith(".gguf") && f.length() > 1000000; }
    public interface Progress { void onProgress(long bytes, long total); }
    public static class ModelInfo {
        public File file; public String name; public long sizeBytes;
        public ModelInfo(File f){ file=f; name=f.getName(); sizeBytes=f.length(); }
        public String sizeMB(){ return String.format("%.1f MB", sizeBytes/1024.0/1024.0); }
    }
}
