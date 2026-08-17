package ugit.commands;

import ugit.model.Blob;
import ugit.storage.ObjectStore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class HashObjectCommand {
    public static void execute(String[] args) throws IOException {
        if (args.length < 3 || !args[1].equals("-w")) {
            System.err.println("Usage: ugit hash-object -w <file>");
            return;
        }
        
        Path filePath = Paths.get(args[2]);
        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            System.err.println("File not found or is a directory.");
            return;
        }

        byte[] content = Files.readAllBytes(filePath);
        Blob blob = new Blob(content);
        String hash = ObjectStore.writeObject(blob);
        System.out.println(hash);
    }
}
