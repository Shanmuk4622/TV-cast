import javax.tools.*;
import com.sun.source.util.JavacTask;
import java.nio.file.*;
import java.util.*;

class Syntax {
    public static void main(String[] args)throws Exception{
        List<Path> files=new ArrayList<>();
        for(String dir:List.of("common/src","platform/java","mobile/src","tv/src","scripts","tests")){
            try(var paths=Files.walk(Path.of(dir))){
                paths.filter(p->p.toString().endsWith(".java")).forEach(files::add);
            }
        }
        var compiler=ToolProvider.getSystemJavaCompiler();
        var diagnostics=new DiagnosticCollector<JavaFileObject>();
        try(var mgr=compiler.getStandardFileManager(diagnostics,null,java.nio.charset.StandardCharsets.UTF_8)){
            var sources=mgr.getJavaFileObjectsFromPaths(files);
            JavacTask task=(JavacTask)compiler.getTask(null,mgr,diagnostics,List.of("--release","17","-proc:none"),null,sources);
            task.parse();
            for(var d:diagnostics.getDiagnostics())System.err.println(d);
            if(!diagnostics.getDiagnostics().isEmpty())System.exit(1);
            System.out.println("Syntax OK for "+files.size()+" Java files. Android types not checked.");
        }
    }
}
