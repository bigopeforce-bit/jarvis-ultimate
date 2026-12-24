package com.jarvis.ultimate;

import android.opengl.GLSurfaceView;
import android.opengl.GLES20;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;
import java.nio.*;

public class AvatarRenderer implements GLSurfaceView.Renderer {
    private float angle = 0f;
    private float blink = 1f;
    private long lastBlink = 0;
    private boolean speaking = false;
    private FloatBuffer[] parts = new FloatBuffer[6];
    private int prog;
    public void setSpeaking(boolean s){ speaking = s; }
    private FloatBuffer buf(float[] a){ ByteBuffer bb=ByteBuffer.allocateDirect(a.length*4); bb.order(ByteOrder.nativeOrder()); FloatBuffer fb=bb.asFloatBuffer(); fb.put(a); fb.position(0); return fb; }
    public void onSurfaceCreated(GL10 gl, EGLConfig cfg){
        GLES20.glClearColor(0.04f,0.055f,0.102f,1f);
        // head, body, left arm, right arm, left leg, right leg
        parts[0]=buf(new float[]{0f,0.85f,0f, -0.15f,0.6f,0f, 0.15f,0.6f,0f}); // head
        parts[1]=buf(new float[]{0f,0.55f,0f, -0.2f,0.1f,0f, 0.2f,0.1f,0f}); // body
        parts[2]=buf(new float[]{-0.22f,0.5f,0f, -0.3f,0.15f,0f, -0.18f,0.15f,0f}); // L arm
        parts[3]=buf(new float[]{0.22f,0.5f,0f, 0.3f,0.15f,0f, 0.18f,0.15f,0f}); // R arm
        parts[4]=buf(new float[]{-0.1f,0.05f,0f, -0.12f,-0.5f,0f, 0.0f,0.05f,0f}); // L leg
        parts[5]=buf(new float[]{0.1f,0.05f,0f, 0.12f,-0.5f,0f, 0.0f,0.05f,0f}); // R leg
        String vs = "attribute vec4 v; uniform float u; uniform float s; void main(){ gl_Position=v; gl_Position.x += sin(u+s)*0.01; }";
        String fs = "precision mediump float; uniform float blink; void main(){ gl_FragColor=vec4(0.0,0.9,1.0,1.0); }";
        int v = GLES20.glCreateShader(GLES20.GL_VERTEX_SHADER); GLES20.glShaderSource(v,vs); GLES20.glCompileShader(v);
        int f = GLES20.glCreateShader(GLES20.GL_FRAGMENT_SHADER); GLES20.glShaderSource(f,fs); GLES20.glCompileShader(f);
        prog = GLES20.glCreateProgram(); GLES20.glAttachShader(prog,v); GLES20.glAttachShader(prog,f); GLES20.glLinkProgram(prog);
    }
    public void onSurfaceChanged(GL10 gl,int w,int h){ GLES20.glViewport(0,0,w,h); }
    public void onDrawFrame(GL10 gl){
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        angle += 0.03f;
        long now = System.currentTimeMillis();
        if (now - lastBlink > 2500){ blink = 0.15f; lastBlink = now; }
        else if (now - lastBlink > 180){ blink = 1f; }
        GLES20.glUseProgram(prog);
        int uloc = GLES20.glGetUniformLocation(prog,"u");
        int sloc = GLES20.glGetUniformLocation(prog,"s");
        int bpos = 0;
        for(int i=0;i<parts.length;i++){
            GLES20.glUniform1f(uloc, angle);
            GLES20.glUniform1f(sloc, i*0.7f);
            GLES20.glEnableVertexAttribArray(0);
            GLES20.glVertexAttribPointer(0,3,GLES20.GL_FLOAT,false,0,parts[i]);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,3);
        }
    }
}
