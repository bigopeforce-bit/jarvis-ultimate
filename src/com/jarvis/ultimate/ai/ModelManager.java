package com.jarvis.ultimate.ai;

import android.content.Context;
import java.io.*;
import java.net.*;
import java.util.*;

public class ModelManager {
    private File dir;
    public ModelManager(Context c){ dir = new File(c.getFilesDir(),"models"); if(!dir.exists()) dir.mkdirs(); }
    public File getDir(){ return dir; }
    public List<File> listModels(){ List<File> out=new ArrayList<File>(); File[] fs=dir.listFiles(); if(fs!=null) for(File f:fs) if(f.getName().endsWith(".gguf")) out.add(f); return out; }
    public void deleteModel(File f){ if(f!=null && f.exists()) f.delete(); }
    public void download(String url, String name, Progress cb) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(15000); conn.setReadTimeout(60000);
        InputStream is = conn.getInputStream();
        File out = new File(dir, name);
        FileOutputStream fos = new FileOutputStream(out);
        byte[] buf = new byte[8192];
        int n; long total=0;
        while((n=is.read(buf))>0){ fos.write(buf,0,n); total+=n; if(cb!=null) cb.onProgress(total); }
        fos.close(); is.close();
    }
    public interface Progress { void onProgress(long bytes); }
}
