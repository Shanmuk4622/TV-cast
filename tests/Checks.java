import com.directcast.common.*;
import static com.directcast.common.Wire.*;
import java.net.*;
import java.security.*;
import java.security.cert.X509Certificate;
import java.io.*;
import java.nio.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

class Checks {
    static int count;
    static void check(boolean ok) { if(!ok) throw new AssertionError("check "+(count+1)); count++; }
    interface Task { void run() throws Exception; }
    static void fails(Task f)throws Exception {
        try { f.run(); throw new AssertionError("Unexpected acceptance"); }
        catch(IOException | IllegalArgumentException expected) { count++; }
    }
    static Pairing device(String name)throws Exception {
        char[] pass="testonly".toCharArray();
        KeyStore ks=KeyStore.getInstance("PKCS12");
        try(var in=new FileInputStream(".local/"+name+".p12")){ks.load(in,pass);}
        return new Pairing((PrivateKey)ks.getKey(name,pass),(X509Certificate)ks.getCertificate(name));
    }
    static Packet config() throws IOException {
        return new Format(720,1280,30,3000000,90,new byte[]{1,2},new byte[]{3}).packet();
    }
    static void connect(Pairing a,Pairing b,boolean first,int how)throws Exception {
        var pair=new AtomicReference<String>();
        try(var listener=new ServerSocket(0,1,InetAddress.getLoopbackAddress())) {
            var task=new FutureTask<Void>(()-> {
                try(Socket s=listener.accept()) {
                    Wire w=a.authorize(s,true,"Phone",(code,peer)->{
                        if(!first || !peer.equals("TV")) throw new AssertionError();
                        pair.set(code); return how!=1;
                    });
                    w.send(config());
                    for(int i=0;i<120;i++) w.send(new Packet(i==0?KEY:VIDEO,i*33333L,new byte[12500]));
                    if(w.read().type!=SYNC || w.read().data[0]!=0) throw new AssertionError();
                    w.send(new Packet(PING));
                    if(w.read().type!=PONG) throw new AssertionError();
                    w.send(new Packet(BYE));
                }
                return null;
            });
            new Thread(task).start();
            try(Socket s=new Socket(listener.getInetAddress(),listener.getLocalPort())) {
                var shown=new AtomicReference<String>();
                Pairing.Prompt prompt=(code,peer)->{shown.set(code);return true;};
                if(how!=0) fails(()->b.authorize(s,false,"TV",prompt));
                else {
                    Wire w=b.authorize(s,false,"TV",prompt);
                    check(first?shown.get().equals(pair.get()):shown.get()==null);
                    check(Format.parse(w.read()).height==1280);
                    for(int i=0;i<120;i++){
                        Packet p=w.read();
                        check(p.pts==i*33333L && p.data.length==12500 && p.type==(i==0?KEY:VIDEO));
                    }
                    w.send(new Packet(SYNC));
                    w.send(new Packet(QUALITY,0,new byte[]{0}));
                    check(w.read().type==PING);
                    w.send(new Packet(PONG));
                    check(w.read().type==BYE);
                    fails(w::read);
                }
            }
            try {task.get(10,TimeUnit.SECONDS);check(how==0);}
            catch(ExecutionException e) { if(how==0 || !(e.getCause() instanceof IOException)) throw e; check(true); }
        }
    }
    public static void main(String[] args)throws Exception {
        var a=Lan.address("192.168.27.1");
        check(Lan.sameSubnet(a,Lan.address("192.168.27.30"),24));
        check(!Lan.sameSubnet(a,Lan.address("192.168.28.3"),24));
        check(Lan.gateway(List.of(InetAddress.getLoopbackAddress(),a)).equals(a.getHostAddress()));
        check(Lan.gateway(List.of()).isEmpty());
        for(String bad:List.of("host","127.0.0.1","8.8.8.8","192.168.0.256","10.0.0.03")) fails(()->Lan.address(bad));
        fails(()->Lan.port("65536"));
        check(Lan.retryMillis(1)==500 && Lan.retryMillis(100)==8000);
        check(Arrays.equals(Profiles.fit(1080,1920,1,2,2),new int[]{720,1280}));
        check(Profiles.lower(3)==1 && Profiles.lower(0)==-1);
        var out=new ByteArrayOutputStream();
        new Wire(null,out).send(config());
        var bytes=out.toByteArray();
        for(int pos:new int[]{0,4,5,6,10,38}) {
            byte[] bad=bytes.clone(); bad[pos]=(byte)255;
            fails(()->Format.parse(new Wire(new ByteArrayInputStream(bad),null).read()));
        }
        fails(()->new Wire(new ByteArrayInputStream(Arrays.copyOf(bytes,22)),null).read());
        fails(()->new Wire(null,out).send(new Packet(KEY,0,new byte[2097153])));
        var q=new Frames();
        q.offer(config()); q.offer(new Packet(VIDEO));
        check(q.size()==0); q.offer(new Packet(KEY));
        for(int i=0;i<9;i++) q.offer(new Packet(VIDEO));
        check(q.size()==0); q.offer(new Packet(VIDEO)); q.offer(new Packet(KEY));
        check(q.take(0).type==CONFIG && q.take(0).type==KEY);
        System.out.println("Packet, LAN, geometry and queue checks passed");
        var phone=device("phone"); var tv=device("tv");
        connect(phone,tv,true,1);
        connect(phone,tv,true,0);
        connect(phone,tv,false,0);
        connect(phone,device("other"),false,2);
        System.out.println(count+" checks passed including mutual TLS, rejection, reconnect, 240 synthetic frames and clean EOF");
    }
}
