package com.jarvis.ultimate;

import java.io.*;
import java.net.*;
import java.util.*;

public class RemoteBackend {
    private String serverUrl = "";
    private String deviceId = "";
    public void setServerUrl(String u){ serverUrl = u==null?"":u.trim(); }
    public void setDeviceId(String id){ deviceId = id==null?"":id.trim(); }
    public boolean isConfigured(){ return serverUrl.length()>0 && deviceId.length()>0; }
    public String register() throws Exception {
        if(!isConfigured()) throw new IllegalStateException("Backend not configured");
        String url = serverUrl + "/register";
        return post(url, "deviceId=" + URLEncoder.encode(deviceId,"UTF-8"));
    }
    public String sendCommand(String command) throws Exception {
        if(!isConfigured()) throw new IllegalStateException("Backend not configured");
        String url = serverUrl + "/command";
        return post(url, "deviceId=" + URLEncoder.encode(deviceId,"UTF-8") + "&command=" + URLEncoder.encode(command,"UTF-8"));
    }
    public String getStatus() throws Exception {
        if(!isConfigured()) throw new IllegalStateException("Backend not configured");
        String url = serverUrl + "/status?deviceId=" + URLEncoder.encode(deviceId,"UTF-8");
        return get(url);
    }
    private String post(String urlStr, String body) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type","application/x-www-form-urlencoded");
        conn.setDoOutput(true);
        conn.setConnectTimeout(10000); conn.setReadTimeout(15000);
        OutputStream os = conn.getOutputStream(); os.write(body.getBytes("UTF-8")); os.close();
        int code = conn.getResponseCode();
        InputStream is = code>=200 && code<300 ? conn.getInputStream() : conn.getErrorStream();
        BufferedReader br = new BufferedReader(new InputStreamReader(is,"UTF-8"));
        StringBuilder sb = new StringBuilder(); String line;
        while((line=br.readLine())!=null) sb.append(line);
        br.close();
        if(code!=200) throw new IOException("HTTP "+code+": "+sb);
        return sb.toString();
    }
    private String get(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10000); conn.setReadTimeout(15000);
        int code = conn.getResponseCode();
        InputStream is = code>=200 && code<300 ? conn.getInputStream() : conn.getErrorStream();
        BufferedReader br = new BufferedReader(new InputStreamReader(is,"UTF-8"));
        StringBuilder sb = new StringBuilder(); String line;
        while((line=br.readLine())!=null) sb.append(line);
        br.close();
        if(code!=200) throw new IOException("HTTP "+code+": "+sb);
        return sb.toString();
    }
}
