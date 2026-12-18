import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.security.*;

class Verify {
    static String run(String... command)throws Exception{
        Process p=new ProcessBuilder(command).redirectErrorStream(true).start();
        String out=new String(p.getInputStream().readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
        if(p.waitFor()!=0)throw new IOException(out);
        return out;
    }
    static void require(String s,String token)throws Exception{
        if(!s.contains(token))throw new IOException("Missing "+token);
    }
    public static void main(String[] args)throws Exception{
        Path tools=Path.of(args[0],"build-tools","35.0.0");
        String win=System.getProperty("os.name").startsWith("Windows")?".exe":"";
        StringBuilder report=new StringBuilder("# DirectCast v1.0 • debug signed\n\n");
        Map<Path,Path> copies=new LinkedHashMap<>();
        for(String mod:List.of("mobile","tv")){
            Path apk=Path.of(mod,"build/outputs/apk/debug/"+mod+"-debug.apk");
            String signature=run("java","-jar",tools.resolve("lib/apksigner.jar").toString(),"verify","--verbose","--print-certs",apk.toString());
            String meta=run(tools.resolve("aapt"+win).toString(),"dump","badging",apk.toString());
            String xml=run(tools.resolve("aapt"+win).toString(),"dump","xmltree",apk.toString(),"AndroidManifest.xml");
            require(signature,"Verified using v2 scheme (APK Signature Scheme v2): true");
            require(meta,"package: name='com.directcast."+mod+"'");
            require(meta,"sdkVersion:'26'");require(meta,"targetSdkVersion:'35'");
            for(String perm:mod.equals("mobile")?List.of("INTERNET","ACCESS_NETWORK_STATE","FOREGROUND_SERVICE","FOREGROUND_SERVICE_MEDIA_PROJECTION","FOREGROUND_SERVICE_MICROPHONE","RECORD_AUDIO","POST_NOTIFICATIONS"):List.of("INTERNET","ACCESS_NETWORK_STATE"))
                require(meta,"'android.permission."+perm+"'");
            if(mod.equals("tv")){
                require(meta,"leanback-launchable-activity: name='com.directcast.tv.MainActivity'");
                require(xml,"android.intent.category.LEANBACK_LAUNCHER");
                require(xml,"android.software.leanback");require(xml,"android:banner");
            }
            Path dest=Path.of("releases","DirectCast-"+(mod.equals("tv")?"TV":"Mobile")+"-v1.0.apk");
            copies.put(apk,dest);
            String sha=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(apk)));
            report.append("## "+dest.getFileName()+"\n\n"+Files.size(apk)+" bytes • SHA-256 "+sha+"\n\n~~~\n");
            meta.lines().filter(l->l.startsWith("package:")||l.contains("dkVersion")||l.contains("uses-permission")||l.contains("leanback")).forEach(l->report.append(l+"\n"));
            report.append(signature+"\n~~~\n\n");
        }
        Files.createDirectories(Path.of("releases"));
        for(var c:copies.entrySet())Files.copy(c.getKey(),c.getValue(),StandardCopyOption.REPLACE_EXISTING);
        Files.writeString(Path.of("releases/BUILD.md"),report.toString().replace("\r\n","\n").stripTrailing()+"\n");
    }
}
