package com.directcast.common;

import java.io.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;

public final class Wire {
    public static final int HELLO=1, ACCEPT=2, CONFIG=3, VIDEO=4, KEY=5, PING=6, PONG=7,
            SYNC=8, QUALITY=9, BYE=10, ERROR=11, AUDIO_CONFIG=12, AUDIO=13;
    private static final int MAGIC=0x44434153, VERSION=1;
    private final DataInputStream in;
    private final DataOutputStream out;
    public Wire(InputStream input, OutputStream output) {
        in = new DataInputStream(new BufferedInputStream(input,32768));
        out = new DataOutputStream(new BufferedOutputStream(output,32768));
    }
    private static void validate(int type,int size,long pts) throws IOException {
        boolean valid = switch(type) {
            case HELLO, ERROR -> size>0 && size<=256;
            case CONFIG -> size>=25 && size<=65536;
            case KEY,VIDEO -> size>0 && size<=2097152;
            case AUDIO_CONFIG -> size>0 && size<=128;
            case AUDIO -> size>0 && size<=8192;
            case QUALITY -> size==1;
            case ACCEPT,PING,PONG,SYNC,BYE -> size==0;
            default -> false;
        };
        if (!valid || pts<0) throw new IOException("Invalid DirectCast packet");
    }
    public synchronized void send(Packet p) throws IOException {
        validate(p.type,p.data.length,p.pts);
        out.writeInt(MAGIC);
        out.writeByte(VERSION);
        out.writeByte(p.type);
        out.writeInt(p.data.length);
        out.writeLong(p.pts);
        out.write(p.data);
        out.flush();
    }
    public Packet read() throws IOException {
        if(in.readInt()!=MAGIC || in.readUnsignedByte()!=VERSION)
            throw new IOException("Incompatible DirectCast version");
        int type=in.readUnsignedByte(), n=in.readInt();
        long pts=in.readLong();
        validate(type,n,pts);
        byte[] bytes=new byte[n];
        in.readFully(bytes);
        if(type==QUALITY && (bytes[0]<0 || bytes[0]>4)) throw new IOException("Bad preset");
        return new Packet(type,pts,bytes);
    }
    public static final class Packet {
        public final int type;
        public final long pts;
        public final byte[] data;
        public Packet(int type,long pts,byte[] data) { this.type=type; this.pts=pts; this.data=data; }
        public Packet(int type) { this(type,0,new byte[0]); }
        public Packet(int type,String text) { this(type,0,text.getBytes(StandardCharsets.UTF_8)); }
        public String text() { return new String(data,StandardCharsets.UTF_8).replaceAll("\\p{C}",""); }
    }
    public static final class Format {
        public final int width,height,fps,rate,rotation;
        public final byte[] sps,pps;
        public Format(int w,int h,int f,int r,int degrees,byte[] a,byte[] b) throws IOException {
            if (w<64||h<64||w>1920||h>1920||w*h>2073600||f<1||f>60||r<100000||r>16000000
                    ||degrees<0||degrees>270||degrees%90!=0||a.length==0||a.length+b.length>65512)
                throw new IOException("Unsupported AVC geometry or configuration");
            width=w; height=h; fps=f; rate=r; rotation=degrees; sps=a; pps=b;
        }
        public Packet packet() {
            ByteBuffer buf=ByteBuffer.allocate(24+sps.length+pps.length);
            buf.putInt(width).putInt(height).putInt(fps).putInt(rate).putInt(rotation)
               .putInt(sps.length).put(sps).put(pps);
            return new Packet(CONFIG,0,buf.array());
        }
        public static Format parse(Packet p) throws IOException {
            if (p.type!=CONFIG || p.data.length<25) throw new IOException("Missing AVC format");
            ByteBuffer b=ByteBuffer.wrap(p.data);
            int w=b.getInt(),h=b.getInt(),f=b.getInt(),r=b.getInt(),degrees=b.getInt(),len=b.getInt();
            if(len<1 || len>b.remaining()) throw new IOException("Invalid SPS length");
            byte[] a=new byte[len],z=new byte[b.remaining()-len];
            b.get(a).get(z);
            return new Format(w,h,f,r,degrees,a,z);
        }
        public String toString() { return width+" × "+height+"  ·  "+fps+" fps  ·  "+rate/1000+" kbps"; }
    }
}
