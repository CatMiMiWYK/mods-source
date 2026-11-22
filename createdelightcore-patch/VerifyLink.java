import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;

public final class VerifyLink {
    public static void main(String[] args) throws Exception {
        URL[] urls = new URL[args.length];
        for (int i = 0; i < args.length; i++) {
            urls[i] = new File(args[i]).toURI().toURL();
        }
        try (URLClassLoader loader = new URLClassLoader("verify", urls, ClassLoader.getPlatformClassLoader())) {
            Class<?> type = Class.forName("io.github.jasonsimpart.mixin.resourcepack.PathPackResourcesMixin", true, loader);
            System.out.println("VERIFIED ok: " + type.getName() + " methods=" + type.getDeclaredMethods().length);
        }
    }
}
