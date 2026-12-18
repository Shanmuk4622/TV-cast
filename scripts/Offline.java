import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.security.*;
import java.util.zip.*;

class Offline {
    private static Path android,tools;
    private static String password;
    private static final Path store=Path.of(".local/debug.p12");
    private static void run(String... args)throws Exception{
        var p=new ProcessBuilder(args).inheritIO();
        if(password!=null && (args[0].equals("keytool") || Arrays.asList(args).contains("sign")))
            p.environment().put("DIRECTCAST_DEBUG",password);
        if(p.start().waitFor()!=0)throw new IOException("Failed at "+args[0]);
    }
    private static void key()throws Exception {
        Path secret=Path.of(".local/debug.password");
        if(!Files.exists(store)){
            if(!Files.exists(secret)){
                byte[] bytes=new byte[24];new SecureRandom().nextBytes(bytes);
                Files.writeString(secret,HexFormat.of().formatHex(bytes),StandardOpenOption.CREATE_NEW);
            }
            password=Files.readString(secret).trim();
            run("keytool","-genkeypair","-keystore",store.toString(),"-storetype","PKCS12","-alias","directcastdebug",
                "-keyalg","RSA","-keysize","2048","-validity","10000","-dname","CN=DirectCast Local Debug",
                "-storepass:env","DIRECTCAST_DEBUG","-noprompt");
        } else password=Files.readString(secret).trim();
    }
    private static String exe(String name){
        return tools.resolve(name+(File.separatorChar=='\\'?".exe":"")).toString();
    }
    private static void build(String mod)throws Exception {
        System.out.println("Building "+mod);
        Path work=Files.createTempDirectory(Path.of(".local"),mod+"-");
        Path classes=Files.createDirectory(work.resolve("classes"));
        Path dex=Files.createDirectory(work.resolve("dex"));
        Path out=Path.of(mod,"build/outputs/apk/debug");
        Files.createDirectories(out);
        var javac=new ArrayList<>(List.of("javac","--release","17","-encoding","UTF-8","-cp",android.toString(),"-d",classes.toString()));
        for(String dir:List.of("common/src/main/java","platform/java",mod+"/src/main/java")){
            try(var src=Files.walk(Path.of(dir))){src.map(Path::toString).filter(p->p.endsWith(".java")).forEach(javac::add);}
        }
        run(javac.toArray(String[]::new));
        String jar=work.resolve("input.jar").toString();
        run("jar","cf",jar,"-C",classes.toString(),".");
        run("java","-Xmx768m","-cp",tools.resolve("lib/d8.jar").toString(),"com.android.tools.r8.D8","--min-api","26",
            "--thread-count","2","--lib",android.toString(),"--output",dex.toString(),jar);
        String name="com.directcast."+mod;
        Path manifest=work.resolve("AndroidManifest.xml");
        Files.writeString(manifest,Files.readString(Path.of(mod,"src/main/AndroidManifest.xml"))
            .replace("<manifest ","<manifest package=\""+name+"\" "));
        Path unsigned=work.resolve("unsigned.apk");
        var link=new ArrayList<>(List.of(exe("aapt2"),"link","-o",unsigned.toString(),"-I",android.toString(),
            "--manifest",manifest.toString(),"--min-sdk-version","26","--target-sdk-version","35","--version-code","1","--version-name","1.0"));
        for(String dir:List.of("platform/res",mod+"/src/main/res")){
            if(!Files.isDirectory(Path.of(dir)))continue;
            String res=work.resolve("res"+link.size()+".zip").toString();
            run(exe("aapt2"),"compile","--dir",dir,"-o",res);
            link.add(res);
        }
        run(link.toArray(String[]::new));
        run("jar","uf",unsigned.toString(),"-C",dex.toString(),"classes.dex");
        String aligned=work.resolve("aligned.apk").toString();
        run(exe("zipalign"),"-f","4",unsigned.toString(),aligned);
        String apk=out.resolve(mod+"-debug.apk").toString();
        run("java","-jar",tools.resolve("lib/apksigner.jar").toString(),"sign","--ks",store.toString(),
            "--ks-pass","env:DIRECTCAST_DEBUG","--ks-key-alias","directcastdebug","--out",apk,aligned);
        run(exe("zipalign"),"-c","4",apk);
    }
    public static void main(String[] args)throws Exception{
        Path sdk=Path.of(args[0]);
        tools=sdk.resolve("build-tools/35.0.0");
        android=sdk.resolve("platforms/android-35/android.jar");
        Files.createDirectories(Path.of(".local"));
        key();build("mobile");build("tv");
    }
}
