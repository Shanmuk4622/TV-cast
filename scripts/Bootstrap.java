import java.nio.file.*;
import java.security.MessageDigest;
import java.net.*;
import java.util.HexFormat;

class Bootstrap {
    public static void main(String[] args) throws Exception {
        Path jar = Path.of("gradle/wrapper/gradle-wrapper.jar");
        byte[] data;
        if (Files.exists(jar)) data = Files.readAllBytes(jar);
        else {
            URLConnection c = URI.create("https://raw.githubusercontent.com/gradle/gradle/v8.11.1/gradle/wrapper/gradle-wrapper.jar").toURL().openConnection();
            c.setConnectTimeout(15000);
            c.setReadTimeout(30000);
            try (var stream = c.getInputStream()) { data = stream.readNBytes(200000); }
        }
        String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
        if (!hash.equals("2db75c40782f5e8ba1fc278a5574bab070adccb2d21ca5a6e5ed840888448046"))
            throw new SecurityException("Unexpected Gradle wrapper SHA-256");
        if (!Files.exists(jar)) Files.write(jar, data, StandardOpenOption.CREATE_NEW);
    }
}
