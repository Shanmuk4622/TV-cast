package com.directcast.common;

import java.util.ArrayDeque;
import static com.directcast.common.Wire.*;

// One producer per track. Configuration is replayed at every discontinuity.
public final class Frames {
    private final ArrayDeque<Packet> queue=new ArrayDeque<>();
    private Packet config,audioConfig;
    private boolean waiting=true;
    private int bytes;
    public synchronized void reset() {
        queue.clear(); bytes=0; waiting=true;
    }
    public synchronized boolean offer(Packet p) {
        if(p.type==CONFIG) { config=p; reset(); return true; }
        if(p.type==AUDIO_CONFIG) { audioConfig=p; if(waiting) return true; }
        boolean overflow=queue.size()>=10 || bytes+p.data.length>3145728;
        if(overflow) reset();
        if(waiting) {
            if(p.type!=KEY || config==null) return !overflow;
            add(config);
            if(audioConfig!=null) add(audioConfig);
            waiting=false;
        }
        add(p);
        return true;
    }
    private void add(Packet p) { queue.add(p); bytes+=p.data.length; notifyAll(); }
    public synchronized Packet take(int ms) throws InterruptedException {
        if(queue.isEmpty() && ms>0) wait(ms);
        Packet p=queue.poll();
        if(p!=null) bytes-=p.data.length;
        return p;
    }
    public synchronized int size() { return queue.size(); }
}
