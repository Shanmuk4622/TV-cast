package com.directcast.mobile;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.media.projection.MediaProjectionManager;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.net.*;
import java.util.*;
import com.directcast.common.*;
import com.directcast.platform.*;

public class MainActivity extends Screen {
    private TextView status,network;
    private Button start,stop,quality,sound,address;
    private EditText port;
    private int preset=1,audio;
    private String ip="";
    private final Handler ui=new Handler(Looper.getMainLooper());
    private final Runnable refresh=new Runnable(){
        public void run(){
            CastService.Host s=CastService.active;
            boolean running=s!=null && !s.stopped;
            status.setText(running?s.state+"\n"+s.peer+"\n"+s.stream+"\nAudio • "+s.audio:CastService.last);
            start.setVisibility(running?View.GONE:View.VISIBLE);
            stop.setVisibility(running?View.VISIBLE:View.GONE);
            address.setEnabled(!running);port.setEnabled(!running);sound.setEnabled(!running);
            if(running){preset=s.preset;ip=s.host;audio=s.mode;}
            address.setText(ip.isEmpty()?"Find hotspot address":ip+"   ▾");
            quality.setText(Profiles.LABELS[preset]+"   ▾");
            sound.setText("Audio • "+sounds[audio]+"   ▾");
            prompt(s);ui.postDelayed(this,400);
        }
    };
    private final String[] sounds={"Off","Device playback","Microphone"};
    public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(BG);
        if(Build.VERSION.SDK_INT>=35)scroll.setOnApplyWindowInsetsListener((view,insets)->{
            android.graphics.Insets pad=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            view.setPadding(pad.left,pad.top,pad.right,pad.bottom);return insets;
        });
        LinearLayout root=box(false,20);scroll.addView(root);setContentView(scroll);
        label(root,"DIRECTCAST   /   MOBILE",14,MINT);
        label(root,"Mirror your screen",29,LIGHT);
        LinearLayout info=add(root,box(false,14));info.setBackground(shape(CARD,CARD));
        status=label(info,"Ready",18,LIGHT);network=label(info,"",14,DIM);
        label(root,"1   Turn on your hotspot and join it on the TV.",15,DIM);
        button(root,"Hotspot settings",false,()->{
            try {startActivity(new Intent("android.settings.TETHER_SETTINGS"));}
            catch(ActivityNotFoundException e){startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS));}
        });
        label(root,"2   Choose the address shown as TV gateway.",15,DIM);
        address=button(root,"",false,()->scan(true));
        LinearLayout row=add(root,box(true,0));label(row,"TCP port",16,DIM);
        port=number(row,"Port","48484",false);
        quality=button(root,"",false,()->new AlertDialog.Builder(this).setTitle("Video quality")
            .setItems(Profiles.LABELS,(d,i)->{preset=i;CastService.Host s=CastService.active;if(s!=null)s.preset=i;}).show());
        sound=button(root,"",false,()->new AlertDialog.Builder(this).setTitle("Share audio")
            .setItems(sounds,(d,i)->{
                if(i==1 && Build.VERSION.SDK_INT<29)toast("Playback requires Android 10 or later.");
                else audio=i;
            }).show());
        start=button(root,"Start casting",true,this::begin);
        stop=button(root,"Stop casting",true,()->stopService(new Intent(this,CastService.class)));
        button(root,"Connection report",false,()->{
            CastService.Host s=CastService.active;
            report(true,s==null?ip+" • "+port.getText()+" • "+CastService.last:s.host+":"+s.port+"\n"+s.summary());
        });
        label(root,"Open DirectCast TV and connect. Confirm matching codes on both screens. If the gateway is blank, enter this address and port on the TV. Use Low if playback stalls.",14,DIM);
        if(b!=null){ip=b.getString("ip","");audio=b.getInt("audio");preset=b.getInt("preset");port.setText(b.getString("port"));}
        CastService.Host existing=CastService.active;
        if(existing!=null)port.setText(String.valueOf(existing.port));
    }
    protected void onSaveInstanceState(Bundle b){
        super.onSaveInstanceState(b);b.putString("ip",ip);b.putInt("audio",audio);
        b.putInt("preset",preset);b.putString("port",port.getText().toString());
    }
    private void scan(boolean choose){
        List<String> ips=new ArrayList<>();
        for(InterfaceAddress a:Devices.addresses())ips.add(a.getAddress().getHostAddress());
        if(!ips.contains(ip))ip=ips.isEmpty()?"":ips.get(0);
        network.setText(ips.isEmpty()?"No private IPv4 detected. Enable hotspot and retry.":"Local addresses • "+String.join(", ",ips));
        if(choose&&!ips.isEmpty())new AlertDialog.Builder(this).setTitle("Select your hotspot IP")
            .setItems(ips.toArray(new String[0]),(d,i)->ip=ips.get(i)).show();
    }
    protected void onResume(){super.onResume();scan(false);ui.post(refresh);}
    protected void onPause(){ui.removeCallbacks(refresh);super.onPause();}
    private void toast(String m){Toast.makeText(this,m,Toast.LENGTH_LONG).show();}
    private void begin(){
        scan(false);
        try{Lan.address(ip);Lan.port(port.getText().toString());}
        catch(IllegalArgumentException e){toast("Select a hotspot address and port 1024–65535.");return;}
        List<String> ask=new ArrayList<>();
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)
            ask.add("android.permission.POST_NOTIFICATIONS");
        if(audio!=0 && checkSelfPermission("android.permission.RECORD_AUDIO")!=0)ask.add("android.permission.RECORD_AUDIO");
        if(!ask.isEmpty())requestPermissions(ask.toArray(new String[0]),1);else consent();
    }
    public void onRequestPermissionsResult(int id,String[] p,int[] result){
        super.onRequestPermissionsResult(id,p,result);
        if(id!=1)return;
        if(audio!=0 && checkSelfPermission("android.permission.RECORD_AUDIO")!=PackageManager.PERMISSION_GRANTED){
            audio=0;toast("Audio permission denied. Continuing with video only.");
        }
        consent();
    }
    private void consent(){
        startActivityForResult(getSystemService(MediaProjectionManager.class).createScreenCaptureIntent(),2);
    }
    protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request!=2||result!=RESULT_OK||data==null)return;
        try{
            startForegroundService(new Intent(this,CastService.class).putExtra("grant",data)
                .putExtra("ip",ip).putExtra("port",Lan.port(port.getText().toString()))
                .putExtra("preset",preset).putExtra("mode",audio));
        }catch(Exception e){toast(Session.issue(e));}
    }
}
