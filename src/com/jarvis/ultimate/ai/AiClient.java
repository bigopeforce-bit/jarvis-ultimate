package com.jarvis.ultimate.ai;

import org.json.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class AiClient {
    // OpenAI-compatible endpoint (user supplies key in settings)
    private String baseUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent";
    private String apiKey = "";

    public void setApiKey(String k){ apiKey = k==null?"":k.trim(); }
    public void setBaseUrl(String u){ if(u!=null && !u.isEmpty()) baseUrl=u.trim(); }

    public String chat(List<String[]> history) throws Exception {
        // Build Gemini request
        StringBuilder sb = new StringBuilder();
        sb.append("{\"contents\":[");
        for (int i=0;i<history.size();i++){
            String[] m = history.get(i);
            if(i>0) sb.append(",");
            sb.append("{\"role\":\"").append(m[0].equals("user")?"user":"model").append("\",\"parts\":[{\"text\":\"")
              .append(escape(m[1])).append("\"}]}");
        }
        sb.append("]}");
        String url = baseUrl + (baseUrl.contains("?")?"&":"?") + "key=" + URLEncoder.encode(apiKey,"UTF-8");
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type","application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(30000);
        OutputStream os = conn.getOutputStream();
        os.write(sb.toString().getBytes("UTF-8"));
        os.close();
        int code = conn.getResponseCode();
        InputStream is = code>=200 && code<300 ? conn.getInputStream() : conn.getErrorStream();
        BufferedReader br = new BufferedReader(new InputStreamReader(is,"UTF-8"));
        StringBuilder resp = new StringBuilder();
        String line;
        while((line=br.readLine())!=null) resp.append(line);
        br.close();
        if(code!=200) throw new IOException("HTTP "+code+": "+resp);
        JSONObject j = new JSONObject(resp.toString());
        JSONArray cands = j.getJSONArray("candidates");
        JSONObject content = cands.getJSONObject(0).getJSONObject("content");
        JSONArray parts = content.getJSONArray("parts");
        return parts.getJSONObject(0).getString("text");
    }

    private String escape(String s){
        return s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r");
    }
}
