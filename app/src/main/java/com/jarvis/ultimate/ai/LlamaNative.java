package com.jarvis.ultimate.ai;

import java.io.*;

/**
 * JNI wrapper for llama.cpp native integration.
 *
 * When the Android NDK is available, compile llama.cpp as a shared library
 * (libllama.so) for arm64-v8a and bundle it in app/src/main/jniLibs/arm64-v8a/.
 *
 * Then uncomment the System.loadLibrary call and implement the native methods.
 *
 * Until then, OfflineAi falls back to the system llama-cli subprocess.
 */
public class LlamaNative {
    static {
        try {
            System.loadLibrary("llama");
        } catch (UnsatisfiedLinkError e) {
            // Native library not bundled yet; fallback to subprocess mode
        }
    }

    private long nativeContext = 0;

    public native boolean nativeLoadModel(String modelPath, int ctxSize, int nThreads);
    public native String nativeInfer(String prompt, int nTokens);
    public native void nativeRelease();
    public native boolean nativeIsLoaded();

    public boolean loadModel(String modelPath, int ctxSize, int nThreads){
        if(nativeContext != 0) release();
        boolean ok = nativeLoadModel(modelPath, ctxSize, nThreads);
        if(ok) nativeContext = 1;
        return ok;
    }

    public String infer(String prompt, int nTokens){
        if(nativeContext == 0) throw new IllegalStateException("Model not loaded");
        return nativeInfer(prompt, nTokens);
    }

    public void release(){
        if(nativeContext != 0){
            nativeRelease();
            nativeContext = 0;
        }
    }

    public boolean isLoaded(){
        return nativeContext != 0 && nativeIsLoaded();
    }
}
