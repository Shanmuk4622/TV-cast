package com.directcast.tv;

import android.os.Build;
import android.view.Surface;
import android.net.*;
import com.directcast.common.*;
import com.directcast.platform.*;
import java.io.*;
import java.net.*;
import java.util.*;
import static com.directcast.common.Wire.*;

final class Receiver extends Session {
    private final MainActivity activity;
    private final Surface surface;
    private final String manual;
    private final int port;
    volatile boolean playing,muted;
    Receiver(MainActivity a,Surface s,String ip,int port){activity=a;surface=s;manual=ip;this.port=port;}
    void start(){new Thread(this::run,"wifi-client").start();}
    void quality(int i){
        Wire w=channel;
        if(w!=null&&!commands.isShutdown())commands.execute(()->{
            try{w.send(new Packet(QUALITY,0,new byte[]{(byte)i}));}catch(IOException ignored){}
        });
    }
    private void run(){
        try{
            Pairing pairing=identity("DirectCastTV");
            int failures=0;
            while(!stopped){
                try{
                    Devices.Route selected=null;
                    InetAddress target=null;
                    for(Devices.Route r:Devices.wifi(activity)){
                        String ip=manual.isEmpty()?r.gateway:manual;
                        if(ip.isEmpty())continue;
                        InetAddress candidate=Lan.address(ip);
                        if(r.matches(candidate)){selected=r;target=candidate;break;}
                    }
                    if(selected==null)throw new IOException("Check hotspot Wi-Fi or enter phone IP");
                    peer=target.getHostAddress()+":"+port;
                    state="Connecting to "+peer;
                    try(Socket s=selected.network.getSocketFactory().createSocket()){
                        socket=s;
                        s.setReceiveBufferSize(131072);
                        if(stopped)return;
                        s.connect(new InetSocketAddress(target,port),3500);
                        Wire w=pairing.authorize(s,false,Build.MODEL,this::confirm);
                        if(stopped)return;
                        channel=w;connected=true;state="Waiting for video…";
                        receive(w,s,selected.network);
                        state="Sharing ended";return;
                    }
                }catch(Exception e){
                    if(stopped)return;
                    lastError=issue(e);
                    if(connected)interruptions++;
                    if(playing)failures=0;
                    if(++failures>10||lastError.contains("declined")||lastError.contains("Peer changed"))throw e;
                    state=lastError+" • retry "+failures;
                }finally{playing=false;connected=false;channel=null;socket=null;}
                Thread.sleep(Lan.retryMillis(failures));
            }
        }catch(Exception e){state=issue(e);}
        finally{if(!stopped)finish();}
    }
    private void receive(Wire w,Socket s,Network n)throws Exception {
        Frames q=new Frames();
        Playback play=new Playback(this,surface,activity,q,w,s);
        Thread decoder=new Thread(play,"av-decode");decoder.start();
        long last=0,videoAt=android.os.SystemClock.elapsedRealtime();
        try{
            while(!stopped){
                Packet p=w.read();
                long now=android.os.SystemClock.elapsedRealtime();
                if(p.type==BYE)return;
                if(p.type==ERROR)throw new IOException(p.text());
                if(p.type==PING||now-last>1500){
                    if(activity.getSystemService(ConnectivityManager.class).getLinkProperties(n)==null)
                        throw new IOException("Wi-Fi changed");
                    w.send(new Packet(PONG));last=now;
                }
                if(p.type==KEY||p.type==VIDEO)videoAt=now;
                if(now-videoAt>10000)throw new IOException("Video stalled");
                if(p.type==PING)continue;
                if(p.type!=CONFIG&&p.type!=KEY&&p.type!=VIDEO&&p.type!=AUDIO_CONFIG&&p.type!=AUDIO)
                    throw new IOException("Unexpected media packet");
                if(p.type==CONFIG)Format.parse(p);
                sample(p);
                if(!q.offer(p))w.send(new Packet(SYNC));
            }
        }finally{play.end=true;decoder.interrupt();decoder.join(700);}
    }
}
