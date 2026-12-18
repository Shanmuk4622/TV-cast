package com.directcast.tv;

import android.media.*;
import android.os.Build;
import android.view.Surface;
import com.directcast.common.*;
import com.directcast.platform.*;
import static com.directcast.common.Wire.*;
import java.nio.*;
import java.net.Socket;
import java.io.IOException;

final class Playback implements Runnable {
    private final Receiver session;
    private final Surface surface;
    private final MainActivity activity;
    private final Frames queue;
    private final Wire wire;
    private final Socket socket;
    private MediaCodec video,aac;
    private AudioTrack track;
    private final MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
    private long anchor,first,lastRender;
    private boolean rendered;
    private int recoveries;
    volatile boolean end;
    Playback(Receiver s,Surface v,MainActivity a,Frames q,Wire w,Socket sock){
        session=s;surface=v;activity=a;queue=q;wire=w;socket=sock;
    }
    public void run(){
        try{
            while(!end&&!session.stopped&&surface.isValid()){
                Packet p=queue.take(6);
                try{
                    if(p!=null)switch(p.type){
                        case CONFIG -> init(Format.parse(p));
                        case VIDEO, KEY -> {
                            if(video!=null&&!feed(video,p,14000))throw new IOException("Decoder busy");
                        }
                        case AUDIO_CONFIG,AUDIO -> sound(p);
                    }
                    if(video!=null){
                        display();
                        if(System.nanoTime()-lastRender>5000000000L)throw new IOException("No decoded frames");
                    }
                }catch(Exception e){
                    session.lastError=Session.issue(e);
                    releaseVideo();queue.reset();session.playing=false;
                    if(++recoveries>3)throw e;
                    session.state="Decoder retry • "+session.lastError;
                    if(recoveries==2)wire.send(new Packet(QUALITY,0,new byte[]{0}));
                    wire.send(new Packet(SYNC));
                }
            }
        }catch(Exception e){
            if(!end&&!session.stopped){
                session.lastError=Session.issue(e);
                try{wire.send(new Packet(ERROR,"AVC decoder unavailable. Select Low."));}catch(IOException ignored){}
                try{socket.close();}catch(IOException ignored){}
            }
        }finally{releaseVideo();releaseSound();}
    }
    private void init(Format f)throws Exception {
        releaseVideo();rendered=false;first=-1;
        for(MediaCodecInfo c:Devices.codecs(false)){
            try{
                var caps=c.getCapabilitiesForType("video/avc");
                if(!caps.getVideoCapabilities().isSizeSupported(f.width,f.height))continue;
                MediaFormat format=MediaFormat.createVideoFormat("video/avc",f.width,f.height);
                format.setByteBuffer("csd-0",ByteBuffer.wrap(f.sps));
                if(f.pps.length>0)format.setByteBuffer("csd-1",ByteBuffer.wrap(f.pps));
                if(Build.VERSION.SDK_INT>=30 && caps.isFeatureSupported(MediaCodecInfo.CodecCapabilities.FEATURE_LowLatency))
                    format.setInteger(MediaFormat.KEY_LOW_LATENCY,1);
                video=MediaCodec.createByCodecName(c.getName());video.configure(format,surface,null,0);video.start();
                activity.fit(session,f.width,f.height);
                session.stream=f+" • "+c.getName();lastRender=System.nanoTime();return;
            }catch(Exception e){releaseVideo();}
        }
        throw new IOException("TV cannot decode "+f.width+" × "+f.height);
    }
    private boolean feed(MediaCodec c,Packet p,long wait)throws IOException{
        int i=c.dequeueInputBuffer(wait);
        if(i<0)return false;
        ByteBuffer b=c.getInputBuffer(i);b.clear();
        if(p.data.length>b.remaining())throw new IOException("Frame exceeds codec capacity");
        b.put(p.data);c.queueInputBuffer(i,0,p.data.length,p.pts,0);return true;
    }
    private void display(){
        for(int j=0;j<8;j++){
            int i=video.dequeueOutputBuffer(info,0);
            if(i<0)return;
            long now=System.nanoTime();
            if(first<0 || Math.abs((info.presentationTimeUs-first)-(now-anchor)/1000)>180000){
                first=info.presentationTimeUs;anchor=now;
            }
            long due=anchor+(info.presentationTimeUs-first)*1000+30000000;
            if(rendered && due<now-90000000)video.releaseOutputBuffer(i,false);
            else{
                video.releaseOutputBuffer(i,Math.max(now,Math.min(due,now+60000000)));
                lastRender=now;session.playing=true;rendered=true;recoveries=0;
            }
        }
    }
    private void sound(Packet p){
        try{
            if(p.type==AUDIO_CONFIG){
                releaseSound();
                MediaFormat f=MediaFormat.createAudioFormat("audio/mp4a-latm",48000,1);
                f.setByteBuffer("csd-0",ByteBuffer.wrap(p.data));
                aac=MediaCodec.createDecoderByType("audio/mp4a-latm");aac.configure(f,null,null,0);aac.start();
                track=new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA).build())
                    .setAudioFormat(new AudioFormat.Builder().setSampleRate(48000).setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT).build())
                    .setBufferSizeInBytes(Math.max(6144,AudioTrack.getMinBufferSize(48000,AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT))).build();
                track.play();session.audio="AAC";return;
            }
            if(aac==null||!rendered)return;
            track.setVolume(session.muted?0:1);
            session.audio=session.muted?"Muted":"AAC";
            if(!feed(aac,p,0))return;
            for(int j=0;j<4;j++){
                int i=aac.dequeueOutputBuffer(info,0);
                if(i<0)break;
                long delta=info.presentationTimeUs-first-(System.nanoTime()-anchor)/1000;
                if(delta>-120000&&delta<120000)
                    track.write(aac.getOutputBuffer(i),info.size,AudioTrack.WRITE_NON_BLOCKING);
                aac.releaseOutputBuffer(i,false);
            }
        }catch(Exception e){releaseSound();session.audio="Off • AAC error";}
    }
    private void releaseSound(){
        if(track!=null)try{track.release();}catch(Exception ignored){}
        if(aac!=null)try{aac.release();}catch(Exception ignored){}
        track=null;aac=null;
    }
    private void releaseVideo(){
        if(video!=null)try{video.release();}catch(Exception ignored){}
        video=null;
    }
}
