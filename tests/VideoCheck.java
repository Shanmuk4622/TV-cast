import com.directcast.common.*;
import static com.directcast.common.Wire.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

class VideoCheck {
    static List<Packet> parse(Path file,int w,int h)throws Exception {
        byte[] d=Files.readAllBytes(file);
        List<Integer> starts=new ArrayList<>();
        int sps=-1,pps=-1,after=-1;
        for(int i=0;i+4<d.length;i++){
            if(d[i]!=0||d[i+1]!=0||d[i+2]!=1)continue;
            int pos=i>0 && d[i-1]==0?i-1:i;
            int type=d[i+3]&31;
            if(type==9)starts.add(pos);
            if(pps>=0&&after<0)after=pos;
            if(type==7&&sps<0)sps=pos;
            if(type==8&&pps<0)pps=pos;
        }
        if(starts.size()!=60 || sps<0 || pps<=sps || after<=pps)throw new IOException("Expected AUD and AVC headers");
        starts.add(d.length);
        List<Packet> frames=new ArrayList<>();
        frames.add(new Format(w,h,30,3000000,w>h?90:0,
            Arrays.copyOfRange(d,sps,pps),Arrays.copyOfRange(d,pps,after)).packet());
        for(int i=0;i<60;i++)frames.add(new Packet(i%30==0?KEY:VIDEO,i*1000000L/30,
            Arrays.copyOfRange(d,starts.get(i),starts.get(i+1))));
        return frames;
    }
    public static void main(String[] args)throws Exception{
        var a=Checks.device("phone");var b=Checks.device("tv");
        List<Packet> packets=new ArrayList<>();
        for(int w:new int[]{720,1280})packets.addAll(parse(Path.of(".local/"+w+".h264"),w,w==720?1280:720));
        var code=new AtomicReference<String>();
        var ready=new CountDownLatch(1);
        try(ServerSocket server=new ServerSocket(0,1,InetAddress.getLoopbackAddress())){
            var send=new FutureTask<Void>(()->{
                try(Socket s=server.accept()){
                    var wire=a.authorize(s,true,"Sender",(c,n)->{code.set(c);ready.countDown();return true;});
                    for(Packet p:packets)wire.send(p);
                    wire.send(new Packet(BYE));
                }
                return null;
            });
            new Thread(send).start();
            try(Socket s=new Socket(server.getInetAddress(),server.getLocalPort())){
                var wire=b.authorize(s,false,"TV",(c,n)->ready.await(3,TimeUnit.SECONDS)&&c.equals(code.get()));
                long t=System.nanoTime(),bytes=0;
                for(int width:new int[]{720,1280}){
                    Format format=Format.parse(wire.read());
                    if(format.width!=width||format.sps.length<4||format.pps.length<4)throw new AssertionError();
                    try(var out=Files.newOutputStream(Path.of(".local/"+width+"-rx.h264"))){
                        for(int j=0;j<60;j++){
                            Packet p=wire.read();
                            if(p.type!=(j%30==0?KEY:VIDEO)||p.pts!=j*1000000L/30)throw new AssertionError();
                            out.write(p.data);bytes+=p.data.length;
                        }
                    }
                }
                if(wire.read().type!=BYE)throw new AssertionError();
                System.out.printf(Locale.ROOT,"120 AVC frames, %d bytes, %.1f ms unpaced loopback receive and file write%n",bytes,(System.nanoTime()-t)/1e6);
            }
            send.get();
        }
    }
}
