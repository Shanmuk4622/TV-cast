package com.directcast.common;

import java.net.*;
import java.util.*;

public final class Lan {
    private Lan() {}
    public static int port(String text) {
        int value = Integer.parseInt(text);
        if (value < 1024 || value > 65535) throw new IllegalArgumentException("Use port 1024–65535");
        return value;
    }
    public static InetAddress address(String text) {
        if (text == null || !text.matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}"))
            throw new IllegalArgumentException("Enter a private IPv4 address");
        byte[] bytes = new byte[4];
        int i = 0;
        for (String part : text.split("\\.")) {
            int value = Integer.parseInt(part);
            if (value > 255 || !String.valueOf(value).equals(part))
                throw new IllegalArgumentException("Invalid IP");
            bytes[i++] = (byte)value;
        }
        try {
            InetAddress ip = InetAddress.getByAddress(bytes);
            if (ip.isSiteLocalAddress()) return ip;
        } catch (UnknownHostException ignored) {}
        throw new IllegalArgumentException("Only private LAN addresses are allowed");
    }
    public static boolean candidate(InetAddress a) {
        return a instanceof Inet4Address && a.isSiteLocalAddress();
    }
    public static boolean sameSubnet(InetAddress a, InetAddress b, int prefix) {
        if (!candidate(a) || !candidate(b) || prefix < 1 || prefix > 32) return false;
        byte[] x = a.getAddress(), y = b.getAddress();
        for (int i=0; i<prefix; i++)
            if (((x[i/8]^y[i/8]) & (128 >> (i%8))) != 0) return false;
        return !a.equals(b);
    }
    public static String gateway(Iterable<InetAddress> defaults) {
        for (InetAddress ip : defaults) if (candidate(ip)) return ip.getHostAddress();
        return "";
    }
    public static int retryMillis(int failures) {
        return 500 << Math.min(4,Math.max(0, failures-1));
    }
}
