package com.jarvis.ultimate;

import android.opengl.GLSurfaceView;
import android.opengl.GLES20;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;
import java.nio.*;

public class AvatarRenderer implements GLSurfaceView.Renderer {
    private float angle = 0f;
    private float blink = 1f;
    private boolean speaking = false;
    private long lastBlink = 0;
    private FloatBuffer bodyBuf;
    private FloatBuffer headBuf;
    private int prog;
    public void setSpeaking(boolean s){ speaking = s; }
    public void onSurfaceCreated(GL10 gl, EGLConfig cfg){
        GLES20.glClearColor(0.04f,0.055f,0.102f,1f);
        float[] body = {0f,0.2f,0f, -0.25f,-0.5f,0f, 0.25f,-0.5f,0f};
        float[] head = {0f,0.8f,0f, -0.2f,0.5f,0f, 0.2f,0.5f,0f};
        bodyBuf = buf(body); headBuf = buf(head);
        String vs = "attribute vec4 v; uniform float u; void main(){ gl_Position=v; gl_Position.y += sin(u)*0.02; }";
        String fs = "precision mediump float; void main(){ gl_FragColor=vec4(0.0,0.9,1.0,1.0); }";
        int v = GLES20.glCreateShader(GLES20.GL_VERTEX_SHADER); GLES20.glShaderSource(v,vs); GLES20.glCompileShader(v);
        int f = GLES20.glCreateShader(GLES20.GL_FRAGMENT_SHADER); GLES20.glShaderSource(f,fs); GLES20.glCompileShader(f);
        prog = GLES20.glCreateProgram(); GLES20.glAttachShader(prog,v); GLES20.glAttachShader(prog,f); GLES20.glLinkProgram(prog);
    }
    private FloatBuffer buf(float[] a){ ByteBuffer bb=ByteBuffer.allocateDirect(a.length*4); bb.order(ByteOrder.nativeOrder()); FloatBuffer fb=bb.asFloatBuffer(); fb.put(a); fb.position(0); return fb; }
    public void onSurfaceChanged(GL10 gl,int w,int h){ GLES20.glViewport(0,0,w,h); }
    public void onDrawFrame(GL10 gl){
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        angle += 0.02f;
        long now = System.currentTimeMillis();
        if (now - lastBlink > 3000){ blink = 0.1f; lastBlink = now; }
        else if (now - lastBlink > 200){ blink = 1f; }
        GLES20.glUseProgram(prog);
        int loc = GLES20.glGetUniformLocation(prog,"u");
        GLES20.glUniform1f(loc, angle);
        GLES20.glEnableVertexAttribArray(0);
        GLES20.glVertexAttribPointer(0,3,GLES20.GL_FLOAT,false,0,bodyBuf);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,3);
        GLES20.glVertexAttribPointer(0,3,GLES20.GL_FLOAT,false,0,headBuf);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,3);
    }
}
