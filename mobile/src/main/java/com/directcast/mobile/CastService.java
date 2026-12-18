package com.directcast.mobile;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.media.projection.*;
import android.hardware.display.*;
import android.os.*;
import android.view.*;
import android.util.DisplayMetrics;
import com.directcast.common.*;
import com.directcast.platform.*;
import static com.directcast.common.Wire.*;
import java.io.*;
import java.net.*;

public class CastService extends Service {
    static volatile Host active;
    static volatile String last="Ready to connect";
    private Host host;
    private MediaProjection projection;
    private volatile int width,height;
    private final Handler ui=new Handler(Looper.getMainLooper());
    static final class Host extends Session {
        String host;
        int port,mode;
        volatile int preset;
        volatile ServerSocket listener;
        volatile boolean sync;
    }
    public IBinder onBind(Intent i){return null;}
    public int onStartCommand(Intent i,int flags,int id){
        if(i==null||"stop".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
        if(host!=null)return START_NOT_STICKY;
        host=new Host();
        host.host=i.getStringExtra("ip");host.port=i.getIntExtra("port",48484);
        host.preset=i.getIntExtra("preset",1);host.mode=i.getIntExtra("mode",0);
        active=host;last="Casting stopped";
        try{
            NotificationManager nm=getSystemService(NotificationManager.class);
            nm.createNotificationChannel(new NotificationChannel("cast","Screen sharing",NotificationManager.IMPORTANCE_LOW));
            PendingIntent stop=PendingIntent.getService(this,0,new Intent(this,CastService.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
            Notification n=new Notification.Builder(this,"cast").setSmallIcon(android.R.drawable.ic_menu_view)
                .setContentTitle("DirectCast • Screen sharing").setContentText("Tap to manage your private connection")
                .setContentIntent(PendingIntent.getActivity(this,1,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE))
                .addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"Stop",stop).build())
                .setOngoing(true).build();
            if(Build.VERSION.SDK_INT>=29) {
                int type=ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION;
                if(host.mode==2 && Build.VERSION.SDK_INT>=30)type|=ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE;
                startForeground(8,n,type);
            } else startForeground(8,n);
            Intent grant=i.getParcelableExtra("grant");
            projection=getSystemService(MediaProjectionManager.class).getMediaProjection(Activity.RESULT_OK,grant);
            projection.registerCallback(new MediaProjection.Callback(){
                public void onStop(){stopSelf();}
                public void onCapturedContentResize(int w,int h){width=w;height=h;}
            },ui);
            new Thread(this::serve,"hotspot").start();
        }catch(Exception e){last=Session.issue(e);stopSelf();}
        return START_NOT_STICKY;
    }
    public void onDestroy(){
        if(host!=null){
            host.finish();
            try{if(host.listener!=null)host.listener.close();}catch(IOException ignored){}
        }
        if(active==host)active=null;
        if(projection!=null)projection.stop();
        stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();
    }
    private void serve(){
        Video video=new Video(projection);
        try(ServerSocket server=new ServerSocket()){
            host.listener=server;
            InetAddress address=Lan.address(host.host);
            server.setReuseAddress(true);
            server.bind(new InetSocketAddress(address,host.port),1);server.setSoTimeout(1000);
            Pairing pairing=Session.identity("DirectCastMobile");
            long deadline=SystemClock.elapsedRealtime()+180000;
            while(!host.stopped){
                if(SystemClock.elapsedRealtime()>deadline)throw new IOException("No TV connected. Start again.");
                InterfaceAddress local=null;
                for(InterfaceAddress a:Devices.addresses())if(a.getAddress().equals(address))local=a;
                if(local==null)throw new IOException("Hotspot address changed. Select it again.");
                host.state="Listening • "+host.host+":"+host.port;
                Socket next;
                try{next=server.accept();}catch(SocketTimeoutException wait){continue;}
                try(Socket socket=next){
                    if(!Lan.sameSubnet(address,socket.getInetAddress(),local.getNetworkPrefixLength()))continue;
                    host.socket=socket;
                    socket.setSendBufferSize(131072);
                    host.peer=socket.getInetAddress().getHostAddress();
                    Wire w=pairing.authorize(socket,true,Build.MODEL,(code,name)->{
                        host.peer=name+" • "+socket.getInetAddress().getHostAddress();
                        return host.confirm(code,name);
                    });
                    if(host.stopped)return;
                    host.channel=w;host.connected=true;host.lastError="";host.state="Sharing • encrypted";
                    stream(w,socket,video);
                }catch(Exception e){
                    if(!host.stopped){
                        host.lastError=Session.issue(e);
                        if(host.connected){host.interruptions++;deadline=SystemClock.elapsedRealtime()+60000;}
                        Thread.sleep(600);
                    }
                }finally{host.connected=false;host.socket=null;host.channel=null;host.peer=host.lastError;host.stream="";}
            }
        }catch(Exception e){if(!host.stopped)last=Session.issue(e);}
        finally{video.release();stopSelf();}
    }
    private void stream(Wire wire,Socket socket,Video video)throws Exception{
        Frames queue=new Frames();
        Thread output=new Thread(()->{
            try{
                while(!socket.isClosed()&&!host.stopped){
                    Packet p=queue.take(1200);
                    if(p==null)p=new Packet(PING);
                    wire.send(p);host.sample(p);
                }
            }catch(Exception e){close(socket);}
        },"av-send");
        Thread control=new Thread(()->{
            try{
                while(!host.stopped&&!socket.isClosed()){
                    Packet p=wire.read();
                    if(p.type==BYE){host.state="TV disconnected";stopSelf();return;}
                    if(p.type==SYNC)host.sync=true;
                    else if(p.type==QUALITY)host.preset=p.data[0];
                    else if(p.type==ERROR)throw new IOException(p.text());
                    else if(p.type!=PONG)throw new IOException("Unexpected command");
                }
            }catch(Exception e){if(!socket.isClosed())host.lastError=Session.issue(e);}
            finally{close(socket);}
        },"control");
        output.start();control.start();
        Thread audio=Sound.start(host,projection,queue,socket);
        Display display=getSystemService(DisplayManager.class).getDisplay(Display.DEFAULT_DISPLAY);
        DisplayMetrics metrics=new DisplayMetrics();
        int previous=-1,fallen=-1,oldW=0,oldH=0,oldR=-1;
        try{
            while(!host.stopped&&!socket.isClosed()){
                display.getRealMetrics(metrics);
                int w=width>0?width:metrics.widthPixels,h=height>0?height:metrics.heightPixels,r=display.getRotation()*90;
                int choice=host.preset;
                try{
                    if(previous!=choice||w!=oldW||h!=oldH||r!=oldR){
                        if(previous!=choice || (oldW!=0 && (oldW!=w||oldH!=h)))fallen=choice;
                        previous=choice;oldW=w;oldH=h;oldR=r;
                        queue.reset();
                        fallen=video.start(w,h,r,metrics.densityDpi,fallen);
                    }
                    if(host.sync){host.sync=false;video.sync();}
                    video.drain(queue,host);
                }catch(Exception e){
                    video.detach();host.lastError=Session.issue(e);fallen=Profiles.lower(fallen);
                    if(fallen<0){
                        last="AVC failed • "+host.lastError;stopSelf();return;
                    }
                    oldW=0;
                }
            }
        }finally{
            video.detach();close(socket);
            if(audio!=null){audio.interrupt();audio.join(500);}
            output.join(500);control.join(500);
        }
    }
    static void close(Socket s){try{s.close();}catch(IOException ignored){}}
}
