import java.io.IOException;
import java.nio.file.*;
import java.util.*;

// Import a bundled repo into an existing, empty clone. Never replace work or force a push.
class Transfer {
    static String git(Path at, String... args) throws Exception {
        List<String> cmd=new ArrayList<>(List.of("git","-C",at.toString()));
        cmd.addAll(List.of(args));
        Process p=new ProcessBuilder(cmd).redirectInput(ProcessBuilder.Redirect.INHERIT)
            .redirectError(ProcessBuilder.Redirect.INHERIT).start();
        String result=new String(p.getInputStream().readAllBytes(),java.nio.charset.StandardCharsets.UTF_8).trim();
        if(p.waitFor()!=0)throw new IOException("Git failed at "+args[0]+". Resolve the message above, then retry.");
        return result;
    }
    static void require(boolean ok,String message)throws IOException{
        if(!ok)throw new IOException(message);
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=3)throw new IllegalArgumentException("Expected handoff directory, destination and origin URL");
        Path source=Path.of(args[0]).toRealPath(),dest=Path.of(args[1]).toRealPath();
        String origin=args[2];
        require(Files.isDirectory(dest.resolve(".git"),LinkOption.NOFOLLOW_LINKS)
            && Files.isSameFile(dest,Path.of(git(dest,"rev-parse","--show-toplevel"))),"Open the intended Git repository.");
        require(git(dest,"remote","get-url","--all","origin").equals(origin)
            && git(dest,"remote","get-url","--push","--all","origin").equals(origin),"Unexpected Git remote. Nothing pushed.");
        Path bundle=source.resolve("DirectCast-history.bundle");
        git(dest,"bundle","verify",bundle.toString());
        String head=git(dest,"bundle","list-heads",bundle.toString(),"refs/heads/main").split(" ")[0];
        require(head.matches("[0-9a-f]{40}"),"Bundle has no main branch.");
        require(git(dest,"status","--porcelain").isEmpty(),"Destination has local changes. No files overwritten.");
        String existing=git(dest,"branch","--list","main","--format=%(objectname)");
        if(existing.isBlank()){
            require(git(dest,"rev-list","--all","--count").equals("0"),"The destination already contains history. Reconcile manually.");
            try(var files=Files.list(dest)){
                require(files.allMatch(f->f.getFileName().toString().equals(".git")),"Destination must be empty except for .git.");
            }
            git(dest,"fetch","--no-tags",bundle.toString(),"refs/heads/main:refs/heads/main");
        }else require(existing.equals(head),"Destination main differs from the handoff. No history will be replaced.");
        if(!git(dest,"branch","--show-current").equals("main"))git(dest,"switch","main");
        require(git(dest,"rev-parse","HEAD").equals(head),"Unexpected checkout.");
        git(dest,"fsck","--full");
        Path releases=dest.resolve("releases");
        require(Files.isSameFile(releases.toRealPath().getParent(),dest),"Unexpected releases path.");
        String receipt=Files.readString(releases.resolve("BUILD.md"));
        for(String app:List.of("Mobile","TV")){
            String name="DirectCast-"+app+"-v1.0.apk";
            Path from=source.resolve(name),to=releases.resolve(name);
            byte[] raw=Files.readAllBytes(from);
            String digest=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(raw));
            require(receipt.contains("SHA-256 "+digest),"APK checksum mismatch for "+name);
            if(!Files.exists(to))Files.write(to,raw,StandardOpenOption.CREATE_NEW);
            require(Files.isRegularFile(to,LinkOption.NOFOLLOW_LINKS) && Files.mismatch(from,to)==-1,"Existing APK differs. Kept "+to);
        }
        System.out.println("Local project and APKs verified at "+dest);
        require(git(dest,"status","--porcelain").isBlank(),"Unexpected local changes. Push cancelled.");
        System.out.println("Pushing source history to "+origin);
        git(dest,"push","--no-follow-tags","--set-upstream","origin","refs/heads/main:refs/heads/main");
        require(git(dest,"ls-remote","origin","refs/heads/main").startsWith(head+"\t"),"Remote main not confirmed.");
        System.out.println("Remote main verified at "+head);
    }
}
