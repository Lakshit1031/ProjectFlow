import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class StartProjectFlow {
    static final Path run = Path.of(".run").toAbsolutePath();
    static final boolean windows = File.separatorChar == '\\';
    static final List<Process> children = new CopyOnWriteArrayList<>();
    static final Console console = System.console();
    static String db, jwt;

    static String tool(String name) {
        return Path.of(System.getProperty("java.home"), "bin", name + (windows ? ".exe" : "")).toString();
    }
    static boolean listening(int port) {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress("127.0.0.1", port), 600);
            return true;
        } catch (IOException ex) { return false; }
    }
    static String password(String env, String label) {
        String value = System.getenv(env);
        if (value != null) return value;
        if (console == null) throw new IllegalStateException("Open a terminal or set " + env);
        return new String(console.readPassword("%s (input hidden): ", label));
    }
    static ProcessBuilder command(String... args) {
        var pb = new ProcessBuilder(args);
        pb.environment().remove("DB_PASSWORD");
        pb.environment().remove("JWT_KEYSTORE_PASSWORD");
        return pb;
    }
    static void certificate() throws Exception {
        Path file = Path.of(System.getProperty("user.home"), ".projectflow", "projectflow.p12");
        System.out.println("Keystore: " + file);
        boolean create = Files.notExists(file);
        if (create && (console == null || !"y".equalsIgnoreCase(console.readLine(
                "Missing keystore. Create a new local signing key? [y/N] "))))
            throw new IOException("Restore your keystore at the path above and retry.");
        jwt = password("JWT_KEYSTORE_PASSWORD", create ? "Choose a new keystore password (12+ characters)" : "Existing keystore password");
        if (create) {
            if (jwt.length() < 12) throw new IOException("Use at least 12 characters for the new keystore.");
            Files.createDirectories(file.getParent());
            var keytool = command(tool("keytool"), "-genkeypair", "-alias", "projectflow", "-keyalg", "RSA",
                    "-keysize", "3072", "-validity", "3650", "-storetype", "PKCS12", "-keystore", file.toString(),
                    "-storepass:env", "JWT_KEYSTORE_PASSWORD", "-dname", "CN=ProjectFlow");
            keytool.environment().put("JWT_KEYSTORE_PASSWORD", jwt);
            if (keytool.inheritIO().start().waitFor() != 0) throw new IOException("Key generation failed.");
        }
        var store = KeyStore.getInstance("PKCS12");
        try (var in = Files.newInputStream(file)) { store.load(in, jwt.toCharArray()); }
        if (!(store.getKey("projectflow", jwt.toCharArray()) instanceof java.security.interfaces.RSAPrivateKey))
            throw new IOException("Expected RSA private key under alias projectflow.");
        Files.write(run.resolve("public.crt"), store.getCertificate("projectflow").getEncoded());
    }
    static void check() throws Exception {
        for (Process p : children)
            if (!p.isAlive()) throw new IOException("Process " + p.pid() + " stopped. Check logs in " + run);
    }
    static void start(String name, int port) throws Exception {
        Path log = run.resolve(name + ".log");
        var pb = command(tool("java"), "-jar", name + "/target/" + name + "-0.0.1-SNAPSHOT.jar");
        if (name.endsWith("-service")) pb.environment().put("DB_PASSWORD", db);
        if (name.equals("people-service")) pb.environment().put("JWT_KEYSTORE_PASSWORD", jwt);
        if (name.equals("apigateway") || name.equals("project-service") || name.equals("resource-service"))
            pb.command().add("--jwt.public-key=" + run.resolve("public.crt").toUri());
        Process p = pb.redirectErrorStream(true).redirectOutput(log.toFile()).start();
        children.add(p);
        System.out.println("Starting " + name + " PID " + p.pid() + "  Log " + log);
        for (int i=0; i<180; i++) {
            Thread.sleep(1000);
            check();
            if (listening(port) && new String(Files.readAllBytes(log), java.nio.charset.StandardCharsets.UTF_8).contains("Application in ")) return;
        }
        throw new IOException("Startup timed out. See " + log);
    }
    static void launch() throws Exception {
        if (Runtime.version().feature() != 27 || !Files.exists(Path.of(tool("javac"))))
            throw new IOException("Use JDK 27. Check java -version and JAVA_HOME.");
        for (int port : new int[]{8080,8081,8082,8083,8761})
            if (listening(port)) throw new IOException("Port " + port + " is busy. Stop its owner first. See README.md.");
        if (!listening(3306)) throw new IOException("Start MySQL on port 3306 first.");
        Files.createDirectories(run);
        db = password("DB_PASSWORD", "MySQL password for " + System.getenv().getOrDefault("DB_USERNAME", "root"));
        certificate();
        var build = windows ? command("cmd.exe", "/d", "/c", "mvnw.cmd", "-B", "-DskipTests", "package")
                            : command("sh", "mvnw", "-B", "-DskipTests", "package");
        build.environment().put("JAVA_HOME", System.getProperty("java.home"));
        if (build.inheritIO().start().waitFor()!=0) throw new IOException("Build failed. See Maven output above.");
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            for (var p : children.reversed()) if (p.isAlive()) p.destroy();
        }));
        start("eurekaserver",8761);
        start("people-service",8081);
        start("project-service",8082);
        start("resource-service",8083);
        start("apigateway",8080);
        System.out.println("Waiting for service discovery...");
        var client = java.net.http.HttpClient.newHttpClient();
        var probe = java.net.http.HttpRequest.newBuilder(URI.create("http://127.0.0.1:8080/api/v1/auth/login"))
                .timeout(java.time.Duration.ofSeconds(10)).header("Content-Type","application/json")
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString("{}")).build();
        for (int i=0; i<30; i++) {
            check();
            if (client.send(probe, java.net.http.HttpResponse.BodyHandlers.discarding()).statusCode()==400) {
                System.out.println("Open http://127.0.0.1:8080/   Press Ctrl+C here to stop all five services.");
                while (true) { Thread.sleep(3000); check(); }
            }
            Thread.sleep(4000);
        }
        throw new IOException("Login route did not respond as expected. See " + run);
    }
    public static void main(String[] args) {
        try { launch(); }
        catch (Exception e) { System.err.println("ProjectFlow: " + e); System.exit(1); }
    }
}
