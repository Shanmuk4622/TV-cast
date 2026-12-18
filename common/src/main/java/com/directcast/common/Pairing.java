package com.directcast.common;

import java.io.*;
import java.net.*;
import java.security.*;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.*;
import javax.net.ssl.*;
import static com.directcast.common.Wire.*;

public final class Pairing {
    private final SSLContext context;
    private final X509Certificate local;
    private byte[] trusted;
    public interface Prompt { boolean confirm(String code,String peer) throws InterruptedException; }

    // A completed TLS handshake proves key possession only. Approval below gates all media.
    public Pairing(PrivateKey privateKey,X509Certificate cert) throws GeneralSecurityException {
        local=cert;
        context=SSLContext.getInstance("TLSv1.2");
        X509ExtendedKeyManager identity=new X509ExtendedKeyManager() {
            public String[] getClientAliases(String t,Principal[] p){return new String[]{"cast"};}
            public String[] getServerAliases(String t,Principal[] p){return new String[]{"cast"};}
            public String chooseClientAlias(String[] t,Principal[] p,Socket s){return "cast";}
            public String chooseServerAlias(String t,Principal[] p,Socket s){return "EC".equals(t)?"cast":null;}
            public PrivateKey getPrivateKey(String a){return privateKey;}
            public X509Certificate[] getCertificateChain(String a){return new X509Certificate[]{local};}
        };
        X509TrustManager provisional=new X509TrustManager() {
            public X509Certificate[] getAcceptedIssuers(){return new X509Certificate[0];}
            private void check(X509Certificate[] c) throws CertificateException {
                if(c==null || c.length!=1 || !"EC".equals(c[0].getPublicKey().getAlgorithm()))
                    throw new CertificateException("Expected one DirectCast EC identity");
                c[0].checkValidity();
                try { c[0].verify(c[0].getPublicKey()); }
                catch(GeneralSecurityException e){throw new CertificateException(e);}
            }
            public void checkClientTrusted(X509Certificate[] c,String t)throws CertificateException{check(c);}
            public void checkServerTrusted(X509Certificate[] c,String t)throws CertificateException{check(c);}
        };
        context.init(new KeyManager[]{identity},new TrustManager[]{provisional},new SecureRandom());
    }
    public Wire authorize(Socket raw,boolean phone,String model,Prompt prompt) throws Exception {
        raw.setTcpNoDelay(true);
        raw.setSoTimeout(6000);
        SSLSocket tls=(SSLSocket)context.getSocketFactory().createSocket(raw,raw.getInetAddress().getHostAddress(),raw.getPort(),true);
        tls.setUseClientMode(!phone);
        tls.setEnabledProtocols(new String[]{"TLSv1.2"});
        tls.setEnabledCipherSuites(new String[]{"TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256"});
        if(phone) tls.setNeedClientAuth(true);
        tls.startHandshake();
        byte[] other=tls.getSession().getPeerCertificates()[0].getEncoded(), mine=local.getEncoded();
        MessageDigest digest=MessageDigest.getInstance("SHA-256");
        digest.update(phone?mine:other);
        byte[] id=digest.digest(phone?other:mine);
        if(trusted!=null && !MessageDigest.isEqual(id,trusted)) throw new IOException("Peer changed. Restart pairing on both devices.");
        Wire wire=new Wire(tls.getInputStream(),tls.getOutputStream());
        wire.send(new Packet(HELLO,model));
        Packet hello=wire.read();
        if(hello.type!=HELLO) throw new IOException("Expected DirectCast greeting");
        if(trusted==null) {
            StringBuilder code=new StringBuilder();
            for(int i=0;i<6;i++) code.append(String.format(Locale.ROOT,"%02X%s",id[i]&255,i==1||i==3?" ":""));
            if(!prompt.confirm(code.toString(),hello.text())) throw new IOException("Pairing declined or timed out");
        }
        tls.setSoTimeout(65000);
        wire.send(new Packet(ACCEPT));
        if(wire.read().type!=ACCEPT) throw new IOException("Peer did not approve");
        trusted=id;
        tls.setSoTimeout(8000);
        return wire;
    }
}
