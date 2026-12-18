package com.directcast.mobile;

import android.hardware.display.*;
import android.media.*;
import android.media.projection.MediaProjection;
import android.os.*;
import android.view.Surface;
import com.directcast.common.*;
import com.directcast.platform.*;
import java.nio.*;
import java.io.*;
import static com.directcast.common.Wire.*;

final class Video {
    private final MediaProjection projection;
    private VirtualDisplay display;
    private MediaCodec codec;
    private Surface surface;
    private final MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
    private int w,h,fps,rate,degrees;
    private long started;
    private boolean configured;
    Video(MediaProjection p){projection=p;}
    int start(int width,int height,int rotation,int dpi,int preset)throws Exception{
        detach();
        degrees=rotation;
        Exception failure=new IOException("No compatible hardware AVC encoder");
        for(int i=preset;i>=0;i=Profiles.lower(i)){
            for(MediaCodecInfo c:Devices.codecs(true)){
                if(!Devices.hardware(c))continue;
                try{
                    var caps=c.getCapabilitiesForType("video/avc").getVideoCapabilities();
                    int[] size=Profiles.fit(width,height,i,Math.max(2,caps.getWidthAlignment()),Math.max(2,caps.getHeightAlignment()));
                    w=size[0];h=size[1];fps=Profiles.FPS[i];
                    if(!caps.areSizeAndRateSupported(w,h,fps))continue;
                    rate=caps.getBitrateRange().clamp(Profiles.RATE[i]);
                    MediaFormat f=MediaFormat.createVideoFormat("video/avc",w,h);
                    f.setInteger(MediaFormat.KEY_COLOR_FORMAT,MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
                    f.setInteger(MediaFormat.KEY_FRAME_RATE,fps);
                    f.setInteger(MediaFormat.KEY_BIT_RATE,rate);
                    f.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL,1);
                    f.setLong(MediaFormat.KEY_REPEAT_PREVIOUS_FRAME_AFTER,500000L);
                    if(Build.VERSION.SDK_INT>=29){
                        f.setFloat(MediaFormat.KEY_MAX_FPS_TO_ENCODER,fps);
                        f.setInteger(MediaFormat.KEY_MAX_B_FRAMES,0);
                    }
                    codec=MediaCodec.createByCodecName(c.getName());
                    codec.configure(f,null,null,MediaCodec.CONFIGURE_FLAG_ENCODE);
                    surface=codec.createInputSurface();codec.start();
                }catch(Exception e){failure=e;detach();continue;}
                if(display==null)display=projection.createVirtualDisplay("DirectCast",w,h,dpi,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,surface,null,null);
                else {display.resize(w,h,dpi);display.setSurface(surface);}
                if(display==null)throw new IOException("Virtual display unavailable");
                configured=false;started=SystemClock.elapsedRealtime();return i;
            }
        }
        throw failure;
    }
    void sync(){
        Bundle b=new Bundle();b.putInt(MediaCodec.PARAMETER_KEY_REQUEST_SYNC_FRAME,0);codec.setParameters(b);
    }
    static byte[] bytes(ByteBuffer buf){
        if(buf==null)return new byte[0];
        byte[] data=new byte[buf.remaining()];buf.get(data);return data;
    }
    void drain(Frames q,CastService.Host host)throws Exception {
        int index=codec.dequeueOutputBuffer(info,20000);
        if(index==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED){
            MediaFormat f=codec.getOutputFormat();
            byte[] sps=bytes(f.getByteBuffer("csd-0"));
            if(sps.length>0)configure(q,host,sps,bytes(f.getByteBuffer("csd-1")));
        }else if(index>=0){
            try{
                if(info.size<=0)return;
                if(info.size>2097152)throw new IOException("AVC unit too large");
                byte[] data=bytes(codec.getOutputBuffer(index));
                if((info.flags&MediaCodec.BUFFER_FLAG_CODEC_CONFIG)!=0){
                    if(!configured)configure(q,host,data,new byte[0]);
                }else if(configured){
                    started=SystemClock.elapsedRealtime();
                    int type=(info.flags&MediaCodec.BUFFER_FLAG_KEY_FRAME)!=0?KEY:VIDEO;
                    if(!q.offer(new Packet(type,info.presentationTimeUs,data)))sync();
                }
            }finally{codec.releaseOutputBuffer(index,false);}
        }
        if(SystemClock.elapsedRealtime()-started>6000)throw new IOException("AVC encoder stalled");
    }
    private void configure(Frames q,CastService.Host host,byte[] a,byte[] b)throws IOException{
        Format f=new Format(w,h,fps,rate,degrees,a,b);q.offer(f.packet());configured=true;host.stream=f.toString();
    }
    void detach(){
        if(display!=null)try{display.setSurface(null);}catch(Exception ignored){}
        if(codec!=null)try{codec.release();}catch(Exception ignored){}
        if(surface!=null)surface.release();
        codec=null;surface=null;
    }
    void release(){detach();if(display!=null)display.release();}
}
