package com.directcast.platform;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.text.InputType;

public class Screen extends Activity {
    public static final int BG=0xff0b1320, CARD=0xff172539, MINT=0xff68ebc6, LIGHT=0xfff3f7ff, DIM=0xffb5c7db;
    protected int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    protected GradientDrawable shape(int color,int stroke){
        GradientDrawable g=new GradientDrawable(); g.setCornerRadius(dp(13));g.setColor(color);
        g.setStroke(dp(2),stroke);return g;
    }
    protected LinearLayout box(boolean horizontal,int pad){
        LinearLayout v=new LinearLayout(this); v.setOrientation(horizontal?0:1); v.setPadding(dp(pad),dp(pad),dp(pad),dp(pad));return v;
    }
    protected <T extends View> T add(LinearLayout parent,T child){
        boolean row=parent.getOrientation()==LinearLayout.HORIZONTAL;
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(row?0:-1,-2,row?1:0);
        lp.setMargins(dp(3),dp(4),dp(3),dp(4));parent.addView(child,lp);return child;
    }
    protected TextView label(LinearLayout parent,String text,int size,int color){
        TextView t=add(parent,new TextView(this));t.setText(text);t.setTextColor(color);t.setTextSize(size);
        t.setLineSpacing(dp(2),1);return t;
    }
    protected Button button(LinearLayout parent,String text,boolean primary,Runnable action){
        Button b=add(parent,new Button(this)); b.setAllCaps(false);b.setText(text);b.setTextSize(16);
        b.setTextColor(primary?BG:LIGHT);b.setMinHeight(dp(48));b.setPadding(dp(8),dp(7),dp(8),dp(7));
        StateListDrawable d=new StateListDrawable();
        d.addState(new int[]{android.R.attr.state_pressed},shape(0xff3c95a5,LIGHT));
        d.addState(new int[]{android.R.attr.state_focused},shape(primary?MINT:0xff28577d,LIGHT));
        d.addState(new int[]{},shape(primary?MINT:CARD,primary?MINT:CARD));
        b.setBackground(d);b.setOnClickListener(v->action.run());return b;
    }
    protected EditText number(LinearLayout p,String hint,String value,boolean ip){
        EditText e=add(p,new EditText(this));e.setHint(hint);e.setText(value);e.setSingleLine(true);e.setTextColor(LIGHT);
        e.setHintTextColor(DIM);e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setKeyListener(android.text.method.DigitsKeyListener.getInstance(ip?"0123456789.":"0123456789"));
        e.setTextSize(17);e.setSelectAllOnFocus(true);return e;
    }
    protected void report(boolean sender,String status){
        new Thread(()->{
            String info=status+"\n"+Devices.diagnostics(this,sender);
            runOnUiThread(()->{
                if(isFinishing()||isDestroyed())return;
                new AlertDialog.Builder(this).setTitle("Connection report").setMessage(info)
                .setPositiveButton("Copy",(d,i)->getSystemService(ClipboardManager.class)
                        .setPrimaryClip(ClipData.newPlainText("DirectCast",info))).setNegativeButton("Close",null).show();
            });
        }).start();
    }
    private Session.Request shown;
    private AlertDialog dialog;
    protected void prompt(Session s){
        Session.Request r=s==null?null:s.request;
        if(shown==r)return;
        if(dialog!=null)dialog.dismiss();
        shown=r;
        if(r!=null) {
            dialog=new AlertDialog.Builder(this).setTitle(r.code)
                .setMessage("Does this exact code appear on "+r.model+"? Compare all three groups on both devices.")
                .setPositiveButton("Codes match",(d,i)->r.answer(true))
                .setNegativeButton("Reject",(d,i)->r.answer(false)).setOnCancelListener(d->r.answer(false)).show();
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).requestFocus();
        }
    }
    protected void onDestroy(){if(dialog!=null)dialog.dismiss();super.onDestroy();}
}
