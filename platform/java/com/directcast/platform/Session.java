package com.directcast.platform;

import android.os.Build;
import android.security.keystore.*;
import com.directcast.common.*;
import java.security.*;
import java.security.cert.X509Certificate;
import java.security.spec.ECGenParameterSpec;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import static com.directcast.common.Wire.*;

public class Session {
    public volatile String state="Starting…", stream="", audio="Muted", peer="", lastError="";
    public volatile int interruptions, measuredFps, kbps;
    public volatile boolean stopped, connected;
    public volatile Socket socket;
    public volatile Request request;
    public volatile Wire channel;
    public final ExecutorService commands=new ThreadPoolExecutor(1,1,0L,TimeUnit.MILLISECONDS,
            new ArrayBlockingQueue<>(4),new ThreadPoolExecutor.DiscardPolicy());
    public static final class Request {
        public final String code, model;
        final CountDownLatch done=new CountDownLatch(1);
        volatile boolean ok;
        Request(String code,String model){this.code=code;this.model=model;}
        public void answer(boolean yes){ok=yes;done.countDown();}
    }
    public boolean confirm(String code,String model)throws InterruptedException {
        Request r=new Request(code,model);
        state="Check both screens";
        request=r;
        try { return !stopped && r.done.await(60,TimeUnit.SECONDS) && r.ok && !stopped; }
        finally { request=null; }
    }
    public void closeLink() {
        Socket s=socket;
        if(s!=null) try {s.close();} catch(IOException ignored){}
    }
    public synchronized void finish() {
        if(stopped)return;
        stopped=true;
        Request r=request;
        if(r!=null)r.answer(false);
        Wire w=channel;
        if(w!=null && !commands.isShutdown()) commands.execute(()->{
            try {w.send(new Packet(BYE));} catch(IOException ignored){}
        });
        commands.shutdown();
        new Thread(()->{
            try{commands.awaitTermination(120,TimeUnit.MILLISECONDS);}catch(InterruptedException ignored){}
            closeLink();
        },"close").start();
    }
    public String summary(){
        return state+"\n"+peer+"\n"+stream+"\n"+measuredFps+" fps received/sent • "+kbps+" kbps • Audio "+audio
            +"\nInterruptions "+interruptions+"\nLast issue "+lastError;
    }
    private long start,bytes;
    private int frames;
    public void sample(Packet p){
        long now=android.os.SystemClock.elapsedRealtime();
        bytes+=p.data.length;
        if(p.type==KEY || p.type==VIDEO) frames++;
        if(now-start>=1000){
            measuredFps=(int)(frames*1000L/(now-start)); kbps=(int)(bytes*8/(now-start));
            frames=0; bytes=0; start=now;
        }
    }
    public static Pairing identity(String alias)throws Exception {
        // Replace the previous session key, even after an unexpected process death.
        synchronized(Session.class) {
            KeyStore store=KeyStore.getInstance("AndroidKeyStore");
            store.load(null);
            if(store.containsAlias(alias)) store.deleteEntry(alias);
            KeyPairGenerator g=KeyPairGenerator.getInstance("EC","AndroidKeyStore");
            g.initialize(new KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_SIGN|KeyProperties.PURPOSE_VERIFY)
                    .setAlgorithmParameterSpec(new ECGenParameterSpec("secp256r1"))
                    .setDigests(KeyProperties.DIGEST_SHA256,KeyProperties.DIGEST_SHA384,KeyProperties.DIGEST_SHA512,KeyProperties.DIGEST_NONE)
                    .setCertificateSubject(new javax.security.auth.x500.X500Principal("CN=DirectCast"))
                    .build());
            KeyPair pair=g.generateKeyPair();
            return new Pairing(pair.getPrivate(),(X509Certificate)store.getCertificate(alias));
        }
    }
    public static String issue(Throwable e){
        if(e instanceof EOFException)return "Other device closed the link";
        if(e instanceof SocketTimeoutException)return "Timed out. Check hotspot and port.";
        return e.getClass().getSimpleName()+" • "+String.valueOf(e.getMessage());
    }
}
