import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;
import javax.xml.parsers.*;
import org.w3c.dom.*;

class Setup {
    static final String BASE="https://dl.google.com/android/repository/";
    static String value(Element parent,String name) {
        Node n=parent.getElementsByTagName(name).item(0);
        return n==null?"":n.getTextContent().trim();
    }
    static InputStream get(String file)throws Exception {
        URLConnection c=URI.create(BASE+file).toURL().openConnection();
        c.setConnectTimeout(15000);c.setReadTimeout(60000);
        return c.getInputStream();
    }
    public static void main(String[] args)throws Exception {
        Path base=Path.of(".tools").toAbsolutePath().normalize();
        Path target=base.resolve("sdk/cmdline-tools/latest");
        if(Files.exists(target.resolve("bin/sdkmanager.bat")))return;
        System.out.println("Reading Google's SDK repository index...");
        var factory=DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl",true);
        Document doc;
        try(var in=get("repository2-3.xml")){doc=factory.newDocumentBuilder().parse(in);}
        NodeList packages=doc.getElementsByTagName("remotePackage");
        for(int i=0;i<packages.getLength();i++){
            Element p=(Element)packages.item(i);
            if(!"cmdline-tools;latest".equals(p.getAttribute("path")))continue;
            NodeList archives=p.getElementsByTagName("archive");
            for(int j=0;j<archives.getLength();j++){
                Element a=(Element)archives.item(j);
                if(!value(a,"host-os").equals("windows"))continue;
                String file=value(a,"url"),sum=value(a,"checksum");
                if(!file.matches("commandlinetools-win[-_a-zA-Z0-9]*\\.zip")|| !sum.matches("[0-9a-fA-F]{40}|[0-9a-fA-F]{64}"))
                    throw new IOException("Unknown Android archive format. See SETUP.md");
                Files.createDirectories(base);
                Path zip=base.resolve(file);
                if(!Files.exists(zip)){
                    System.out.println("Downloading "+file+" ("+value(a,"size")+" bytes)");
                    Path tmp=Files.createTempFile(base,"tools",".part");
                    try(var in=get(file)){Files.copy(in,tmp,StandardCopyOption.REPLACE_EXISTING);}
                    Files.move(tmp,zip);
                }
                MessageDigest digest=MessageDigest.getInstance(sum.length()==64?"SHA-256":"SHA-1");
                try(var in=new DigestInputStream(Files.newInputStream(zip),digest)){in.transferTo(OutputStream.nullOutputStream());}
                if(!HexFormat.of().formatHex(digest.digest()).equalsIgnoreCase(sum))
                    throw new IOException("SDK checksum mismatch. Discard "+zip+" before retrying.");
                try(var in=new ZipInputStream(Files.newInputStream(zip))){
                    for(ZipEntry e;(e=in.getNextEntry())!=null;){
                        if(e.isDirectory())continue;
                        if(!e.getName().startsWith("cmdline-tools/"))throw new IOException("Invalid SDK layout");
                        Path dest=target.resolve(e.getName().substring("cmdline-tools/".length())).normalize();
                        if(!dest.startsWith(target))throw new IOException("Invalid SDK path");
                        Files.createDirectories(dest.getParent());
                        Files.copy(in,dest,StandardCopyOption.REPLACE_EXISTING);
                    }
                }
                if(!Files.exists(target.resolve("bin/sdkmanager.bat")))throw new IOException("Missing sdkmanager");
                return;
            }
        }
        throw new IOException("Windows command line tools missing from index. See SETUP.md.");
    }
}
