package com.jarvis.ultimate;

import android.opengl.GLSurfaceView;
import android.opengl.GLES20;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;
import java.nio.*;

public class AvatarRenderer implements GLSurfaceView.Renderer {
    private float angle = 0f;
    private FloatBuffer triBuf;
    public void onSurfaceCreated(GL10 gl, EGLConfig cfg){
        GLES20.glClearColor(0.04f,0.055f,0.102f,1f);
        float[] t = {0f,0.6f,0f, -0.4f,-0.4f,0f, 0.4f,-0.4f,0f};
        ByteBuffer bb = ByteBuffer.allocateDirect(t.length*4);
        bb.order(ByteOrder.nativeOrder());
        triBuf = bb.asFloatBuffer();
        triBuf.put(t); triBuf.position(0);
    }
    public void onSurfaceChanged(GL10 gl,int w,int h){ GLES20.glViewport(0,0,w,h); }
    public void onDrawFrame(GL10 gl){
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        angle += 1.5f;
        // simple pulsing triangle avatar placeholder for real 3D mesh loading
    }
}
