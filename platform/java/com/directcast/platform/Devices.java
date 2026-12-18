package com.directcast.platform;

import android.content.*;
import android.media.*;
import android.net.*;
import android.os.Build;
import com.directcast.common.Lan;
import java.net.*;
import java.util.*;

public final class Devices {
    public static List<InterfaceAddress> addresses() {
        List<InterfaceAddress> result=new ArrayList<>();
        try {
            Enumeration<NetworkInterface> interfaces=NetworkInterface.getNetworkInterfaces();
            while(interfaces!=null && interfaces.hasMoreElements()){
                NetworkInterface i=interfaces.nextElement();
                if(i.isUp()&&!i.isLoopback()) for(InterfaceAddress a:i.getInterfaceAddresses())
                    if(Lan.candidate(a.getAddress()))result.add(a);
            }
        }catch(Exception ignored){}
        return result;
    }
    public static List<MediaCodecInfo> codecs(boolean encoder) {
        List<MediaCodecInfo> list=new ArrayList<>();
        for(MediaCodecInfo c:new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos()){
            if(c.isEncoder()!=encoder)continue;
            for(String type:c.getSupportedTypes()) if(type.equalsIgnoreCase("video/avc"))list.add(c);
        }
        list.sort(Comparator.comparingInt(c->hardware(c)?0:1));
        return list;
    }
    public static boolean hardware(MediaCodecInfo c){
        if(Build.VERSION.SDK_INT>=29)return c.isHardwareAccelerated();
        String n=c.getName().toLowerCase(Locale.ROOT);
        return !n.startsWith("omx.google.")&&!n.startsWith("c2.android.")&&!n.contains(".sw.");
    }
    public static final class Route {
        public final Network network;
        public final String gateway;
        public final List<LinkAddress> locals;
        Route(Network n,LinkProperties p){
            network=n; locals=p.getLinkAddresses();
            List<InetAddress> defaults=new ArrayList<>();
            for(RouteInfo r:p.getRoutes())if(r.isDefaultRoute() && Lan.candidate(r.getGateway()))defaults.add(r.getGateway());
            gateway=Lan.gateway(defaults);
        }
        public boolean matches(InetAddress ip){
            for(LinkAddress a:locals)if(Lan.sameSubnet(a.getAddress(),ip,a.getPrefixLength()))return true;
            return false;
        }
    }
    public static List<Route> wifi(Context context){
        ConnectivityManager cm=context.getSystemService(ConnectivityManager.class);
        Network active=cm.getActiveNetwork();
        List<Route> result=new ArrayList<>();
        for(Network n:cm.getAllNetworks()){
            NetworkCapabilities caps=cm.getNetworkCapabilities(n);
            LinkProperties link=cm.getLinkProperties(n);
            if(link!=null && caps!=null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN))
                result.add(n.equals(active)?0:result.size(),new Route(n,link));
        }
        return result;
    }
    public static String diagnostics(Context c,boolean sender){
        StringBuilder b=new StringBuilder(Build.MODEL+" • Android "+Build.VERSION.RELEASE+"\n");
        for(InterfaceAddress a:addresses()){
            try{b.append(NetworkInterface.getByInetAddress(a.getAddress()).getName()).append(" ");}catch(Exception ignored){}
            b.append(a.getAddress().getHostAddress()).append("/").append(a.getNetworkPrefixLength()).append("\n");
        }
        for(Route r:wifi(c))b.append("Wi-Fi gateway ").append(r.gateway).append("\n");
        b.append(sender?"AVC encoders":"AVC decoders");
        for(MediaCodecInfo i:codecs(sender)) b.append("\n").append(i.getName()).append(hardware(i)?" • HW":" • SW");
        return b.toString();
    }
}
