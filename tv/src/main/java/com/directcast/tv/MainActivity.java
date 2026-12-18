package com.directcast.tv;

import android.os.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import com.directcast.platform.*;
import com.directcast.common.*;
import java.util.*;

public class MainActivity extends Screen implements SurfaceHolder.Callback {
    private FrameLayout root;
    private SurfaceView video;
    private View home;
    private LinearLayout overlay;
    private TextView status,guide,stats;
    private Button connect,disconnect,close,mute;
    private EditText ip,port;
    private Receiver link;
    private boolean playing,ready;
    private final Handler ui=new Handler(Looper.getMainLooper());
    private final Runnable render=new Runnable(){
        public void run(){
            Receiver r=link;
            if(r!=null&&r.stopped){status.setText(r.state);link=null;r=null;connect.setVisibility(View.VISIBLE);connect.requestFocus();}
            prompt(r);
            connect.setVisibility(r==null?View.VISIBLE:View.GONE);
            disconnect.setVisibility(r==null?View.GONE:View.VISIBLE);
            ip.setEnabled(r==null);port.setEnabled(r==null);
            if(r!=null){
                status.setText(r.state);
                stats.setText(r.stream+"\n"+r.measuredFps+" fps • "+r.kbps+" kbps • "+r.audio);
            }
            boolean show=r!=null && r.playing;
            if(show!=playing){
                playing=show;
                overlay.setVisibility(View.GONE);
                home.setVisibility(show?View.GONE:View.VISIBLE);
                if(!show)(r==null?connect:disconnect).requestFocus();
            }
            ui.postDelayed(this,350);
        }
    };
    public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON|WindowManager.LayoutParams.FLAG_FULLSCREEN);
        root=new FrameLayout(this);root.setBackgroundColor(Color.BLACK);setContentView(root);
        video=new SurfaceView(this);root.addView(video,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));
        video.getHolder().addCallback(this);
        LinearLayout columns=box(true,24);columns.setBackgroundColor(BG);root.addView(columns);home=columns;
        LinearLayout left=add(columns,box(false,12));
        label(left,"DIRECTCAST   /   TV",16,MINT);
        label(left,"Connect your phone",27,LIGHT);
        status=label(left,"Ready",17,LIGHT);
        guide=label(left,"",16,MINT);
        label(left,"Join your phone’s hotspot. Start casting on the phone, then connect here. Check both codes. Press OK during playback for controls.",15,DIM);
        ScrollView scroll=new ScrollView(this);add(columns,scroll);
        LinearLayout right=box(false,12);scroll.addView(right);
        label(right,"Connection settings",17,LIGHT);
        ip=number(right,"Automatic • leave blank","",true);
        port=number(right,"Port","48484",false);
        connect=button(right,"Connect",true,this::connect);
        disconnect=button(right,"Cancel connection",true,this::disconnect);
        button(right,"Use Wi-Fi gateway",false,()->{if(link==null){ip.setText("");detect();connect();}});
        button(right,"Connection report",false,()->report(false,"Port "+port.getText()+"\n"+(link==null?status.getText():link.summary())));
        overlay=box(false,16);overlay.setBackground(shape(0xf2172539,MINT));overlay.setVisibility(View.GONE);
        root.addView(overlay,new FrameLayout.LayoutParams(dp(410),-2,Gravity.CENTER));
        stats=label(overlay,"",16,LIGHT);
        LinearLayout actions=add(overlay,box(true,0));
        close=button(actions,"Resume",true,this::toggle);
        mute=button(actions,"Mute",false,()->{
            if(link!=null){link.muted=!link.muted;mute.setText(link.muted?"Unmute":"Mute");}
        });
        button(actions,"Disconnect",false,this::disconnect);
        button(overlay,"Change quality",false,()->new android.app.AlertDialog.Builder(this)
            .setItems(Profiles.LABELS,(d,i)->{if(link!=null)link.quality(i);}).show());
        button(overlay,"Stream report",false,()->{if(link!=null)report(false,link.summary());});
        connect.requestFocus();
    }
    private void detect(){
        List<Devices.Route> routes=Devices.wifi(this);
        String gateway=routes.isEmpty()?"":routes.get(0).gateway;
        guide.setText(gateway.isEmpty()?"No Wi-Fi gateway found. Enter phone IP.":"Gateway • "+gateway);
    }
    private void connect(){
        if(link!=null)return;
        if(!ready){status.setText("Display starting. Try again.");return;}
        String manual=ip.getText().toString().trim();
        try{
            if(!manual.isEmpty())Lan.address(manual);
            link=new Receiver(this,video.getHolder().getSurface(),manual,Lan.port(port.getText().toString()));
            mute.setText("Mute");link.start();disconnect.setVisibility(View.VISIBLE);disconnect.requestFocus();
        }catch(Exception e){status.setText("Check IPv4 address and port 1024–65535.");}
    }
    void fit(Receiver r,int w,int h){
        runOnUiThread(()->{
            if(link!=r)return;
            double scale=Math.min(root.getWidth()/(double)w,root.getHeight()/(double)h);
            video.setLayoutParams(new FrameLayout.LayoutParams((int)(w*scale),(int)(h*scale),Gravity.CENTER));
        });
    }
    private void toggle(){
        overlay.setVisibility(overlay.isShown()?View.GONE:View.VISIBLE);
        if(overlay.isShown())close.requestFocus();
    }
    private void disconnect(){
        if(link!=null){link.finish();link=null;}
        overlay.setVisibility(View.GONE);home.setVisibility(View.VISIBLE);status.setText("Disconnected");
        connect.setVisibility(View.VISIBLE);connect.requestFocus();
    }
    public boolean onKeyDown(int code,KeyEvent event){
        if(playing&&link!=null&&!overlay.isShown()&&(code==KeyEvent.KEYCODE_DPAD_CENTER||code==KeyEvent.KEYCODE_ENTER||code==KeyEvent.KEYCODE_MENU)){
            toggle();return true;
        }
        return super.onKeyDown(code,event);
    }
    public void onBackPressed(){
        if(overlay.isShown())toggle();else if(link!=null)disconnect();else super.onBackPressed();
    }
    protected void onStart(){super.onStart();detect();ui.post(render);}
    protected void onStop(){ui.removeCallbacks(render);disconnect();super.onStop();}
    public void surfaceCreated(SurfaceHolder h){ready=true;}
    public void surfaceChanged(SurfaceHolder h,int format,int w,int height){}
    public void surfaceDestroyed(SurfaceHolder h){ready=false;disconnect();}
}
