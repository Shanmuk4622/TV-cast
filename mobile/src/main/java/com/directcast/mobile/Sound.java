package com.directcast.mobile;

import android.media.*;
import android.media.projection.MediaProjection;
import android.os.*;
import java.net.Socket;
import java.nio.*;
import com.directcast.common.*;
import static com.directcast.common.Wire.*;

final class Sound {
    static Thread start(CastService.Host host,MediaProjection projection,Frames q,Socket socket){
        if(host.mode==0)return null;
        Thread thread=new Thread(()->{
            AudioRecord record=null;MediaCodec codec=null;
            try{
                AudioFormat pcm=new AudioFormat.Builder().setSampleRate(48000)
                    .setChannelMask(AudioFormat.CHANNEL_IN_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build();
                AudioRecord.Builder builder=new AudioRecord.Builder().setAudioFormat(pcm)
                    .setBufferSizeInBytes(Math.max(8192,AudioRecord.getMinBufferSize(48000,
                        AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT)));
                if(host.mode==2)builder.setAudioSource(MediaRecorder.AudioSource.MIC);
                else if(Build.VERSION.SDK_INT>=29)builder.setAudioPlaybackCaptureConfig(
                    new AudioPlaybackCaptureConfiguration.Builder(projection).addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                    .addMatchingUsage(AudioAttributes.USAGE_GAME).addMatchingUsage(AudioAttributes.USAGE_UNKNOWN).build());
                else throw new IllegalStateException("Playback needs Android 10");
                record=builder.build();
                MediaFormat f=MediaFormat.createAudioFormat("audio/mp4a-latm",48000,1);
                f.setInteger(MediaFormat.KEY_AAC_PROFILE,MediaCodecInfo.CodecProfileLevel.AACObjectLC);
                f.setInteger(MediaFormat.KEY_BIT_RATE,80000);
                codec=MediaCodec.createEncoderByType("audio/mp4a-latm");
                codec.configure(f,null,null,MediaCodec.CONFIGURE_FLAG_ENCODE);codec.start();record.startRecording();
                MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
                host.audio=host.mode==2?"Microphone":"Playback • source must allow";
                while(!host.stopped&&!socket.isClosed()&&!Thread.currentThread().isInterrupted()){
                    int i=codec.dequeueInputBuffer(5000);
                    if(i>=0){
                        ByteBuffer b=codec.getInputBuffer(i);b.clear();
                        int n=record.read(b,Math.min(2048,b.capacity()),AudioRecord.READ_BLOCKING);
                        if(n<=0)throw new IllegalStateException("Audio input unavailable");
                        codec.queueInputBuffer(i,0,n,System.nanoTime()/1000-n*1000000L/96000,0);
                    }
                    int out=codec.dequeueOutputBuffer(info,0);
                    if(out==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED)
                        q.offer(new Packet(AUDIO_CONFIG,0,Video.bytes(codec.getOutputFormat().getByteBuffer("csd-0"))));
                    else if(out>=0){
                        if(info.size>0 && (info.flags&MediaCodec.BUFFER_FLAG_CODEC_CONFIG)==0)
                            if(!q.offer(new Packet(AUDIO,info.presentationTimeUs,Video.bytes(codec.getOutputBuffer(out)))))host.sync=true;
                        codec.releaseOutputBuffer(out,false);
                    }
                }
            }catch(Exception e){host.audio="Off • "+e.getMessage();}
            finally{
                if(record!=null)record.release();
                if(codec!=null)codec.release();
            }
        },"optional-aac");
        thread.start();return thread;
    }
}
