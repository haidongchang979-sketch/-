import java.nio.file.*;
import java.io.*;
public class TestWrite {
    public static void main(String[] args) throws Exception {
        String path = args[0];
        System.out.println("Trying to write to: " + path);
        try {
            Files.write(Paths.get(path), "Hello from Java".getBytes());
            System.out.println("SUCCESS: Wrote to " + path);
        } catch (Exception e) {
            System.out.println("FAILED: " + e.getMessage());
        }
    }
}