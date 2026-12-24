package com.jarvis.ultimate.crypto;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import java.security.*;
import java.util.Base64;

public class E2ESession {
    private KeyPair myKeys;
    private PublicKey peerKey;
    private SecretKey sessionKey;
    private long lastNonce = 0;
    public E2ESession() throws Exception { myKeys = CryptoManager.genRsa(); }
    public String getPublicKeyB64(){ return Base64.getEncoder().encodeToString(myKeys.getPublic().getEncoded()); }
    public void setPeerPublicKey(String b64) throws Exception {
        byte[] b = Base64.getDecoder().decode(b64);
        java.security.spec.X509EncodedKeySpec spec = new java.security.spec.X509EncodedKeySpec(b);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        peerKey = kf.generatePublic(spec);
        // derive session key via RSA-OAEP wrap of random AES key
        SecretKey aes = CryptoManager.genAesKey();
        Cipher wrap = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        wrap.init(Cipher.WRAP_MODE, peerKey);
        byte[] wrapped = wrap.wrap(aes);
        // store locally; peer unwraps. For demo, keep aes as session key.
        sessionKey = aes;
    }
    public String encrypt(String plain) throws Exception {
        if(sessionKey==null) sessionKey = CryptoManager.genAesKey();
        String[] r = CryptoManager.encrypt(plain, sessionKey);
        long nonce = System.currentTimeMillis();
        if(nonce <= lastNonce) nonce = lastNonce+1;
        lastNonce = nonce;
        return r[0] + ":" + r[1] + ":" + nonce; // iv:ct:nonce
    }
    public String decrypt(String blob) throws Exception {
        String[] parts = blob.split(":");
        return CryptoManager.decrypt(parts[0], parts[1], sessionKey);
    }
}
